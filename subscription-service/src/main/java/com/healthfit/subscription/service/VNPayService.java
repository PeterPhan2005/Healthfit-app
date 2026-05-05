package com.healthfit.subscription.service;

import com.healthfit.subscription.config.VNPayConfig;
import com.healthfit.subscription.entity.Payment;
import com.healthfit.subscription.entity.UserSubscription;
import com.healthfit.subscription.repository.PaymentRepository;
import com.healthfit.subscription.repository.UserSubscriptionRepository;
import com.healthfit.subscription.util.VNPayUtil;
import com.healthfit.common.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * VNPay Service for Payment Processing
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VNPayService {

    private final VNPayConfig vnPayConfig;
    private final PaymentRepository paymentRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;

    // Pricing: 99,000 VND/month
    private static final long PRO_MONTHLY_PRICE_VND = 99000;

    /**
     * Create payment URL for PRO subscription
     */
    @Transactional
    public String createPaymentUrl(String userId, int months, HttpServletRequest request) {
        log.info("Creating payment URL for user ID: {}, months: {}", userId, months);

        // Calculate amount
        long amountVND = PRO_MONTHLY_PRICE_VND * months;
        long amountInSmallestUnit = amountVND * 100; // VNPay requires amount * 100

        // Generate transaction reference (only numbers, max 8 digits)
        String txnRef = String.valueOf(System.currentTimeMillis()).substring(5);

        // Create payment record
        Payment payment = Payment.builder()
                .userId(userId)
                .vnpTxnRef(txnRef)
                .amount(amountVND)
                .orderInfo("HealthFit PRO " + months + " thang")
                .status(Payment.PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        // Get IP address (must be valid IPv4)
        String ipAddr = VNPayUtil.getIpAddress(request);
        if (ipAddr.contains(":")) {
            ipAddr = "127.0.0.1"; // Fallback for IPv6
        }

        // Create timestamp
        String vnpCreateDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // Build VNPay params in exact order required by VNPay
        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", vnPayConfig.getVnpTmnCode());
        vnpParams.put("vnp_Amount", String.valueOf(amountInSmallestUnit));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", txnRef);
        vnpParams.put("vnp_OrderInfo", payment.getOrderInfo());
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", vnPayConfig.getVnpReturnUrl());
        vnpParams.put("vnp_IpAddr", ipAddr);
        vnpParams.put("vnp_CreateDate", vnpCreateDate);

        // Build query string for hash (URL encoded)
        String hashData = VNPayUtil.buildQueryString(vnpParams);
        String secureHash = VNPayUtil.hmacSHA512(vnPayConfig.getVnpHashSecret(), hashData);

        // Build final payment URL
        String paymentUrl = VNPayConfig.VNP_PAY_URL + "?" + VNPayUtil.buildPaymentUrl(vnpParams) + "&vnp_SecureHash=" + secureHash;

        log.info("Payment URL created for txnRef: {}, amount: {}", txnRef, amountVND);
        log.debug("Hash data: {}", hashData);
        log.debug("Secure hash: {}", secureHash);
        
        return paymentUrl;
    }

    /**
     * Process VNPay callback
     */
    @Transactional
    public Map<String, String> processCallback(Map<String, String> params) {
        log.info("Processing VNPay callback");

        String vnpSecureHash = params.get("vnp_SecureHash");
        params.remove("vnp_SecureHash");
        params.remove("vnp_SecureHashType");

        // Verify signature
        String signValue = VNPayUtil.hmacSHA512(vnPayConfig.getVnpHashSecret(), VNPayUtil.buildQueryString(params));

        Map<String, String> result = new HashMap<>();

        if (!signValue.equals(vnpSecureHash)) {
            log.error("Invalid signature");
            result.put("status", "error");
            result.put("message", "Invalid signature");
            return result;
        }

        // Get payment info
        String txnRef = params.get("vnp_TxnRef");
        String responseCode = params.get("vnp_ResponseCode");
        String transactionNo = params.get("vnp_TransactionNo");
        String bankCode = params.get("vnp_BankCode");

        Payment payment = paymentRepository.findByVnpTxnRef(txnRef)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        // Update payment
        payment.setVnpResponseCode(responseCode);
        payment.setVnpTransactionNo(transactionNo);
        payment.setVnpBankCode(bankCode);
        payment.setVnpSecureHash(vnpSecureHash);

        if ("00".equals(responseCode)) {
            // Payment successful
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setPaidAt(LocalDateTime.now());

            // Activate PRO subscription
            UserSubscription subscription = userSubscriptionRepository.findByUserId(payment.getUserId())
                    .orElseGet(() -> {
                        UserSubscription newSub = UserSubscription.builder()
                                .userId(payment.getUserId())
                                .isPro(false)
                                .build();
                        // Save immediately to get ID
                        return userSubscriptionRepository.save(newSub);
                    });

            // Calculate expiry date (always 1 month from payment, not extending)
            LocalDateTime expiryDate;
            if (subscription.isProActive()) {
                // Extend existing subscription
                expiryDate = subscription.getProExpiryDate().plusMonths(1);
            } else {
                // New subscription
                expiryDate = LocalDateTime.now().plusMonths(1);
            }

            subscription.setIsPro(true);
            subscription.setProExpiryDate(expiryDate);
            userSubscriptionRepository.save(subscription);

            log.info("PRO subscription activated for user ID: {}, expires: {}", payment.getUserId(), expiryDate);

            result.put("status", "success");
            result.put("message", "Payment successful");
            result.put("txnRef", txnRef);
        } else {
            // Payment failed
            payment.setStatus(Payment.PaymentStatus.FAILED);
            log.warn("Payment failed for txnRef: {}, responseCode: {}", txnRef, responseCode);

            result.put("status", "failed");
            result.put("message", "Payment failed");
            result.put("responseCode", responseCode);
        }

        paymentRepository.save(payment);
        return result;
    }

    /**
     * Get payment history for user
     */
    @Transactional(readOnly = true)
    public List<Payment> getPaymentHistory(String userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}


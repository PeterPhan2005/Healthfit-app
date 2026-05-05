package com.healthfit.subscription.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * VNPay Configuration for Payment Integration
 */
@Configuration
public class VNPayConfig {
    
    public static final String VNP_PAY_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    
    @Value("${vnpay.return-url:http://localhost:8081/api/subscriptions/payment-callback}")
    private String vnpReturnUrl;
    
    @Value("${vnpay.tmn-code:TSPYPMGW}")
    private String vnpTmnCode;
    
    @Value("${vnpay.hash-secret:9RNCXLEJ6D5GQFPY7AAPXNDBY8RHPL4U}")
    private String vnpHashSecret;
    
    public static final String VNP_VERSION = "2.1.0";
    public static final String VNP_COMMAND = "pay";
    public static final String VNP_ORDER_TYPE = "other";
    public static final String VNP_LOCALE = "vn";
    public static final String VNP_CURRENCY_CODE = "VND";
    
    // Getter methods
    public String getVnpReturnUrl() {
        return vnpReturnUrl;
    }
    
    public String getVnpTmnCode() {
        return vnpTmnCode;
    }
    
    public String getVnpHashSecret() {
        return vnpHashSecret;
    }
    
    // Static accessors
    public static String VNP_RETURN_URL;
    public static String VNP_TMN_CODE;
    public static String VNP_HASH_SECRET;
    
    @Value("${vnpay.return-url:http://localhost:8081/api/subscriptions/payment-callback}")
    public void setStaticVnpReturnUrl(String url) {
        VNP_RETURN_URL = url;
    }
    
    @Value("${vnpay.tmn-code:TSPYPMGW}")
    public void setStaticVnpTmnCode(String code) {
        VNP_TMN_CODE = code;
    }
    
    @Value("${vnpay.hash-secret:9RNCXLEJ6D5GQFPY7AAPXNDBY8RHPL4U}")
    public void setStaticVnpHashSecret(String secret) {
        VNP_HASH_SECRET = secret;
    }
}


# HealthFit - AI-Powered Fitness Platform

## 📋 Giới thiệu

HealthFit là một nền tảng fitness toàn diện sử dụng AI để cung cấp:
- **Kế hoạch tập luyện thông minh**: Chương trình 4 tuần được cá nhân hóa theo mục tiêu và trình độ
- **Kế hoạch dinh dưỡng**: Thực đơn 4 tuần với 70+ món ăn Việt Nam, tự động điều chỉnh theo TDEE và workout
- **AI Fitness Coach**: Trợ lý ảo trả lời mọi câu hỏi về dinh dưỡng và tập luyện
- **Theo dõi tiến độ**: Thống kê chi tiết về cân nặng, BMI, calories, và khối lượng tập luyện

## 🏗️ Kiến trúc hệ thống

Hệ thống được xây dựng theo kiến trúc **Microservices** với 7 services độc lập:

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend (React)                      │
│                     http://localhost:5173                    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     API Gateway (Port 8080)                  │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│ Auth Service │    │ User Service │    │Chat Service  │
│   Port 8081  │    │   Port 8082  │    │  Port 8084   │
└──────────────┘    └──────────────┘    └──────────────┘
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│Fitness Svc   │    │ Meal Service │    │Notification  │
│  Port 8083   │    │   Port 8085  │    │  Port 8086   │
└──────────────┘    └──────────────┘    └──────────────┘
                              │
                              ▼
                    ┌──────────────┐
                    │Subscription  │
                    │  Port 8087   │
                    └──────────────┘
```

### Services

| Service | Port | Database | Mô tả |
|---------|------|----------|-------|
| **Auth Service** | 8081 | PostgreSQL | Xác thực, đăng ký, JWT token |
| **User Service** | 8082 | PostgreSQL | Quản lý profile, tính TDEE/BMI |
| **Fitness Service** | 8083 | PostgreSQL | Workout plans, exercise logs |
| **Chat Service** | 8084 | PostgreSQL | AI chatbot với Gemini API |
| **Meal Service** | 8085 | PostgreSQL | Meal plans, nutrition tracking |
| **Notification Service** | 8086 | PostgreSQL | Workout reminders |
| **Subscription Service** | 8087 | PostgreSQL | FREE/PRO membership |

## 🛠️ Công nghệ sử dụng

### Backend
- **Java 17** + **Spring Boot 3.x**
- **Spring Data JPA** + **PostgreSQL**
- **Spring Cloud OpenFeign** (Inter-service communication)
- **JWT Authentication**
- **Google Gemini AI API**

### Frontend
- **React 18** + **TypeScript**
- **Material-UI (MUI)**
- **React Router**
- **Axios**
- **Recharts** (Data visualization)

### Database
- **PostgreSQL 15** (8 databases riêng biệt cho mỗi service)

## 📦 Cài đặt và Chạy

### Yêu cầu hệ thống
- Java 17+
- Node.js 18+
- PostgreSQL 15+
- Maven 3.8+

### 1. Cấu hình Database

Tạo 8 databases trong PostgreSQL:

```sql
CREATE DATABASE auth_db;
CREATE DATABASE user_db;
CREATE DATABASE fitness_db;
CREATE DATABASE chat_db;
CREATE DATABASE meal_db;
CREATE DATABASE notification_db;
CREATE DATABASE subscription_db;
```

### 2. Cấu hình Environment Variables

Tạo file `.env` hoặc cấu hình trong `application.properties` của mỗi service:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/[database_name]
spring.datasource.username=postgres
spring.datasource.password=your_password

# JWT Secret (Auth Service)
jwt.secret=your-secret-key-here

# Gemini API (Chat Service)
gemini.api.key=your-gemini-api-key
```

### 3. Chạy Backend Services

Chạy từng service theo thứ tự:

```bash
# 1. Auth Service
cd auth_service
mvn spring-boot:run

# 2. User Service
cd user_service
mvn spring-boot:run

# 3. Fitness Service
cd fitness-service
mvn spring-boot:run

# 4. Meal Service
cd meal_service
mvn spring-boot:run

# 5. Chat Service
cd chat-service
mvn spring-boot:run

# 6. Notification Service
cd notification-service
mvn spring-boot:run

# 7. Subscription Service
cd subscription-service
mvn spring-boot:run
```

### 4. Chạy Frontend

```bash
cd frontend
npm install
npm run dev
```

Truy cập: http://localhost:5173

## 🔑 API Endpoints chính

### Authentication
```
POST /api/v1/auth/register     - Đăng ký tài khoản
POST /api/v1/auth/login        - Đăng nhập
POST /api/v1/auth/refresh      - Refresh token
```

### User Profile
```
GET  /api/v1/users/profile     - Lấy thông tin profile
POST /api/v1/users/profile     - Tạo/cập nhật profile
GET  /api/v1/users/statistics  - Thống kê user
```

### Workout
```
POST /api/v1/workout/plan/generate        - Tạo workout plan 4 tuần
GET  /api/v1/workout/plan/active          - Lấy plan đang active
POST /api/v1/workout/log                  - Log bài tập
GET  /api/v1/workout/stats/lifetime       - Thống kê lifetime
```

### Meal
```
POST /api/v1/meal/plan/generate           - Tạo meal plan 4 tuần
GET  /api/v1/meal/plan/active             - Lấy plan đang active
POST /api/v1/meal/log                     - Log bữa ăn
GET  /api/v1/meal/today                   - Meal plan hôm nay
```

### Chat
```
POST /api/v1/chat/send                    - Gửi tin nhắn cho AI
GET  /api/v1/chat/history                 - Lịch sử chat
```

### Subscription
```
GET  /api/v1/subscription/status          - Kiểm tra gói đăng ký
POST /api/v1/subscription/upgrade         - Nâng cấp PRO
```

## 📊 Database Schema

### User Service
- `users` - Thông tin user cơ bản
- `user_profiles` - Profile chi tiết (height, weight, goal, TDEE)
- `weight_logs` - Lịch sử cân nặng

### Fitness Service
- `workout_plans` - Kế hoạch tập 4 tuần
- `workout_sessions` - Session theo ngày
- `session_exercises` - Bài tập trong session
- `workout_logs` - Log thực tế đã tập
- `exercises` - Database 100+ bài tập

### Meal Service
- `meal_plans` - Kế hoạch ăn 4 tuần
- `meal_sessions` - Session theo ngày
- `session_meals` - Món ăn trong session
- `diet_logs` - Log thực tế đã ăn
- `meals` - Database 70+ món ăn Việt

## 🎯 Tính năng chính

### 1. Workout Plan Generation
- Tự động tạo chương trình 4 tuần dựa trên:
  - Mục tiêu: Giảm cân / Tăng cơ / Duy trì
  - Trình độ: Beginner / Intermediate / Advanced
  - Thiết bị: Gym / Home / Bodyweight
- Progressive overload tự động
- Rest days hợp lý

### 2. Meal Plan Generation
- Tự động tạo thực đơn 4 tuần:
  - Điều chỉnh theo TDEE và goal
  - Tăng calories vào ngày tập (TDEE + calories burned)
  - Phân bổ: 30% sáng, 40% trưa, 30% tối
  - Ưu tiên carb cao vào ngày tập
- 70+ món ăn Việt Nam truyền thống

### 3. AI Fitness Coach
- Powered by Google Gemini AI
- Trả lời câu hỏi về:
  - Dinh dưỡng và calories
  - Kỹ thuật tập luyện
  - Phân tích tiến độ
- FREE: 25 tin nhắn/ngày
- PRO: Unlimited

### 4. Progress Tracking
- Biểu đồ cân nặng theo thời gian
- Thống kê workout: streak, volume, calories
- Thống kê dinh dưỡng: protein, carbs, fat
- BMI và TDEE tracking

### 5. Workout Reminders
- Nhắc nhở tập luyện hàng ngày
- Tùy chỉnh giờ nhắc
- Bật/tắt linh hoạt

## 🔐 Authentication Flow

1. User đăng ký → Auth Service tạo account
2. User đăng nhập → Nhận JWT access token (15 phút) + refresh token (7 ngày)
3. Mọi request đều gửi kèm: `Authorization: Bearer <token>`
4. Token hết hạn → Dùng refresh token để lấy token mới

## 🌐 Inter-Service Communication

Services giao tiếp với nhau qua:

### 1. REST API (OpenFeign)
```java
// Meal Service gọi User Service
@FeignClient(name = "user-service", url = "${user-service.url}")
public interface UserClient {
    @GetMapping("/api/v1/users/internal/info/{userId}")
    ApiResponse<UserProfileResponse> getUserProfile(@PathVariable String userId);
}
```

### 2. RestTemplate
```java
// Meal Service gọi Workout Service
WorkoutDayInfo workoutInfo = workoutServiceClient.getWorkoutDayInfo(userId, date);
double caloriesBurned = workoutInfo.getCaloriesBurned();
double targetCalories = tdee + caloriesBurned;
```

## 📈 Subscription Model

| Feature | FREE | PRO (99,000 VND/tháng) |
|---------|------|------------------------|
| Workout Plans | ✅ Unlimited | ✅ Unlimited |
| Meal Plans | ✅ Unlimited | ✅ Unlimited |
| AI Chat | 25 messages/day | ✅ Unlimited |
| Progress Tracking | ✅ | ✅ |
| Priority Support | ❌ | ✅ |

## 🧪 Testing

### Test User Account
```
Email: test@example.com
Password: Test123!
```

### Sample API Call
```bash
# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Test123!"}'

# Get Profile (with token)
curl -X GET http://localhost:8082/api/v1/users/profile \
  -H "Authorization: Bearer <your-token>"
```

## 📝 Notes

### Service Dependencies
- **Meal Service** phụ thuộc vào:
  - User Service (lấy TDEE, goal)
  - Workout Service (lấy calories burned)
  
- **Fitness Service** phụ thuộc vào:
  - User Service (lấy fitness level, goal)

### Data Seeding
- Exercises: 100+ bài tập có sẵn trong database
- Meals: 70+ món ăn Việt Nam có sẵn
- Chạy SQL scripts trong `/resources/data.sql` của mỗi service

## 🐛 Troubleshooting

### Service không kết nối được database
```bash
# Kiểm tra PostgreSQL đang chạy
psql -U postgres -l

# Kiểm tra connection string trong application.properties
```

### Frontend không gọi được API
```bash
# Kiểm tra CORS configuration trong mỗi service
# Đảm bảo http://localhost:5173 được allow
```

### JWT token invalid
```bash
# Đảm bảo jwt.secret giống nhau trong Auth Service
# Token có thể hết hạn (15 phút) → dùng refresh token
```

## 👥 Team & Contact

- **Developer**: Phan Huy Phat
- **Email**: 523H0073@student.tdtu.edu.vn

## 📄 License

This project is for educational purposes.

---


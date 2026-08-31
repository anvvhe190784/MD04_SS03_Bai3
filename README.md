# Microservices Architecture: Decomposition, Customer Service & Product Service

> **Môn học / Chuyên đề:** Microservices Architecture, Domain-Driven Design (DDD), Error Standardization & Bean Validation  
> **Repositories:** `MD04_SS03_Bai1` | `MD04_SS03_Bai2` | `MD04_SS03_Bai3`

---

## 1. Bài tập 3: Triển khai Product Service & Bean Validation

### 1.1. Mục tiêu & Công nghệ
- **Ngôn ngữ & Framework:** Java 21, Spring Boot 3.4.3, Spring Data JPA, `spring-boot-starter-validation`.
- **Cơ sở dữ liệu:** PostgreSQL (`product_db`) với connection pool HikariCP.
- **Port:** `8082`
- **Validation:** Áp dụng Jakarta Bean Validation trên `ProductRequestDTO` (`@NotBlank`, `@Min`).
- **Xử lý lỗi:** Bắt `MethodArgumentNotValidException` trong `@RestControllerAdvice` và chuẩn hóa về định dạng `ApiResponseError`.

### 1.2. Cấu trúc Thực thể & DTOs
- **Entity [`Product`](file:///c:/Users/vanan/Downloads/SS03/product-service/src/main/java/com/example/productservice/entity/Product.java)**:
  - `id` (`Long`, Primary Key, Auto-increment)
  - `name` (`String`, not null)
  - `price` (`Double`, not null)
  - `stockQuantity` (`Integer`, not null)
- **DTOs**:
  - [`ProductRequestDTO`](file:///c:/Users/vanan/Downloads/SS03/product-service/src/main/java/com/example/productservice/dto/ProductRequestDTO.java):
    - `name`: `@NotBlank(message = "Tên sản phẩm không được để trống")`
    - `price`: `@NotNull`, `@Min(value = 1, message = "Giá sản phẩm phải lớn hơn 0")`
    - `stockQuantity`: `@NotNull`, `@Min(value = 0, message = "Số lượng tồn kho không được âm")`
  - [`ProductResponseDTO`](file:///c:/Users/vanan/Downloads/SS03/product-service/src/main/java/com/example/productservice/dto/ProductResponseDTO.java):
    - `id`, `name`, `price`, `stockQuantity`

### 1.3. Chuẩn hóa Phản hồi Lỗi Validation (`ApiResponseError`)
Khi gửi request tạo sản phẩm với `price = -500`, hệ thống validation kích hoạt và `GlobalExceptionHandler` trả về format:

```json
{
  "timestamp": "2024-03-20T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Giá sản phẩm phải lớn hơn 0"
}
```

```mermaid
sequenceDiagram
    autonumber
    actor Client as Postman / Client
    participant Controller as ProductController
    participant Validator as Spring Bean Validation
    participant Handler as GlobalExceptionHandler (@RestControllerAdvice)
    participant DB as PostgreSQL (product_db)

    Client->>Controller: POST /api/v1/products (price: -500)
    Controller->>Validator: Validate @Valid ProductRequestDTO
    Validator-->>Handler: throws MethodArgumentNotValidException
    Handler-->>Client: HTTP 400 Bad Request + ApiResponseError JSON
```

### 1.4. Danh sách REST API Endpoints của Product Service

| Method | Endpoint | Yêu cầu nghiệp vụ | Request Body mẫu | Response thành công | Response lỗi (`ApiResponseError`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/products` | Tạo sản phẩm mới (có `@Valid` Bean Validation) | `{"name": "iPhone 16 Pro Max", "price": 1299.0, "stockQuantity": 50}` | `201 Created`<br>`{"id": 1, "name": "iPhone 16 Pro Max", "price": 1299.0, "stockQuantity": 50}` | `400 Bad Request`<br>`{"timestamp": "...", "status": 400, "error": "Bad Request", "message": "Giá sản phẩm phải lớn hơn 0"}` |
| `GET` | `/api/v1/products/{id}` | Lấy chi tiết sản phẩm theo ID | *None* | `200 OK`<br>`{"id": 1, "name": "...", "price": 1299.0, "stockQuantity": 50}` | `404 Not Found`<br>`{"timestamp": "...", "status": 404, "error": "Not Found", "message": "Sản phẩm với ID 99 không tồn tại!"}` |
| `GET` | `/api/v1/products` | Lấy danh sách toàn bộ sản phẩm | *None* | `200 OK`<br>`[...]` | - |
| `DELETE` | `/api/v1/products/{id}` | Xóa sản phẩm theo ID | *None* | `204 No Content` | `404 Not Found` |

---

## 2. Bài tập 2: Customer Service & Chuẩn hóa API Error

- **Port:** `8081` | **DB:** `customer_db` (PostgreSQL)
- **Mã hóa mật khẩu:** BCrypt Password Hashing (`PasswordEncoder`).
- **Endpoints:**
  - `POST /api/v1/customers/register`: Đăng ký, băm mật khẩu, trả về `CustomerResponseDTO` (không chứa password).
  - `GET /api/v1/customers/{id}`: Lấy thông tin khách hàng, ném `ResourceNotFoundException` (404) nếu không thấy.
  - `PUT /api/v1/customers/login`: Đăng nhập, trả về `CustomerResponseDTO` hoặc báo `400 Bad Request` với `"email or password incorrect"`.

---

## 3. Bài tập 1: Kiến trúc Phân rã (Decomposition) & Tư duy DDD

- **3 Standalone Spring Boot Projects:** `customer-service` (8081), `product-service` (8082), `order-service` (8083).
- **Lý do Order chỉ lưu `customerId` mà không lưu cả đối tượng `Customer`:**
  1. *DDD Bounded Context:* Order Context chỉ cần reference định danh người mua, không quản lý thông tin/mật khẩu tài khoản khách hàng.
  2. *Loose Coupling:* Thay đổi cấu trúc bảng Customer không làm gãy Order Service.
  3. *Database-per-Service:* Các database phân tán độc lập không hỗ trợ Foreign Key vật lý.
  4. *Single Source of Truth:* Tránh dữ liệu cũ/lạc hậu (Stale Data).
  5. *Security:* Không sao chép thông tin nhạy cảm (mật khẩu) sang database khác.
  6. *Storage & Efficiency:* Tiết kiệm bộ nhớ và băng thông.

---

## 4. Hướng dẫn Khởi chạy & Kiểm thử

### Khởi chạy Product Service (Port 8082):
```powershell
cd product-service
.\gradlew.bat bootRun
```

### Chạy Automated Tests cho Product Service:
```powershell
cd product-service
.\gradlew.bat test
```
Tất cả 6 test cases trong [`ProductControllerTest`](file:///c:/Users/vanan/Downloads/SS03/product-service/src/test/java/com/example/productservice/ProductControllerTest.java) đều đạt **100% SUCCESS**:
- Kiểm tra validation thất bại khi `price = -500` -> `400 Bad Request` với `ApiResponseError`.
- Kiểm tra validation thất bại khi `name` để trống -> `400 Bad Request`.
- Kiểm tra validation thất bại khi `stockQuantity < 0` -> `400 Bad Request`.
- Kiểm tra tạo sản phẩm thành công khi dữ liệu hợp lệ -> `201 Created`.
- Kiểm tra `GET /api/v1/products/99` không tồn tại -> `404 Not Found`.
- Kiểm tra `GET /api/v1/products` danh sách -> `200 OK`.

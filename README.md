# OmniOrderHub 🚀
> Hệ thống Quản lý Đơn hàng Đa kênh tập trung (Omni-channel Order Management System) kết nối Website, Shopee, TikTok Shop.

OmniOrderHub được phát triển nhằm mục tiêu giúp chủ cửa hàng theo dõi, quản lý sản phẩm, thông tin khách hàng và tự động đồng bộ hóa đơn hàng đa kênh từ các sàn TMĐT về một hệ thống quản trị duy nhất.

---

## 🌟 Tính năng chính

- 🔐 **Xác thực an toàn**: Đăng nhập bằng tài khoản quản trị chủ cửa hàng (`StoreOwner`) thông qua token JWT.
- 📦 **Quản lý Đơn hàng (Order CRUD)**: Xem danh sách phân trang, tìm kiếm, lọc theo trạng thái và theo kênh bán hàng.
- 👥 **Quản lý Khách hàng (Customer Registry)**: Quản lý thông tin liên hệ và lịch sử mua hàng của khách hàng.
- 🏷️ **Quản lý Sản phẩm & Tồn kho (Product & Stock)**: Theo dõi mã SKU, giá bán, tự động trừ kho khi phát sinh đơn hàng.
- 📊 **Báo cáo Thống kê (Dashboard Stats)**: Thống kê doanh thu thực tế, biểu đồ tăng trưởng doanh thu theo ngày và tỷ lệ đơn hàng theo kênh.
- 🔄 **Đồng bộ tự động Shopee**:
  - Webhook nhận thông báo cập nhật đơn hàng tức thời.
  - Bộ lập lịch (Scheduler) tự động quét và đồng bộ các đơn hàng mới mỗi 5 phút.
  - Tự động đồng bộ khách hàng và tạo mã sản phẩm mock khi phát hiện mã sản phẩm (SKU) mới.

---

## 🛠️ Công nghệ sử dụng

### Backend (Spring Boot)
- **Runtime**: Java 17, Spring Boot 3.2.10
- **Database**: PostgreSQL, Spring Data JPA, Hibernate
- **Security**: Spring Security, JWT (Json Web Token)
- **Utilities**: Lombok, Jackson (JSON parser), Apache Commons Codec
- **Build Tool**: Maven

### Frontend (React)
- **Runtime**: Node.js, React 18, Vite
- **Styling**: TailwindCSS, CSS Variables
- **HTTP Client**: Axios

---

## 📐 Kiến trúc dự án (Hexagonal Architecture / DDD)

Dự án tuân thủ mô hình kiến trúc Lục giác (Ports & Adapters) kết hợp Thiết kế hướng tên miền (Domain-Driven Design) để tách biệt mã nguồn cốt lõi khỏi chi tiết kỹ thuật bên ngoài:

```
                  +----------------------------------------------+
                  |                 Infrastructure               |
                  |                                              |
                  |   +--------------------------------------+   |
                  |   |                Domain                |   |
                  |   |                                      |   |
                  |   |   +------------------------------+   |   |
  [Client/UI] ----+-->|-->|      REST Controllers        |   |   |
  (React App)     |   |   +------------------------------+   |   |
                  |   |                  |                   |   |
  [Security] -----+-->|   +------------------------------+   |   |
  (JWT Filter)    |   |   |      Services (Core logic)   |   |   |
                  |   |   +------------------------------+   |   |
                  |   |                  |                   |   |
  [Database] <----+---+---+------------------------------+   |   |
  (PostgreSQL)    |   |   |   Entities & Repositories    |   |   |
                  |   |   +------------------------------+   |   |
                  |   +--------------------------------------+   |
                  |                                              |
  [TMĐT API]  <---+-------[Integration Adapters (Shopee)]        |
                  +----------------------------------------------+
```

### Sắp xếp thư mục backend (`/backend/src/main/java/...`):
- `domain/`: Chứa nghiệp vụ cốt lõi không phụ thuộc vào hạ tầng bên ngoài.
  - `order/`, `customer/`, `product/`, `auth/`, `dashboard/`: Mỗi mô-đun chức năng bao gồm `entity`, `repository`, `service`, `dto` và `controller`.
  - `shared/`: Chứa các thành phần dùng chung như enum, util, security core.
- `infrastructure/`: Các cầu nối (adapters) kỹ thuật.
  - `security/`: Cấu hình Spring Security, CORS, JWT Filter.
  - `integration/`: Đồng bộ API của Shopee (`ShopeeApiClient`, `ShopeeAuthService`), và tương lai là TikTok Shop.

---

## 🚀 Hướng dẫn Cài đặt & Khởi chạy

### Yêu cầu hệ thống
- JDK 17
- Node.js (v18+)
- PostgreSQL (Đã khởi tạo cơ sở dữ liệu `vua_tinh_dau` trên cổng `5432`)

### 1. Cấu hình & Khởi chạy Backend
Di chuyển vào thư mục backend:
```bash
cd backend
```

Cập nhật cấu hình kết nối cơ sở dữ liệu và Shopee API key trong file `src/main/resources/application.properties` nếu cần:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/vua_tinh_dau
spring.datasource.username=postgres
spring.datasource.password=your_password
shopee.partnerId=your_partner_id
shopee.partnerKey=your_partner_key
shopee.redirectUri=http://localhost:8080/api/webhooks/shopee
```

Biên dịch ứng dụng:
```bash
./mvnw.cmd clean compile
```

Chạy bộ kiểm thử (Unit test):
```bash
./mvnw.cmd test
```

Khởi chạy ứng dụng:
```bash
./mvnw.cmd spring-boot:run
```
*Backend sẽ chạy trên cổng `8080` với context path `/api`.*

### 2. Khởi chạy Frontend
Di chuyển vào thư mục frontend:
```bash
cd ../frontend
```

Cài đặt các gói phụ thuộc:
```bash
npm install
```

Khởi chạy máy chủ phát triển:
```bash
npm run dev
```
*Frontend sẽ chạy mặc định tại địa chỉ `http://localhost:5173`.*

---

## 📡 Danh sách API Endpoints chính

| Method | Endpoint | Mô tả | Quyền truy cập |
|---|---|---|---|
| `POST` | `/api/auth/login` | Đăng nhập chủ cửa hàng, trả về JWT Token | Public |
| `GET` | `/api/dashboard/stats` | Thống kê số liệu doanh thu, đơn hàng tổng quan | Yêu cầu JWT |
| `GET` | `/api/orders` | Danh sách đơn hàng (tìm kiếm, lọc theo kênh, trạng thái) | Yêu cầu JWT |
| `POST` | `/api/orders` | Tạo đơn hàng mới | Yêu cầu JWT |
| `PUT` | `/api/orders/{id}/status` | Cập nhật trạng thái đơn hàng (PENDING, CONFIRMED...) | Yêu cầu JWT |
| `GET` | `/api/customers` | Lấy danh sách khách hàng | Yêu cầu JWT |
| `POST` | `/api/webhooks/shopee` | Endpoint tiếp nhận Webhook đồng bộ từ Shopee | Public |

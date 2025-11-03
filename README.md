# ClothingShop (PRM392-ASM)

Một ứng dụng Android mẫu (Clothing Shop) cho việc bán hàng trực tuyến, kèm quản trị nội bộ (admin/employee). Ứng dụng hỗ trợ đăng nhập/đăng ký, duyệt sản phẩm, giỏ hàng, thanh toán (ZaloPay), lịch sử đơn hàng, quản lý sản phẩm/danh mục/thuộc tính cho admin và quản lý đơn cho nhân viên.

## Tổng quan

- Ngôn ngữ: Java (mã nguồn chính trong `app/src/main/java`)
- Build: Gradle (Kotlin DSL) — `app/build.gradle.kts`
- Min SDK: 24, Target/Compile SDK: 35
- JDK: Java 11 (project compileOptions tương ứng)
- Thư viện chính: Firebase (Auth, Storage, Analytics), Retrofit, Glide, Room, ZaloPay AAR (thư mục `app/libs`), Generative AI client dependency, v.v.

File cấu hình quan trọng:

- `app/src/main/AndroidManifest.xml` — liệt kê các Activity chính và quyền
- `app/build.gradle.kts` — dependencies, tính năng (ViewBinding/DataBinding)
- `app/src/main/res/layout/` — nhiều layout/activity/fragment mô tả UI (xem phần "Cấu trúc" bên dưới)
- `app/google-services.json` — cấu hình Firebase (đã có file mẫu trong repo)

## Cấu trúc dự án (chỉ điểm qua)

- `app/`
  - `src/main/java/com/example/` — mã nguồn (chia theo package `ui.customer`, `ui.admin`, `ui.employee`, `ui.auth`, `payment`, ...)
  - `src/main/res/layout/` — chứa các layout XML: activity*\*.xml, fragment*\_.xml, item\_\_.xml, view\_\*.xml
  - `build.gradle.kts` — cấu hình module app
  - `libs/` — chứa `zpdk-release-v3.1.aar` (ZaloPay)

## Tính năng chính

- Xác thực người dùng: đăng nhập, đăng ký, quên mật khẩu (Firebase Auth)
- Màn hình chính (Splash + Main)
- Duyệt danh mục và danh sách sản phẩm
- Tìm kiếm sản phẩm
- Trang chi tiết sản phẩm (hình ảnh, mô tả, variant, size, color)
- Giỏ hàng: thêm/xóa/sửa số lượng, badge giỏ hàng
- Thanh toán/Checkout: tạo đơn, chọn phương thức, tích hợp ZaloPay (deep link `clothingshop://app`)
- Kết quả thanh toán: `PaymentSuccessActivity` / `PaymentResultActivity`
- Lịch sử đơn hàng / chi tiết đơn hàng (customer)
- Hồ sơ người dùng: xem & chỉnh sửa thông tin, cài đặt
- Chat / chatbot (có fragment `fragment_chat_bot.xml`) — tích hợp AI client dependency
- Offline cache/local DB: Room (cấu hình dependencies trong build)
- Quản trị (Admin):
  - Quản lý sản phẩm (create/edit/list)
  - Quản lý danh mục (category)
  - Quản lý thuộc tính: màu (color), size, variant
  - Quản lý nhân viên, vị trí
  - Xem đơn hàng, invoice, báo cáo (order reports)
- Nhân viên (Employee): xem, tìm kiếm và xử lý đơn hàng

## Các Activity/Fragment quan trọng (tóm tắt)

- Splash & Khởi động: `ui.splash.SplashActivity`
- Auth:
  - `ui.auth.login.LoginActivity`
  - `ui.auth.register.RegisterActivity`
  - `ui.auth.forgotpassword.ForgotPasswordActivity`
- Customer:
  - `ui.customer.main.MainActivity` (Tab/Navigation chính)
  - `ui.customer.product.list.ProductListActivity`
  - `ui.customer.product.detail.ProductDetailActivity`
  - `ui.customer.product.search.ProductSearchActivity`
  - `ui.customer.cart.CartActivity`
  - `ui.customer.checkout.CheckoutActivity`
  - `ui.customer.payment.ZaloPayActivity` (Xử lý deep-link từ ZaloPay)
  - `ui.customer.payment.PaymentSuccessActivity`
  - `ui.customer.order.history.CustomerOrderListActivity`
  - `ui.customer.order.detail.CustomerOrderDetailActivity`
- Admin (chỉ mục chính):
  - `ui.admin.main.AdminMainActivity`
  - Product/Category/Variant/Color/Size/Position/Employee management activities & fragments
  - `ui.admin.order.list.AdminOrderListActivity`, `ui.admin.invoice.list.AdminInvoiceListActivity`
- Employee:
  - `ui.employee.main.EmployeeMainActivity`
  - `ui.employee.order.search.OrderSearchActivity`

Danh sách layout chính nằm trong `app/src/main/res/layout/`, ví dụ: `activity_product_list.xml`, `activity_product_detail.xml`, `activity_cart.xml`, `activity_checkout.xml`, `activity_login.xml`, `activity_register.xml`, `activity_admin_main.xml`, `activity_employee_main.xml`, ... (vì repo có rất nhiều layout, bạn có thể xem toàn bộ thư mục để biết chi tiết).

## Các luồng (flows) chính

1. Luồng người dùng (Customer) — Duyệt & Mua hàng

   - Splash -> Main (home)
   - Home/Category -> Product List -> Product Detail
   - Chọn variant/size/color -> Thêm vào giỏ hàng
   - Mở Giỏ hàng (`CartActivity`) -> Kiểm tra đơn -> Checkout
   - Checkout -> Chọn phương thức thanh toán -> Thanh toán (ZaloPayActivity)
   - Nhận callback thanh toán (deep link) -> `PaymentResultActivity`/`PaymentSuccessActivity`
   - Sau khi thanh toán thành công: chuyển đến Order History / Detail

2. Luồng đăng nhập/đăng ký

   - Người dùng mở app -> nếu chưa login: `LoginActivity` hoặc `RegisterActivity`
   - Quên mật khẩu -> `ForgotPasswordActivity`
   - Sau khi đăng nhập thành công -> chuyển về `MainActivity` tương ứng role (customer/employee/admin)

3. Luồng Admin — Quản lý nội dung

   - Admin đăng nhập -> `AdminMainActivity` (Dashboard)
   - Từ dashboard: vào Product Management -> Create/Edit/Delete product
   - Category Management / Variant / Size / Color / Position / Employee Management tương tự (list -> create -> edit)
   - Xem danh sách đơn hàng / hoá đơn -> xem chi tiết -> xử lý
   - Chạy báo cáo đơn hàng (`OrderReportActivity`)

4. Luồng Employee — Xử lý đơn

   - Employee login -> `EmployeeMainActivity`
   - Xem danh sách đơn được giao/relevant -> Mở chi tiết -> Cập nhật trạng thái
   - Tìm kiếm đơn (`OrderSearchActivity`)

5. Luồng Invoice

   - Tạo hoá đơn (admin/employee) -> xem `activity_invoice_create.xml` và `activity_invoice_detail.xml`

6. Luồng Chat / AI
   - Mở `fragment_chat_bot.xml` -> gửi tin nhắn -> xử lý qua backend/AI client (repo có dependency `com.google.ai.client.generativeai`) để trả lời

## Công nghệ & thư viện nổi bật

- Firebase: Auth, Storage, Analytics
- Retrofit + OkHttp + Gson: networking
- Glide: load ảnh
- Room: local database (những file cấu hình và lib đã có trong build.gradle)
- ZaloPay: AAR (`zpdk-release-v3.1.aar`) và Activity `ui.customer.payment.ZaloPayActivity`
- ViewBinding / DataBinding: được bật trong `build.gradle.kts`

## Hướng dẫn build & chạy (quick-start)

Yêu cầu môi trường:

- JDK 11
- Android SDK (API 35 compile)
- Android Studio (recommended)

Build & chạy:

1. Mở project bằng Android Studio (Open -> chọn thư mục `d:/idle/prm392-asm`)
2. Đồng bộ Gradle (Gradle sync) để tải dependencies
3. Nếu muốn build qua terminal PowerShell (Windows):

```powershell
cd d:/idle/prm392-asm
.\gradlew assembleDebug
```

4. Cài APK từ `app/build/outputs/apk/debug/app-debug.apk` hoặc chạy trực tiếp trên emulator/device từ Android Studio.

Lưu ý cấu hình:

- `app/google-services.json` đã có trong repo — kiểm tra xem đây có phải file của dự án Firebase đúng hay không. Nếu không, thay bằng file của dự án Firebase của bạn.
- ZaloPay AAR đã có trong `app/libs` — nếu muốn test thanh toán thực tế, cần cấu hình đúng AppID/Key của ZaloPay sandbox/production theo hướng dẫn ZaloPay.

## Gợi ý tiếp theo / Nâng cấp

- Viết tài liệu kiến trúc (module responsibilities, service endpoints) nếu có backend riêng
- Thêm tests (unit/UI)
- Tách network layer, repository pattern, và thêm DI (Hilt/Dagger) để dễ bảo trì
- Thêm file CONTRIBUTING.md nếu cần nhiều người cộng tác

## Tóm tắt

Đây là một ứng dụng bán hàng hoàn chỉnh trên Android với đầy đủ UX cho người mua, quản trị viên và nhân viên. README này tóm tắt cấu trúc, tính năng và các luồng chính — đủ để người mới vào repo có cái nhìn tổng quan và biết cách build/running dự án.

## Role & Account

```json
String[][] identityData = {
{"admin@clothingshop.com", "admin", "admin123", UserType.ADMIN.getValue()},
{"manager@clothingshop.com", "manager", "manager123", UserType.EMPLOYEE.getValue()},
{"employee1@clothingshop.com", "employee1", "emp123", UserType.EMPLOYEE.getValue()},
{"customer1@gmail.com", "customer1", "cust123", UserType.CUSTOMER.getValue()},
{"customer2@gmail.com", "customer2", "cust123", UserType.CUSTOMER.getValue()}
};
```

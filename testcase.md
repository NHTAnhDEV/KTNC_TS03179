# TÀI LIỆU TEST CASE (`testcase.md`)

> **Mô tả:** Bộ 30 Test Cases được thiết kế bám sát đặc tả nghiệp vụ `BUSINESS_RULES.md` (áp dụng phân vùng tương đương, giá trị biên, negative test), chia rõ cho 3 công cụ: **JUnit 5 (14 TC)**, **TestNG (8 TC)** và **Selenium WebDriver (8 TC)**.

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)
*Phạm vi: `AuthService`, `ProductService`, `DiscountService` (14 Test Cases).*

| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản active | `AuthService.login` | `username="admin", password="Admin@123"` | Trả về `User` có `username="admin"`, `active=true` | Pending |
| TC_JU_02 | Đăng nhập thất bại khi tài khoản bị khóa | `AuthService.login` | `username="lockeduser", password="Lock@123"` | Ném `IllegalStateException("Tai khoan da bi khoa")` | Pending |
| TC_JU_03 | Đăng nhập thất bại khi sai mật khẩu | `AuthService.login` | `username="admin", password="Wrong@123"` | Ném `IllegalArgumentException("Mat khau khong chinh xac")` | Pending |
| TC_JU_04 | Đăng ký tài khoản mới hợp lệ | `AuthService.register` | `user="newuser_01", email="new01@fpt.edu.vn", pass="Pass@123", confirm="Pass@123"` | Trả về `User` mới với `role="USER"`, `active=true` | Pending |
| TC_JU_05 | Đăng ký thất bại khi mật khẩu không đạt chuẩn (Parameterized) | `AuthService.register` | `pass` trong `{"Ab123", "abcdef12", "ABCDEFGH"}` | Ném `IllegalArgumentException` | Pending |
| TC_JU_06 | Thêm sản phẩm mới hợp lệ (chuẩn hóa mã viết hoa) | `ProductService.create` | `code="sp005", name="Tai nghe Sony", price=500000, qty=10, cat="Phu kien"` | Trả về `Product` có `code="SP005"`, `id > 0` | Pending |
| TC_JU_07 | Thêm sản phẩm thất bại khi trùng mã | `ProductService.create` | `code="SP001", name="San pham trung", price=100000, qty=5, cat="Test"` | Ném `IllegalArgumentException` | Pending |
| TC_JU_08 | Cập nhật sản phẩm giữ nguyên mã của chính mình | `ProductService.update` | `id=1, code="SP001", name="Laptop Gaming Updated", price=20000000, qty=8, cat="Laptop"` | Cập nhật thành công, giữ `code="SP001"` | Pending |
| TC_JU_09 | Tìm kiếm và xóa sản phẩm (tồn tại & không tồn tại) | `ProductService.search` / `delete` | `search("SP001")`, `delete(1)`, `delete(999)` | `search` trả về >= 1 SP; `delete(1)=true`; `delete(999)=false` | Pending |
| TC_JU_10 | Tính giá không giảm (biên trên qty=4) | `DiscountService.calculateFinalPrice` | `unitPrice=100000, quantity=4, coupon=""` | `400000.0` | Pending |
| TC_JU_11 | Tính giá giảm 5% theo số lượng (biên dưới qty=5) | `DiscountService.calculateFinalPrice` | `unitPrice=100000, quantity=5, coupon=""` | `475000.0` | Pending |
| TC_JU_12 | Giảm 10% số lượng + mã `SALE10` chạm trần tối đa 100.000đ | `DiscountService.calculateFinalPrice` | `unitPrice=200000, quantity=10, coupon="SALE10"` | `1700000.0` (`afterBulk=1800000`, giảm tối đa `100000`) | Pending |
| TC_JU_13 | Áp mã `VIP50K` khi `subtotal >= 500000` nhưng `afterBulk < 500000` (BR-DISC-03) | `DiscountService.calculateFinalPrice` | `unitPrice=100000, quantity=5, coupon="VIP50K"` | `475000.0` (không giảm thêm vì `afterBulk=475000 < 500000`) | Pending |
| TC_JU_14 | Tính giá thất bại khi đầu vào không hợp lệ (Parameterized) | `DiscountService.calculateFinalPrice` | `(0, 1, "")`, `(100000, 0, "")`, `(100000, 5, "INVALID")` | Ném `IllegalArgumentException` | Pending |

---

## 2. Phần TestNG — Servlet / Integration & Group Test (Tầng `Servlet`)
*Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet` (8 Test Cases, gồm 4 `smoke` và 4 `regression`).*

| Mã TC | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Đăng nhập hợp lệ lưu session & redirect `/products` | `LoginServlet.doPost` | `smoke` | `username="admin", password="Admin@123"` | `session.setAttribute("currentUser", user)` & `sendRedirect("/products")` | Pending |
| TC_TN_02 | Đăng nhập sai mật khẩu forward về `login.jsp` kèm lỗi | `LoginServlet.doPost` | `regression` | `username="admin", password="Wrong@123"` | `setAttribute("error", ...)` & `forward("/WEB-INF/views/login.jsp")` | Pending |
| TC_TN_03 | Mở trang login sau khi đăng ký (`registered=true`) | `LoginServlet.doGet` | `regression` | `param registered="true"` | `setAttribute("success", ...)` & `forward("/WEB-INF/views/login.jsp")` | Pending |
| TC_TN_04 | Đăng ký hợp lệ redirect `/login?registered=true` | `RegisterServlet.doPost` | `smoke` | `newuser_tn / tn@fpt.edu.vn / Pass@123 / Pass@123` | `sendRedirect("/login?registered=true")` | Pending |
| TC_TN_05 | Đăng ký thất bại (xác nhận mật khẩu sai) forward `register.jsp` | `RegisterServlet.doPost` | `regression` | `newuser_tn2 / tn2@fpt.edu.vn / Pass@123 / Diff@123` | `setAttribute("error", ...)` & `forward("/WEB-INF/views/register.jsp")` | Pending |
| TC_TN_06 | Truy cập `GET /products` khi chưa đăng nhập bị redirect `/login` | `ProductServlet.doGet` | `smoke` | `session = null` | `sendRedirect("/login")` | Pending |
| TC_TN_07 | Truy cập `GET /products` khi đã đăng nhập hiển thị danh sách | `ProductServlet.doGet` | `smoke` | `session` có `currentUser` | `setAttribute("products", ...)` & `forward("/WEB-INF/views/products.jsp")` | Pending |
| TC_TN_08 | Gửi `POST /products` khi chưa đăng nhập bị redirect `/login` (BR-PROD-01) | `ProductServlet.doPost` | `regression` | `session = null`, form tạo sản phẩm | `sendRedirect("/login")`, không gọi `productService.create` | Pending |

---

## 3. Phần Selenium — E2E UI Automation Test (Các trang `JSP`)
*Phạm vi: Đăng ký (`/register`), Đăng nhập (`/login`), CRUD & Tìm kiếm Sản phẩm (`/products`) (8 Test Cases, áp dụng POM).*

| Mã TC | Tên Test Case | Trang / Page Object | Các bước thực hiện | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công trên UI | `RegisterPage` | Mở `/register`, nhập user mới duy nhất, email hợp lệ, `Pass@123`, `Pass@123`, bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiển thị `#success-msg` | Pending |
| TC_SE_02 | Đăng ký thất bại khi mật khẩu xác nhận không khớp | `RegisterPage` | Mở `/register`, nhập `Pass@123` và confirm `Wrong@123`, bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` | Pending |
| TC_SE_03 | Đăng nhập thành công trên UI | `LoginPage` | Mở `/login`, nhập `admin`, `Admin@123`, bấm `#btn-login` | Chuyển sang `/products`, hiển thị `#welcome-user` chứa `admin` | Pending |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | `LoginPage` | Mở `/login`, nhập `lockeduser`, `Lock@123`, bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` thông báo tài khoản bị khóa | Pending |
| TC_SE_05 | Thêm mới sản phẩm thành công trên UI | `ProductsPage` | Đăng nhập, điền form sản phẩm mới (`SP901`, `Chuot Logitech`, `450000`, `20`, `Phu kien`), bấm `#btn-save` | Hiển thị `#success-msg`, bảng `#product-table` có dòng `SP901` | Pending |
| TC_SE_06 | Tìm kiếm sản phẩm theo mã/tên | `ProductsPage` | Đăng nhập, nhập `SP001` vào `#search-input`, bấm `#btn-search` | Bảng `#product-table` hiển thị sản phẩm `SP001` | Pending |
| TC_SE_07 | Cập nhật sản phẩm hiện có trên UI | `ProductsPage` | Đăng nhập, bấm nút Sửa sản phẩm đầu tiên, đổi tên sản phẩm, bấm `#btn-save` | Hiển thị `#success-msg` chứa `"Cap nhat san pham thanh cong!"` | Pending |
| TC_SE_08 | Xóa sản phẩm trên UI | `ProductsPage` | Đăng nhập, bấm nút Xóa sản phẩm `SP901` vừa tạo | Hiển thị `#success-msg`, dòng `SP901` không còn trong bảng | Pending |

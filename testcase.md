# Danh sách Test Case — Cinema Ticket Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả thực tế | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 14 (24 lần chạy tham số hóa) | 13 Pass / 1 Fail | Unit test Service, phân vùng & biên |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 8 (3 `smoke`, 5 `regression`) | 7 Pass / 1 Fail | Servlet + Mockito (`smoke` 3/3 Pass) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 8 | 7 Pass / 1 Fail | E2E UI + Screenshot + ExtentReport |
| **Tổng cộng** | **≥ 28** | **30** | **27 Pass / 3 Fail** | 3 Fail tương ứng 3 Bug nghiệp vụ |

## 2. JUnit 5 Test Cases (`AuthService`, `ShowService`, `TicketPricingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập hợp lệ (trim & case-insensitive) | `username="  ADMIN  "`, `password="Admin123"` | Trả về `User` active, `role="ADMIN"` | Trả về đúng `User` `admin`, `role="ADMIN"`, `active=true` | Pass |
| TC_JU_02 | Đăng nhập tài khoản bị khóa | `username="locked"`, `password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | Pass |
| TC_JU_03 | Đăng nhập sai mật khẩu / rỗng | `admin`/`WrongPass1`, `""`/`Admin123`, `null` | Trả về `null` | Trả về `null` cho cả 6 trường hợp | Pass |
| TC_JU_04 | Đăng ký tài khoản hợp lệ | user/email mới, pass `Pass123`, confirm `Pass123` | Tạo `User` với `role="USER"`, `active=true` | Tạo `User` mới `id > 0`, `role="USER"`, `active=true` | Pass |
| TC_JU_05 | Đăng ký lỗi password / trùng / lệch confirm | `12345`, `abcdef`, `123456`, `pass 123`, trùng `admin`, lệch confirm | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` đầy đủ | Pass |
| TC_JU_06 | Tạo suất chiếu hợp lệ & chuẩn hóa mã | `mv-099`, `  Dune 2  `, `120000`, `100`, `Sci-Fi` | Lưu mã `MV-099`, tên `Dune 2` | Lưu đúng mã `MV-099`, tên `Dune 2` | Pass |
| TC_JU_07 | Biên giá vé & số ghế trống | `seats=0`, `seats=500`, `price=0`, `price=5000001`, `seats=-1`, `seats=501` | `0` & `500` hợp lệ; còn lại ném `IllegalArgumentException` | Đạt đúng các biên hợp lệ và ném lỗi biên ngoài | Pass |
| TC_JU_08 | Tạo suất chiếu trùng mã | `code="mv-001"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` | Pass |
| TC_JU_09 | Cập nhật giữ nguyên mã của chính bản ghi | `id=1`, `code="MV-001"`, đổi `title` | Cập nhật thành công | Cập nhật thành công, giữ nguyên `id=1`, `MV-001` | Pass |
| TC_JU_10 | Cập nhật / xóa ID không tồn tại | `id=999999` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả `update` và `delete` | Pass |
| TC_JU_11 | Tìm kiếm suất chiếu | `null`, `"   "`, `"mv-001"`, `"Animation"` | Trả về đủ danh sách hoặc đúng kết quả khớp | Trả về đúng danh sách tương ứng | Pass |
| TC_JU_12 | Tính tổng vé theo bậc số lượng | 1–3 vé (0%), 4–7 vé (10%), ≥8 vé (15%), biên lỗi `price=0`/`qty=0` | Trả về `Math.round(afterBulk)` / ném `IllegalArgumentException` | Tính đúng theo từng bậc và ném lỗi đầu vào | Pass |
| TC_JU_13 | Khuyến mãi `POPCORN20` có trần 150.000 | `price=1000000, qty=1, promo="POPCORN20"`, dưới ngưỡng `300000`, mã sai | Giảm tối đa `150000` -> `850000`; dưới ngưỡng không giảm | Trả về `850000`, dưới ngưỡng `300000`, mã sai ném lỗi | Pass |
| TC_JU_14 | Khuyến mãi `MEMBER10` có trần 80.000 | `price=1000000, qty=1, promo="MEMBER10"` | Kỳ vọng `920000` (`BR-PRICE-03`) | Trả về `900000` (Bug #1: quên áp trần `80000`) | Fail |

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward `/WEB-INF/views/login.jsp` | Forward đúng `/WEB-INF/views/login.jsp` | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | `currentUser != null` | Redirect `/shows` (`BR-AUTH-01`) | Không gọi `sendRedirect("/shows")`, forward `login.jsp` (Bug #2) | Fail |
| TC_NG_03 | `smoke` | `LoginServlet.doPost` hợp lệ | `admin` / `Admin123` | Set `currentUser`, redirect `/shows` | Set `currentUser` và redirect `/shows` | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `locked` / `Locked123` | Set `error`, forward `/WEB-INF/views/login.jsp` | Set `error` và forward `/WEB-INF/views/login.jsp` | Pass |
| TC_NG_05 | `regression` | `RegisterServlet.doPost` hợp lệ | user/email mới, pass khớp | Set `success`, forward `/WEB-INF/views/login.jsp` | Set `success` và forward `/WEB-INF/views/login.jsp` | Pass |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` lỗi validate | `confirmPassword` lệch | Giữ `username`, `email`, forward `register.jsp` | Giữ `username`, `email`, set `error`, forward `register.jsp` | Pass |
| TC_NG_07 | `smoke` | `LogoutServlet.doGet` có session | `session != null` | `session.invalidate()`, redirect `/login` | Gọi `invalidate()` và redirect `/login` | Pass |
| TC_NG_08 | `regression` | `ShowServlet.doGet` chưa đăng nhập | `session == null` | Redirect `/login` | Redirect `/login`, không gọi `ShowService` | Pass |

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `shows.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công | Mở `/register`, nhập user/email/pass động -> `#btn-register` | Hiển thị `#success-msg` | Chuyển về màn hình đăng nhập, hiển thị `#success-msg` | Pass |
| TC_SE_02 | Đăng ký lỗi mật khẩu | Nhập pass lệch confirm -> `#btn-register` | Hiển thị `#error-msg`, giữ `username`/`email` | Hiển thị `#error-msg`, giữ đúng `username` & `email` | Pass |
| TC_SE_03 | Đăng nhập hợp lệ | Nhập `admin` / `Admin123` -> `#btn-login` | Chuyển `/shows`, hiển thị `#welcome-user` | Chuyển `/shows`, `#welcome-user` hiển thị `admin` | Pass |
| TC_SE_04 | Đăng nhập tài khoản bị khóa | Nhập `locked` / `Locked123` -> `#btn-login` | Ở `/login`, hiển thị `#error-msg` | Vẫn ở `/login`, hiển thị lỗi bị khóa tại `#error-msg` | Pass |
| TC_SE_05 | Thêm suất chiếu mới | Tạo `MV-<6 số>` -> `#btn-save` | Hiển thị `#success-msg` và dòng mới trong bảng | Hiển thị `#success-msg` và dòng mới xuất hiện | Pass |
| TC_SE_06 | Sửa suất chiếu | Bấm `#btn-edit-1`, đổi tên -> `#btn-save` | Cập nhật đúng bản ghi, hiển thị `#success-msg` | Cập nhật đúng `MV-001`, hiển thị `#success-msg` | Pass |
| TC_SE_07 | Tìm kiếm suất chiếu | Nhập `MV-001` vào `#search-input` -> `#btn-search` | Lọc còn đúng 1 dòng `MV-001` (`BR-SHOW-08`) | Trả về toàn bộ 6 dòng (Bug #3: `name="q"` vs `keyword`) | Fail |
| TC_SE_08 | Xóa suất chiếu | Tạo `MV-<6 số>` rồi bấm `#btn-delete-{id}` | Xóa khỏi bảng, hiển thị `#success-msg` | Xóa khỏi bảng và hiển thị `#success-msg` | Pass |

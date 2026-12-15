# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Đảm bảo các chức năng xác thực (`/login`, `/register`, `/logout`), quản lý suất chiếu (`/shows`), và tính giá vé/khuyến mãi (`TicketPricingService`) hoạt động đúng theo đặc tả nghiệp vụ `BUSINESS_RULES.md`, đồng thời phát hiện và ghi nhận trung thực các sai lệch (bug).
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5):** `AuthService`, `ShowService`, `TicketPricingService` (14 test cases).
  - **Servlet Test (TestNG + Mockito):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet` (8 test cases, gồm 3 `smoke` và 5 `regression`).
  - **E2E UI Test (Selenium POM):** Luồng `/register`, `/login`, `/shows` (8 test cases).
- **Môi trường & Công cụ:** Java 17, Maven 3.9+, Embedded Tomcat 10.1, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0 (Headless Chrome), ExtentReports 5.1.2, GitHub Actions.
- **Chiến lược dữ liệu test:**
  - JUnit 5: Reset `DataStore.getInstance().reset()` trước mỗi test (`@BeforeEach`), sử dụng `@ParameterizedTest` cho phân vùng tương đương và giá trị biên.
  - TestNG: Mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và Service để cô lập tầng Servlet.
  - Selenium: Sinh dữ liệu động bằng 6 số cuối timestamp (`user_<6 số>`, `MV-<6 số>`) để chạy lặp lại nhiều lần không trùng dữ liệu trên RAM.
- **Tiêu chí Pass / Fail:**
  - Đạt ≥ 28 Test Case (thực hiện 30 Test Case).
  - Nhóm `smoke` chạy Pass 100% (3/3).
  - Mọi sai lệch so với `BUSINESS_RULES.md` phải được giữ nguyên code DEV và ghi nhận Fail kèm minh chứng.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:**
  > "Đọc file `BUSINESS_RULES.md` làm ngữ cảnh chuẩn (RAG). Hãy thiết kế tối thiểu 28 test case chia rõ 3 phần: JUnit 5 (Service), TestNG (Servlet + group smoke), và Selenium POM (E2E UI), áp dụng phân vùng tương đương, giá trị biên và negative test."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI đã trích xuất đầy đủ các rule `BR-AUTH-*`, `BR-SHOW-*`, `BR-PRICE-*` để tạo 30 test case vào `testcase.md`.
  - Sinh viên rà soát lại các giá trị biên quan trọng (`seats=0`, `seats=500`, `ticketPrice=5_000_000`, `POPCORN20` ngưỡng `400_000` / trần `150_000`, `MEMBER10` ngưỡng `200_000` / trần `80_000`) và cập nhật cột kết quả thực tế sau khi chạy.

### Giai đoạn 2: Sinh code JUnit 5 (`Service` & Giá trị biên)
- **Prompt đã dùng:**
  > "Dựa trên `AuthService`, `ShowService`, `TicketPricingService` và `testcase.md`, hãy viết 3 class JUnit 5 trong `src/test/java/com/demo/junit/` dùng `@BeforeEach` gọi `DataStore.getInstance().reset()` và `@ParameterizedTest`."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh `AuthServiceTest`, `ShowServiceTest`, `TicketPricingServiceTest` phủ đủ 14 test case (24 lượt chạy tham số hóa).
  - Sinh viên kiểm tra chạy `mvn test -Pjunit`: 23/24 Pass, phát hiện 1 Fail tại `TC_JU_14` (`testPromoMember10Cap`: kỳ vọng `920000.0`, thực tế `900000.0`).

### Giai đoạn 3: Sinh code TestNG + Mockito (`Servlet` & `smoke`)
- **Prompt đã dùng:**
  > "Viết 8 test case TestNG + Mockito cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet` trong `src/test/java/com/demo/testng/`, gán group `smoke` (≥ 3 TC) và `regression`, đảm bảo chạy được `mvn test -Ptestng -Dgroups=smoke`."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh `AuthServletTestNG` và `ShowServletTestNG`, dùng `@BeforeMethod(alwaysRun = true)` để hook khởi tạo mock vẫn chạy khi lọc `-Dgroups=smoke`.
  - Kết quả chạy: `mvn test -Ptestng -Dgroups=smoke` Pass 3/3; `mvn test -Ptestng` 7/8 Pass, 1 Fail tại `TC_NG_02` (`testLoginDoGetAlreadyAuthenticated`).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > "Áp dụng Page Object Model cho `login.jsp`, `register.jsp`, `shows.jsp` trong `src/test/java/com/demo/selenium/pages/` và viết 8 E2E test trong `tests/CinemaE2ESeleniumTest.java` dùng dữ liệu động theo timestamp, hỗ trợ headless Chrome, xuất ExtentReport và screenshot khi Pass/Fail."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh `LoginPage`, `RegisterPage`, `ShowsPage` và `CinemaE2ESeleniumTest` dùng JUnit 5 `TestWatcher` chụp ảnh vào `target/screenshots/` và đính kèm vào `target/extent-reports/selenium-report.html`.
  - Sinh viên bổ sung logic tự kiểm tra cổng `8080` để tự khởi chạy `AppServer` nếu chưa chạy sẵn, giúp chạy được cả local lẫn CI. Kết quả: 7/8 Pass, 1 Fail tại `TC_SE_07` (`testSearchShow`).

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Prompt đã dùng:**
  > "Tạo file `.github/workflows/ci.yml` chạy JUnit 5, TestNG (`smoke` và full), khởi chạy nền `AppServer` rồi chạy Selenium Headless Chrome, và upload `target/surefire-reports/`, `target/extent-reports/`, `target/screenshots/` lên Artifacts."
- **AI Code Review & Quyết định tiếp thu:**
  - AI đề xuất thêm `if: always()` và `continue-on-error: true` cho các suite có seeded bug để workflow vẫn chạy hết cả 3 công cụ và upload đầy đủ báo cáo, riêng step `smoke` bắt buộc Pass 100%. Sinh viên giữ nguyên cấu hình này vì phù hợp với yêu cầu bảo vệ.
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 (`TicketPricingService.java`, dòng 40–41):** `MEMBER10` quên áp dụng trần giảm tối đa `80.000 VNĐ` (`PROMO_MEMBER_CAP`), làm `calculateTotal(1_000_000, 1, "MEMBER10")` trả về `900.000` thay vì `920.000` theo `BR-PRICE-03` (`TC_JU_14` Fail).
  2. **Bug #2 (`LoginServlet.java`, dòng 25–28):** `doGet` không kiểm tra `session.getAttribute("currentUser") != null` để `sendRedirect("/shows")` mà luôn forward về `login.jsp`, vi phạm `BR-AUTH-01` (`TC_NG_02` Fail).
  3. **Bug #3 (`shows.jsp`, dòng 85):** Ô tìm kiếm `#search-input` đặt `name="q"` trong khi `ShowServlet.doGet()` đọc `req.getParameter("keyword")`, khiến tìm kiếm luôn trả về toàn bộ danh sách thay vì lọc theo từ khóa theo `BR-SHOW-08` (`TC_SE_07` Fail).

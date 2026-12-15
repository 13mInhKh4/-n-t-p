package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ShowsPage;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CinemaE2ESeleniumTest {

    private static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    private static Tomcat embeddedTomcat;
    private static ExtentReports extent;
    private WebDriver driver;
    private ExtentTest extentTest;

    @RegisterExtension
    TestWatcher watcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            captureAndLog(context.getDisplayName(), context.getRequiredTestMethod().getName(), true, null);
            quitDriver();
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            captureAndLog(context.getDisplayName(), context.getRequiredTestMethod().getName(), false, cause);
            quitDriver();
        }

        @Override
        public void testAborted(ExtensionContext context, Throwable cause) {
            quitDriver();
        }
    };

    @BeforeAll
    static void startServerAndReport() throws LifecycleException {
        if (!isPortOpen("localhost", 8080)) {
            embeddedTomcat = AppServer.createAndStart(8080);
        }
        Path reportDir = Paths.get("target", "extent-reports");
        try {
            Files.createDirectories(reportDir);
            Files.createDirectories(Paths.get("target", "screenshots"));
        } catch (IOException ignored) {
        }
        ExtentSparkReporter spark = new ExtentSparkReporter(reportDir.resolve("selenium-report.html").toString());
        spark.config().setDocumentTitle("Cinema Ticket Mini - Selenium Report");
        spark.config().setReportName("E2E UI Test Report (POM)");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @AfterAll
    static void stopServerAndFlushReport() throws LifecycleException {
        if (extent != null) {
            extent.flush();
        }
        if (embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        extentTest = extent.createTest(testInfo.getDisplayName());
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"))
                || "true".equalsIgnoreCase(System.getenv("CI"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900", "--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
    }

    private void captureAndLog(String displayName, String methodName, boolean passed, Throwable cause) {
        String screenshotRelPath = null;
        if (driver instanceof TakesScreenshot ts) {
            try {
                File src = ts.getScreenshotAs(OutputType.FILE);
                String status = passed ? "PASS" : "FAIL";
                Path dest = Paths.get("target", "screenshots", methodName + "_" + status + ".png");
                Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
                screenshotRelPath = "../screenshots/" + dest.getFileName();
            } catch (Exception ignored) {
            }
        }
        if (extentTest != null) {
            if (passed) {
                if (screenshotRelPath != null) {
                    extentTest.pass("PASSED: " + displayName,
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotRelPath).build());
                } else {
                    extentTest.pass("PASSED: " + displayName);
                }
            } else {
                if (screenshotRelPath != null) {
                    extentTest.fail(cause,
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotRelPath).build());
                } else {
                    extentTest.fail(cause);
                }
            }
        }
    }

    private void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket ignored = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private String uniqueSuffix() {
        String ts = String.valueOf(System.currentTimeMillis());
        return ts.substring(ts.length() - 6);
    }

    private ShowsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        return new ShowsPage(driver);
    }

    @Test
    @Order(1)
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công")
    void testRegisterSuccess() {
        String suffix = uniqueSuffix();
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("user_" + suffix, "user_" + suffix + "@example.com", "Pass123", "Pass123");

        String success = registerPage.getSuccessMessage();
        assertTrue(success.contains("Đăng ký thành công"), "Expected success message, got: " + success);
    }

    @Test
    @Order(2)
    @DisplayName("TC_SE_02: Đăng ký lỗi mật khẩu xác nhận giữ lại username và email")
    void testRegisterPasswordMismatch() {
        String suffix = uniqueSuffix();
        String username = "bad_" + suffix;
        String email = "bad_" + suffix + "@example.com";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass123", "Mismatch123");

        String error = registerPage.getErrorMessage();
        assertFalse(error.isEmpty());
        assertEquals(username, registerPage.getUsernameValue());
        assertEquals(email, registerPage.getEmailValue());
    }

    @Test
    @Order(3)
    @DisplayName("TC_SE_03: Đăng nhập hợp lệ chuyển sang trang /shows")
    void testLoginSuccess() {
        ShowsPage showsPage = loginAsAdmin();
        assertTrue(driver.getCurrentUrl().contains("/shows"));
        assertTrue(showsPage.getWelcomeText().contains("admin"));
    }

    @Test
    @Order(4)
    @DisplayName("TC_SE_04: Đăng nhập tài khoản bị khóa hiển thị lỗi tại /login")
    void testLoginLockedAccount() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("khóa"));
    }

    @Test
    @Order(5)
    @DisplayName("TC_SE_05: Thêm suất chiếu mới thành công")
    void testCreateShow() {
        ShowsPage showsPage = loginAsAdmin();
        String code = "MV-" + uniqueSuffix();

        showsPage.fillAndSaveShow(code, "Inception SE", "120000", "90", "Sci-Fi");

        assertTrue(showsPage.getSuccessMessage().contains("thành công"));
        assertTrue(showsPage.hasShowCode(code));
    }

    @Test
    @Order(6)
    @DisplayName("TC_SE_06: Sửa suất chiếu cập nhật đúng bản ghi")
    void testUpdateShow() {
        ShowsPage showsPage = loginAsAdmin();
        String newTitle = "Updated Title " + uniqueSuffix();

        showsPage.clickEditById(1);
        showsPage.fillAndSaveShow("MV-001", newTitle, "105000", "75", "Action");

        assertTrue(showsPage.getSuccessMessage().contains("Cập nhật"));
        assertTrue(showsPage.getRowTextByCode("MV-001").contains(newTitle));
    }

    @Test
    @Order(7)
    @DisplayName("TC_SE_07: Tìm kiếm suất chiếu theo mã MV-001 (BR-SHOW-08)")
    void testSearchShow() {
        ShowsPage showsPage = loginAsAdmin();
        showsPage.search("MV-001");

        assertEquals(1, showsPage.getRowCount(), "Expected 1 matching row for MV-001");
        assertTrue(showsPage.hasShowCode("MV-001"));
    }

    @Test
    @Order(8)
    @DisplayName("TC_SE_08: Xóa suất chiếu mới tạo khỏi bảng")
    void testDeleteShow() {
        ShowsPage showsPage = loginAsAdmin();
        String code = "MV-" + uniqueSuffix();

        showsPage.fillAndSaveShow(code, "Temp Show", "80000", "40", "Comedy");
        assertTrue(showsPage.hasShowCode(code));

        int id = showsPage.getShowIdByCode(code);
        showsPage.clickDeleteById(id);

        assertTrue(showsPage.getSuccessMessage().contains("xóa"));
        assertFalse(showsPage.hasShowCode(code));
    }
}

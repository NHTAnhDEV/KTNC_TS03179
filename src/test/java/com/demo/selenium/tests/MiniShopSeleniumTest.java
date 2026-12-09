package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Selenium E2E UI Tests (POM)")
public class MiniShopSeleniumTest {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String SCREENSHOT_DIR = "target/screenshots";
    private static final String CREATED_CODE = "SP901";

    private static ExtentReports extent;
    private WebDriver driver;
    private ExtentTest currentTest;

    @BeforeAll
    static void initReport() throws IOException {
        Files.createDirectories(Paths.get("target/extent-reports"));
        Files.createDirectories(Paths.get(SCREENSHOT_DIR));
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/selenium-report.html");
        spark.config().setDocumentTitle("Mini Shop - Selenium E2E Report");
        spark.config().setReportName("SOF309 Selenium Automation Report");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @AfterAll
    static void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1366,768");
        driver = new ChromeDriver(options);
        currentTest = extent.createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String captureScreenshot(String fileName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = Paths.get(SCREENSHOT_DIR, fileName + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin@123");
    }

    @Test
    @Order(1)
    @DisplayName("TC_SE_01: Dang ky tai khoan moi thanh cong tren UI")
    void testRegisterSuccess() {
        try {
            RegisterPage registerPage = new RegisterPage(driver);
            registerPage.open(BASE_URL);
            String unique = String.valueOf(System.currentTimeMillis() % 100000);
            registerPage.register("user_" + unique, "user" + unique + "@fpt.edu.vn", "Pass@123", "Pass@123");

            LoginPage loginPage = new LoginPage(driver);
            String success = loginPage.getSuccessMessage();
            assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
            assertTrue(success.toLowerCase().contains("thanh cong"));

            String path = captureScreenshot("TC_SE_01_register_success");
            currentTest.pass("Dang ky thanh cong").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_01_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(2)
    @DisplayName("TC_SE_02: Dang ky that bai khi mat khau xac nhan khong khop")
    void testRegisterPasswordMismatch() {
        try {
            RegisterPage registerPage = new RegisterPage(driver);
            registerPage.open(BASE_URL);
            registerPage.register("user_err02", "err02@fpt.edu.vn", "Pass@123", "Wrong@123");

            String error = registerPage.getErrorMessage();
            assertTrue(driver.getCurrentUrl().contains("/register"));
            assertTrue(error.toLowerCase().contains("khong khop"));

            String path = captureScreenshot("TC_SE_02_register_mismatch");
            currentTest.pass("Hien thi loi dung").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_02_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(3)
    @DisplayName("TC_SE_03: Dang nhap thanh cong tren UI")
    void testLoginSuccess() {
        try {
            loginAsAdmin();
            ProductsPage productsPage = new ProductsPage(driver);
            assertTrue(driver.getCurrentUrl().contains("/products"));
            assertTrue(productsPage.getWelcomeText().contains("admin"));

            String path = captureScreenshot("TC_SE_03_login_success");
            currentTest.pass("Dang nhap thanh cong").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_03_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(4)
    @DisplayName("TC_SE_04: Dang nhap that bai voi tai khoan bi khoa")
    void testLoginLockedAccount() {
        try {
            LoginPage loginPage = new LoginPage(driver);
            loginPage.open(BASE_URL);
            loginPage.login("lockeduser", "Lock@123");

            String error = loginPage.getErrorMessage();
            assertTrue(driver.getCurrentUrl().contains("/login"));
            assertTrue(error.toLowerCase().contains("khoa"));

            String path = captureScreenshot("TC_SE_04_login_locked");
            currentTest.pass("Chan tai khoan bi khoa dung").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_04_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(5)
    @DisplayName("TC_SE_05: Them moi san pham thanh cong tren UI")
    void testCreateProductSuccess() {
        try {
            loginAsAdmin();
            ProductsPage productsPage = new ProductsPage(driver);
            productsPage.fillAndSaveProduct(CREATED_CODE, "Chuot Logitech", "450000", "20", "Phu kien");

            assertTrue(productsPage.getSuccessMessage().toLowerCase().contains("them san pham thanh cong"));
            assertTrue(productsPage.hasProductCode(CREATED_CODE));

            String path = captureScreenshot("TC_SE_05_create_product");
            currentTest.pass("Them san pham thanh cong").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_05_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(6)
    @DisplayName("TC_SE_06: Tim kiem san pham theo ma SP001")
    void testSearchProduct() {
        try {
            loginAsAdmin();
            ProductsPage productsPage = new ProductsPage(driver);
            productsPage.search("SP001");

            assertTrue(productsPage.hasProductCode("SP001"));
            assertEquals(1, productsPage.getRowCount());

            String path = captureScreenshot("TC_SE_06_search_product");
            currentTest.pass("Tim kiem san pham chinh xac").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_06_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(7)
    @DisplayName("TC_SE_07: Cap nhat san pham hien co tren UI")
    void testUpdateProduct() {
        try {
            loginAsAdmin();
            ProductsPage productsPage = new ProductsPage(driver);
            productsPage.clickEditForCode("SP001");
            productsPage.updateNameAndSave("Laptop Gaming Updated UI");

            assertTrue(productsPage.hasSuccessMessage(),
                    "Ky vong cap nhat thanh cong nhung bi loi (DEV bug: input hidden name='productId' thay vi 'id')");
            assertTrue(productsPage.getSuccessMessage().toLowerCase().contains("cap nhat san pham thanh cong"));

            String path = captureScreenshot("TC_SE_07_update_product");
            currentTest.pass("Cap nhat san pham thanh cong").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_07_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }

    @Test
    @Order(8)
    @DisplayName("TC_SE_08: Xoa san pham vua tao tren UI")
    void testDeleteProduct() {
        try {
            loginAsAdmin();
            ProductsPage productsPage = new ProductsPage(driver);
            productsPage.clickDeleteForCode(CREATED_CODE);

            assertTrue(productsPage.getSuccessMessage().toLowerCase().contains("xoa san pham thanh cong"));
            assertFalse(productsPage.hasProductCode(CREATED_CODE));

            String path = captureScreenshot("TC_SE_08_delete_product");
            currentTest.pass("Xoa san pham thanh cong").addScreenCaptureFromPath(path);
        } catch (AssertionError | Exception e) {
            String path = captureScreenshot("TC_SE_08_FAIL");
            currentTest.fail(e.getMessage()).addScreenCaptureFromPath(path);
            throw e;
        }
    }
}

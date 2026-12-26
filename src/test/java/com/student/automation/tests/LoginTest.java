package com.student.automation.tests;

import com.student.automation.pages.LoginPage;
import com.student.automation.utils.ExcelReader;
import java.util.Map;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest {

    private static final String BASE_URL =
            System.getProperty("baseUrl", "https://www.saucedemo.com/");

    private WebDriver driver;
    private static final Logger CDP_LOG =
            Logger.getLogger("org.openqa.selenium.devtools");
    private static final Logger CHROMIUM_LOG =
            Logger.getLogger("org.openqa.selenium.chromium");

    static {
        CDP_LOG.setLevel(Level.SEVERE);
        CHROMIUM_LOG.setLevel(Level.SEVERE);
    }

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return ExcelReader.read("testdata/login-data.xlsx", "Login");
    }

    @Test(dataProvider = "loginData")
    public void loginTest(String testCase, String username, String password,
                          String expectedResult, String expectedMessage) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(username, password);

        if (expectedResult.equalsIgnoreCase("SUCCESS")) {
            Assertions.assertThat(loginPage.isLoginSuccessful()).as(testCase).isTrue();
        } else {
            loginPage.assertFailedLoginAlert();
            Assertions.assertThat(loginPage.getErrorMessage()).as(testCase).isEqualTo(expectedMessage);
        }

        System.out.println("PASSED: " + testCase
                + " | username=" + username
                + " | expected=" + expectedResult);
    }

    @Test
    public void hardAssertLoginBerhasil() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("standard_user", "secret_sauce");

        Assertions.assertThat(loginPage.isLoginSuccessful())
                .as("URL harus halaman inventory").isTrue();
        Assertions.assertThat(loginPage.isInventoryDisplayed())
                .as("Daftar produk harus tampil").isTrue();
    }

    @Test
    public void softAssertLoginGagal() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked_out_user", "secret_sauce");
        String error = loginPage.getErrorMessage();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(error)
                .as("Pesan error harus menyebut user terkunci")
                .contains("locked out");
        softly.assertThat(loginPage.isLoginButtonDisplayed())
                .as("Tombol login harus tampil")
                .isTrue();
        softly.assertThat(loginPage.isInventoryDisplayed())
                .as("Inventory tidak boleh tampil")
                .isFalse();

        softly.assertAll();
    }
}

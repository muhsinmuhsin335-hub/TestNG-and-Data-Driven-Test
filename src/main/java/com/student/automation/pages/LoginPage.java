package com.student.automation.pages;

import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String url) {
        driver.get(url);
    }

    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(loginButton).click();
    }

    public boolean isLoginSuccessful() {
        return wait.until(ExpectedConditions.urlContains("inventory"));
    }

    public boolean isInventoryDisplayed() {
        return !driver.findElements(By.id("inventory_container")).isEmpty();
    }

    public boolean isLoginButtonDisplayed() {
        return !driver.findElements(loginButton).isEmpty();
    }

    public void assertFailedLoginAlert() {
        boolean displayed = wait.until(
                ExpectedConditions.visibilityOfElementLocated(errorMessage)).isDisplayed();
        Assertions.assertThat(displayed)
                .as("Login error must be displayed")
                .withFailMessage("Login error is not displayed")
                .isTrue();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }
}

package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeInput = By.id("product-code");
    private final By nameInput = By.id("product-name");
    private final By priceInput = By.id("product-price");
    private final By quantityInput = By.id("product-quantity");
    private final By categoryInput = By.id("product-category");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMessage = By.id("success-msg");
    private final By errorMessage = By.id("error-msg");
    private final By tableRows = By.cssSelector("#product-table tbody tr");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillAndSaveProduct(String code, String name, String price, String quantity, String category) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput)).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(priceInput).clear();
        driver.findElement(priceInput).sendKeys(price);
        driver.findElement(quantityInput).clear();
        driver.findElement(quantityInput).sendKeys(quantity);
        driver.findElement(categoryInput).clear();
        driver.findElement(categoryInput).sendKeys(category);
        driver.findElement(saveButton).click();
    }

    public void search(String keyword) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public void clickEditForCode(String code) {
        By editBtn = By.cssSelector("tr[data-product-code='" + code + "'] .btn-edit");
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
    }

    public void clickDeleteForCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-product-code='" + code + "'] .btn-delete");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public void updateNameAndSave(String newName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).clear();
        driver.findElement(nameInput).sendKeys(newName);
        driver.findElement(saveButton).click();
    }

    public boolean hasProductCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-product-code='" + code + "']"));
        return !rows.isEmpty();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successMessage).isEmpty();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }
}

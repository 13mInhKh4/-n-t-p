package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ShowsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeInput = By.id("code");
    private final By titleInput = By.id("title");
    private final By ticketPriceInput = By.id("ticketPrice");
    private final By seatsInput = By.id("seats");
    private final By genreInput = By.id("genre");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");
    private final By tableRows = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillAndSaveShow(String code, String title, String price, String seats, String genre) {
        WebElement codeEl = wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput));
        codeEl.clear();
        codeEl.sendKeys(code);

        WebElement titleEl = driver.findElement(titleInput);
        titleEl.clear();
        titleEl.sendKeys(title);

        WebElement priceEl = driver.findElement(ticketPriceInput);
        priceEl.clear();
        priceEl.sendKeys(price);

        WebElement seatsEl = driver.findElement(seatsInput);
        seatsEl.clear();
        seatsEl.sendKeys(seats);

        WebElement genreEl = driver.findElement(genreInput);
        genreEl.clear();
        genreEl.sendKeys(genre);

        driver.findElement(saveButton).click();
    }

    public void clickEditById(int id) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-edit-" + id))).click();
    }

    public void clickDeleteById(int id) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-delete-" + id))).click();
    }

    public void search(String keyword) {
        WebElement searchEl = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        searchEl.clear();
        searchEl.sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean hasShowCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-show-code='" + code + "']")).isEmpty();
    }

    public int getShowIdByCode(String code) {
        WebElement row = driver.findElement(By.cssSelector("tr[data-show-code='" + code + "']"));
        List<WebElement> cells = row.findElements(By.tagName("td"));
        return Integer.parseInt(cells.get(0).getText().trim());
    }

    public String getRowTextByCode(String code) {
        return driver.findElement(By.cssSelector("tr[data-show-code='" + code + "']")).getText();
    }
}

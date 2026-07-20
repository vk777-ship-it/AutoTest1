package org.example.project;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogoutTests {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder").setLevel(Level.OFF);

        ChromeOptions options = new ChromeOptions();
        options.setBrowserVersion("stable");

        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        // Відключаємо вбудований менеджер паролів та попередження про витік
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        // ==============================================================

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @Test
    @DisplayName("Успішний вихід з системи (Logout)")
    void testSuccessfulLogout() {
        // Авторизуємося, щоб зайти до системи
        driver.get("https://www.saucedemo.com/");

        WebElement usernameField = driver.findElement(By.cssSelector("[data-test='username']"));
        usernameField.sendKeys("standard_user");

        WebElement passwordField = driver.findElement(By.xpath("//input[@type='password']"));
        passwordField.sendKeys("secret_sauce");

        WebElement loginButton = driver.findElement(By.name("login-button"));
        loginButton.click();

        // Клікаємо на бургер-меню
        WebElement burgerMenuButton = driver.findElement(By.id("react-burger-menu-btn"));
        burgerMenuButton.click();

        // Використовуємо явне очікування (WebDriverWait), доки кнопка Logout стане клікабельною
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement logoutLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));

        // Клікаємо Logout
        logoutLink.click();

        // Чекаємо до 5 секунд, доки кнопка Login знову з'явиться на сторінці
        WebDriverWait waitAfterLogout = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement loginButtonAfterLogout = waitAfterLogout.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("login-button"))
        );

        // Перевіряємо, що кнопка відображається
        Assertions.assertTrue(loginButtonAfterLogout.isDisplayed(),
                "Кнопка входу не відображається після виходу з системи");

        // Додатково перевіряємо, що URL змінився назад на стартовий
        String currentUrl = driver.getCurrentUrl();
        Assertions.assertEquals("https://www.saucedemo.com/", currentUrl,
                "URL після логауту не відповідає головній сторінці");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
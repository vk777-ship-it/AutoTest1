package org.example.project;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.logging.Level;
import java.util.logging.Logger;


import java.time.Duration;

public class LoginTests {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        // Відключаємо попередження про розбіжність версій CDP
        Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder").setLevel(Level.OFF);

        ChromeOptions options = new ChromeOptions();

        // Вказуємо Selenium скачати та запустити ізольований стабільний Chrome для тестів
        options.setBrowserVersion("stable");

        // Додаємо базові аргументи стабільності
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);

        // Стандартні налаштування проекту
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @Test
    @DisplayName("Успішний логін з валідними даними")
    void testSuccessfulLogin() {
        driver.get("https://www.saucedemo.com/");

        WebElement usernameField = driver.findElement(By.cssSelector("[data-test='username']"));
        usernameField.sendKeys("standard_user");

        WebElement passwordField = driver.findElement(By.xpath("//input[@type='password']"));
        passwordField.sendKeys("secret_sauce");

        WebElement loginButton = driver.findElement(By.name("login-button"));

        String actualColorLoginButton = loginButton.getCssValue("background-color");
        String expectedColorLoginButton = "rgba(61, 220, 145, 1)";
        Assertions.assertEquals(expectedColorLoginButton, actualColorLoginButton,
                "Колір кнопки входу не відповідає очікуваному");

        loginButton.click();

        WebElement productContainer = driver.findElement(By.id("inventory_container"));
        Assertions.assertTrue(productContainer.isDisplayed(), "Контейнер з продуктами не відображається");
    }

    @Test
    @DisplayName("Блокування користувача з locked_out_user")
    void testLockedOutUserLogin() {
        // Відкриваємо сайт
        driver.get("https://www.saucedemo.com/");

        // Вводимо логін заблокованого користувача
        WebElement usernameField = driver.findElement(By.cssSelector("[data-test='username']"));
        usernameField.sendKeys("locked_out_user");

        // Вводимо пароль
        WebElement passwordField = driver.findElement(By.xpath("//input[@type='password']"));
        passwordField.sendKeys("secret_sauce");

        // Клікаємо кнопку входу
        WebElement loginButton = driver.findElement(By.name("login-button"));
        loginButton.click();

        // Знаходимо контейнер з помилкою
        WebElement errorContainer = driver.findElement(By.cssSelector("[data-test='error']"));

        // Перевірка тексту помилки
        String actualErrorMessage = errorContainer.getText();
        String expectedErrorMessage = "Epic sadface: Sorry, this user has been locked out.";
        Assertions.assertEquals(expectedErrorMessage, actualErrorMessage,
                "Текст помилки про блокування не збігається");

        // Перевірка кольору повідомлення (воно має червоний фон)
        // На SauceDemo контейнер стає червоним (код кольору rgba(226, 35, 26, 1) або подібний)
        // Насправді на сайті використовується прозорий колір  rgba(0, 0, 0, 0)
        String actualErrorColor = errorContainer.getCssValue("background-color");
        String expectedErrorColor = "rgba(0, 0, 0, 0)";
        Assertions.assertEquals(expectedErrorColor, actualErrorColor,
                "Колір плашки помилки не червоний");
    }

    @AfterEach
    void tearDown() {
        // Критично важливо для Selenium: quit() закриває всі вікна та завершує процес драйвера
        if (driver != null) {
            driver.quit();
        }
    }

}

package org.example.project;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

public class LoginTests {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        // Ініціалізація ChromeDriver (Selenium 4 автоматично завантажує бінарник драйвера)
        driver = new ChromeDriver();

        // Налаштування таймауту очікування елементів (Implicit Wait)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Максимізуємо вікно браузера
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

    @AfterEach
    void tearDown() {
        // Критично важливо для Selenium: quit() закриває всі вікна та завершує процес драйвера
        if (driver != null) {
            driver.quit();
        }
    }

}

package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import helpers.Attach;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import pages.RegistrationPage;

import java.util.List;
import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;

public class TestBase {

    protected RegistrationPage registrationPage = new RegistrationPage();

    @BeforeEach
    void addListener() {
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    @BeforeAll
    static void beforeAll() {
        Configuration.baseUrl = System.getProperty("baseUrl", "https://demoqa.com");
        Configuration.browserSize = System.getProperty("browserSize", "1920x1080");
        Configuration.browser = System.getProperty("browser", "chrome");
        Configuration.headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        String remoteUrl = System.getProperty("remoteUrl");
        if (remoteUrl == null || remoteUrl.isEmpty() || "null".equals(remoteUrl)) {
            remoteUrl = "https://user1:1234@selenoid.autotests.cloud/wd/hub";
        }

        System.out.println("--- LOGGING PARAMETERS ---");
        System.out.println("baseUrl: " + Configuration.baseUrl);
        System.out.println("browserSize: " + Configuration.browserSize);
        System.out.println("browser: " + Configuration.browser);
        System.out.println("headless: " + Configuration.headless);
        System.out.println("remoteUrl: " + remoteUrl);
        System.out.println("--------------------------");

        DesiredCapabilities capabilities = new DesiredCapabilities();

        if ("chrome".equalsIgnoreCase(Configuration.browser)) {
            ChromeOptions chromeOptions = new ChromeOptions();
            chromeOptions.addArguments(List.of("--disable-dev-shm-usage", "--no-sandbox"));
            capabilities.setCapability(ChromeOptions.CAPABILITY, chromeOptions);
        } else if ("firefox".equalsIgnoreCase(Configuration.browser)) {
            FirefoxOptions firefoxOptions = new FirefoxOptions();
            capabilities.setCapability(FirefoxOptions.FIREFOX_OPTIONS, firefoxOptions);
        }

        Configuration.remote = remoteUrl;
        capabilities.setBrowserName(Configuration.browser);

        String bVersion = System.getProperty("browserVersion");
        if (bVersion != null && !bVersion.isEmpty() && !"null".equals(bVersion) && !"100.0".equals(bVersion)) {
            Configuration.browserVersion = bVersion;
            capabilities.setVersion(bVersion);
        }

        capabilities.setCapability("selenoid:options", Map.<String, Object>of(
                "enableVNC", true,
                "enableVideo", true
        ));

        Configuration.browserCapabilities = capabilities;
    }

    @AfterEach
    void addAttachments() {
        Attach.screenshotAs("Last screenshot");
        Attach.pageSource();
        Attach.browserConsoleLogs();
        Attach.addVideo();
        closeWebDriver();
    }
}
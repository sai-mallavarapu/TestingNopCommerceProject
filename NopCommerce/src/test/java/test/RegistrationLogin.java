package test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.By;

import pages.RegistrationPage;
import utils.ExcelUtils;
import pages.LoginPage;
import listeners.ExtentReportListener;

import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Listeners(listeners.ExtentReportListener.class)
public class RegistrationLogin {

	WebDriver driver;
	WebDriverWait wait;
	private static final Logger logger = LogManager.getLogger(RegistrationLogin.class);

	// Step counter for logging
	private static int stepCounter;

	@BeforeMethod
	public void setup() {
		stepCounter = 1; // reset step count for each test
		logStep("Starting browser");
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		// Pass driver to Listener so it can capture screenshots
		ExtentReportListener.setDriver(driver);
	}

	private void logStep(String message) {
		logger.info("Step " + stepCounter++ + ": " + message);
	}

	@Test(dataProvider = "registrationData", priority = 1)
	public void testRegistration(String firstName, String lastName, String email, String company, String gender,
			String newsletter, String password, String confirmPassword) {

		logStep("Navigating to Registration Page");
		driver.get("https://demo.nopcommerce.com/register");

		RegistrationPage reg = new RegistrationPage(driver);

		logStep("Selecting gender: " + gender);
		reg.selectGender(gender);

		logStep("Entering First Name: " + firstName);
		reg.enterFirstName(firstName);

		logStep("Entering Last Name: " + lastName);
		reg.enterLastName(lastName);

		logStep("Entering Email: " + email);
		reg.enterEmail(email);

		logStep("Entering Company: " + company);
		reg.enterCompany(company);

		logStep("Setting Newsletter Subscription: " + newsletter);
		reg.setNewsletterSubscription(newsletter);

		logStep("Entering Password");
		reg.enterPassword(password);

		logStep("Confirming Password");
		reg.enterConfirmPassword(confirmPassword);

		logStep("Clicking Register Button");
		reg.clickRegister();

		logStep("Validating Registration Success Message");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("result")));
		Assert.assertTrue(driver.getPageSource().contains("Your registration completed"),
				"Registration failed for: " + email);

		logStep(" Registration completed successfully for: " + email);
	}

	@Test(dataProvider = "loginData", priority = 2)
	public void testLogin(String email, String password) {
		logStep("Navigating to Login Page");
		driver.get("https://demo.nopcommerce.com/login");

		LoginPage loginPage = new LoginPage(driver);

		logStep("Entering Email: " + email);
		loginPage.enterEmail(email);

		logStep("Entering Password");
		loginPage.enterPassword(password);

		logStep("Clicking Login Button");
		loginPage.clickLogin();

		logStep("Validating Login Success");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("My account")));

		Assert.assertTrue(driver.getPageSource().contains("My account"), "Login failed - My account link not found!");

		logStep(" Login successful for user: " + email);
	}

	@AfterMethod
	public void tearDown() {
		logStep("Closing Browser");
		if (driver != null) {
			driver.quit();
		}
	}

	@DataProvider(name = "registrationData")
	public Object[][] getRegistrationData() {
		String filePath = System.getProperty("user.dir") + "/src/test/resources/TestData.xlsx";
		return ExcelUtils.getSheetData(filePath, "Sheet1");
	}

	@DataProvider(name = "loginData")
	public Object[][] getLoginData() {
		String filePath = System.getProperty("user.dir") + "/src/test/resources/TestData.xlsx";
		return ExcelUtils.getSheetData(filePath, "Sheet2");
	}
}

package project;


import org.openqa.selenium.*;
//import org.openqa.selenium.chrome.ChromeDriver;
//import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
//import org.openqa.selenium.firefox.FirefoxDriver;
//import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;
import org.testng.annotations.*;
//import io.github.bonigarcia.wdm.WebDriverManager;

public class Demoblazeedge {

    WebDriver driver;
    String fixedUser = "sindhuDemo"; 
    String fixedPassword = "123";  

    @BeforeClass
    public void setup() {
    	// Set the EdgeDriver path
        System.setProperty("webdriver.edge.driver", 
                "C:\\Users\\akhil\\Downloads\\edgedriver_win64\\msedgedriver.exe");

        // Create Edge options if needed
        EdgeOptions options = new EdgeOptions();

        // Launch Edge
        driver = new EdgeDriver(options);
        driver.manage().window().maximize();
        driver.get("https://www.demoblaze.com");
    }

    @Test(priority = 1, groups = {"sanity"})
    public void signUpAndLoginTest() throws InterruptedException {
        // Open Sign-Up modal
        driver.findElement(By.id("signin2")).click();
        Thread.sleep(2000); // Wait for the modal to appear

        // Fill sign-up form
        driver.findElement(By.id("sign-username")).sendKeys(fixedUser);
        driver.findElement(By.id("sign-password")).sendKeys(fixedPassword);
        driver.findElement(By.xpath("//button[text()='Sign up']")).click();

        // Handle alert after clicking Sign up
        Thread.sleep(2000);
        Alert alert = driver.switchTo().alert();
        String alertText = alert.getText();
        System.out.println("Signup Alert: " + alertText);
        alert.accept(); // Click OK on alert

        // If user already exists, close the signup modal explicitly
        if (alertText.contains("This user already exist.")) {
            System.out.println("User already exists → Closing signup modal.");
            Thread.sleep(1000);

            // Click the Close (×) button on the modal
            WebElement closeBtn = driver.findElement(By.xpath("//div[@id='signInModal']//button[@class='close']"));
            closeBtn.click();

            Thread.sleep(2000); // Wait for modal to complete
        }

        // ---- Login flow ----
        driver.findElement(By.id("login2")).click();
        Thread.sleep(2000); // Wait for login modal to appear

        driver.findElement(By.id("loginusername")).sendKeys(fixedUser);
        driver.findElement(By.id("loginpassword")).sendKeys(fixedPassword);
        driver.findElement(By.xpath("//button[text()='Log in']")).click();

        Thread.sleep(3000); // Wait for login to complete
        WebElement welcomeMsg = driver.findElement(By.id("nameofuser"));
        Assert.assertTrue(welcomeMsg.getText().contains("Welcome"), "Login failed!");
        System.out.println("Login successful!");
    }

    @Test(priority = 2, groups = {"regression"}, dependsOnMethods = {"signUpAndLoginTest"})
    public void addToCartTest() throws InterruptedException {
        driver.findElement(By.linkText("Phones")).click();
        Thread.sleep(2000);

        driver.findElement(By.linkText("Nokia lumia 1520")).click();
        Thread.sleep(2000);

        driver.findElement(By.xpath("//a[@class='btn btn-success btn-lg']")).click();
        Thread.sleep(2000);

        Alert alert = driver.switchTo().alert();
        System.out.println("Add to Cart Alert: " + alert.getText());
        alert.accept();
    }

    @Test(priority = 3, groups = {"regression"}, dependsOnMethods = {"addToCartTest"})
    public void purchaseTest() throws InterruptedException {
        driver.findElement(By.id("cartur")).click();
        Thread.sleep(3000);

        WebElement cartItem = driver.findElement(By.xpath("//td[text()='Nokia lumia 1520']"));
        Assert.assertTrue(cartItem.isDisplayed(), "Product not added to cart!");

        // Place order
        driver.findElement(By.xpath("//button[text()='Place Order']")).click();
        Thread.sleep(2000);

        // Fill purchase form
        driver.findElement(By.id("name")).sendKeys("Sindhu");
        driver.findElement(By.id("country")).sendKeys("India");
        driver.findElement(By.id("city")).sendKeys("Hyderabad");
        driver.findElement(By.id("card")).sendKeys("1234567890123456");
        driver.findElement(By.id("month")).sendKeys("12");
        driver.findElement(By.id("year")).sendKeys("2025");

        driver.findElement(By.xpath("//button[text()='Purchase']")).click();
        Thread.sleep(3000);

        // Verify success message
        WebElement confirmMsg = driver.findElement(By.xpath("//h2[text()='Thank you for your purchase!']"));
        Assert.assertTrue(confirmMsg.isDisplayed(), "Purchase failed!");

        System.out.println("Purchase Completed Successfully");

        // Close confirmation
        driver.findElement(By.xpath("//button[text()='OK']")).click();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }
}

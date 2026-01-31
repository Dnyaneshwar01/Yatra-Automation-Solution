package com.yatra.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class YatraAutomationScript {

    public static void main(String[] args) throws InterruptedException {

        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("--start-maximized");
        chromeOptions.addArguments("--disable-notifications");
        WebDriver driver = new ChromeDriver(chromeOptions);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20L));
        driver.get("https://www.yatra.com/");

        By popUpLocator = By.xpath("//div[contains(@class,'style_popup')]");
        if (driver.findElement(popUpLocator).isDisplayed()) {
            handlingLoginPopUp(wait);
        }

        By departureDataButtonLocator = By.xpath("//div[@aria-label='Departure Date inputbox' and @role='button']//div[starts-with(@class,'css-')]");
        WebElement deparatureDateButton = wait.until(ExpectedConditions.visibilityOfElementLocated(departureDataButtonLocator));
        deparatureDateButton.click();

        WebElement currentMonthWebElement = selectTheMonthFromCalender(wait, 0);
        WebElement nextMonthWebElement = selectTheMonthFromCalender(wait, 1);

        String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
        String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);

        System.out.println(lowestPriceForCurrentMonth);
        System.out.println(lowestPriceForNextMonth);
        compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);
    }

    private static String getMeLowestPrice(WebElement currentMonthWebElement) throws InterruptedException {
        By priceLocator = By.xpath(".//span[contains(@class,'custom-day-content')]");
        List<WebElement> currentMonthpriceList = currentMonthWebElement.findElements(priceLocator);
        int lowestPrice = Integer.MAX_VALUE;
        Thread.sleep(3000);

        WebElement priceElement = null;
        for (WebElement price : currentMonthpriceList) {
            String priceString = price.getText();
            if (priceString.length() > 0) {
                priceString = priceString.replace("₹", "").replace(",", "");

                int priceInt = Integer.valueOf(priceString);
                if (priceInt < lowestPrice) {
                    lowestPrice = priceInt;
                    priceElement = price;
                }
            }
        }

        WebElement dateElement = priceElement.findElement(By.xpath(".//ancestor::div[@role='option']"));
        String result = dateElement.getAttribute("aria-label") + "--- price is Rs" + lowestPrice;
        return result;
    }

    public static WebElement selectTheMonthFromCalender(WebDriverWait wait, int index) {
        By calenderMonthsLocator = By.xpath("//div[@class='react-datepicker__month-container']");
        List<WebElement> calenderMonthsList = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calenderMonthsLocator));
        WebElement currentCalendarWebElement = calenderMonthsList.get(index);
        return currentCalendarWebElement;
    }

    public static void compareTwoMonthsPrices(String currentMonthPrice, String nextMonthPrice) {
        int currentMonthRsIndex = currentMonthPrice.indexOf("Rs");
        int nextMonthRsIndex = nextMonthPrice.indexOf("Rs");

        String currentPrice = currentMonthPrice.substring(currentMonthRsIndex + 2);
        String nextPrice = nextMonthPrice.substring(nextMonthRsIndex + 2);

        int current = Integer.parseInt(currentPrice);
        int next = Integer.parseInt(nextPrice);

        if (current < next) {
            System.out.println("The lowest price for the two months is : " + current);
        } else if (current == next) {
            System.out.println("Price is same for both months..!! chose whatever you prefer..!!");

        } else {
            System.out.println("The lowest prince for the two month is : " + next);
        }
    }

    public static void handlingLoginPopUp(WebDriverWait wait) {
        By popUpCloseLocator = By.xpath("//section[contains(@class,'style_box')]//img[@alt='cross']");
        try {
            WebElement popUpClose = wait.until(ExpectedConditions.visibilityOfElementLocated(popUpCloseLocator));
            popUpClose.click();
        } catch (TimeoutException e) {
            System.out.println("Pop up not shown in screen!!");
        }

    }

}
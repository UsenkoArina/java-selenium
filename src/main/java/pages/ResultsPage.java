package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ResultsPage {
    public ResultsPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath="//tr[2]/td[2]/b/a")
    private WebElement productId;

    public boolean isInitialized() {
        return this.productId.isDisplayed();
    }

    public String getProductId(){
        return this.productId.getText();
    }

}

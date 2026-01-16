package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class HomePage {
    public HomePage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    @FindBy(name="keyword")
    private WebElement searchField;

    @FindBy(name="searchProducts")
    private WebElement searchButton;

    public boolean isInitialized() {
        return this.searchField.isDisplayed();
    }

    public void search(String searchText){
        this.searchField.sendKeys(searchText);
        this.searchButton.click();
    }

    public void writeInSearchField(String text){
        this.searchField.sendKeys(text);
    }

    public String getSearchButtonName(){
        return this.searchButton.getAttribute("value");
    }
}

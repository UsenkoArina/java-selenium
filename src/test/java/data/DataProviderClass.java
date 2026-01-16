package data;
import java.awt.print.Book;
import java.util.ArrayList;
import java.util.Iterator;
import org.testng.annotations.DataProvider;

public class DataProviderClass {
    @DataProvider(name = "userData")
    public static Object[][] getUserData() {
        return new Object[][] {
                {"Emily", "emily55@gmail.com"},
                {"Aria", "ariasmith@gmail.com"},
                {"Mike", "mikemike25@gmail.com"}
        };

    }

}





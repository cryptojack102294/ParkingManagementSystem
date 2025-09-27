
package theme;
import com.formdev.flatlaf.FlatLightLaf ;

public class MyCustomUI extends FlatLightLaf  {
    public static boolean setup() {
        return setup( new MyCustomUI() );
    }
    @Override
    public String getName() {
        return "MyCustomUI";
    }
}

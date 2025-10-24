import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CaptureUtil {
    public static void takeScreenshot(Component component, String actionName) {
        try {
            // Tentukan ukuran screenshot
            Rectangle rect = new Rectangle(component.getSize());
            BufferedImage captureImage = new BufferedImage(rect.width, rect.height, BufferedImage.TYPE_INT_ARGB);
            component.paint(captureImage.getGraphics());

            // Buat folder 'captures' jika belum ada
            File capturesDir = new File("captures");
            if (!capturesDir.exists()) {
                capturesDir.mkdirs();
            }

            // Buat nama file yang unik
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = String.format("captures/%s_%s.png", actionName, timestamp);

            // Simpan file
            ImageIO.write(captureImage, "png", new File(fileName));
            System.out.println("Screenshot saved to: " + fileName);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
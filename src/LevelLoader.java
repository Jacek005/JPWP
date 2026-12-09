import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class LevelLoader {

    public static BufferedImage loadMap(String fileName, int targetSize) {
        File file = new File("res/" + fileName);

        try {
            BufferedImage rawImage = ImageIO.read(file);
            if (rawImage == null) {
                System.err.println("Błąd: Plik nie jest poprawnym obrazem: " + file.getAbsolutePath());
                return null;
            }

            // Skalujemy mapę do dokładnego kwadratu 640x640 na jednolitym białym tle
            BufferedImage scaledMap = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = scaledMap.createGraphics();

            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, targetSize, targetSize);

            // Ostre krawędzie bez rozmywania kolorów (kluczowe dla detekcji ścian i pułapek)
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(rawImage, 0, 0, targetSize, targetSize, null);
            g2d.dispose();

            return scaledMap;

        } catch (IOException e) {
            System.err.println("Nie znaleziono pliku mapy pod ścieżką: " + file.getAbsolutePath());
            return null;
        }
    }
}
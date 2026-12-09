import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Uruchamiamy interfejs w bezpiecznym wątku graficznym Swinga (EDT)
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Matematyczny Labirynt");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);

            GamePanel gamePanel = new GamePanel();
            window.add(gamePanel);
            window.pack(); // Dopasowuje rozmiar okna dokładnie do wnętrza (pasek tytułu nie ucina mapy)

            window.setLocationRelativeTo(null); // Wyśrodkowanie na monitorze
            window.setVisible(true);
        });
    }
}
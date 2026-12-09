import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel {
    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;
    public static final int TOP_BAR_HEIGHT = 80;
    public static final int MAP_SIZE = 640;
    public static final int MAP_X = (SCREEN_WIDTH - MAP_SIZE) / 2;
    public static final int MAP_Y = TOP_BAR_HEIGHT;

    private static final int[][] ANSWER_POSITIONS = {
            {78, 66},
            {562, 66},
            {562, 578}
    };
    private static final String[] HARD_LABELS = {"A", "B", "C"};
    private static final int ANSWER_TRIGGER_RADIUS = 32;

    private boolean inMenu = true;
    private BufferedImage currentMap;
    private String currentLevelName = "";

    private final KeyHandler keyHandler = new KeyHandler();
    private final Player player = new Player();
    private final MathQuiz mathQuiz = new MathQuiz();
    private final Timer gameLoop;

    private JButton btnEasy;
    private JButton btnMedium;
    private JButton btnHard;
    private JButton btnExit;
    private JButton btnBackToMenu;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(new Color(30, 34, 42));
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        this.setLayout(null);
        this.addKeyListener(keyHandler);

        initButtons();

        gameLoop = new Timer(16, e -> {
            updateGame();
            repaint();
        });

        showMenu();
    }

    private void initButtons() {
        int btnWidth = 300;
        int btnHeight = 55;
        int centerX = (SCREEN_WIDTH - btnWidth) / 2;

        btnEasy = createButton("ŁATWY", centerX, 250, btnWidth, btnHeight);
        btnEasy.addActionListener(e -> startLevel("latwy1.png", "Łatwy (1/3)", MathQuiz.EASY));

        // Tymczasowo ładują latwy1.png – gdy będą gotowe mapy, wystarczy zmienić nazwę pliku
        btnMedium = createButton("ŚREDNI", centerX, 325, btnWidth, btnHeight);
        btnMedium.addActionListener(e -> startLevel("sredni1.png", "Średni (1/3)", MathQuiz.MEDIUM));

        btnHard = createButton("TRUDNY", centerX, 400, btnWidth, btnHeight);
        btnHard.addActionListener(e -> startLevel("trudny1.png", "Trudny (1/3)", MathQuiz.HARD));

        btnExit = createButton("WYJDŹ Z GRY", centerX, 495, btnWidth, btnHeight);
        btnExit.addActionListener(e -> System.exit(0));

        btnBackToMenu = createButton("Menu", SCREEN_WIDTH - 145, 20, 120, 40);
        btnBackToMenu.addActionListener(e -> showMenu());

        this.add(btnEasy);
        this.add(btnMedium);
        this.add(btnHard);
        this.add(btnExit);
        this.add(btnBackToMenu);
    }

    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setBounds(x, y, width, height);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setFocusable(false);
        return button;
    }

    private void showMenu() {
        inMenu = true;
        gameLoop.stop();
        keyHandler.reset();

        btnEasy.setVisible(true);
        btnMedium.setVisible(true);
        btnHard.setVisible(true);
        btnExit.setVisible(true);
        btnBackToMenu.setVisible(false);
        repaint();
    }

    private void startLevel(String mapFileName, String levelLabel, int difficulty) {
        BufferedImage loaded = LevelLoader.loadMap(mapFileName, MAP_SIZE);
        if (loaded == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie udało się wczytać pliku: res/" + mapFileName,
                    "Błąd ładowania mapy",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        currentMap = loaded;
        currentLevelName = levelLabel;
        inMenu = false;

        player.resetAll();
        mathQuiz.generateQuestion(difficulty);
        keyHandler.reset();

        btnEasy.setVisible(false);
        btnMedium.setVisible(false);
        btnHard.setVisible(false);
        btnExit.setVisible(false);
        btnBackToMenu.setVisible(true);

        this.requestFocusInWindow();
        gameLoop.start();
        repaint();
    }

    private void updateGame() {
        if (inMenu) return;

        int dx = 0;
        int dy = 0;
        if (keyHandler.up) dy -= 1;
        if (keyHandler.down) dy += 1;
        if (keyHandler.left) dx -= 1;
        if (keyHandler.right) dx += 1;

        if (dx != 0 || dy != 0) {
            player.move(dx, dy, currentMap);
        }

        if (player.isTouchingTrap(currentMap)) {
            handleDamage("Wpadłeś w pułapkę! Tracisz życie.");
            return;
        }

        checkAnswerRooms();
    }

    private void checkAnswerRooms() {
        int playerCenterX = player.getX() + Player.SIZE / 2;
        int playerCenterY = player.getY() + Player.SIZE / 2;

        for (int i = 0; i < 3; i++) {
            int distX = playerCenterX - ANSWER_POSITIONS[i][0];
            int distY = playerCenterY - ANSWER_POSITIONS[i][1];

            if (distX * distX + distY * distY <= ANSWER_TRIGGER_RADIUS * ANSWER_TRIGGER_RADIUS) {
                if (i == mathQuiz.getCorrectIndex()) {
                    gameLoop.stop();
                    keyHandler.reset();
                    JOptionPane.showMessageDialog(
                            this,
                            "Brawo! Poprawna odpowiedź!",
                            "Poziom ukończony",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    showMenu();
                } else {
                    handleDamage("Błędna odpowiedź! Tracisz życie.");
                }
                return;
            }
        }
    }

    private void handleDamage(String message) {
        gameLoop.stop();
        keyHandler.reset();
        player.loseLife();
        repaint();

        if (player.getLives() <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    message + "\nStraciłeś wszystkie życia! Koniec gry.",
                    "Game Over",
                    JOptionPane.ERROR_MESSAGE
            );
            showMenu();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    message + "\nPozostałe życia: " + player.getLives(),
                    "Uwaga",
                    JOptionPane.WARNING_MESSAGE
            );
            player.resetPosition();
            this.requestFocusInWindow();
            gameLoop.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (inMenu) {
            drawMenu(g);
        } else {
            drawGame(g);
        }
    }

    private void drawMenu(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 44));
        drawCenteredText(g, "MATEMATYCZNY LABIRYNT", SCREEN_WIDTH / 2, 130);

        g.setColor(new Color(180, 185, 195));
        g.setFont(new Font("Arial", Font.PLAIN, 22));
        drawCenteredText(g, "Wybierz poziom trudności", SCREEN_WIDTH / 2, 190);
    }

    private void drawGame(Graphics g) {
        int difficulty = mathQuiz.getCurrentDifficulty();

        // 1. Górny pasek z zadaniem
        g.setColor(new Color(22, 25, 32));
        g.fillRect(0, 0, SCREEN_WIDTH, TOP_BAR_HEIGHT);

        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Poziom: " + currentLevelName, 25, 32);
        g.drawString("Życia: " + player.getLives(), 25, 60);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, difficulty == MathQuiz.HARD ? 24 : 28));
        String prompt = (difficulty == MathQuiz.HARD)
                ? "Policz f'(x) dla:  " + mathQuiz.getEquationText()
                : "Rozwiąż:  " + mathQuiz.getEquationText();
        drawCenteredText(g, prompt, SCREEN_WIDTH / 2, TOP_BAR_HEIGHT / 2);

        // 2. Mapa labiryntu
        if (currentMap != null) {
            g.drawImage(currentMap, MAP_X, MAP_Y, null);
        }

        // 3. Odpowiedzi w narożnikach (i legenda dla pochodnych)
        String[] answers = mathQuiz.getAnswers();
        g.setColor(new Color(20, 90, 210));

        if (difficulty == MathQuiz.EASY) {
            g.setFont(new Font("Arial", Font.BOLD, 22));
            for (int i = 0; i < 3; i++) {
                drawCenteredText(g, answers[i], MAP_X + ANSWER_POSITIONS[i][0], MAP_Y + ANSWER_POSITIONS[i][1]);
            }
        } else if (difficulty == MathQuiz.MEDIUM) {
            g.setFont(new Font("Arial", Font.BOLD, 17));
            for (int i = 0; i < 3; i++) {
                String[] lines = answers[i].split("\n");
                int ansX = MAP_X + ANSWER_POSITIONS[i][0];
                int ansY = MAP_Y + ANSWER_POSITIONS[i][1];
                drawCenteredText(g, lines[0], ansX, ansY - 11);
                drawCenteredText(g, lines[1], ansX, ansY + 11);
            }
        } else {
            g.setFont(new Font("Arial", Font.BOLD, 28));
            for (int i = 0; i < 3; i++) {
                drawCenteredText(g, HARD_LABELS[i], MAP_X + ANSWER_POSITIONS[i][0], MAP_Y + ANSWER_POSITIONS[i][1]);
            }
            drawHardLegend(g, answers);
        }

        // 4. Gracz
        player.draw(g, MAP_X, MAP_Y);
    }

    private void drawHardLegend(Graphics g, String[] answers) {
        int boxX = MAP_X + MAP_SIZE + 18;
        int boxY = MAP_Y + 40;
        int boxWidth = SCREEN_WIDTH - boxX - 18;
        int boxHeight = 310;

        g.setColor(new Color(40, 46, 58));
        g.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 14, 14);

        g.setColor(new Color(90, 100, 120));
        g.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 14, 14);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Odpowiedzi  f'(x):", boxX + 16, boxY + 35);

        for (int i = 0; i < 3; i++) {
            int rowY = boxY + 85 + i * 75;

            g.setColor(new Color(80, 160, 255));
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("Pokój " + HARD_LABELS[i] + ":", boxX + 16, rowY);

            g.setColor(new Color(235, 240, 248));
            g.setFont(new Font("Arial", Font.PLAIN, 15));
            g.drawString(answers[i], boxX + 16, rowY + 24);
        }
    }

    private void drawCenteredText(Graphics g, String text, int centerX, int centerY) {
        FontMetrics fm = g.getFontMetrics();
        int x = centerX - (fm.stringWidth(text) / 2);
        int y = centerY + (fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, x, y);
    }
}
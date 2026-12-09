import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MathQuiz {
    public static final int EASY = 1;
    public static final int MEDIUM = 2;
    public static final int HARD = 3;

    // Baza pochodnych: { funkcja f(x), poprawna pochodna, błędna 1, błędna 2 }
    private static final String[][] HARD_BANK = {
            {
                    "f(x) = x * cos(x^2)",
                    "cos(x^2) - 2x^2*sin(x^2)",
                    "cos(x^2) - x*sin(x^2)",
                    "sin(x) - 2x*tan(x)"
            },
            {
                    "f(x) = x^2 * e^(3x)",
                    "e^(3x) * (3x^2 + 2x)",
                    "e^(3x) * (x^2 + 2x)",
                    "6x * e^(3x)"
            },
            {
                    "f(x) = ln(x^2 + 1)",
                    "2x / (x^2 + 1)",
                    "1 / (x^2 + 1)",
                    "2x / (x^2 + 1)^2"
            },
            {
                    "f(x) = sqrt(4x^2 + 1)",
                    "4x / sqrt(4x^2 + 1)",
                    "8x / sqrt(4x^2 + 1)",
                    "1 / (2*sqrt(4x^2 + 1))"
            },
            {
                    "f(x) = sin(x) / x",
                    "(x*cos(x) - sin(x)) / x^2",
                    "(x*cos(x) + sin(x)) / x^2",
                    "cos(x) / x^2"
            },
            {
                    "f(x) = sin^3(2x)",
                    "6*sin^2(2x)*cos(2x)",
                    "3*sin^2(2x)*cos(2x)",
                    "6*cos^2(2x)"
            },
            {
                    "f(x) = x^3 * ln(x)",
                    "x^2 * (3*ln(x) + 1)",
                    "3x^2*ln(x) + 1",
                    "3x^2 / x"
            },
            {
                    "f(x) = e^sin(2x)",
                    "2*cos(2x) * e^sin(2x)",
                    "cos(2x) * e^sin(2x)",
                    "-2*cos(2x) * e^sin(2x)"
            }
    };

    private final Random random = new Random();
    private String equationText;
    private String[] answers = new String[3];
    private int correctIndex;
    private int currentDifficulty = EASY;

    public MathQuiz() {
        generateQuestion(EASY);
    }

    public void generateQuestion(int difficulty) {
        this.currentDifficulty = difficulty;
        if (difficulty == EASY) {
            generateEasyEquation();
        } else if (difficulty == MEDIUM) {
            generateMediumEquation();
        } else {
            generateHardEquation();
        }
    }

    private void generateEasyEquation() {
        int a = random.nextInt(5) + 2;   // 2..6
        int x = random.nextInt(15) + 1;  // 1..15
        int b = random.nextInt(20) + 1;  // 1..20

        if (random.nextBoolean()) {
            equationText = a + "x + " + b + " = " + (a * x + b);
        } else {
            equationText = a + "x - " + b + " = " + (a * x - b);
        }

        Set<Integer> unique = new HashSet<>();
        unique.add(x);
        while (unique.size() < 3) {
            int offset = random.nextInt(9) - 4;
            if (offset != 0) {
                unique.add(x + offset);
            }
        }

        List<Integer> shuffled = new ArrayList<>(unique);
        Collections.shuffle(shuffled);

        for (int i = 0; i < 3; i++) {
            answers[i] = "x = " + shuffled.get(i);
            if (shuffled.get(i) == x) {
                correctIndex = i;
            }
        }
    }

    private void generateMediumEquation() {
        // Losujemy dwa różne całkowite pierwiastki z zakresu -7..7
        int x1 = random.nextInt(15) - 7;
        int x2 = x1;
        while (x2 == x1) {
            x2 = random.nextInt(15) - 7;
        }
        if (x1 > x2) {
            int tmp = x1;
            x1 = x2;
            x2 = tmp;
        }

        // (x - x1)(x - x2) = x^2 - (x1 + x2)x + x1*x2 = 0
        int b = -(x1 + x2);
        int c = x1 * x2;
        equationText = formatQuadratic(b, c);

        String correctStr = formatRoots(x1, x2);
        Set<String> unique = new HashSet<>();
        unique.add(correctStr);

        // Pierwsza pułapka: odwrotne znaki pierwiastków (częsty błąd przy wzorach Viète'a)
        int neg1 = -x2;
        int neg2 = -x1;
        if (neg1 != x1 || neg2 != x2) {
            unique.add(formatRoots(neg1, neg2));
        }

        while (unique.size() < 3) {
            int w1 = x1 + (random.nextInt(5) - 2);
            int w2 = x2 + (random.nextInt(5) - 2);
            if (w1 != w2) {
                if (w1 > w2) {
                    int tmp = w1;
                    w1 = w2;
                    w2 = tmp;
                }
                unique.add(formatRoots(w1, w2));
            }
        }

        List<String> shuffled = new ArrayList<>(unique);
        Collections.shuffle(shuffled);

        for (int i = 0; i < 3; i++) {
            answers[i] = shuffled.get(i);
            if (answers[i].equals(correctStr)) {
                correctIndex = i;
            }
        }
    }

    private String formatQuadratic(int b, int c) {
        StringBuilder sb = new StringBuilder("x^2");
        if (b > 0) {
            sb.append(" + ").append(b == 1 ? "" : b).append("x");
        } else if (b < 0) {
            sb.append(" - ").append(b == -1 ? "" : Math.abs(b)).append("x");
        }
        if (c > 0) {
            sb.append(" + ").append(c);
        } else if (c < 0) {
            sb.append(" - ").append(Math.abs(c));
        }
        sb.append(" = 0");
        return sb.toString();
    }

    private String formatRoots(int r1, int r2) {
        return "x1 = " + r1 + "\nx2 = " + r2;
    }

    private void generateHardEquation() {
        String[] entry = HARD_BANK[random.nextInt(HARD_BANK.length)];
        equationText = entry[0];
        String correctAnswer = entry[1];

        List<String> shuffled = new ArrayList<>(Arrays.asList(entry[1], entry[2], entry[3]));
        Collections.shuffle(shuffled);

        for (int i = 0; i < 3; i++) {
            answers[i] = shuffled.get(i);
            if (answers[i].equals(correctAnswer)) {
                correctIndex = i;
            }
        }
    }

    public String getEquationText() { return equationText; }
    public String[] getAnswers() { return answers; }
    public int getCorrectIndex() { return correctIndex; }
    public int getCurrentDifficulty() { return currentDifficulty; }
}
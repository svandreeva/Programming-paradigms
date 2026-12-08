package Final;
import Final.AboutGames.AboutPanel;
import Final.SortDemonstration.SortPanel;
import Final.SpaceshipGame.StarWarsPanel;
import Final.TaxiGame.PathPanel;
import Final.TaxiGame.TaxiPanel;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Main extends JFrame {
    public StarWarsPanel starWarsPanel;
    public SortPanel sortPanel;
    public TaxiPanel taxiPanel;
    public AboutPanel aboutPanel;
    public static JPanel menu;
    public static int highScore = 0;
    private static JLabel highScoreLabel;

    private static final String HIGH_SCORE_FILE = "highscore.dat";

    Main() {
        super("");
        setSize(600, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        menu = new JPanel();
        menu.setLayout(null);
        menu.setBounds(0, 0, getWidth(), getHeight());
        add(menu);

        starWarsPanel = new StarWarsPanel();
        starWarsPanel.setBounds(0, 0, 800, 900);
        starWarsPanel.setVisible(false);
        add(starWarsPanel);

        sortPanel = new SortPanel();
        sortPanel.setBounds(0, 0, 905, 600);
        sortPanel.setVisible(false);
        add(sortPanel);

        taxiPanel = new TaxiPanel();
        taxiPanel.setBounds(0, 0, 30 * PathPanel.CELL_SIZE+120, 29 * PathPanel.CELL_SIZE+50);
        taxiPanel.setVisible(false);
        add(taxiPanel);

        aboutPanel = new AboutPanel();
        aboutPanel.setBounds(0, 0, 830, 900);
        aboutPanel.setVisible(false);
        add(aboutPanel);

        JButton taxiButton = new JButton("Игра таксист");
        taxiButton.setBounds(200, 100, 200, 50);
        taxiButton.addActionListener((ActionEvent e) -> {
            taxiPanel.setVisible(true);
            menu.setVisible(false);
            taxiPanel.resetGame();
            setSize(taxiPanel.getSize());
        });
        menu.add(taxiButton);

        JButton starWarsButton = new JButton("STAR WARS");
        starWarsButton.setBounds(200, 200, 200, 50);
        starWarsButton.addActionListener((ActionEvent e) -> {
            starWarsPanel.setVisible(true);
            menu.setVisible(false);
            starWarsPanel.resetGame();
            setSize(starWarsPanel.getSize());
        });
        menu.add(starWarsButton);

        highScoreLabel = new JLabel("Рекорд: " + Main.highScore);
        highScoreLabel.setBounds(starWarsButton.getX()+210, starWarsButton.getY()-5, 100, 30);
        menu.add(highScoreLabel);

        JButton sortButton = new JButton("Сортировка вставками");
        sortButton.setBounds(200, 300, 200, 50);
        sortButton.addActionListener((ActionEvent e) -> {
            sortPanel.setVisible(true);
            menu.setVisible(false);
            setSize(sortPanel.getSize());
        });
        menu.add(sortButton);

        JButton aboutButton = new JButton("Об играх и авторах");
        aboutButton.setBounds(200, 400, 200, 50);
        aboutButton.addActionListener((ActionEvent e) -> {
            aboutPanel.setVisible(true);
            menu.setVisible(false);
            setSize(aboutPanel.getSize());
        });
        menu.add(aboutButton);

        JButton exitButton = new JButton("Выход");
        exitButton.setBounds(200, 500, 200, 50);
        exitButton.addActionListener((ActionEvent e) -> {
            System.exit(0);
        });
        menu.add(exitButton);

        setVisible(true);
    }

    public static void backToMenu(JPanel currentPanel) {
        currentPanel.setVisible(false);
        Main.menu.setVisible(true);
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(currentPanel);
        topFrame.setSize(Main.menu.getSize());
    }
    // Обновление рекорда
    public static void updateHighScore(int score) {
        if (score > highScore) {
            highScore = score;
            saveHighScore();
            highScoreLabel.setText("Рекорд: " + Main.highScore);
        }
    }

    // Загрузка рекорда из файла
    public static void loadHighScore() {
        try {
            File file = new File(HIGH_SCORE_FILE);
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                highScore = scanner.nextInt();
                scanner.close();
            }
        } catch (IOException e) {}
    }

    // Сохранение рекорда в файл
    public static void saveHighScore() {
        try (PrintWriter writer = new PrintWriter(HIGH_SCORE_FILE)) {
            writer.println(highScore);
        } catch (IOException e) {}
    }

    public static void main(String[] args) {
        loadHighScore(); // Загружаем рекорд
        new Main();
    }
}

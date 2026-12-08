package Final.SpaceshipGame;
import Final.Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StarWarsPanel extends JPanel{

    public static int score = 0;
    public static int level = 1;
    public static int health = 3;
    public static JLabel scoreLabel;
    public static JLabel levelLabel;
    public static JLabel healthLabel;
    public static double enemySpeed = 2.0;

    private Image back;
    public static boolean isPaused = false;
    public static JDialog pauseDialog;

    public StarWarsPanel() {
        super();

        setLayout(null);

        JLabel killedEnemy = new JLabel(new ImageIcon("src/Final/SpaceshipGame/pics/killed_enemy.png"));
        killedEnemy.setBounds(10, 10, 30, 30);
        add(killedEnemy);

        scoreLabel = new JLabel(": 0");
        scoreLabel.setForeground(Color.MAGENTA);
        scoreLabel.setBounds(40, 10, 120, 40);
        Font starJediFont;
        try {
            starJediFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/Final/SpaceshipGame/fonts/starjedi_cyrillic.otf"));
        } catch (FontFormatException | IOException e) {throw new RuntimeException(e);}

        scoreLabel.setFont(starJediFont.deriveFont(Font.BOLD, 16));
        scoreLabel.setForeground(new Color(255, 215, 0)); // Золотой
        scoreLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(scoreLabel);

        levelLabel = new JLabel("Уровень: 1");
        levelLabel.setForeground(new Color(255, 215, 0));
        levelLabel.setBounds(10, 30, 160, 40);
        levelLabel.setFont(starJediFont.deriveFont(Font.BOLD, 16));
        add(levelLabel);

        healthLabel = new JLabel("Прочность: 3");
        healthLabel.setForeground(new Color(255, 215, 0));
        healthLabel.setBounds(10, 50, 160, 40);
        healthLabel.setFont(starJediFont.deriveFont(Font.BOLD, 16));
        add(healthLabel);

        back = new ImageIcon("src/Final/SpaceshipGame/pics/back_2.png").getImage();

        // Создаем корабль
        RotImage spaceship = new RotImage(new ImageIcon("src/Final/SpaceshipGame/pics/falcon.png"));
        spaceship.setBounds(-100, -100, 80, 97);
        add(spaceship);

        // Создаем Controls (мышь и клава)
        Controls controls = new Controls(spaceship, this);
        addMouseMotionListener(controls);
        addMouseListener(controls);

        // Создаем физику пуль, врагов, астероидов и взрывов
        List<Enemy> enemies = new ArrayList<>();
        List<Bullet> bullets = new ArrayList<>();
        List<Asteroid> asteroids = new ArrayList<>();

        Physics physics = new Physics(bullets, enemies, asteroids, this, spaceship);
        Timer timer = new Timer(13, physics);
        timer.start();

        // Создаем спавнер для врагов и астероидов
        new ObjectSpawner(enemies, asteroids, this);

        // Создаем и запускаем поток для вращения астероидов
        Parallel asteroidAsteroid = new Parallel(asteroids);
        Thread asteroidRotationThread = new Thread(asteroidAsteroid);
        asteroidRotationThread.start();

        // ESC = выход в меню
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    if (!isPaused) pauseGame();
                    else resumeGame();
                }
            }
        });
        setFocusable(true);
    }

    public static void updateHUD() {
        scoreLabel.setText(": " + score);
        levelLabel.setText("Уровень: " + level);
        healthLabel.setText("Прочность: " + health);

        if(score >= level * 2) {
            level++;
            enemySpeed += 0.2;
            ObjectSpawner.levelUp();
        }

        if (health <= 2) {
            int g = (int)(215 * (health / 4.0)); // health=2 -> g=108, health=1 -> g=54
            healthLabel.setForeground(new Color(255, g, 0));
        }
        else  healthLabel.setForeground(new Color(255, 215, 0)); // Ставим золотой если 3хп
    }

    public void resetGame() {
        score = 0;
        level = 1;
        health = 3;
        enemySpeed = 2.0;
        isPaused = false;
        Physics.proxy.clearAll();
        updateHUD();
    }

    public void pauseGame() {
        if (!isPaused) {
            isPaused = true;
            ObjectSpawner.enemySpawnTimer.stop();
            ObjectSpawner.asteroidSpawnTimer.stop();
            pauseDialog();
            pauseDialog.setVisible(true);
        }
    }

    public void resumeGame() {
        if (isPaused) {
            isPaused = false;
            ObjectSpawner.enemySpawnTimer.start();
            ObjectSpawner.asteroidSpawnTimer.start();
            pauseDialog.dispose();
            requestFocusInWindow();
        }
    }

    private void pauseDialog() {
        pauseDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Пауза", true);
        pauseDialog.setLayout(null);
        pauseDialog.setSize(214, 225);
        pauseDialog.setLocationRelativeTo(this);

        JButton resumeButton = new JButton("Продолжить");
        resumeButton.setBounds(10, 10, 180, 50);
        resumeButton.addActionListener(e -> resumeGame());
        pauseDialog.add(resumeButton);

        JButton restartButton = new JButton("Начать заново");
        restartButton.setBounds(10, 70, 180, 50);
        restartButton.addActionListener(e -> {
            resetGame();
            pauseDialog.dispose();
        });
        pauseDialog.add(restartButton);

        JButton exitButton = new JButton("Выйти в меню");
        exitButton.setBounds(10, 130, 180, 50);
        exitButton.addActionListener(e -> {
            pauseDialog.dispose();
            confirmExit();
        });
        pauseDialog.add(exitButton);
    }

    private void confirmExit() {
        String[] options = {"Да, выйти", "Нет, остаться"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Вы действительно хотите выйти из игры?",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]
        );

        if (choice == JOptionPane.YES_OPTION) {
            Main.backToMenu(this);
        } else {
            resumeGame();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Отрисовываем фон тут
        if (back != null) {
            g.drawImage(back, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
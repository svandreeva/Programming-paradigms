package Final.TaxiGame;
import Final.Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class TaxiPanel extends JPanel {

    protected JLabel scoreLabel;
    protected JLabel goalLabel;
    protected JLabel timeLabel; // Таймер
    public PathPanel pathPanel;

    public int deliveredClients = 0; // Счетчик доставленных
    private Timer gameTimer; // Таймер игры (2 минуты)

    private boolean isPaused = false;
    private JDialog pauseDialog;

    public TaxiPanel() {
        super();
        setSize(30 * PathPanel.CELL_SIZE + 120, 29 * PathPanel.CELL_SIZE);
        setLayout(null);

        // Отображения счета
        scoreLabel = new JLabel("Очков: 0");
        scoreLabel.setBounds(getWidth() - 100, 120, 100, 30);
        add(scoreLabel);

        goalLabel = new JLabel("Цель: 0/5");
        goalLabel.setBounds(getWidth() - 100, 150, 100, 30);
        add(goalLabel);

        timeLabel = new JLabel("Время: 120");
        timeLabel.setBounds(getWidth() - 100, 180, 100, 30);
        add(timeLabel);

        startGameTimer();

        pathPanel = new PathPanel(getWidth(), getHeight(), scoreLabel, this);
        pathPanel.setLocation(0, 0);
        add(pathPanel);

        JButton genButton = new JButton("GEN");
        genButton.setBounds(getWidth() - 100, 0, 100, 30);
        add(genButton);
        genButton.addActionListener(e -> {
            pathPanel.gen();
            pathPanel.repaint();
            requestFocusInWindow();
        });

        JButton pathButton = new JButton("Astar");
        pathButton.setBounds(getWidth() - 100, 30, 100, 30);
        add(pathButton);
        pathButton.addActionListener(e -> {
            pathPanel.AStar();
            pathPanel.repaint();
            requestFocusInWindow();
        });

        JButton pathFButton = new JButton("Сброс пути");
        pathFButton.setBounds(getWidth() - 100, 60, 100, 30);
        add(pathFButton);
        pathFButton.addActionListener(e -> {
            pathPanel.resetPath(false);
            pathPanel.repaint();
            requestFocusInWindow();
        });

        JButton autoMoveButton = new JButton("Автодвижение");
        autoMoveButton.setBounds(getWidth() - 100, 90, 100, 30);
        add(autoMoveButton);
        autoMoveButton.addActionListener(e -> {
            new Thread(() -> {
                if (!pathPanel.currentPath.steps.isEmpty()) { // Добавляем конечную точку в путь если список пути не пустой
                    pathPanel.currentPath.steps.add(0, pathPanel.finish);
                }

                for (int i = pathPanel.currentPath.steps.size() - 1; i >= 0; i--) {
                    Point step = pathPanel.currentPath.steps.get(i);
                    pathPanel.start.setLocation(step);
                    pathPanel.repaint();
                    pathPanel.sleep(100);
                }
                pathPanel.checkClientPickup();
                pathPanel.resetPath(false);
                requestFocusInWindow();
            }).start();
        });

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

        new Thread(pathPanel).start();

        setVisible(true);
    }
    // Пауза игры
    public void pauseGame() {
        if (!isPaused) {
            isPaused = true;
            gameTimer.stop();
            PathPanel.addClientTimer.stop();
            PathPanel.removeClientTimer.stop();
            pathPanel.setPaused(true);
            pauseDialog();
            pauseDialog.setVisible(true);
        }
    }
    // Продолжение игры
    public void resumeGame() {
        if (isPaused) {
            isPaused = false;
            gameTimer.start();
            PathPanel.addClientTimer.start();
            PathPanel.removeClientTimer.start();
            pathPanel.setPaused(false);
            pauseDialog.dispose();
            requestFocusInWindow();
        }
    }
    // Окно паузы/новой игры/выхода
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
    // Подтверждение выхода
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

        if (choice == JOptionPane.YES_OPTION) Main.backToMenu(TaxiPanel.this);
        else resumeGame();
    }
    // Сброс игры
    public void resetGame() {
        deliveredClients = 0;
        goalLabel.setText("Цель: 0/5");

        // Остановим текущий поток pathPanel перед сбросом
        pathPanel.setPaused(true);

        // Пересоздаем pathPanel
        remove(pathPanel);
        pathPanel = new PathPanel(getWidth() - 100, getHeight() - 50, scoreLabel, this);
        pathPanel.setLocation(0, 0);
        add(pathPanel);

        // Запускаем новый поток
        new Thread(pathPanel).start();

        gameTimer.stop();
        timeLabel.setText("Время: 120");
        startGameTimer();

        isPaused = false;
        requestFocusInWindow();
        repaint();
    }

    // Таймер игры (2 минуты)
    public void startGameTimer() {
        int[] timeLeft = {120}; // 2 минуты = 120 секунд
        gameTimer = new Timer(1000, e -> {
            timeLeft[0]--;
            timeLabel.setText("Время: " + timeLeft[0]);
            if (timeLeft[0] <= 0) {
                gameTimer.stop();
                JOptionPane.showMessageDialog(this, "Вы прогирали:( Очки: " + pathPanel.score);
                Main.backToMenu(TaxiPanel.this);
            }
        });
        gameTimer.start();
    }
}
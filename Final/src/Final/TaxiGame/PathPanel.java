package Final.TaxiGame;
import Final.Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Random;

public class PathPanel extends JComponent implements MouseListener, Runnable {
    public static final int CELL_SIZE = 30;
    char [][] field; // Матрица поле
    Point start = new Point(0, 0), finish = new Point(0, 0);

    private boolean isPaused = false;
    public JPanel frame;

    public static Timer removeClientTimer;
    public static Timer addClientTimer;

    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (!paused) {
            repaint();
        }
    }

    class Path{
        ArrayList<Point> steps;
        Path(){
            steps = new ArrayList<>(20);
        }
    }

    Path currentPath = new Path();
    boolean searching = false;

    protected Image taxiImage;
    protected Image clientImage;

    PathPanel(int W, int H, JLabel scoreLabel, JPanel frame){
        this.scoreLabel = scoreLabel;
        this.frame = frame;
        setSize(W, H);
        field = new char[W/CELL_SIZE][H/CELL_SIZE]; // 30 пикселей - клетка

        taxiImage = new ImageIcon(("src/Final/TaxiGame/pics/taxi.png")).getImage();
        clientImage = new ImageIcon(("src/Final/TaxiGame/pics/client.png")).getImage();

        gen();
        addMouseListener(this);

        removeClientTimer = new Timer(20000, e -> {
            if (!clients.isEmpty()) {
                clients.remove(0);
                repaint();
            }
        });
        removeClientTimer.start();

        addClient();
        addClientTimer = new Timer(6000, e -> {
            addClient();
            repaint();
            requestFocusInWindow();
        });
        addClientTimer.start();
    }

    void gen(){
        Random rng = new Random();
        for(int i = 0; i < field.length; i++)
            for(int j = 0; j < field[i].length; j++) {
                int rnd = rng.nextInt(100);
                if(rnd < 70){
                    field[i][j] = '_';
                } else {
                    field[i][j] = '0';
                }
            }
    }

    int [][] matrix;

    boolean checkOutRange (int x, int y) {
        return y < 0 || y >= matrix.length || x < 0 || x >= matrix[y].length;
    }

    class Node {
        int x, y, step, length;
        Node(int x, int y, int step) {
            this.x = x;
            this.y = y;
            this.step = step;
            estimate();
        }

        void estimate() {
            length = (int)(Math.abs(finish.x - x) + Math.abs(finish.y - y));
        }
    }

    void AStar() {
        searching = true;
        currentPath = new Path();

        // Инициализация матрицы расстояний
        matrix = new int[field.length][field[0].length];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                matrix[i][j] = field[i][j] == '0' ? -2 : -1;
            }
        }

        Point[] steps = new Point[]{
                new Point(0, 1), new Point(0, -1),
                new Point(1, 0), new Point(-1, 0)
        };

        ArrayList<Node> openList = new ArrayList<>(); // Эти узлы надо исследовать (открытый список)
        ArrayList<Node> closedList = new ArrayList<>(); // Эти уже исследованы (закрытый)

        openList.add(new Node(start.x, start.y, 0));
        matrix[start.y][start.x] = 0; // нулевая стоимость стартовой точки

        Node current = null;
        while (!openList.isEmpty()) {
            // Находим узел с наименьшей оценкой F = step + length
            current = openList.get(0);
            for (Node node : openList) {
                if (node.step + node.length < current.step + current.length) {
                    current = node;
                }
            }

            // Если достигли конечной точки
            if (current.x == finish.x && current.y == finish.y) break;

            openList.remove(current);
            closedList.add(current); // Переносим текущий узел в закрытый список

            // Проверяем соседей
            for (Point step : steps) {
                int newX = current.x + step.x; // Считаем координаты соседа
                int newY = current.y + step.y;

                // Проверка на выход за границы и препятствия
                if (checkOutRange(newX, newY) || field[newY][newX] == '0') continue;

                // Пропускаем если уже в закрытом списке
                boolean inClosed = false;
                for (Node closedNode : closedList) {
                    if (closedNode.x == newX && closedNode.y == newY) {
                        inClosed = true;
                        break;
                    }
                }
                if (inClosed) continue;

                // Создаем новый узел-сосед
                Node neighbor = new Node(newX, newY, current.step + 1);

                // Проверяем есть ли он уже в открытом списке
                boolean inOpen = false;
                for (Node openNode : openList) {
                    if (openNode.x == newX && openNode.y == newY) {
                        inOpen = true;
                        // Если нашли лучший путь, обновляем
                        if (neighbor.step < openNode.step) {
                            openNode.step = neighbor.step;
                            matrix[newY][newX] = neighbor.step;
                        }
                        break;
                    }
                }
                // Если нет в открытом списке, добавляем
                if (!inOpen) {
                    openList.add(neighbor);
                    matrix[newY][newX] = neighbor.step;
                }
                sleep(3);
                repaint();
            }
        }

        // Восстанавливаем путь, если он существует
        if (current.x == finish.x && current.y == finish.y) {
            Point currentPos = new Point(finish.x, finish.y); // Начинаем с конца
            while (currentPos.x != start.x || currentPos.y != start.y) {
                Point bestStep = null;
                int minStep = 10000000;

                // Ищем соседа с минимальным значением step
                for (Point step : steps) {
                    int checkX = currentPos.x + step.x;
                    int checkY = currentPos.y + step.y;

                    if (!checkOutRange(checkX, checkY) && matrix[checkY][checkX] >= 0 &&
                            matrix[checkY][checkX] < minStep) {
                        minStep = matrix[checkY][checkX];
                        bestStep = new Point(checkX, checkY);
                    }
                }
                currentPath.steps.add(new Point(bestStep.x, bestStep.y));
                currentPos = bestStep;
            }
        }
        searching = false;
    }

    Color getColor(int i, int j){
        if (finish.x == j && finish.y == i)
            return Color.RED;
        if (destination.x == j && destination.y == i)  // Фиолетовая точка доставки
            return new Color(128, 0, 128); // Фиолетовый цвет
        if (currentPath.steps.contains(new Point(j, i)))
            return Color.blue;

        switch (field[i][j]){
            case '_':
                if(searching) {
                    if (matrix[i][j] == -1)
                        return Color.MAGENTA;
                    return new Color(Math.min(matrix[i][j] * 3,255), Math.min(matrix[i][j] * 3,255), 0);
                }
                return Color.white;
            case '0': return Color.gray;
            default: return Color.black;
        }
    }

    void sleep(int delay){
        try {
            Thread.sleep(delay);
        }catch (InterruptedException e){}
    }

    ArrayList<Point> clients = new ArrayList<>();
    Point destination = new Point(-1, -1);
    int score = 0;
    Random rand = new Random();

    public void addClient() {
        boolean validPosition = false;
        Point clientPos = null;

        while (!validPosition) {
            clientPos = new Point(rand.nextInt(field[0].length), rand.nextInt(field.length));
            validPosition = field[clientPos.y][clientPos.x] != '0' && !clientPos.equals(start);
        }

        clients.add(new Point(clientPos));
    }

    JLabel scoreLabel;
    void checkClientPickup() {
        for (int i = 0; i < clients.size(); i++) {
            Point client = clients.get(i);
            if (client.equals(start)) {
                // Подобрали клиента - устанавливаем случайную точку доставки
                boolean validDestination = false;
                Point newDestination = null;

                while (!validDestination) {
                    newDestination = new Point(rand.nextInt(field[0].length), rand.nextInt(field.length));
                    validDestination = field[newDestination.y][newDestination.x] != '0' && !newDestination.equals(start);
                }

                clients.remove(i);
                destination = newDestination; // Устанавливаем точку доставки
                break;

            } else if (destination.equals(start)) {  // Проверяем достижение точки доставки
                // Доставили в точку назначения
                score += 10;
                scoreLabel.setText("Очков: " + score);

                TaxiPanel taxiPanel = (TaxiPanel) getParent();
                taxiPanel.deliveredClients++;
                taxiPanel.goalLabel.setText("Цель: " + taxiPanel.deliveredClients + "/5");

                // Проверяем победу
                if (taxiPanel.deliveredClients >= 5) {
                    JOptionPane.showMessageDialog(this, "Победа! Очки: " + score);
                    Main.backToMenu(frame);
                }

                resetPath(true);
                break;
            }
        }
    }

    public void resetPath(boolean goal) {
        if (goal) { // Сброс всего
            currentPath = new Path();
            destination = new Point(-1, -1); // Сбрасываем точку доставки
            finish = new Point(-1, -1);     // Сбрасываем указатель
            repaint();
        }
        else { // Сброс только пути!
            currentPath = new Path();
            repaint();
        }
    }

    @Override
    public void run() {
        while (true) {
            if(searching && !isPaused)
                paint(getGraphics());
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
            }
        }
    }

    @Override
    public void paint(Graphics g) {
        for(int i = 0; i < field.length; i++)
            for(int j = 0; j < field[i].length; j++) {
                g.setColor(getColor(i,j));
                g.fillRect(j*CELL_SIZE, i*CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        // Отрисовка клиентов
        for (Point client : clients) {
            if (client.x >= 0 && client.y >= 0) {
                g.drawImage(clientImage, client.x * CELL_SIZE, client.y * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
            }
        }
        // Отрисовка такси
        if (start.x >= 0 && start.y >= 0) {
            g.drawImage(taxiImage, start.x * CELL_SIZE, start.y * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        int clickX = e.getX() / CELL_SIZE;
        int clickY = e.getY() / CELL_SIZE;

        if (e.getButton() == MouseEvent.BUTTON1) {
            if ((Math.abs(start.x - clickX) + Math.abs(start.y - clickY)) <= 2) {
                if (field[clickY][clickX] != '0') {
                    start.setLocation(clickX, clickY);
                    checkClientPickup();
                    repaint();
                }
            }
        }
        else if (e.getButton() == MouseEvent.BUTTON3) {
            // Только перемещаем указатель (красную точку)
            if (field[clickY][clickX] != '0') {
                finish = new Point(clickX, clickY);
                AStar(); // Строим путь
                repaint();
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}
}
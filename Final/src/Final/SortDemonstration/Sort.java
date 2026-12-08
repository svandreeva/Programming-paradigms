package Final.SortDemonstration;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Sort extends JLabel implements Runnable {
    private int N;
    private int[] array;
    public boolean isRunning = false;

    public Sort(int N) {
        this.N = N;
        array = new int[N];
        gen();
    }

    public void gen() {
        Random rng = new Random();
        sorted = 0; // Сброс подсветки
        for (int i = 0; i < N; i++)
            array[i] = rng.nextInt(250);
    }

    public void insertsort() {
        new Thread(this).start();
    }

    int currentIndex = -1; // Текущий элемент (key)
    int comparingIndex = -1; // Элемент для сравнения

    int sorted = 0; // До какого индекса массив отсортирован

    @Override
    public void run() {
        sorted = 1;
        isRunning = true;
        for (int i = 1; i < N; i++) {
            int key = array[i];
            int j = i - 1; // Элемент слева
            currentIndex = i; // Запоминаем текущий элемент

            // Сдвигаем элементы больше key
            while (j >= 0 && array[j] > key) { // Пока эл-нт слева > key
                comparingIndex = j; // Подсвечиваем сравнение
                array[j + 1] = array[j]; // Двигаем вправо, т.к он > key
                repaint();
                try { Thread.sleep(10); }
                catch (InterruptedException e) { return; }
                j--; // Следующий элемент
            }
            if (!isRunning) break;
            array[j + 1] = key; // Вставляем в нужное(освободившееся) место key
            sorted = i + 1; // Отсортированные
        }
        currentIndex = -1; // Сброс подсветки
        comparingIndex = -1;

        repaint();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setColor(new Color(0, 0, 0, 0)); // Прозрачный фон
        g.fillRect(0, 0, getWidth(), getHeight());

        // Отрисовка столбцов с цветами
        for (int i = 0; i < N; i++) {
            if (i == currentIndex) {
                g.setColor(Color.RED); // Текущий перемещаемый элемент
            }
            else if (i == comparingIndex) {
                g.setColor(Color.GREEN); // Сравниваемый сейчас
            }
            else if (i < sorted) {
                g.setColor(Color.BLUE); // Отсортированная часть
            }
            else {
                g.setColor(Color.GRAY); // Еще не отсорт
            }
            g.fillRect(i * 9, getHeight() - array[i], 8, array[i]);
        }
    }

    public void reset() {
        gen(); // Новый массив
        sorted = 0; // Сброс подсветки
        currentIndex = -1; // Сброс индекса
        repaint();
    }
}
package Final.SpaceshipGame;

import javax.swing.*;

public class Bullet {

    public double x, y; // Координаты пули
    public double vy; // Скорость по оси Y (пуля будет двигаться только вверх)
    public JLabel pic; // Изображение пули (JLabel)

    public Bullet(JLabel pic) {
        this.pic = pic;
        x = 0;
        y = 0;
        vy = -4; // Пуля будет двигаться вверх с постоянной скоростью
    }

    // Устанавливаем начальное положение пули
    void setLocation(double x, double y) {
        this.x = x;
        this.y = y;
        pic.setLocation((int) x, (int) y);
    }

    // Движение пули
    void move() {
        y += vy; // Двигаем пулю вверх
        pic.setLocation((int) x, (int) y); // Обновляем положение пули на экране
    }
}
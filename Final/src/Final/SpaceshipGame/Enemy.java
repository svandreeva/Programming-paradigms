package Final.SpaceshipGame;

import javax.swing.*;
import java.util.Random;

public class Enemy {

    double x, y; // Координаты врага
    double vy; // Скорость по оси y (двигается вниз)
    JLabel pic; // Картинка врага

    public Enemy(JLabel pic) {
        this.pic = pic;
        Random random = new Random();
        x = random.nextInt(750); // Случайная позиция по х
        y = 0; // Начинаем с верхней части экрана
        vy = StarWarsPanel.enemySpeed; // Скорость движения вниз
    }

    // Движение врага
    void move() {
        y += vy; // Двигаем врага вниз
        pic.setLocation((int) x, (int) y); // Обновляем положение врага на экране
    }

    // Проверка столкновения с пулей
    boolean isCollision(JLabel objects) {
        return x < objects.getX() + objects.getWidth() &&
                x + pic.getWidth() > objects.getX() &&
                y < objects.getY() + objects.getHeight() &&
                y + pic.getHeight() > objects.getY();
    }
}
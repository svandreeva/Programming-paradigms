package Final.SpaceshipGame;

import javax.swing.*;
import java.util.Random;

public class Asteroid {

    double x, y; // Координаты астероида
    double vy; // Скорость по оси Y (астероид будет двигаться вниз)
    RotImage pic; // Изображение астероида (RotImage)
    int hitCount = 0;

    public Asteroid(RotImage pic) {
        this.pic = pic;
        Random random = new Random();
        x = random.nextInt(750); // Случайная позиция по X
        y = 0; // Начинаем с верхней части экрана
        vy = 1.5; // Скорость движения вниз (медленнее, чем у врагов)
    }

    // Движение астероида
    void move() {
        y += vy; // Двигаем астероид вниз
        pic.setLocation((int) x, (int) y); // Обновляем положение астероида на экране
    }

    // Увеличиваем счетчик попаданий
    public void registerHit() {
        hitCount++;
    }

    // Проверяем, нужно ли удалять астероид
    public boolean shouldRemove() {
        return hitCount >= 5;
    }

    // Вращение астероида
    void rotate() {
        pic.RotateAngle(pic.angle + Math.PI / 120); // Медленно вращаем астероид
    }

    // Проверка столкновения с другими объектами
    boolean isCollision(JLabel objects) {
        return x < objects.getX() + objects.getWidth() &&
                x + pic.getWidth() > objects.getX() &&
                y < objects.getY() + objects.getHeight() &&
                y + pic.getHeight() > objects.getY();
    }
}
package Final.SpaceshipGame;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;

public class RotImage extends JLabel {

    double angle = 0; // Угол поворота
    int lastX; // Последняя позиция по X

    public RotImage(Icon image) {
        super(image);
    }

    // Метод для обновления наклона корабля
    public void updateShipRotate(int mouseX) {
        int newX = mouseX - getWidth() / 2; // Новая позиция корабля по х

        // Вычисляем разницу между текущей и предыдущей позицией
        int deltaX = newX - lastX;

        // Угол наклона пропорционален скорости движения мыши
        double angle = deltaX * Math.PI/90; // Увеличиваем угол
        angle = Math.max(-Math.PI/6, Math.min(Math.PI/5, angle)); // Ограничения угола наклона
        RotateAngle(angle); // Применяем поворот

        lastX = newX; // Обновляем последнюю позицию
    }

    // Метод для наклона
    public void RotateAngle(double angle) {
        this.angle = angle; // Сохраняем угол в поле angle
        repaint(); // Перерисовываем корабль с новым углом
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        AffineTransform at = g2.getTransform();
        at.rotate(angle, getWidth() / 2, getHeight() / 2); // Вращаем изображение
        g2.setTransform(at);

        super.paint(g2);
    }
}
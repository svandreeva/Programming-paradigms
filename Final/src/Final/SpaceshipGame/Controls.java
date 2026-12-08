package Final.SpaceshipGame;
import javax.swing.*;
import java.awt.event.*;

public class Controls implements MouseMotionListener, MouseListener {

    RotImage spaceship; // Корабль
    JPanel frame;

    public Controls(RotImage spaceship, JPanel frame) {
        this.spaceship = spaceship;
        this.frame = frame;
    }

    public void updateSpaceshipPosition(int mouseX) {
        // Обновляем наклон корабля и его позицию
        spaceship.updateShipRotate(mouseX);
        spaceship.setLocation(mouseX - spaceship.getWidth() / 2, frame.getHeight() - 150);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        updateSpaceshipPosition(e.getX());
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        updateSpaceshipPosition(e.getX());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        Physics.proxy.createBullet();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        Physics.proxy.startShooting(); // Начинаем стрельбу при нажатии кнопки мыши
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        Physics.proxy.stopShooting(); // Останавливаем стрельбу при отпускании кнопки мыши
    }

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}
}
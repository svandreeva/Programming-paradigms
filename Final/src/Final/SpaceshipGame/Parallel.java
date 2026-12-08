package Final.SpaceshipGame;

import java.util.List;

public class Parallel implements Runnable {
    List<Asteroid> asteroids; // Для вращения астероидов
    Animage explosion;  // Для анимации взрыва (уже готовая)
    boolean AsteroidRotate;  // Флаг типа задачи

    // Конструктор для вращения астероидов
    public Parallel(List<Asteroid> asteroids) {
        this.asteroids = asteroids;
        this.AsteroidRotate = true;
    }

    // Конструктор для анимации взрыва
    public Parallel(Animage explosion) {
        this.explosion = explosion;
        this.AsteroidRotate = false;
    }

    @Override
    public void run() {
        if (AsteroidRotate) {
            rotateAsteroids();
        } else {
            startExplosion();
        }
    }

    private void rotateAsteroids() {
        while (true) {
            for (Asteroid asteroid : asteroids) {
                asteroid.rotate();
            }
            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void startExplosion() {
        try {
            for (int i = 0; i < explosion.images.length; i++) {
                explosion.frame_id = i;
                explosion.repaint();
                Thread.sleep(50);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally { // Удаление взрыва
            explosion.getParent().remove(explosion);
        }
    }
}
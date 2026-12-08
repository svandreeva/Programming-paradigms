package Final.SpaceshipGame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ObjectSpawner {

    List<Enemy> enemies;
    List<Asteroid> asteroids;
    JPanel frame;
    static Timer enemySpawnTimer;
    static Timer asteroidSpawnTimer;

    public ObjectSpawner(List<Enemy> enemies, List<Asteroid> asteroids, JPanel frame) {
        this.enemies = enemies;
        this.asteroids = asteroids;
        this.frame = frame;

        // Таймер для спавна врагов
        enemySpawnTimer = new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spawnEnemy();
            }
        });
        enemySpawnTimer.start();

        // Таймер для спавна астероидов
        asteroidSpawnTimer = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spawnAsteroid();
            }
        });
        asteroidSpawnTimer.start();
    }

    public void spawnEnemy() {
        JLabel enemyPic = new JLabel(new ImageIcon("src/Final/SpaceshipGame/pics/enemy_stormtrooper.png"));
        enemyPic.setSize(30, 30);
        Enemy enemy = new Enemy(enemyPic);
        enemy.move();
        frame.add(enemyPic);
        enemies.add(enemy);
    }

    public void spawnAsteroid() {
        RotImage asteroidPic = new RotImage(new ImageIcon("src/Final/SpaceshipGame/pics/asteroid.png"));
        asteroidPic.setSize(40, 40);
        Asteroid asteroid = new Asteroid(asteroidPic);
        asteroid.move();

        boolean collision = false;
        for (Enemy enemy : enemies) {
            if (asteroid.isCollision(enemy.pic)) {
                collision = true;
                break;
            }
        }

        if (!collision) {
            frame.add(asteroidPic);
            asteroids.add(asteroid);
        }
    }

    public static int enemySpawnInterval = 2000;
    private static int asteroidSpawnInterval = 3000;

    public static void levelUp() {
        enemySpawnInterval = Math.max(800, enemySpawnInterval - 200);
        asteroidSpawnInterval = Math.max(1100, asteroidSpawnInterval - 300);
        enemySpawnTimer.setDelay(enemySpawnInterval);
        asteroidSpawnTimer.setDelay(asteroidSpawnInterval);
    }
}
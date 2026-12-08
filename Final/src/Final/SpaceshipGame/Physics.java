package Final.SpaceshipGame;

import Final.Main;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class Physics implements ActionListener {

    public List<Bullet> bullets;
    public List<Enemy> enemies;
    public List<Asteroid> asteroids;
    public JPanel frame;
    public Timer shootTimer; // Таймер для стрельбы
    public RotImage spaceship;

    static Physics proxy; // Статическое поле

    public Physics(List<Bullet> bullets, List<Enemy> enemies, List<Asteroid> asteroids, JPanel frame, RotImage spaceship) {
        this.bullets = bullets;
        this.enemies = enemies;
        this.asteroids = asteroids;
        this.frame = frame;
        this.spaceship = spaceship;
        proxy = this; // proxy ссылается на этот объект(физику)

        // Таймер для стрельбы
        shootTimer = new Timer(180, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createBullet();
            }
        });
    }

    public void startShooting() {shootTimer.start();}

    public void stopShooting() {shootTimer.stop();}

    public void createBullet() {
        // Создаем изображение пули
        JLabel bulletPic = new JLabel(new ImageIcon("src/Final/SpaceshipGame/pics/bullet3.png"));
        bulletPic.setBounds(0, 0, 7, 10);
        frame.add(bulletPic);

        // Создаем объект пули и добавляем её в список
        Bullet bullet = new Bullet(bulletPic);
        bullets.add(bullet);

        // Запускаем пулю из центра корабля
        int bulletX = spaceship.getX() + spaceship.getWidth() / 2 - bullet.pic.getWidth() / 2;
        int bulletY = spaceship.getY();
        bullet.setLocation(bulletX, bulletY);
    }

    private void collisionBulletAndEnemy(Bullet bullet, Enemy enemy) {
        removeBullet(bullet);
        removeEnemy(enemy);

        // Создаем анимацию взрыва
        Animage explosion = new Animage("src/Final/SpaceshipGame/pics/explosion");
        explosion.setBounds((int)enemy.x, (int)enemy.y, 50, 50);
        frame.add(explosion);

        // Передаём её в Parallel
        Parallel explosionTask = new Parallel(explosion);
        Thread explosionThread = new Thread(explosionTask);
        explosionThread.start();

        StarWarsPanel.score++;
        StarWarsPanel.updateHUD();
    }

    private void removeEnemy(Enemy enemy) {
        SwingUtilities.invokeLater(() -> {
            if (enemy.pic.getParent() != null) { // Проверяем, что компонент ещё в контейнере
                frame.remove(enemy.pic);
                enemies.remove(enemy);
                frame.repaint();
            }
        });
    }

    private void removeAsteroid(Asteroid asteroid) {
        SwingUtilities.invokeLater(() -> {
            if (asteroid.pic.getParent() != null) {
                frame.remove(asteroid.pic);
                asteroids.remove(asteroid);
                frame.repaint();
            }
        });
    }

    private void removeBullet(Bullet bullet) {
        SwingUtilities.invokeLater(() -> {
            if (bullet.pic.getParent() != null) {
                frame.remove(bullet.pic);
                bullets.remove(bullet);
                frame.repaint();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!StarWarsPanel.isPaused) {
            updateBullets();
            updateEnemies();
            updateAsteroids();
            checkPlayerCollisions();
            frame.repaint();
        }
    }

    private void updateBullets() {
        SwingUtilities.invokeLater(() -> {
            for (int i = bullets.size() - 1; i >= 0; i--) {
                //for (int i = 0; i <= bullets.size() - 1; i++) {
                Bullet bullet = bullets.get(i);
                bullet.move();

                // Проверка столкновений с врагами
                for (int j = enemies.size() - 1; j >= 0; j--) {
                    //for (int j = 0; j <= enemies.size() - 1; j++) {
                    Enemy enemy = enemies.get(j);
                    if (enemy.isCollision(bullet.pic)) {
                        collisionBulletAndEnemy(bullet, enemy);
                        break;
                    }
                }

                // Проверка столкновений с астероидами
                for (int j = asteroids.size() - 1; j >= 0; j--) {
                    //for (int j = 0; j <= asteroids.size() - 1; j++) {
                    Asteroid asteroid = asteroids.get(j);
                    if (asteroid.isCollision(bullet.pic)) {
                        asteroid.registerHit();
                        removeBullet(bullet);

                        if (asteroid.shouldRemove()) {
                            removeAsteroid(asteroid);
                        }
                        break;
                    }
                }

                // Удаление пули, если она вышла за пределы экрана
                if (bullet.y < 0) {
                    removeBullet(bullet);
                }
            }
        });
    }

    private void updateEnemies() {
        SwingUtilities.invokeLater(() -> {
            for (int i = enemies.size() - 1; i >= 0; i--) {
                //for (int i = 0; i <= enemies.size() - 1; i++) {
                Enemy enemy = enemies.get(i);
                enemy.move();

                // Удаление врага, если он вышел за пределы экрана
                if (enemy.y > frame.getHeight()) {
                    removeEnemy(enemy);
                }
            }
        });
    }

    private void updateAsteroids() {
        SwingUtilities.invokeLater(() -> {
            for (int i = asteroids.size() - 1; i >= 0; i--) {
                //for (int i = 0; i <= asteroids.size() - 1; i++) {
                Asteroid asteroid = asteroids.get(i);
                asteroid.move();

                // Удаление астероида, если он вышел за пределы экрана
                if (asteroid.y > frame.getHeight()) {
                    removeAsteroid(asteroid);
                }
            }
        });
    }

    private void checkPlayerCollisions() {
        // Проверка столкновений с врагами
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (enemy.isCollision(spaceship)) {
                getDamage();
                removeEnemy(enemy);
            }
        }

        for (int i = asteroids.size() - 1; i >= 0; i--) {
            Asteroid asteroid = asteroids.get(i);
            if (asteroid.isCollision(spaceship)) {
                getDamage();
                removeAsteroid(asteroid);
            }
        }
    }

    private void getDamage() {
        StarWarsPanel.health -= 1;
        System.out.println("дамаг");
        StarWarsPanel.updateHUD();
        if (StarWarsPanel.health <= 0) {
            gameOver();
        }
    }

    private void gameOver() {
        StarWarsPanel.isPaused = true;
        System.out.println("таймер остановлен");
        ObjectSpawner.enemySpawnTimer.stop();
        ObjectSpawner.asteroidSpawnTimer.stop();
        Main.updateHighScore(StarWarsPanel.score); // Обновляем рекорд когда игра окончена
        JOptionPane.showMessageDialog(null, "Игра окончена! Убито: " + StarWarsPanel.score);
        Main.backToMenu(frame);
    }

    public void clearAll() {
        // Очищаем списки
        SwingUtilities.invokeLater(() -> {
            // Удаляем все пули
            for (Bullet bullet : bullets) {
                frame.remove(bullet.pic);
            }
            bullets.clear();

            // Удаляем всех врагов
            for (Enemy enemy : enemies) {
                frame.remove(enemy.pic);
            }
            enemies.clear();

            // Удаляем все астероиды
            for (Asteroid asteroid : asteroids) {
                frame.remove(asteroid.pic);
            }
            asteroids.clear();

            ObjectSpawner.asteroidSpawnTimer.restart(); // Спавн таймер перезапускаем
            ObjectSpawner.enemySpawnTimer.restart();

            frame.repaint();
        });
    }
}

/*
при создании физики он сохраняет себя в статическое поле proxy, который в свою очередь является обьектом класса физика.
this — это создаваемый объект Physics
При создании объекта Physics, конструктор сохраняет текущий объект в proxy
 Ключевое слово static в Java означает, что поле или метод принадлежит классу, а не отдельным объектам.
 Поле proxy существует в единственном экземпляре для всего класса Physics.
Все объекты Physics разделяют одну и ту же переменную proxy.

Static в Java — модификатор, применяемый к полю, блоку, методу или внутреннему классу.
Он указывает на привязку субъекта к текущему классу. 1

Задача модификатора static — сделать переменную или метод независимыми от объекта.
Если метод (переменная) имеет модификатор static, то это значит, что она объявляется для класса
 */
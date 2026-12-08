package Final.AboutGames;
import Final.Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;

public class AboutPanel extends JPanel {

    public AboutPanel() {
        super();
        setLayout(null);
        setBackground(Color.BLACK);

        Font starJediFont;
        try {
            starJediFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/Final/SpaceshipGame/fonts/starjedi_cyrillic.otf"));
        } catch (FontFormatException | IOException e) {throw new RuntimeException(e);}

        JTextArea aboutLabel = new JTextArea("Привет! Этот проект создали ученики группы НПИбд-01-23 Иванов Сергей и Андреева Софья." +
                "\n\nТут ты можешь поиграть в 2 игры: \n\n1) Star Wars. Тебе предстоит уничтожать имперских штурмовиков на легендарном тысячелетнем соколе." +
                "Но будь осторожен, прочности твоих щитов хватит лишь на 3 удара от врага или астероида. По нажатии на ESC ты можешь взять паузу, " +
                "начать новую игру или выйти из нее. После уничтожения 2 штурмовиков, империя будет отправлять все больше и больше штурмовиков, кроме того, они станут быстрее..." +
                "\n\n2) Игра в таксиста. За 2 минуты тебе предстоит подобрать и довезти до места назначения 5 клиентов, после чего игра завершится." +
                "Клавиша ESC действует аналогично \n\n3) Демонстрация сортировки вставками. Можешь выйти из нее по нажатии ESC");

        aboutLabel.setBounds(30, 30, 770, 840);
        aboutLabel.setFont(starJediFont.deriveFont(Font.ITALIC, 18));
        aboutLabel.setForeground(new Color(255, 215, 0)); // Золотой
        aboutLabel.setBackground(Color.BLACK);
        aboutLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        aboutLabel.setLineWrap(true);
        aboutLabel.setWrapStyleWord(true);
        aboutLabel.setEditable(false);
        aboutLabel.setFocusable(false); // Отключаем фокус чтобы работал ESC
        add(aboutLabel);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    Main.backToMenu(AboutPanel.this);
                }
            }
        });
        setFocusable(true);
        requestFocusInWindow();
    }
}

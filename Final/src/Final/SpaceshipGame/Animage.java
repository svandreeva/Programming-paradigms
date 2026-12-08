package Final.SpaceshipGame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Animage extends JLabel {
    BufferedImage [] images; //массив изображений (кадров)
    int frame_id = 0;

    public Animage(String path) {
        //В конструктор передвем путь к кадрам
        File dir = new File(path);
        File [] files = dir.listFiles();
        images = new BufferedImage[files.length];
        for(int i = 0; i < files.length; i++) {
            try {
                images[i] = ImageIO.read(files[i]);
            } catch (IOException e) {throw new RuntimeException(e);}
        }
    }

    @Override
    public void paint(Graphics g) {
        g.drawImage(images[frame_id], 0, 0, null);
    }
}

package Final.SortDemonstration;

import Final.Main;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SortPanel extends JPanel {

    public SortPanel() {
        super();

        setLayout(null);

        Sort sort = new Sort(100);
        sort.setBounds(0, 310, 890, 250);
        add(sort);

        JButton genButton = new JButton("Gen");
        genButton.setBounds(830, 200, 60, 30);
        add(genButton);
        genButton.addActionListener((ActionEvent e) -> {
            sort.gen();
            sort.repaint();
            requestFocusInWindow();
        });

        JButton sortButton = new JButton("sort");
        sortButton.setBounds(830, 230, 60, 30);
        add(sortButton);
        sortButton.addActionListener((ActionEvent e) -> {
            sort.insertsort();
            sort.repaint();
            requestFocusInWindow();
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    sort.isRunning = false;
                    sort.reset();
                    Main.backToMenu(SortPanel.this);
                }
            }
        });
        setFocusable(true);
        requestFocusInWindow();

        setVisible(true);
    }
}
package ui;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;


/** Main menu: game title, Play button, Exit button. */
public class MenuPanel extends JPanel {

    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());          // stacks items in the center
        setBackground(new Color(25, 25, 45));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;                           // one column
        gbc.insets = new Insets(10, 0, 10, 0);   // space between items

        JLabel title = new JLabel(MainFrame.GAME_TITLE);
        title.setFont(new Font("SansSerif", Font.BOLD, 56));
        title.setForeground(new Color(255, 215, 90));
        gbc.insets = new Insets(0, 0, 50, 0);
        add(title, gbc);

        gbc.insets = new Insets(10, 0, 10, 0);
        JButton playBtn = makeButton("Play");
        JButton exitBtn = makeButton("Exit");
        add(playBtn, gbc);
        add(exitBtn, gbc);

        // What happens when each button is clicked
        playBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showScreen(MainFrame.SELECT);
            }
        });
        exitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(220, 55));
        button.setFont(new Font("SansSerif", Font.BOLD, 22));
        button.setFocusPainted(false);
        return button;
    }
}
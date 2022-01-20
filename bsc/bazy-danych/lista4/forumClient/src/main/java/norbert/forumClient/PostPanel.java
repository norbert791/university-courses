package norbert.forumClient;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class PostPanel extends JPanel {
    public PostPanel(String topic, String author, String content, ActionListener actionListener){
        setLayout(new GridLayout(3,1));
        this.add(new JLabel(author));
        this.add(new JLabel(topic));
        this.add(new JLabel(content));
        this.add(new JButton("Read"));
    }
}

package norbert.forumClient;

import javax.swing.*;
import java.awt.*;

public class CommentPanel extends JPanel {

    public CommentPanel(String author, String content){
        setLayout(new GridLayout(2,1));
        this.add(new JLabel(author));
        this.add(new JLabel(content));
    }
}

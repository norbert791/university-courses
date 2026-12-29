package norbert.forumClient;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;

public class BoardPane extends JScrollBar {
    private final Collection<Component> buttons = new ArrayList<>();
    private final MainFrame frame;
    public BoardPane(MainFrame parent) {
        this.frame = parent;
        fetchBoards();
    }

    private class BoardButton extends JButton {
        public BoardButton(int id, String name) {
            super(name);
            this.setName(name);
            this.addActionListener((e) -> fetchPosts(id));
        }
    }

    private void fetchBoards() {

    }

    private void fetchPosts(int board_id) {

    }

    private void fetchComments(int post_id) {

    }

    private void printPane() {
        this.removeAll();
        for (BoardButton button : buttons) {
            this.add(button);
        }
        repaint();
    }
}

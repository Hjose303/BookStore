package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SidebarSection extends JPanel {

    private final String title;
    private final JLabel header = new JLabel();
    private final JPanel body = new JPanel();
    private boolean expanded;

    public SidebarSection(String title) {
        this(title, true);
    }

    public SidebarSection(String title, boolean expanded) {
        this.title = title;
        this.expanded = expanded;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);

        header.setForeground(new Color(160, 160, 160));
        header.setFont(new Font("Arial", Font.BOLD, 11));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 0));
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setCursor(new Cursor(Cursor.HAND_CURSOR));
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggle();
            }
        });

        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setAlignmentX(LEFT_ALIGNMENT);

        add(header);
        add(body);

        refresh();
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));
    }

    public void addButton(String icon, String text, Runnable action) {
        SidebarButton button = new SidebarButton(icon, text);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addActionListener(e -> action.run());
        body.add(button);
    }

    public void toggle() {
        expanded = !expanded;
        refresh();
    }

    private void refresh() {
        header.setText((expanded ? "▾  " : "▸  ") + title);
        body.setVisible(expanded);
        revalidate();
        repaint();
    }
}
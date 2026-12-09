package ec.edu.espe.bookstoreapp.view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

final class SidebarParts {
    private SidebarParts() {
    }

    static void configurePanel(JPanel sidebar, Dimension size) {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BooklyTheme.SIDEBAR);
        sidebar.setPreferredSize(size);
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 8, 15, 8));
    }

    static JLabel createTitle(int fontSize) {
        JLabel title = new JLabel("  BOOKLY");
        title.setForeground(java.awt.Color.WHITE);
        title.setFont(new Font(BooklyTheme.SIDEBAR_FONT_FAMILY, Font.BOLD, fontSize));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        return title;
    }

    static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(BooklyTheme.SIDEBAR_LABEL);
        label.setFont(new Font(BooklyTheme.SIDEBAR_FONT_FAMILY, Font.BOLD, 11));
        label.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static SidebarButton createButton(String icon, String text) {
        SidebarButton button = new SidebarButton(icon, text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    static void addButton(Container container, String icon, String text, Runnable action) {
        SidebarButton button = createButton(icon, text);
        button.addActionListener(e -> action.run());
        container.add(button);
    }

    static void addSeparator(Container container) {
        JSeparator separator = new JSeparator();
        separator.setForeground(BooklyTheme.BORDER);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        container.add(Box.createVerticalStrut(10));
        container.add((JComponent) separator);
        container.add(Box.createVerticalStrut(10));
    }
}

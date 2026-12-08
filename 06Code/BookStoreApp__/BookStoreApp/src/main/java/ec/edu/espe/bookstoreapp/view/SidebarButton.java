
package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */

public class SidebarButton extends JButton {

    private boolean hovered = false;
    private boolean selected = false;

    private final Color normalColor = new Color(15, 15, 15);
    private final Color hoverColor = new Color(39, 39, 39);
    private final Color selectedColor = new Color(48, 48, 48);

    public SidebarButton(String icon, String text) {
        super(icon + "    " + text);

        setForeground(Color.WHITE);
        setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));

        setHorizontalAlignment(LEFT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setCursor(new Cursor(Cursor.HAND_CURSOR));

        setPreferredSize(new Dimension(220, 45));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        setBorder(javax.swing.BorderFactory.createEmptyBorder(
                0, 15, 0, 10
        ));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color background = normalColor;

        if (selected) {
            background = selectedColor;
        } else if (hovered) {
            background = hoverColor;
        }

        g2.setColor(background);

        g2.fillRoundRect(
                3, 2,
                getWidth() - 6,
                getHeight() - 4,
                12, 12
        );

        g2.dispose();

        super.paintComponent(g);
    }
}

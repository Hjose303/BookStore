
package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.BorderFactory;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class SidebarBookly extends JPanel {

    private SidebarButton selectedButton;

    public SidebarBookly() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(15, 15, 15));

        setPreferredSize(new Dimension(240, 650));

        setBorder(BorderFactory.createEmptyBorder(
                15, 8, 15, 8
        ));

        JLabel title = new JLabel("  BOOKLY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setAlignmentX(LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(25));

        addSeparator();

        addMenuButton("⌂", "Panel principal", null);

        addSeparator();
        addSection("GESTIÓN");

        addMenuButton("▤", "Consultar libros", null);
        addMenuButton("▧", "Consultar revistas", null);
        addMenuButton("🛒", "Nueva venta", null);
        addMenuButton("▣", "Registrar compra", null);

        addSeparator();
        addSection("INVENTARIO");

        addMenuButton("+", "Agregar libro", null);
        addMenuButton("+", "Agregar revista", null);

        addSeparator();
        addSection("REPORTES");

        addMenuButton("▥", "Estado económico", null);
        addMenuButton("♙", "Frecuencia de clientes", null);
        addMenuButton("▤", "Reporte de compras (CSV)", null);

        add(Box.createVerticalGlue());

        addSeparator();

        addMenuButton("↪", "Salir", null);
    }

    private void addSection(String text) {
        JLabel label = new JLabel(text);

        label.setForeground(new Color(160, 160, 160));
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setBorder(BorderFactory.createEmptyBorder(
                12, 12, 8, 0
        ));

        label.setAlignmentX(LEFT_ALIGNMENT);

        add(label);
    }

    private void addSeparator() {
        JSeparator separator = new JSeparator();

        separator.setForeground(new Color(55, 55, 55));
        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        add(Box.createVerticalStrut(10));
        add(separator);
        add(Box.createVerticalStrut(10));
    }

    private SidebarButton addMenuButton(
            String icon,
            String text,
            ActionListener action) {

        SidebarButton button = new SidebarButton(icon, text);

        button.setAlignmentX(LEFT_ALIGNMENT);

        button.addActionListener(e -> {
            if (selectedButton != null) {
                selectedButton.setSelected(false);
            }

            selectedButton = button;
            selectedButton.setSelected(true);

            if (action != null) {
                action.actionPerformed(e);
            }
        });

        add(button);

        return button;
    }
}

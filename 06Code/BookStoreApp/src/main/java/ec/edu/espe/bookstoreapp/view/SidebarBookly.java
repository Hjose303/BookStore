package ec.edu.espe.bookstoreapp.view;

import java.awt.Dimension;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.JPanel;

public class SidebarBookly extends JPanel {
    private SidebarButton selectedButton;

    public SidebarBookly() {
        SidebarParts.configurePanel(this, new Dimension(240, 650));

        add(SidebarParts.createTitle(22));
        add(Box.createVerticalStrut(25));

        SidebarParts.addSeparator(this);

        addMenuButton("⌂", "Panel principal", null);

        SidebarParts.addSeparator(this);
        add(SidebarParts.createSectionLabel("GESTIÓN"));

        addMenuButton("▤", "Consultar libros", null);
        addMenuButton("▧", "Consultar revistas", null);
        addMenuButton("🛒", "Nueva venta", null);
        addMenuButton("▣", "Registrar compra", null);

        SidebarParts.addSeparator(this);
        add(SidebarParts.createSectionLabel("INVENTARIO"));

        addMenuButton("+", "Agregar libro", null);
        addMenuButton("+", "Agregar revista", null);

        SidebarParts.addSeparator(this);
        add(SidebarParts.createSectionLabel("REPORTES"));

        addMenuButton("▥", "Estado económico", null);
        addMenuButton("♙", "Frecuencia de clientes", null);
        addMenuButton("▤", "Reporte de compras (CSV)", null);

        add(Box.createVerticalGlue());

        SidebarParts.addSeparator(this);

        addMenuButton("↪", "Salir", null);
    }

    private SidebarButton addMenuButton(
            String icon,
            String text,
            ActionListener action) {
        SidebarButton button = SidebarParts.createButton(icon, text);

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

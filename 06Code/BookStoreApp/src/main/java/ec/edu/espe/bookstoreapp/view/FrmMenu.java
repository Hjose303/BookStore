package ec.edu.espe.bookstoreapp.view;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JLabel;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class FrmMenu extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmMenu.class.getName());

    /**
     * Creates new form FrmMenu
     */
    public FrmMenu() {
        initComponents();

        ec.edu.espe.bookstoreapp.controller.DataStore.load();

        // Configuración del contenido
        Content.setLayout(new BorderLayout());
        Content.setBackground(new java.awt.Color(245, 245, 245));

        // Cargar logo de la librería
        javax.swing.ImageIcon icon = new javax.swing.ImageIcon(
                getClass().getResource("/images/logo.PNG")
        );

        java.awt.Image img = icon.getImage().getScaledInstance(
                86, 64, java.awt.Image.SCALE_SMOOTH
        );

        lblBookStoreLogo.setIcon(new javax.swing.ImageIcon(img));
        lblBookStoreLogo.setText("");
        lblBookStoreLogo.setHorizontalAlignment(SwingConstants.CENTER);

        // Cargar logo 404 Founders
        javax.swing.ImageIcon iconBookly = new javax.swing.ImageIcon(
                getClass().getResource("/images/booklyLogo.PNG")
        );

        java.awt.Image imgBookly = iconBookly.getImage().getScaledInstance(
                86, 64, java.awt.Image.SCALE_SMOOTH
        );

        lbl404FoundersLogo.setIcon(new javax.swing.ImageIcon(imgBookly));
        lbl404FoundersLogo.setText("");
        lbl404FoundersLogo.setHorizontalAlignment(SwingConstants.CENTER);

        // Configuración del título
        lblName.setText("LIBRERÍA - OLIVO CULTURAL");
        lblName.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 24
        ));
        lblName.setForeground(java.awt.Color.WHITE);
        lblName.setHorizontalAlignment(SwingConstants.CENTER);

        // Configuración del encabezado original jPanel1
        jPanel1.setBackground(new java.awt.Color(24, 24, 24));
        jPanel1.setPreferredSize(new java.awt.Dimension(0, 95));

        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 1, 0,
                new java.awt.Color(55, 55, 55)
        ));

        // Configuración de los logos
        lblBookStoreLogo.setPreferredSize(
                new java.awt.Dimension(110, 75)
        );

        lbl404FoundersLogo.setPreferredSize(
                new java.awt.Dimension(110, 75)
        );

        // Panel central de la aplicación
        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setBackground(new java.awt.Color(245, 245, 245));

        centerPanel.add(jPanel1, BorderLayout.NORTH);
        centerPanel.add(Content, BorderLayout.CENTER);

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(new java.awt.Color(15, 15, 15));

        // Menú lateral
        mainPanel.add(createSidebar(), BorderLayout.WEST);

        // Encabezado y contenido
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Establecer nuevo contenedor
        setContentPane(mainPanel);

        // Configuración de ventana
        setMinimumSize(new java.awt.Dimension(1000, 650));
        setSize(1200, 750);
        setLocationRelativeTo(null);

        revalidate();
        repaint();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(new javax.swing.BoxLayout(
                sidebar, javax.swing.BoxLayout.Y_AXIS
        ));

        sidebar.setBackground(new java.awt.Color(15, 15, 15));
        sidebar.setPreferredSize(new java.awt.Dimension(245, 0));

        sidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                15, 8, 15, 8
        ));

        JLabel title = new JLabel("  BOOKLY");

        title.setForeground(java.awt.Color.WHITE);
        title.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 23));
        title.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(javax.swing.Box.createVerticalStrut(25));

        addSidebarButton(sidebar, "⌂", "Panel principal",
                () -> showHome());

        addSidebarSeparator(sidebar);

        SidebarSection management = new SidebarSection("GESTIÓN", false);
        management.addButton("▤", "Consultar libros", () -> showPanel(new PnlBooks()));
        management.addButton("▧", "Consultar revistas", () -> showPanel(new PnlJournals()));
        management.addButton("🛒", "Nueva venta", () -> showPanel(new PnlNewSale()));
        management.addButton("▣", "Registrar compra", () -> showPanel(new PnlPurchase()));
        sidebar.add(management);

        addSidebarSeparator(sidebar);

        SidebarSection inventory = new SidebarSection("INVENTARIO", false);
        inventory.addButton("+", "Agregar libro", () -> showPanel(new PnlAddBook()));
        inventory.addButton("+", "Agregar revista", () -> showPanel(new PnlAddJournals()));
        sidebar.add(inventory);

        addSidebarSeparator(sidebar);

        SidebarSection reports = new SidebarSection("REPORTES", false);
        reports.addButton("▥", "Estado económico", () -> showPanel(new PnlEconomicStatus()));
        reports.addButton("♙", "Frecuencia de clientes", () -> showPanel(new PnlCustomers()));
        reports.addButton("▤", "Reporte de compras (CSV)", this::exportPurchasesReportCsv);
        reports.addButton("▤", "Reporte de compras (PDF)", this::exportPurchasesReportPdf);
        reports.addButton("▤", "Reporte de ventas (CSV)", this::exportSalesReportCsv);
        reports.addButton("▤", "Reporte de ventas (PDF)", this::exportSalesReportPdf);
        sidebar.add(reports);

        sidebar.add(javax.swing.Box.createVerticalGlue());

        addSidebarSeparator(sidebar);

        addSidebarButton(sidebar, "↪", "Salir",
                () -> System.exit(0));

        return sidebar;
    }

    private void exportPurchasesReportCsv() {
        try {
            java.nio.file.Path file = new ec.edu.espe.bookstoreapp.controller.ReportController()
                    .exportPurchasesReportCsv();
            FileSaveHelper.saveCopy(this, file, "Guardar reporte de compras");
        } catch (ec.edu.espe.bookstoreapp.exception.InvalidValueException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reporte de compras", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (java.io.IOException ex) {
            logger.log(java.util.logging.Level.SEVERE, "No se pudo generar el reporte de compras", ex);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo generar el reporte de compras: " + ex.getMessage(),
                    "Reporte de compras", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportPurchasesReportPdf() {
        try {
            java.nio.file.Path file = new ec.edu.espe.bookstoreapp.controller.ReportController()
                    .exportPurchasesReportPdf();
            FileSaveHelper.saveCopy(this, file, "Guardar reporte de compras (PDF)");
        } catch (ec.edu.espe.bookstoreapp.exception.InvalidValueException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reporte de compras", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (java.io.IOException ex) {
            logger.log(java.util.logging.Level.SEVERE, "No se pudo generar el reporte de compras en PDF", ex);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo generar el reporte de compras en PDF: " + ex.getMessage(),
                    "Reporte de compras", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportSalesReportCsv() {
        try {
            java.nio.file.Path file = new ec.edu.espe.bookstoreapp.controller.ReportController()
                    .exportSalesReportCsv();
            FileSaveHelper.saveCopy(this, file, "Guardar reporte de ventas");
        } catch (ec.edu.espe.bookstoreapp.exception.InvalidValueException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reporte de ventas", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (java.io.IOException ex) {
            logger.log(java.util.logging.Level.SEVERE, "No se pudo generar el reporte de ventas", ex);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo generar el reporte de ventas: " + ex.getMessage(),
                    "Reporte de ventas", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportSalesReportPdf() {
        try {
            java.nio.file.Path file = new ec.edu.espe.bookstoreapp.controller.ReportController()
                    .exportSalesReportPdf();
            FileSaveHelper.saveCopy(this, file, "Guardar reporte de ventas (PDF)");
        } catch (ec.edu.espe.bookstoreapp.exception.InvalidValueException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reporte de ventas", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (java.io.IOException ex) {
            logger.log(java.util.logging.Level.SEVERE, "No se pudo generar el reporte de ventas en PDF", ex);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo generar el reporte de ventas en PDF: " + ex.getMessage(),
                    "Reporte de ventas", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHome() {
        Content.removeAll();
        Content.revalidate();
        Content.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        jPanel1 = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        lbl404FoundersLogo = new javax.swing.JLabel();
        lblBookStoreLogo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btmBooks = new javax.swing.JButton();
        btmJournals = new javax.swing.JButton();
        btmNewSale = new javax.swing.JButton();
        btmPurchase = new javax.swing.JButton();
        btmAddBook = new javax.swing.JButton();
        btmAddJournal = new javax.swing.JButton();
        btmEconomic = new javax.swing.JButton();
        btmCustomers = new javax.swing.JButton();
        btmReport = new javax.swing.JButton();
        btmExit = new javax.swing.JButton();
        Content = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(102, 102, 255));

        lblName.setText("LIBRERÍA - OLIVO CULTURAL");

        lbl404FoundersLogo.setFont(new java.awt.Font("Georgia", 0, 12)); // NOI18N
        lbl404FoundersLogo.setText("Our Logo");
        lbl404FoundersLogo.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        lblBookStoreLogo.setFont(new java.awt.Font("Georgia", 0, 12)); // NOI18N
        lblBookStoreLogo.setText("Logo");
        lblBookStoreLogo.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lbl404FoundersLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblName, javax.swing.GroupLayout.DEFAULT_SIZE, 983, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblBookStoreLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(69, 69, 69))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lblBookStoreLogo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbl404FoundersLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        btmBooks.setText("Consultar libros");
        btmBooks.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmBooks.addActionListener(this::btmBooksActionPerformed);

        btmJournals.setText("Consultar revistas");
        btmJournals.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmJournals.addActionListener(this::btmJournalsActionPerformed);

        btmNewSale.setText("Nueva venta");
        btmNewSale.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmNewSale.addActionListener(this::btmNewSaleActionPerformed);

        btmPurchase.setText("Registrar compra");
        btmPurchase.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmPurchase.addActionListener(this::btmPurchaseActionPerformed);

        btmAddBook.setText("Agregar libro");
        btmAddBook.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmAddBook.addActionListener(this::btmAddBookActionPerformed);

        btmAddJournal.setText("Agregar revista");
        btmAddJournal.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmAddJournal.addActionListener(this::btmAddJournalActionPerformed);

        btmEconomic.setText("Estado económico");
        btmEconomic.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmEconomic.addActionListener(this::btmEconomicActionPerformed);

        btmCustomers.setText("Frecuencia de clientes");
        btmCustomers.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmCustomers.addActionListener(this::btmCustomersActionPerformed);

        btmReport.setText("Reporte de compras (CSV)");
        btmReport.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btmExit.setText("Salir");
        btmExit.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btmExit.addActionListener(this::btmExitActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btmReport)
                    .addComponent(btmExit, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btmCustomers)
                    .addComponent(btmEconomic)
                    .addComponent(btmAddJournal)
                    .addComponent(btmAddBook, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btmPurchase)
                    .addComponent(btmNewSale, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btmJournals)
                    .addComponent(btmBooks))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(btmBooks)
                .addGap(26, 26, 26)
                .addComponent(btmJournals)
                .addGap(27, 27, 27)
                .addComponent(btmNewSale)
                .addGap(18, 18, 18)
                .addComponent(btmPurchase)
                .addGap(26, 26, 26)
                .addComponent(btmAddBook)
                .addGap(29, 29, 29)
                .addComponent(btmAddJournal)
                .addGap(27, 27, 27)
                .addComponent(btmEconomic)
                .addGap(32, 32, 32)
                .addComponent(btmCustomers)
                .addGap(26, 26, 26)
                .addComponent(btmReport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 183, Short.MAX_VALUE)
                .addComponent(btmExit)
                .addContainerGap())
        );

        Content.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Content, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Content, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btmAddJournalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmAddJournalActionPerformed
        showPanel(new PnlAddJournals());
    }//GEN-LAST:event_btmAddJournalActionPerformed

    private void btmAddBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmAddBookActionPerformed
        showPanel(new PnlAddBook());
    }//GEN-LAST:event_btmAddBookActionPerformed

    private void btmBooksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmBooksActionPerformed
        showPanel(new PnlBooks());
    }//GEN-LAST:event_btmBooksActionPerformed

    private void btmExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmExitActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btmExitActionPerformed

    private void btmJournalsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmJournalsActionPerformed
        showPanel(new PnlJournals());
    }//GEN-LAST:event_btmJournalsActionPerformed

    private void btmNewSaleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmNewSaleActionPerformed
        showPanel(new PnlNewSale());
    }//GEN-LAST:event_btmNewSaleActionPerformed

    private void btmPurchaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmPurchaseActionPerformed
        showPanel(new PnlPurchase());
    }//GEN-LAST:event_btmPurchaseActionPerformed

    private void btmEconomicActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmEconomicActionPerformed
        showPanel(new PnlEconomicStatus());
    }//GEN-LAST:event_btmEconomicActionPerformed

    private void btmCustomersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCustomersActionPerformed
        showPanel(new PnlCustomers());
    }//GEN-LAST:event_btmCustomersActionPerformed

    private void addSidebarButton(
            JPanel sidebar,
            String icon,
            String text,
            Runnable action) {

        SidebarButton button = new SidebarButton(icon, text);

        button.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> action.run());

        sidebar.add(button);
    }

    private void addSidebarSection(JPanel sidebar, String text) {

        JLabel label = new JLabel(text);

        label.setForeground(new java.awt.Color(160, 160, 160));
        label.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));

        label.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                12, 12, 8, 0
        ));

        label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        sidebar.add(label);
    }

    private void addSidebarSeparator(JPanel sidebar) {

        javax.swing.JSeparator separator = new javax.swing.JSeparator();

        separator.setForeground(new java.awt.Color(55, 55, 55));

        separator.setMaximumSize(
                new java.awt.Dimension(Integer.MAX_VALUE, 1)
        );

        sidebar.add(javax.swing.Box.createVerticalStrut(10));
        sidebar.add(separator);
        sidebar.add(javax.swing.Box.createVerticalStrut(10));
    }

    void showPanel(JPanel p) {
        Content.removeAll();
        Content.add(p, BorderLayout.CENTER);
        Content.revalidate();
        Content.repaint();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Content;
    private javax.swing.JButton btmAddBook;
    private javax.swing.JButton btmAddJournal;
    private javax.swing.JButton btmBooks;
    private javax.swing.JButton btmCustomers;
    private javax.swing.JButton btmEconomic;
    private javax.swing.JButton btmExit;
    private javax.swing.JButton btmJournals;
    private javax.swing.JButton btmNewSale;
    private javax.swing.JButton btmPurchase;
    private javax.swing.JButton btmReport;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JLabel lbl404FoundersLogo;
    private javax.swing.JLabel lblBookStoreLogo;
    private javax.swing.JLabel lblName;
    // End of variables declaration//GEN-END:variables
}

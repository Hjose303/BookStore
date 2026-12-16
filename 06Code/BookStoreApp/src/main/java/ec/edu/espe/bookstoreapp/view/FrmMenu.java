package ec.edu.espe.bookstoreapp.view;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JLabel;
import ec.edu.espe.bookstoreapp.model.UserProfile;

public class FrmMenu extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmMenu.class.getName());

    private final UserProfile profile;
    private final String userName;
    private final java.util.ArrayList<JPanel> history = new java.util.ArrayList<>();
    private int historyIndex = -1;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnForward;

    public FrmMenu() {
        this(UserProfile.ADMINISTRADOR, "");
    }

    public FrmMenu(UserProfile profile, String userName) {
        this.profile = profile == null ? UserProfile.ADMINISTRADOR : profile;
        this.userName = userName == null ? "" : userName;
        initComponents();

        ec.edu.espe.bookstoreapp.controller.DataStore.load();

        Content.setLayout(new BorderLayout());
        Content.setBackground(BooklyTheme.BACKGROUND);

        javax.swing.ImageIcon icon = new javax.swing.ImageIcon(
                getClass().getResource("/images/logo.png")
        );

        java.awt.Image img = icon.getImage().getScaledInstance(
                86, 64, java.awt.Image.SCALE_SMOOTH
        );

        lblBookStoreLogo.setIcon(new javax.swing.ImageIcon(img));
        lblBookStoreLogo.setText("");
        lblBookStoreLogo.setHorizontalAlignment(SwingConstants.CENTER);

        javax.swing.ImageIcon iconBookly = new javax.swing.ImageIcon(
                getClass().getResource("/images/booklyLogo.png")
        );

        java.awt.Image imgBookly = iconBookly.getImage().getScaledInstance(
                86, 64, java.awt.Image.SCALE_SMOOTH
        );

        lbl404FoundersLogo.setIcon(new javax.swing.ImageIcon(imgBookly));
        lbl404FoundersLogo.setText("");
        lbl404FoundersLogo.setHorizontalAlignment(SwingConstants.CENTER);

        lblName.setText("LIBRERÍA - OLIVO CULTURAL");
        lblName.setFont(BooklyTheme.font(java.awt.Font.BOLD, 24));
        lblName.setForeground(java.awt.Color.WHITE);
        lblName.setHorizontalAlignment(SwingConstants.CENTER);

        jPanel1.setBackground(BooklyTheme.BACKGROUND);
        jPanel1.setPreferredSize(new java.awt.Dimension(0, 95));

        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 1, 0,
                BooklyTheme.BORDER
        ));

        lblBookStoreLogo.setPreferredSize(
                new java.awt.Dimension(110, 75)
        );

        lbl404FoundersLogo.setPreferredSize(
                new java.awt.Dimension(110, 75)
        );

        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setBackground(BooklyTheme.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BooklyTheme.BACKGROUND);
        top.add(jPanel1, BorderLayout.NORTH);
        top.add(createNavigationBar(), BorderLayout.SOUTH);
        centerPanel.add(top, BorderLayout.NORTH);
        centerPanel.add(Content, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(BooklyTheme.SIDEBAR);

        mainPanel.add(createSidebar(), BorderLayout.WEST);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        setMinimumSize(new java.awt.Dimension(1000, 650));
        setSize(1200, 750);
        setLocationRelativeTo(null);

        revalidate();
        repaint();
        showHome();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        SidebarParts.configurePanel(sidebar, new java.awt.Dimension(245, 0));

        sidebar.add(SidebarParts.createTitle(23));
        sidebar.add(javax.swing.Box.createVerticalStrut(25));

        SidebarParts.addButton(sidebar, "⌂", "Panel principal", () -> showHome());

        // El menú cambia según el perfil de la sesión (ver UserProfile).
        SidebarSection management = new SidebarSection("GESTIÓN", false);
        management.addButton("▤", "Consultar libros", () -> showPanel(new PnlBooks()));
        management.addButton("▧", "Consultar revistas", () -> showPanel(new PnlJournals()));
        if (profile.canSell()) {
            management.addButton("🛒", "Nueva venta", () -> showPanel(new PnlNewSale()));
        }
        if (profile.canManageInventory()) {
            management.addButton("▣", "Registrar compra", () -> showPanel(new PnlPurchase()));
        }
        addSection(sidebar, management);

        if (profile.canManageInventory()) {
            SidebarSection inventory = new SidebarSection("INVENTARIO", false);
            inventory.addButton("+", "Agregar libro", () -> showPanel(new PnlAddBook()));
            inventory.addButton("+", "Agregar revista", () -> showPanel(new PnlAddJournals()));
            inventory.addButton("✎", "Editar o eliminar libros", () -> showPanel(
                    new PnlRegistry<>(ec.edu.espe.bookstoreapp.controller.Registries.books(), false, true)));
            inventory.addButton("✎", "Editar o eliminar revistas", () -> showPanel(
                    new PnlRegistry<>(ec.edu.espe.bookstoreapp.controller.Registries.journals(), false, true)));
            addSection(sidebar, inventory);
        }

        SidebarSection records = new SidebarSection("REGISTROS", false);
        boolean hasRecords = false;
        for (ec.edu.espe.bookstoreapp.controller.Registry<?> registry
                : ec.edu.espe.bookstoreapp.controller.Registries.all()) {
            boolean customersForSeller = profile.canSell() && "Clientes".equals(registry.title());
            if (profile.canManageInventory() || customersForSeller) {
                records.addButton("+", registry.title(), () -> showRegistry(registry));
                hasRecords = true;
            }
        }
        if (hasRecords) {
            addSection(sidebar, records);
        }

        SidebarSection records = new SidebarSection("REGISTROS", false);
        for (ec.edu.espe.bookstoreapp.controller.Registry<?> registry
                : ec.edu.espe.bookstoreapp.controller.Registries.all()) {
            records.addButton("+", registry.title(), () -> showRegistry(registry));
        }
        sidebar.add(records);

        SidebarParts.addSeparator(sidebar);

        SidebarSection reports = new SidebarSection("REPORTES", false);
        if (profile.canSeeReports()) {
            reports.addButton("▥", "Estado económico", () -> showPanel(new PnlEconomicStatus()));
        }
        reports.addButton("♙", "Frecuencia de clientes", () -> showPanel(new PnlCustomers()));
        if (profile.canSeeReports()) {
            reports.addButton("▤", "Reporte de compras (CSV)", this::exportPurchasesReportCsv);
            reports.addButton("▤", "Reporte de compras (PDF)", this::exportPurchasesReportPdf);
        }
        reports.addButton("▤", "Reporte de ventas (CSV)", this::exportSalesReportCsv);
        reports.addButton("▤", "Reporte de ventas (PDF)", this::exportSalesReportPdf);
        addSection(sidebar, reports);

        sidebar.add(javax.swing.Box.createVerticalGlue());

        SidebarParts.addSeparator(sidebar);

        SidebarParts.addButton(sidebar, "⇦", "Cerrar sesión", this::logout);
        SidebarParts.addButton(sidebar, "↪", "Salir", this::confirmExit);

        return sidebar;
    }

    private void addSection(JPanel sidebar, SidebarSection section) {
        SidebarParts.addSeparator(sidebar);
        sidebar.add(section);
    }

    private JPanel createNavigationBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BooklyTheme.BACKGROUND);
        bar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, BooklyTheme.BORDER));

        JPanel left = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));
        left.setOpaque(false);
        btnBack = new javax.swing.JButton("◀ Atrás");
        UiStyler.styleButton(btnBack, BooklyTheme.NEUTRAL_BUTTON, 6, 14);
        btnBack.addActionListener(e -> goBack());
        btnForward = new javax.swing.JButton("Adelante ▶");
        UiStyler.styleButton(btnForward, BooklyTheme.NEUTRAL_BUTTON, 6, 14);
        btnForward.addActionListener(e -> goForward());
        javax.swing.JButton btnHome = new javax.swing.JButton("⌂ Inicio");
        UiStyler.styleButton(btnHome, BooklyTheme.NEUTRAL_BUTTON, 6, 14);
        btnHome.addActionListener(e -> showHome());
        left.add(btnBack);
        left.add(btnForward);
        left.add(btnHome);

        JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);
        JLabel lblUser = new JLabel((userName.isEmpty() ? "" : "Usuario: " + userName + "   |   ")
                + "Perfil: " + profile.getLabel());
        UiStyler.styleLabel(lblUser, java.awt.Font.PLAIN, 13, BooklyTheme.TEXT_SECONDARY);
        javax.swing.JButton btnExitNav = new javax.swing.JButton("Salir");
        UiStyler.styleButton(btnExitNav, BooklyTheme.DANGER, 6, 14);
        btnExitNav.addActionListener(e -> confirmExit());
        right.add(lblUser);
        right.add(btnExitNav);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel createHomePanel() {
        JPanel home = new JPanel(new java.awt.GridBagLayout());
        home.setBackground(BooklyTheme.BACKGROUND);
        JLabel welcome = new JLabel("<html><div style='text-align:center'>Bienvenido"
                + (userName.isEmpty() ? "" : ", " + userName)
                + "<br><span style='font-size:13px'>Perfil: " + profile.getLabel()
                + " · Use el menú lateral para comenzar</span></div></html>", SwingConstants.CENTER);
        UiStyler.styleLabel(welcome, java.awt.Font.BOLD, 24, BooklyTheme.TEXT);
        home.add(welcome);
        return home;
    }

    private void goBack() {
        if (historyIndex > 0) {
            historyIndex--;
            display(history.get(historyIndex));
        }
    }

    private void goForward() {
        if (historyIndex < history.size() - 1) {
            historyIndex++;
            display(history.get(historyIndex));
        }
    }

    private void logout() {
        int option = javax.swing.JOptionPane.showConfirmDialog(this, "¿Desea cerrar la sesión actual?",
                "Cerrar sesión", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (option == javax.swing.JOptionPane.YES_OPTION) {
            dispose();
            new FrmLogin().setVisible(true);
        }
    }

    private void confirmExit() {
        int option = javax.swing.JOptionPane.showConfirmDialog(this, "¿Desea salir de Bookly?",
                "Salir", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (option == javax.swing.JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void exportPurchasesReportCsv() {
        var range = ReportRangeDialog.ask(this, "Reporte de compras (CSV)");
        if (range == null) {
            return;
        }
        ReportExporter.export(this, logger,
                () -> new ec.edu.espe.bookstoreapp.controller.ReportController()
                        .exportPurchasesReportCsv(range.from(), range.to()),
                "Guardar reporte de compras", "Reporte de compras",
                "No se pudo generar el reporte de compras");
    }

    private void exportPurchasesReportPdf() {
        var range = ReportRangeDialog.ask(this, "Reporte de compras (PDF)");
        if (range == null) {
            return;
        }
        ReportExporter.export(this, logger,
                () -> new ec.edu.espe.bookstoreapp.controller.ReportController()
                        .exportPurchasesReportPdf(range.from(), range.to()),
                "Guardar reporte de compras (PDF)", "Reporte de compras",
                "No se pudo generar el reporte de compras en PDF");
    }

    private void exportSalesReportCsv() {
        var range = ReportRangeDialog.ask(this, "Reporte de ventas (CSV)");
        if (range == null) {
            return;
        }
        ReportExporter.export(this, logger,
                () -> new ec.edu.espe.bookstoreapp.controller.ReportController()
                        .exportSalesReportCsv(range.from(), range.to()),
                "Guardar reporte de ventas", "Reporte de ventas",
                "No se pudo generar el reporte de ventas");
    }

    private void exportSalesReportPdf() {
        var range = ReportRangeDialog.ask(this, "Reporte de ventas (PDF)");
        if (range == null) {
            return;
        }
        ReportExporter.export(this, logger,
                () -> new ec.edu.espe.bookstoreapp.controller.ReportController()
                        .exportSalesReportPdf(range.from(), range.to()),
                "Guardar reporte de ventas (PDF)", "Reporte de ventas",
                "No se pudo generar el reporte de ventas en PDF");
    }

    private void showHome() {
        showPanel(createHomePanel());
    }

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

        lbl404FoundersLogo.setFont(new java.awt.Font("Georgia", 0, 12));
        lbl404FoundersLogo.setText("Our Logo");
        lbl404FoundersLogo.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        lblBookStoreLogo.setFont(new java.awt.Font("Georgia", 0, 12));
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

    private <T> void showRegistry(ec.edu.espe.bookstoreapp.controller.Registry<T> registry) {
<<<<<<< HEAD
        showPanel(new PnlRegistry<>(registry, false, profile.canEditRecords()));
    }

    /** Muestra un panel y lo registra en el historial de navegación (Atrás / Adelante). */
=======
        showPanel(new PnlRegistry<>(registry));
    }

>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
    void showPanel(JPanel p) {
        while (history.size() > historyIndex + 1) {
            history.remove(history.size() - 1);
        }
        history.add(p);
        historyIndex = history.size() - 1;
        display(p);
    }

    private void display(JPanel p) {
        Content.removeAll();
        Content.add(p, BorderLayout.CENTER);
        Content.revalidate();
        Content.repaint();
        if (btnBack != null) {
            btnBack.setEnabled(historyIndex > 0);
            btnForward.setEnabled(historyIndex < history.size() - 1);
        }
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

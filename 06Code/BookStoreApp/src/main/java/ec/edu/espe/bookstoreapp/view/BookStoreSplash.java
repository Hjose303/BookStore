package ec.edu.espe.bookstoreapp.view;

import javax.swing.SwingConstants;

public class BookStoreSplash extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(BookStoreSplash.class.getName());

    public BookStoreSplash() {
        initComponents();

        setBackground(BooklyTheme.BACKGROUND);
        setResizable(false);

        jPanel1.setBackground(BooklyTheme.BACKGROUND);

        jPanel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(
                        BooklyTheme.BORDER, 1
                ),
                javax.swing.BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        ));

        lblName.setText("BOOKLY");
        lblName.setForeground(java.awt.Color.WHITE);
        lblName.setFont(BooklyTheme.font(java.awt.Font.BOLD, 30));
        lblName.setHorizontalAlignment(SwingConstants.CENTER);

        javax.swing.ImageIcon icon = new javax.swing.ImageIcon(
                getClass().getResource("/images/logo.png")
        );

        java.awt.Image img = icon.getImage().getScaledInstance(
                150, 150, java.awt.Image.SCALE_SMOOTH
        );

        lblLogo.setIcon(new javax.swing.ImageIcon(img));
        lblLogo.setText("");
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);

        lblVersion.setText("Versión 1.0.16");
        lblVersion.setForeground(BooklyTheme.TEXT_SECONDARY);
        lblVersion.setFont(BooklyTheme.font(java.awt.Font.PLAIN, 13));
        lblVersion.setHorizontalAlignment(SwingConstants.CENTER);

        lblCopyright.setText("© 2026 Olivo Cultural");
        lblCopyright.setForeground(BooklyTheme.TEXT_MUTED);
        lblCopyright.setFont(BooklyTheme.font(java.awt.Font.PLAIN, 12));
        lblCopyright.setHorizontalAlignment(SwingConstants.CENTER);

        lblTeam.setText("404 FOUNDERS");
        lblTeam.setForeground(java.awt.Color.WHITE);
        lblTeam.setFont(BooklyTheme.font(java.awt.Font.BOLD, 13));
        lblTeam.setHorizontalAlignment(SwingConstants.CENTER);

        pack();
        setLocationRelativeTo(null);

        // Comprueba la conexion a MongoDB mientras se muestra la pantalla de inicio.
        final java.util.concurrent.atomic.AtomicReference<String> connectionError =
                new java.util.concurrent.atomic.AtomicReference<>();
        new Thread(() -> {
            try {
                ec.edu.espe.bookstoreapp.model.MongoStore.ping();
            } catch (RuntimeException ex) {
                connectionError.set(ErrorHandler.userMessage("Fallo la comprobacion inicial de MongoDB", ex));
            }
        }, "mongo-ping").start();

        timer = new javax.swing.Timer(5000, e -> {
            if (connectionError.get() != null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        connectionError.get() + "\nPuedes intentar ingresar igual; se reintentará la conexión.",
                        "Sin conexión a la base de datos", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
            new FrmLogin().setVisible(true);
            dispose();
        });

        timer.setRepeats(false);
        timer.start();
    }

    private javax.swing.Timer timer;

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        lblVersion = new javax.swing.JLabel();
        lblCopyright = new javax.swing.JLabel();
        lblTeam = new javax.swing.JLabel();
        lblLogo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblName.setText("Olivo Cultural");

        lblVersion.setText("0.1.7");

        lblCopyright.setText("(C) 2026");

        lblTeam.setText("404 Founders");

        lblLogo.setText("logo");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 330, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblVersion, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                .addComponent(lblCopyright, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addGap(77, 77, 77)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(103, Short.MAX_VALUE))
                .addComponent(lblTeam, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 302, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addGap(26, 26, 26)
                    .addComponent(lblName)
                    .addGap(5, 5, 5)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(lblVersion)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(lblCopyright)
                    .addGap(12, 12, 12)
                    .addComponent(lblTeam)
                    .addContainerGap(27, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        AppLog.init();
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new BookStoreSplash().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblTeam;
    private javax.swing.JLabel lblVersion;
    // End of variables declaration//GEN-END:variables
}

package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.AuthController;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

public class FrmLogin extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmLogin.class.getName());

    private final AuthController authController = new AuthController();

    public FrmLogin() {
        initComponents();

        setTitle("BOOKLY - Iniciar sesión");
        setResizable(false);

        getContentPane().setBackground(BooklyTheme.BACKGROUND);

        jPanel1.setBackground(BooklyTheme.BACKGROUND);
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 15, 12, 15));

        lblRegister.setText("INICIAR SESIÓN");
        UiStyler.styleTitle(lblRegister, 25);

        jPanel2.setBackground(BooklyTheme.PANEL);
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 15, 20, 15));

        jLabel2.setText("Usuario");
        jLabel3.setText("Contraseña");
        // Enter en cualquiera de los campos inicia sesion.
        getRootPane().setDefaultButton(btmLogin);
        UiStyler.styleLabels(java.awt.Font.PLAIN, 14, BooklyTheme.TEXT, jLabel2, jLabel3);

        UiStyler.styleTextField(txtUserName, 14);
        UiStyler.styleTextField(pwdPassword, 14);

        jPanel3.setBackground(BooklyTheme.PANEL);

        UiStyler.styleButton(btmLogin, BooklyTheme.ACCENT, 10, 25);
        btmLogin.setFont(BooklyTheme.font(java.awt.Font.BOLD, 14));

        jPanel4.setBackground(BooklyTheme.PANEL);
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 5, 8, 5));

        UiStyler.styleLabel(lblAskCreateAccount, java.awt.Font.PLAIN, 12, BooklyTheme.TEXT_SECONDARY);
        lblAskCreateAccount.setHorizontalAlignment(SwingConstants.CENTER);

        jPanel5.setBackground(BooklyTheme.PANEL);
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 12, 10));

        btmCreateAccount.setText("Crear cuenta");
        UiStyler.styleButton(btmCreateAccount, BooklyTheme.NEUTRAL_BUTTON, 9, 15);
        btmCreateAccount.setFont(BooklyTheme.font(java.awt.Font.BOLD, 12));

        UiStyler.styleButton(btmCancel, BooklyTheme.NEUTRAL_BUTTON, 9, 15);
        btmCancel.setFont(BooklyTheme.font(java.awt.Font.PLAIN, 12));

        pack();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        lblRegister = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtUserName = new javax.swing.JTextField();
        pwdPassword = new javax.swing.JPasswordField();
        jPanel3 = new javax.swing.JPanel();
        btmLogin = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        lblAskCreateAccount = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        btmCreateAccount = new javax.swing.JButton();
        btmCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        lblRegister.setBackground(new java.awt.Color(0, 0, 0));
        lblRegister.setText("INICIAR SESIÓN");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRegister, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblRegister, javax.swing.GroupLayout.DEFAULT_SIZE, 62, Short.MAX_VALUE))
        );

        jLabel2.setText("Usuario:");

        jLabel3.setText("Contraseña:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtUserName, javax.swing.GroupLayout.DEFAULT_SIZE, 207, Short.MAX_VALUE)
                    .addComponent(pwdPassword))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtUserName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        btmLogin.setText("Ingresar");
        btmLogin.addActionListener(this::btmLoginActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(124, 124, 124)
                .addComponent(btmLogin)
                .addContainerGap(161, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btmLogin)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        lblAskCreateAccount.setText("¿No tienes cuenta?");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblAskCreateAccount)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(lblAskCreateAccount)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        btmCreateAccount.setText("Crear cuenta");
        btmCreateAccount.addActionListener(this::btmCreateAccountActionPerformed);

        btmCancel.setText("Salir");
        btmCancel.addActionListener(this::btmCancelActionPerformed);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btmCancel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btmCreateAccount)
                .addGap(39, 39, 39))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btmCreateAccount)
                    .addComponent(btmCancel))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, 0))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btmCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCancelActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btmCancelActionPerformed

    private void btmLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmLoginActionPerformed
        final String userName = txtUserName.getText().trim();
        final String password = new String(pwdPassword.getPassword());
        if (userName.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(rootPane, "Ingresa usuario y contraseña.", "Iniciar sesión",
                    JOptionPane.WARNING_MESSAGE);
            (userName.isEmpty() ? txtUserName : pwdPassword).requestFocusInWindow();
            return;
        }
        setBusy(true, "Verificando...");
        // Validacion y carga de datos fuera del hilo de la interfaz: la ventana nunca se congela.
        new javax.swing.SwingWorker<Boolean, String>() {
            @Override
            protected Boolean doInBackground() {
                if (!authController.authenticateWithRetry(userName, password)) {
                    return false;
                }
                if (ec.edu.espe.bookstoreapp.model.MongoStore.hasIndexProblems()) {
                    publish("Corrigiendo catálogos...");
                    ec.edu.espe.bookstoreapp.controller.CatalogMigration.repairAndReindex();
                }
                publish("Cargando datos...");
                ec.edu.espe.bookstoreapp.controller.DataStore.load();
                return true;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                btmLogin.setText(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {
                setBusy(false, "Ingresar");
                try {
                    if (get()) {
                        logger.info("Inicio de sesion: " + userName);
<<<<<<< HEAD
                        ec.edu.espe.bookstoreapp.model.Administrator session = authController.getCurrentAdmin();
                        new FrmMenu(session.getProfile(), session.getUsername()).setVisible(true);
=======
                        new FrmMenu().setVisible(true);
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
                        FrmLogin.this.dispose();
                    } else {
                        logger.info("Credenciales incorrectas para el usuario: " + userName);
                        JOptionPane.showMessageDialog(rootPane, "Usuario o contraseña incorrectos.",
                                "Iniciar sesión", JOptionPane.WARNING_MESSAGE);
                        pwdPassword.setText("");
                        pwdPassword.requestFocusInWindow();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException | RuntimeException ex) {
                    ErrorHandler.show(rootPane, "No se pudo iniciar sesión", "Error al iniciar sesion", ex);
                }
            }
        }.execute();
    }//GEN-LAST:event_btmLoginActionPerformed

    private void setBusy(boolean busy, String buttonText) {
        btmLogin.setEnabled(!busy);
        btmCreateAccount.setEnabled(!busy);
        txtUserName.setEnabled(!busy);
        pwdPassword.setEnabled(!busy);
        btmLogin.setText(buttonText);
        setCursor(busy ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : null);
    }

    private void btmCreateAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCreateAccountActionPerformed
        FrmCreateAccount frmCreateAccount = new FrmCreateAccount();
        frmCreateAccount.setVisible(true);
    }//GEN-LAST:event_btmCreateAccountActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btmCancel;
    private javax.swing.JButton btmCreateAccount;
    private javax.swing.JButton btmLogin;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel lblAskCreateAccount;
    private javax.swing.JLabel lblRegister;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JTextField txtUserName;
    // End of variables declaration//GEN-END:variables
}

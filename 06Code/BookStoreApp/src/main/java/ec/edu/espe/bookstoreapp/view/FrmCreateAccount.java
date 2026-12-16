package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.Operations;
import ec.edu.espe.bookstoreapp.controller.AuthController;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

public class FrmCreateAccount extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmCreateAccount.class.getName());

    private final AuthController authController = new AuthController();

    public FrmCreateAccount() {
        initComponents();
        applyDesign();
        pack();
        setLocationRelativeTo(null);
    }

    private void applyDesign() {
        getContentPane().setBackground(BooklyTheme.BACKGROUND);

        jPanel1.setBackground(BooklyTheme.BACKGROUND);
        UiStyler.styleTitle(lblCreateAccount, 25);

        jPanel2.setBackground(BooklyTheme.PANEL);
        UiStyler.styleLabels(java.awt.Font.PLAIN, 14, BooklyTheme.TEXT, jLabel1, jLabel2, jLabel3);

        UiStyler.styleTextField(txtUserName, 14);
        UiStyler.styleTextField(pwdPassword, 14);
        UiStyler.styleTextField(pwdConfirmPassword, 14);

        jPanel3.setBackground(BooklyTheme.PANEL);
        UiStyler.styleButton(btmCreateAccount, BooklyTheme.ACCENT, 10, 25);
        UiStyler.styleButton(btmCancel, BooklyTheme.NEUTRAL_BUTTON, 10, 25);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        lblCreateAccount = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtUserName = new javax.swing.JTextField();
        pwdPassword = new javax.swing.JPasswordField();
        pwdConfirmPassword = new javax.swing.JPasswordField();
        jPanel3 = new javax.swing.JPanel();
        btmCancel = new javax.swing.JButton();
        btmCreateAccount = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(102, 102, 255));

        lblCreateAccount.setText("Crear cuenta");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblCreateAccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblCreateAccount)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jLabel1.setText("Usuario");

        jLabel2.setText("Contraseña (mín. 6)");

        jLabel3.setText("Repite la contraseña");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1))
                .addGap(41, 41, 41)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtUserName)
                    .addComponent(pwdPassword)
                    .addComponent(pwdConfirmPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtUserName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(pwdConfirmPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        btmCancel.setText("Cancelar");
        btmCancel.addActionListener(this::btmCancelActionPerformed);

        btmCreateAccount.setText("Crear cuenta");
        getRootPane().setDefaultButton(btmCreateAccount);
        btmCreateAccount.addActionListener(this::btmCreateAccountActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(72, 72, 72)
                .addComponent(btmCancel)
                .addGap(64, 64, 64)
                .addComponent(btmCreateAccount)
                .addContainerGap(89, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btmCancel)
                    .addComponent(btmCreateAccount))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btmCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCancelActionPerformed
        this.dispose();
    }//GEN-LAST:event_btmCancelActionPerformed

    private void btmCreateAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCreateAccountActionPerformed
        String userName = txtUserName.getText().trim();
        String password = new String(pwdPassword.getPassword());
        String confirmPassword = new String(pwdConfirmPassword.getPassword());
<<<<<<< HEAD
        final ec.edu.espe.bookstoreapp.model.UserProfile profile = (ec.edu.espe.bookstoreapp.model.UserProfile) JOptionPane.showInputDialog(
                rootPane, "Seleccione el perfil de la cuenta:", "Crear cuenta", JOptionPane.QUESTION_MESSAGE, null,
                ec.edu.espe.bookstoreapp.model.UserProfile.values(), ec.edu.espe.bookstoreapp.model.UserProfile.VENDEDOR);
        if (profile == null) {
            return;
        }
        // Registro en segundo plano: el hash y MongoDB no congelan la ventana.
        FormLayout.runInBackground(getContentPane(), btmCreateAccount, "Creando...", "No se pudo crear la cuenta",
                () -> authController.register(userName, password, confirmPassword, profile),
=======
        // Registro en segundo plano: el hash y MongoDB no congelan la ventana.
        FormLayout.runInBackground(getContentPane(), btmCreateAccount, "Creando...", "No se pudo crear la cuenta",
                () -> authController.register(userName, password, confirmPassword),
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
                created -> {
                    if (created) {
                        JOptionPane.showMessageDialog(rootPane, "Cuenta creada. Ya puedes ingresar.", "Crear cuenta",
                                JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(rootPane, "Ese usuario ya existe. Elige otro.", "Crear cuenta",
                                JOptionPane.WARNING_MESSAGE);
                        txtUserName.requestFocusInWindow();
                    }
                });
    }//GEN-LAST:event_btmCreateAccountActionPerformed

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

        java.awt.EventQueue.invokeLater(() -> new FrmCreateAccount().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btmCancel;
    private javax.swing.JButton btmCreateAccount;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblCreateAccount;
    private javax.swing.JPasswordField pwdConfirmPassword;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JTextField txtUserName;
    // End of variables declaration//GEN-END:variables
}

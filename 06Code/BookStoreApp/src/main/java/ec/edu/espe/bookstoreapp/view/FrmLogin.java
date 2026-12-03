package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.Operations;
import ec.edu.espe.bookstoreapp.model.UserMongoPersistence;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class FrmLogin extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmLogin.class.getName());

    /**
     * Creates new form FrmLogin
     */
    public FrmLogin() {
        initComponents();


        setTitle("BOOKLY - Iniciar sesión");
        setLocationRelativeTo(null);
        setResizable(false);


        java.awt.Color background = new java.awt.Color(24, 24, 24);
        java.awt.Color panelColor = new java.awt.Color(36, 36, 36);
        java.awt.Color white = new java.awt.Color(245, 245, 245);
        java.awt.Color gray = new java.awt.Color(170, 170, 170);
        java.awt.Color accent = new java.awt.Color(65, 105, 225);


        getContentPane().setBackground(background);


        jPanel1.setBackground(background);
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                12, 15, 12, 15
        ));

        lblRegister.setText("INICIAR SESIÓN");
        lblRegister.setForeground(white);
        lblRegister.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 25
        ));
        lblRegister.setHorizontalAlignment(SwingConstants.CENTER);


        jPanel2.setBackground(panelColor);
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                20, 15, 20, 15
        ));


        jLabel2.setText("Usuario");
        jLabel3.setText("Contraseña");

        jLabel2.setForeground(white);
        jLabel3.setForeground(white);

        jLabel2.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 14
        ));

        jLabel3.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 14
        ));


        txtUserName.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 14
        ));

        txtUserName.setBackground(new java.awt.Color(50, 50, 50));
        txtUserName.setForeground(white);
        txtUserName.setCaretColor(white);
        txtUserName.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(75, 75, 75)
                ),
                javax.swing.BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));


        pwdPassword.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 14
        ));

        pwdPassword.setBackground(new java.awt.Color(50, 50, 50));
        pwdPassword.setForeground(white);
        pwdPassword.setCaretColor(white);
        pwdPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(75, 75, 75)
                ),
                javax.swing.BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));


        jPanel3.setBackground(panelColor);

        btmLogin.setText("Iniciar sesión");
        btmLogin.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 14
        ));

        btmLogin.setBackground(accent);
        btmLogin.setForeground(java.awt.Color.WHITE);
        btmLogin.setFocusPainted(false);
        btmLogin.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                10, 25, 10, 25
        ));
        btmLogin.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
        ));


        jPanel4.setBackground(panelColor);

        lblAskCreateAccount.setForeground(gray);
        lblAskCreateAccount.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 12
        ));
        lblAskCreateAccount.setHorizontalAlignment(SwingConstants.CENTER);


        jPanel5.setBackground(panelColor);
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                5, 10, 15, 10
        ));

        btmCreateAccount.setText("Crear cuenta");
        btmCreateAccount.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 12
        ));
        btmCreateAccount.setBackground(new java.awt.Color(55, 55, 55));
        btmCreateAccount.setForeground(white);
        btmCreateAccount.setFocusPainted(false);
        btmCreateAccount.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                9, 15, 9, 15
        ));
        btmCreateAccount.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
        ));

        btmCancel.setText("Cancelar");
        btmCancel.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 12
        ));
        btmCancel.setBackground(new java.awt.Color(55, 55, 55));
        btmCancel.setForeground(white);
        btmCancel.setFocusPainted(false);
        btmCancel.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                9, 15, 9, 15
        ));
        btmCancel.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
        ));


        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                8, 5, 8, 5
        ));

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                8, 10, 12, 10
        ));


        pack();
        setLocationRelativeTo(null);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
                .addComponent(lblRegister, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
                .addContainerGap())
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

        btmLogin.setText("Iniciar sesión");
        btmLogin.addActionListener(this::btmLoginActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(124, 124, 124)
                .addComponent(btmLogin)
                .addContainerGap(149, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btmLogin)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        lblAskCreateAccount.setText("¿Todavía no tienes una cuenta?");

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
            .addComponent(lblAskCreateAccount, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        btmCreateAccount.setText("Crear cuenta");
        btmCreateAccount.addActionListener(this::btmCreateAccountActionPerformed);

        btmCancel.setText("Cancelar");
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
                .addGap(0, 8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btmCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCancelActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btmCancelActionPerformed

    private void btmLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmLoginActionPerformed
        String userName = txtUserName.getText().trim();
        String password = new String(pwdPassword.getPassword());

        try {
            if (UserMongoPersistence.validateUser(userName, Operations.encryptPassword(password))) {
                FrmMenu frmMenu = new FrmMenu();
                this.setVisible(false);
                frmMenu.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(rootPane, "Usuario o contraseña incorrectos");
            }
        } catch (RuntimeException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(rootPane, "No se pudo conectar con MongoDB: " + ex.getMessage());
        }
    }//GEN-LAST:event_btmLoginActionPerformed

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

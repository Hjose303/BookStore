package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.JournalController;

import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

public class PnlJournals extends javax.swing.JPanel {

    private final JournalController journalController = new JournalController();

    public PnlJournals() {
        initComponents();
        initLogic();
        applyDesign();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel5 = new javax.swing.JPanel();
        lblJournals = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        txtTitle = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        btmShowAll = new javax.swing.JButton();
        lblCount = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        btmAddJournal = new javax.swing.JButton();
        btmCancel = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblJournals = new javax.swing.JTable();

        setBackground(new java.awt.Color(51, 51, 51));

        jPanel5.setBackground(new java.awt.Color(51, 51, 51));

        lblJournals.setBackground(new java.awt.Color(255, 255, 255));
        lblJournals.setForeground(new java.awt.Color(255, 255, 255));
        lblJournals.setText("REVISTAS");
        lblJournals.setToolTipText("");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addComponent(lblJournals, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblJournals, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel6.setBackground(new java.awt.Color(51, 51, 51));

        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Buscar por:");

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Nombre de la revista:");

        btmShowAll.setText("Mostrar todos");
        btmShowAll.addActionListener(this::btmShowAllActionPerformed);

        lblCount.setBackground(new java.awt.Color(255, 255, 255));
        lblCount.setForeground(new java.awt.Color(255, 255, 255));
        lblCount.setText("Monstrando 0 de 0 revistas");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jLabel6)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(lblCount)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 264, Short.MAX_VALUE)
                                .addComponent(btmShowAll))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTitle)))))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCount)
                    .addComponent(btmShowAll))
                .addGap(18, 18, 18))
        );

        jPanel7.setBackground(new java.awt.Color(51, 51, 51));

        btmAddJournal.setText("Agregar revista");
        btmAddJournal.addActionListener(this::btmAddJournalActionPerformed);

        btmCancel.setText("Cancelar");
        btmCancel.addActionListener(this::btmCancelActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btmCancel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btmAddJournal)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btmAddJournal)
                    .addComponent(btmCancel)))
        );

        tblJournals.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nombre", "Editorial", "Año ", "Precio", "Stock", "Estado"
            }
        ));
        tblJournals.setGridColor(new java.awt.Color(255, 255, 255));
        tblJournals.setSelectionBackground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setViewportView(tblJournals);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2))
                .addGap(0, 0, 0))
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btmShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmShowAllActionPerformed
        txtTitle.setText("");
        search();
    }//GEN-LAST:event_btmShowAllActionPerformed

    private void btmCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmCancelActionPerformed
        int option = JOptionPane.showConfirmDialog(
                this,
                "Toda la informacion escrita se borrara.\nDesea continuar?",
                "Borrar datos",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            txtTitle.setText("");
        }
    }//GEN-LAST:event_btmCancelActionPerformed

    private void btmAddJournalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btmAddJournalActionPerformed
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof FrmMenu menu) {
            menu.showPanel(new PnlAddJournals());
        }
    }//GEN-LAST:event_btmAddJournalActionPerformed

    private void initLogic() {
        txtTitle.addActionListener(e -> search());
        search();
    }

    private void applyDesign() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        jPanel5.setBackground(BooklyTheme.BACKGROUND);        
        jPanel6.setBackground(BooklyTheme.PANEL);
        jPanel7.setBackground(BooklyTheme.BACKGROUND);

        jPanel6.setBorder(UiStyler.panelBorder());

        UiStyler.styleTitle(lblJournals, 22);
        lblJournals.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        UiStyler.styleLabels(Font.PLAIN, 13, BooklyTheme.TEXT_SECONDARY,
                jLabel6, jLabel7, lblCount);

        lblCount.setFont(BooklyTheme.font(Font.PLAIN, 12));

        UiStyler.styleTextField(txtTitle);

        UiStyler.styleButton(btmShowAll, BooklyTheme.NEUTRAL_BUTTON);
        UiStyler.styleButton(btmCancel, BooklyTheme.NEUTRAL_BUTTON);
        UiStyler.styleButton(btmAddJournal, BooklyTheme.ACCENT);

        UiStyler.styleTable(tblJournals);

        UiStyler.styleScrollPane(jScrollPane2);                
    }

    private void search() {
        java.util.ArrayList<ec.edu.espe.bookstoreapp.model.Journal> result = journalController.search(txtTitle.getText());

        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblJournals.getModel();
        model.setRowCount(0);

        for (ec.edu.espe.bookstoreapp.model.Journal journal : result) {
            model.addRow(new Object[]{
                journal.getTitle(),
                journal.getEditorial() != null ? journal.getEditorial().getNameEditorial() : "N/A",
                journal.getYearOfPublication() != null ? journal.getYearOfPublication().getYear() : "",
                journal.getPrice(),
                journal.getStock(),
                journal.getState()
            });
        }

        lblCount.setText("Mostrando " + result.size() + " de " + journalController.countJournals() + " revistas");
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btmAddJournal;
    private javax.swing.JButton btmCancel;
    private javax.swing.JButton btmShowAll;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblJournals;
    private javax.swing.JTable tblJournals;
    private javax.swing.JTextField txtTitle;
    // End of variables declaration//GEN-END:variables
}

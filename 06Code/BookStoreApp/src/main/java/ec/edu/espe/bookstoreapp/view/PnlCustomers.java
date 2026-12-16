package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.ReportController;
import ec.edu.espe.bookstoreapp.model.Customer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

public class PnlCustomers extends javax.swing.JPanel {
    private final ReportController reportController = new ReportController();

public PnlCustomers() {
    initComponents();
    applyDesign();
    loadCustomers();
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        lblCustomers = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCustomers = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lblCountText = new javax.swing.JLabel();
        lblCount = new javax.swing.JLabel();

        setBackground(new java.awt.Color(51, 51, 51));

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        lblCustomers.setBackground(new java.awt.Color(255, 255, 255));
        lblCustomers.setForeground(new java.awt.Color(255, 255, 255));
        lblCustomers.setText("CLIENTES");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(31, Short.MAX_VALUE)
                .addComponent(lblCustomers)
                .addGap(21, 21, 21))
        );

        tblCustomers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Cliente", "Visitas", "Frecuencia"
            }
        ));
        tblCustomers.setGridColor(new java.awt.Color(255, 255, 255));
        tblCustomers.setSelectionBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setViewportView(tblCustomers);

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        lblCountText.setText("Total de clientes:");

        lblCount.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(159, 159, 159)
                .addComponent(lblCountText)
                .addGap(18, 18, 18)
                .addComponent(lblCount, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCountText)
                    .addComponent(lblCount, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 536, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void loadCustomers() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Cliente", "Visitas", "Frecuencia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 || columnIndex == 2 ? Integer.class : String.class;
            }
        };

        java.util.ArrayList<Customer> customers = reportController.getCustomersByFrequency();
        for (Customer customer : customers) {
            String name = customer.getName() == null || customer.getName().isBlank()
                    ? "(Sin nombre)" : customer.getName().trim();
            model.addRow(new Object[]{
                customer.getIdCustomer(),
                name,
                ReportController.visitCount(customer),
                customer.getClientFrequency()
            });
        }

        tblCustomers.setModel(model);
        lblCount.setText(String.valueOf(customers.size()));
    }
private void applyDesign() {
    setBackground(BooklyTheme.BACKGROUND);
    setBorder(new EmptyBorder(15, 20, 15, 20));

    jPanel1.setBackground(BooklyTheme.BACKGROUND);
    jPanel2.setBackground(BooklyTheme.PANEL);

    jPanel2.setBorder(UiStyler.panelBorder());

    UiStyler.styleTitle(lblCustomers, 22);

    lblCountText.setFont(
            BooklyTheme.font(Font.BOLD, 14)
    );
    lblCountText.setForeground(BooklyTheme.TEXT_SECONDARY);

    UiStyler.styleBadge(lblCount, 16, BooklyTheme.ACCENT_TEXT, 5, 10);

    UiStyler.styleTable(tblCustomers);

    UiStyler.styleScrollPane(jScrollPane1);
}
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblCountText;
    private javax.swing.JLabel lblCustomers;
    private javax.swing.JTable tblCustomers;
    // End of variables declaration//GEN-END:variables
}

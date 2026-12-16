package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.ReportController;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class PnlEconomicStatus extends javax.swing.JPanel {
    private static final java.awt.Color POSITIVE_COLOR = new java.awt.Color(0, 110, 40);
    private static final java.awt.Color NEGATIVE_COLOR = new java.awt.Color(180, 0, 0);

    private final ReportController reportController = new ReportController();

    public PnlEconomicStatus() {
        initComponents();
        applyDesign();

        jdcStart.setToolTipText("Dejar vacío para no limitar la fecha inicial");
        jdcEnd.setToolTipText("Dejar vacío para no limitar la fecha final");

        btmCalculate.addActionListener(this::btmCalculateActionPerformed);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblEconomicStatus = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblIncomeText = new javax.swing.JLabel();
        lblBalance = new javax.swing.JLabel();
        lblExpensesText = new javax.swing.JLabel();
        lblIncome = new javax.swing.JLabel();
        lblBalanceText = new javax.swing.JLabel();
        lblExpenses = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblStart = new javax.swing.JLabel();
        jdcStart = new com.toedter.calendar.JDateChooser();
        lblEnd = new javax.swing.JLabel();
        jdcEnd = new com.toedter.calendar.JDateChooser();
        jPanel4 = new javax.swing.JPanel();
        btmCalculate = new javax.swing.JButton();

        setBackground(new java.awt.Color(51, 51, 51));

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        lblEconomicStatus.setBackground(new java.awt.Color(255, 255, 255));
        lblEconomicStatus.setForeground(new java.awt.Color(255, 255, 255));
        lblEconomicStatus.setText("ESTADO ECONÓMICO");

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        lblIncomeText.setBackground(new java.awt.Color(255, 255, 255));
        lblIncomeText.setForeground(new java.awt.Color(255, 255, 255));
        lblIncomeText.setText("Ingresos por ventas:");

        lblBalance.setBackground(new java.awt.Color(255, 255, 255));
        lblBalance.setForeground(new java.awt.Color(255, 255, 255));
        lblBalance.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblExpensesText.setBackground(new java.awt.Color(255, 255, 255));
        lblExpensesText.setForeground(new java.awt.Color(255, 255, 255));
        lblExpensesText.setText("Gastos por compras:");

        lblIncome.setBackground(new java.awt.Color(255, 255, 255));
        lblIncome.setForeground(new java.awt.Color(255, 255, 255));
        lblIncome.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblBalanceText.setBackground(new java.awt.Color(255, 255, 255));
        lblBalanceText.setForeground(new java.awt.Color(255, 255, 255));
        lblBalanceText.setText("Balance:");

        lblExpenses.setBackground(new java.awt.Color(255, 255, 255));
        lblExpenses.setForeground(new java.awt.Color(255, 255, 255));
        lblExpenses.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(126, 126, 126)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblIncomeText)
                    .addComponent(lblExpensesText)
                    .addComponent(lblBalanceText))
                .addGap(36, 36, 36)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblIncome, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblExpenses, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(174, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblIncomeText)
                        .addGap(76, 76, 76)
                        .addComponent(lblExpensesText, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(70, 70, 70)
                        .addComponent(lblBalanceText, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblIncome, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(68, 68, 68)
                        .addComponent(lblExpenses, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(62, 62, 62)
                        .addComponent(lblBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(51, 51, 51));

        lblStart.setBackground(new java.awt.Color(255, 255, 255));
        lblStart.setForeground(new java.awt.Color(255, 255, 255));
        lblStart.setText("Desde:");

        lblEnd.setBackground(new java.awt.Color(255, 255, 255));
        lblEnd.setForeground(new java.awt.Color(255, 255, 255));
        lblEnd.setText("Hasta:");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblStart)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jdcStart, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblEnd)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jdcEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jdcEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEnd)
                    .addComponent(jdcStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStart))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(51, 51, 51));

        btmCalculate.setText("Calcular");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(220, 220, 220)
                .addComponent(btmCalculate)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addComponent(btmCalculate)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEconomicStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblEconomicStatus)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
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
    }// </editor-fold>//GEN-END:initComponents

    private void btmCalculateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            ReportController.EconomicSummary summary = reportController.getEconomicSummary(
                    toLocalDate(jdcStart.getDate()),
                    toLocalDate(jdcEnd.getDate()));

            lblIncome.setText(money(summary.income()));
            lblExpenses.setText(money(summary.expenses()));
            lblBalance.setText(money(summary.balance()));
            lblBalance.setForeground(
        summary.balance() < 0
                ? BooklyTheme.DANGER
                : BooklyTheme.SUCCESS
);
        } catch (InvalidValueException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Estado económico", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static String money(float value) {
        String amount = String.format(Locale.US, "$%.2f", Math.abs(value));
        return value <= -0.005f ? "-" + amount : amount;
    }

    private void applyDesign() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        jPanel1.setBackground(BooklyTheme.BACKGROUND);
        jPanel2.setBackground(BooklyTheme.PANEL);
        jPanel3.setBackground(BooklyTheme.PANEL);
        jPanel4.setBackground(BooklyTheme.PANEL);

        jPanel2.setBorder(UiStyler.panelBorder());

        UiStyler.styleTitle(lblEconomicStatus, 22);

        UiStyler.styleLabel(lblStart, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleLabel(lblEnd, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);

        UiStyler.styleLabel(lblIncomeText, Font.BOLD, 14, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleLabel(lblExpensesText, Font.BOLD, 14, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleLabel(lblBalanceText, Font.BOLD, 15, BooklyTheme.TEXT);

        UiStyler.styleBadge(lblIncome, 17, BooklyTheme.TEXT, 8, 12);
        UiStyler.styleBadge(lblExpenses, 17, BooklyTheme.TEXT, 8, 12);
        UiStyler.styleBadge(lblBalance, 17, BooklyTheme.TEXT, 8, 12);

        lblIncome.setForeground(BooklyTheme.SUCCESS);
        lblExpenses.setForeground(BooklyTheme.DANGER);
        lblBalance.setForeground(BooklyTheme.ACCENT_TEXT);

        styleDateChooser(jdcStart);
        styleDateChooser(jdcEnd);

        UiStyler.styleButton(btmCalculate, BooklyTheme.ACCENT, 10, 25);
        
        jPanel4.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 15, 5));
        jPanel4.removeAll();        
        jPanel4.add(btmCalculate);
        jPanel4.revalidate();
        jPanel4.repaint();
    }

    private void styleDateChooser(
            com.toedter.calendar.JDateChooser dateChooser) {
        dateChooser.setFont(BooklyTheme.font(Font.PLAIN, 13));
        dateChooser.setBackground(BooklyTheme.FIELD);
        dateChooser.setForeground(Color.WHITE);
        dateChooser.setBorder(
                new LineBorder(BooklyTheme.FIELD_BORDER, 1, true)
        );

        dateChooser.setDateFormatString("dd/MM/yyyy");
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btmCalculate;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private com.toedter.calendar.JDateChooser jdcEnd;
    private com.toedter.calendar.JDateChooser jdcStart;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblBalanceText;
    private javax.swing.JLabel lblEconomicStatus;
    private javax.swing.JLabel lblEnd;
    private javax.swing.JLabel lblExpenses;
    private javax.swing.JLabel lblExpensesText;
    private javax.swing.JLabel lblIncome;
    private javax.swing.JLabel lblIncomeText;
    private javax.swing.JLabel lblStart;
    // End of variables declaration//GEN-END:variables
}

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(MainWindow::new);
    }
}

// ── Gradient header panel ─────────────────────────────────────────────────────
class GradientPanel extends JPanel {
    private final Color top, bottom;
    GradientPanel(Color top, Color bottom) {
        this.top = top; this.bottom = bottom; setOpaque(false);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(255,255,255,15));
        g2.fillOval(getWidth()-100,-30,150,150);
        g2.fillOval(-40,getHeight()-70,130,130);
        g2.dispose();
        super.paintComponent(g);
    }
}

// ── Nav button ────────────────────────────────────────────────────────────────
class NavButton extends JButton {
    private static final Color BG_N  = new Color(255,255,255);
    private static final Color BG_H  = new Color(240,246,255);
    private static final Color FG_N  = new Color(40, 55, 90);
    private static final Color ACC   = new Color(37, 99,235);
    private static final Color BDR_N = new Color(218,226,244);
    private static final Color BDR_H = new Color(37, 99,235,140);

    private boolean hovered = false;
    private final String icon;

    NavButton(String icon, String label) {
        super(label); this.icon = icon;
        setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered=true;  repaint(); }
            @Override public void mouseExited (MouseEvent e) { hovered=false; repaint(); }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w=getWidth(), h=getHeight();
        g2.setColor(hovered ? BG_H : BG_N);
        g2.fillRoundRect(0,0,w,h,9,9);
        g2.setColor(hovered ? BDR_H : BDR_N);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0,0,w-1,h-1,9,9);
        g2.setFont(new Font("Dialog",Font.PLAIN,14));
        FontMetrics fmI=g2.getFontMetrics();
        int iy=(h+fmI.getAscent()-fmI.getDescent())/2;
        g2.setColor(hovered ? ACC : new Color(130,148,185));
        g2.drawString(icon,16,iy);
        g2.setFont(new Font("Dialog",Font.PLAIN,13));
        FontMetrics fmL=g2.getFontMetrics();
        int ly=(h+fmL.getAscent()-fmL.getDescent())/2;
        g2.setColor(hovered ? ACC : FG_N);
        g2.drawString(getText(),44,ly);
        g2.dispose();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(320,46); }
}

// ── Main window ───────────────────────────────────────────────────────────────
class MainWindow extends JFrame implements ActionListener {

    Bank bank = new Bank();

    NavButton create    = new NavButton("✦", "Create Account");
    NavButton deposit   = new NavButton("↓", "Deposit");
    NavButton withdraw  = new NavButton("↑", "Withdraw");
    NavButton transfer  = new NavButton("⇄", "Transfer");
    NavButton balance   = new NavButton("◎", "Check Balance");
    NavButton edit      = new NavButton("✎", "Edit Account");
    NavButton statement = new NavButton("⎙", "PDF Statement");
    NavButton remove    = new NavButton("✕", "Remove Account");

    JLabel lblAccounts = new JLabel("...", SwingConstants.CENTER);
    JLabel lblTotalBal = new JLabel("...", SwingConstants.CENTER);
    JLabel lblLastTxn  = new JLabel("...", SwingConstants.CENTER);

    MainWindow() {
        setTitle("Bank Management System");
        setSize(460, 690);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Header ────────────────────────────────────────────────────────────
        GradientPanel header = new GradientPanel(new Color(23,64,156), new Color(37,99,235));
        header.setLayout(new GridLayout(3,1));
        header.setPreferredSize(new Dimension(460,142));

        JLabel bankIcon = new JLabel("🏦", SwingConstants.CENTER);
        bankIcon.setFont(new Font("Dialog",Font.PLAIN,34));
        bankIcon.setBorder(BorderFactory.createEmptyBorder(14,0,0,0));

        JLabel title = new JLabel("Simple Banking System", SwingConstants.CENTER);
        title.setFont(new Font("Dialog",Font.BOLD,20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage your accounts securely", SwingConstants.CENTER);
        subtitle.setFont(new Font("Dialog",Font.PLAIN,12));
        subtitle.setForeground(new Color(180,210,255));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));

        header.add(bankIcon); header.add(title); header.add(subtitle);

        // ── Stats strip ───────────────────────────────────────────────────────
        Font valF  = new Font("Dialog",Font.BOLD,15);
        Font descF = new Font("Dialog",Font.PLAIN,10);
        Color valC  = new Color(37,99,235);
        Color descC = new Color(130,148,185);

        lblAccounts.setFont(valF); lblAccounts.setForeground(valC);
        lblTotalBal.setFont(valF); lblTotalBal.setForeground(valC);
        lblLastTxn.setFont(new Font("Dialog",Font.BOLD,11)); lblLastTxn.setForeground(valC);

        JPanel statsStrip = new JPanel(new GridLayout(1,3,0,0));
        statsStrip.setBackground(new Color(235,242,255));
        statsStrip.setBorder(BorderFactory.createMatteBorder(0,0,1,0,new Color(200,215,245)));
        statsStrip.setPreferredSize(new Dimension(460,60));
        statsStrip.add(statCell(lblAccounts,"Total Accounts",  descF,descC));
        statsStrip.add(statCell(lblTotalBal,"Total Balance",   descF,descC));
        statsStrip.add(statCell(lblLastTxn, "Last Transaction",descF,descC));
        loadStats();

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel,BoxLayout.Y_AXIS));
        buttonsPanel.setBackground(new Color(245,248,255));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(14,28,8,28));

        JLabel secLabel = new JLabel("  SELECT AN OPERATION");
        secLabel.setFont(new Font("Dialog",Font.BOLD,10));
        secLabel.setForeground(new Color(155,168,200));
        secLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        secLabel.setBorder(BorderFactory.createEmptyBorder(0,2,8,0));
        buttonsPanel.add(secLabel);

        // Group 1 — core operations
        addBtn(buttonsPanel, create);
        addBtn(buttonsPanel, deposit);
        addBtn(buttonsPanel, withdraw);
        addBtn(buttonsPanel, transfer);
        addBtn(buttonsPanel, balance);

        // Divider label
        buttonsPanel.add(Box.createVerticalStrut(4));
        JLabel secLabel2 = new JLabel("  ACCOUNT MANAGEMENT");
        secLabel2.setFont(new Font("Dialog",Font.BOLD,10));
        secLabel2.setForeground(new Color(155,168,200));
        secLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        secLabel2.setBorder(BorderFactory.createEmptyBorder(4,2,8,0));
        buttonsPanel.add(secLabel2);

        addBtn(buttonsPanel, edit);
        addBtn(buttonsPanel, statement);
        addBtn(buttonsPanel, remove);

        // ── Footer ────────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(new Color(245,248,255));
        footer.setBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(215,225,245)));
        JLabel footerTxt = new JLabel("© 2025 Simple Banking System  •  All rights reserved");
        footerTxt.setFont(new Font("Dialog",Font.PLAIN,10));
        footerTxt.setForeground(new Color(185,193,215));
        footer.add(footerTxt);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(new Color(245,248,255));
        body.add(statsStrip,   BorderLayout.NORTH);
        body.add(buttonsPanel, BorderLayout.CENTER);
        body.add(footer,       BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);
        setVisible(true);
    }

    private void addBtn(JPanel panel, NavButton btn) {
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        panel.add(btn);
        panel.add(Box.createVerticalStrut(7));
        btn.addActionListener(this);
    }

    private JPanel statCell(JLabel lbl, String desc, Font df, Color dc) {
        JPanel cell = new JPanel(new GridLayout(2,1));
        cell.setBackground(new Color(235,242,255));
        cell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,0,1,new Color(208,220,245)),
                BorderFactory.createEmptyBorder(7,0,7,0)));
        JLabel d = new JLabel(desc,SwingConstants.CENTER);
        d.setFont(df); d.setForeground(dc);
        cell.add(lbl); cell.add(d);
        return cell;
    }

    private void loadStats() {
        new SwingWorker<String[],Void>() {
            @Override protected String[] doInBackground() {
                String acc="—", bal="—", lastTxn="No activity";
                try {
                    Connection con = DBConnection.getConnection();

                    // Total accounts
                    ResultSet r1 = con.createStatement()
                            .executeQuery("SELECT COUNT(*) FROM accounts");
                    if (r1.next()) acc = String.valueOf(r1.getInt(1));

                    // Total balance — comma-formatted, no K/M shorthand
                    ResultSet r2 = con.createStatement()
                            .executeQuery("SELECT COALESCE(SUM(balance),0) FROM accounts");
                    if (r2.next()) {
                        double s = r2.getDouble(1);
                        // Format as "Rs. 1,29,500" (Indian style) using NumberFormat
                        java.text.NumberFormat nf =
                                java.text.NumberFormat.getIntegerInstance(new java.util.Locale("en", "IN"));
                        bal = "Rs. " + nf.format((long) s);
                    }

                    // Last transaction — show date only (today/yesterday) or "dd MMM"
                    ResultSet r3 = con.createStatement()
                            .executeQuery("SELECT MAX(txn_time) FROM transactions");
                    if (r3.next() && r3.getString(1) != null) {
                        java.sql.Timestamp ts = r3.getTimestamp(1);
                        java.util.Calendar txnCal = java.util.Calendar.getInstance();
                        txnCal.setTime(ts);
                        java.util.Calendar now = java.util.Calendar.getInstance();

                        int txnDay = txnCal.get(java.util.Calendar.DAY_OF_YEAR);
                        int txnYr  = txnCal.get(java.util.Calendar.YEAR);
                        int nowDay = now.get(java.util.Calendar.DAY_OF_YEAR);
                        int nowYr  = now.get(java.util.Calendar.YEAR);

                        String timeStr = new java.text.SimpleDateFormat("HH:mm").format(ts);
                        if (txnYr == nowYr && txnDay == nowDay)
                            lastTxn = "Today " + timeStr;
                        else if (txnYr == nowYr && nowDay - txnDay == 1)
                            lastTxn = "Yesterday " + timeStr;
                        else
                            lastTxn = new java.text.SimpleDateFormat("dd MMM, HH:mm").format(ts);
                    }

                } catch (Exception ignored) {}
                return new String[]{acc, bal, lastTxn};
            }
            @Override protected void done() {
                try {
                    String[] v = get();
                    lblAccounts.setText(v[0]);
                    lblTotalBal.setText(v[1]);
                    lblLastTxn.setText(v[2]);
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource()==create)    { new CreateAccountForm(bank);  loadStats(); }
        if (e.getSource()==deposit)   { new DepositForm(bank);        loadStats(); }
        if (e.getSource()==withdraw)  { new WithdrawForm(bank);       loadStats(); }
        if (e.getSource()==transfer)  { new TransferForm(bank);       loadStats(); }
        if (e.getSource()==balance)     new CheckBalanceForm(bank);
        if (e.getSource()==edit)      { new EditAccountForm(bank);    loadStats(); }
        if (e.getSource()==statement)   new StatementForm(bank);
        if (e.getSource()==remove)    { new RemoveAccountForm(bank);  loadStats(); }
    }
}
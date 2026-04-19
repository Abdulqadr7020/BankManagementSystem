import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

// ═══════════════════════════════════════════════════════════════════════════════
//  FormHelper — shared styles and builders
// ═══════════════════════════════════════════════════════════════════════════════
class FormHelper {

    static final Color LABEL_FG = new Color(60, 78, 115);
    static final Color FIELD_BG = new Color(250, 252, 255);
    static final Color BORDER_C = new Color(195, 212, 240);
    static final Color PAGE_BG  = new Color(245, 248, 255);
    static final Color DIV_C    = new Color(215, 225, 245);

    // ── Field ──────────────────────────────────────────────────────────────────
    static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Dialog", Font.PLAIN, 13));
        f.setBackground(FIELD_BG);
        f.setPreferredSize(new Dimension(0, 34));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return f;
    }

    // ── Label above a field ────────────────────────────────────────────────────
    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Dialog", Font.BOLD, 11));
        l.setForeground(LABEL_FG);
        return l;                           // LEFT-aligned by default
    }

    // ── Adds label then field in a vertical BoxLayout panel ───────────────────
    //    padT = top gap above label, padB = gap below field
    static void addField(JPanel p, String label, JComponent field,
                         int padT, int padB) {
        p.add(Box.createVerticalStrut(padT));
        JLabel lbl = fieldLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(5));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        p.add(field);
        if (padB > 0) p.add(Box.createVerticalStrut(padB));
    }

    // Overload with standard gaps
    static void addField(JPanel p, String label, JComponent field) {
        addField(p, label, field, 14, 0);
    }

    // ── Buttons ────────────────────────────────────────────────────────────────
    static JButton primaryBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Dialog", Font.BOLD, 13));
        b.setBackground(new Color(37, 99, 235));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 36));
        return b;
    }

    static JButton secondaryBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Dialog", Font.PLAIN, 13));
        b.setBackground(new Color(236, 241, 255));
        b.setForeground(new Color(55, 75, 130));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(110, 36));
        return b;
    }

    // ── Gradient header bar ────────────────────────────────────────────────────
    static JPanel dialogHeader(String title, String subtitle) {
        JPanel h = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(23, 64, 156),
                        getWidth(), getHeight(), new Color(37, 99, 235)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        h.setOpaque(false);
        h.setLayout(new GridLayout(2, 1));
        h.setPreferredSize(new Dimension(500, 68));

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Dialog", Font.BOLD, 15));
        t.setForeground(Color.WHITE);
        t.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel s = new JLabel(subtitle, SwingConstants.CENTER);
        s.setFont(new Font("Dialog", Font.PLAIN, 11));
        s.setForeground(new Color(178, 208, 255));
        s.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        h.add(t); h.add(s);
        return h;
    }

    // ── Standard button footer bar ─────────────────────────────────────────────
    static JPanel btnBar(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bar.setBackground(PAGE_BG);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DIV_C));
        for (JButton b : buttons) bar.add(b);
        return bar;
    }

    // ── Wraps a content panel with consistent outer padding ───────────────────
    static JPanel padded(JPanel inner) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(BorderFactory.createEmptyBorder(4, 22, 16, 22));
        wrap.add(inner, BorderLayout.CENTER);
        return wrap;
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Create Account Form
// ═══════════════════════════════════════════════════════════════════════════════
class CreateAccountForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum     = FormHelper.styledField();
    JTextField fName    = FormHelper.styledField();
    JTextField fPhone   = FormHelper.styledField();
    JTextField fEmail   = FormHelper.styledField();
    JTextField fDob     = FormHelper.styledField();
    JTextField fAddress = FormHelper.styledField();
    JTextField fBalance = FormHelper.styledField();
    JComboBox<String> fType = new JComboBox<>(
            new String[]{"Savings", "Current", "Fixed Deposit"});

    JButton ok     = FormHelper.primaryBtn("Create");
    JButton cancel = FormHelper.secondaryBtn("Cancel");

    CreateAccountForm(Bank bank) {
        this.bank = bank;
        setTitle("Create Account");
        setSize(430, 610);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        fType.setFont(new Font("Dialog", Font.PLAIN, 13));
        fType.setBackground(FormHelper.FIELD_BG);
        fType.setPreferredSize(new Dimension(0, 34));
        fType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        fDob.setToolTipText("e.g. 1995-06-20");

        // ── Content panel (BoxLayout — vertical, left-aligned) ────────────────
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);

        FormHelper.addField(content, "Account Number  *", fNum,  18, 0);
        FormHelper.addField(content, "Full Name  *",      fName, 14, 0);
        FormHelper.addField(content, "Phone Number",      fPhone,14, 0);
        FormHelper.addField(content, "Email Address",     fEmail,14, 0);
        FormHelper.addField(content, "Date of Birth  (YYYY-MM-DD)", fDob,   14, 0);
        FormHelper.addField(content, "Address",           fAddress,14,0);
        FormHelper.addField(content, "Account Type",      fType,  14, 0);
        FormHelper.addField(content, "Initial Deposit  (Rs.)  *", fBalance, 14, 0);

        content.add(Box.createVerticalStrut(10));

        JPanel padded = FormHelper.padded(content);

        JScrollPane scroll = new JScrollPane(padded,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(FormHelper.dialogHeader("Create New Account",
                "Fill in the account details below"), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(FormHelper.btnBar(cancel, ok), BorderLayout.SOUTH);

        ok.addActionListener(this);
        cancel.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancel) { dispose(); return; }

        String num  = fNum.getText().trim();
        String name = fName.getText().trim();
        String balS = fBalance.getText().trim();

        if (num.isEmpty() || name.isEmpty() || balS.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Account Number, Full Name and Initial Deposit are required.");
            return;
        }
        try {
            double bal = Double.parseDouble(balS);
            if (bal < 0) {
                JOptionPane.showMessageDialog(this, "Deposit cannot be negative.");
                return;
            }
            boolean done = bank.create(num, name, bal,
                    fPhone.getText().trim(), fEmail.getText().trim(),
                    fAddress.getText().trim(), fDob.getText().trim(),
                    (String) fType.getSelectedItem());

            if (done) {
                JOptionPane.showMessageDialog(this, "Account created successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Account number already exists.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid deposit amount.");
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Deposit Form
// ═══════════════════════════════════════════════════════════════════════════════
class DepositForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum = FormHelper.styledField();
    JTextField fAmt = FormHelper.styledField();
    JButton ok      = FormHelper.primaryBtn("Deposit");
    JButton cancel  = FormHelper.secondaryBtn("Cancel");

    DepositForm(Bank bank) {
        this.bank = bank;
        setTitle("Deposit");
        setSize(400, 340);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));

        FormHelper.addField(content, "Account Number", fNum, 22, 0);
        FormHelper.addField(content, "Amount  (Rs.)",  fAmt, 20, 0);
        content.add(Box.createVerticalStrut(10));

        add(FormHelper.dialogHeader("Deposit Funds",
                "Add money to an account"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(FormHelper.btnBar(cancel, ok), BorderLayout.SOUTH);

        ok.addActionListener(this);
        cancel.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancel) { dispose(); return; }
        try {
            String num   = fNum.getText().trim();
            double amount = Double.parseDouble(fAmt.getText().trim());
            boolean ok2   = bank.deposit(num, amount);
            if (ok2) {
                double nb = bank.get(num).balance;
                JOptionPane.showMessageDialog(this,
                        "Deposited successfully!\nNew Balance: Rs." +
                                String.format("%.2f", nb));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Account not found.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.");
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Withdraw Form
// ═══════════════════════════════════════════════════════════════════════════════
class WithdrawForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum = FormHelper.styledField();
    JTextField fAmt = FormHelper.styledField();
    JButton ok      = FormHelper.primaryBtn("Withdraw");
    JButton cancel  = FormHelper.secondaryBtn("Cancel");

    WithdrawForm(Bank bank) {
        this.bank = bank;
        setTitle("Withdraw");
        setSize(400, 340);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));

        FormHelper.addField(content, "Account Number", fNum, 22, 0);
        FormHelper.addField(content, "Amount  (Rs.)",  fAmt, 20, 0);
        content.add(Box.createVerticalStrut(10));

        add(FormHelper.dialogHeader("Withdraw Funds",
                "Withdraw money from an account"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(FormHelper.btnBar(cancel, ok), BorderLayout.SOUTH);

        ok.addActionListener(this);
        cancel.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancel) { dispose(); return; }
        try {
            String num    = fNum.getText().trim();
            double amount = Double.parseDouble(fAmt.getText().trim());
            int result    = bank.withdraw(num, amount);

            if (result == 0) {
                double rem = bank.get(num).balance;
                JOptionPane.showMessageDialog(this,
                        "Withdrawn successfully!\nRemaining Balance: Rs." +
                                String.format("%.2f", rem));
                dispose();
            } else if (result == 1) {
                JOptionPane.showMessageDialog(this, "Account not found.");
            } else {
                double avail = bank.get(num).balance;
                JOptionPane.showMessageDialog(this,
                        "Insufficient balance!\nAvailable: Rs." +
                                String.format("%.2f", avail));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.");
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Transfer Form
// ═══════════════════════════════════════════════════════════════════════════════
class TransferForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fFrom = FormHelper.styledField();
    JTextField fTo   = FormHelper.styledField();
    JTextField fAmt  = FormHelper.styledField();
    JButton ok       = FormHelper.primaryBtn("Transfer");
    JButton cancel   = FormHelper.secondaryBtn("Cancel");

    TransferForm(Bank bank) {
        this.bank = bank;
        setTitle("Transfer");
        setSize(400, 420);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));

        FormHelper.addField(content, "From Account Number", fFrom, 22, 0);
        FormHelper.addField(content, "To Account Number",   fTo,   20, 0);
        FormHelper.addField(content, "Amount  (Rs.)",       fAmt,  20, 0);
        content.add(Box.createVerticalStrut(10));

        add(FormHelper.dialogHeader("Transfer Funds",
                "Move money between accounts"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(FormHelper.btnBar(cancel, ok), BorderLayout.SOUTH);

        ok.addActionListener(this);
        cancel.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancel) { dispose(); return; }

        String from = fFrom.getText().trim();
        String to   = fTo.getText().trim();

        if (from.equals(to)) {
            JOptionPane.showMessageDialog(this,
                    "From and To accounts cannot be the same.");
            return;
        }
        try {
            double amount = Double.parseDouble(fAmt.getText().trim());
            int result    = bank.transfer(from, to, amount);
            String[] msgs = {
                    "Transfer successful!",
                    "Source account not found.",
                    "Destination account not found.",
                    "Insufficient balance in source account."
            };
            JOptionPane.showMessageDialog(this, msgs[result]);
            if (result == 0) dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.");
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Edit Account Form
// ═══════════════════════════════════════════════════════════════════════════════
class EditAccountForm extends JDialog implements ActionListener {

    Bank bank;

    // Search row
    JTextField fSearch = FormHelper.styledField();
    JButton    btnFind = FormHelper.primaryBtn("Find");

    // Editable fields
    JTextField fName    = FormHelper.styledField();
    JTextField fPhone   = FormHelper.styledField();
    JTextField fEmail   = FormHelper.styledField();
    JTextField fDob     = FormHelper.styledField();
    JTextField fAddress = FormHelper.styledField();
    JComboBox<String> fType = new JComboBox<>(
            new String[]{"Savings", "Current", "Fixed Deposit"});

    JButton btnSave   = FormHelper.primaryBtn("Save");
    JButton btnCancel = FormHelper.secondaryBtn("Cancel");

    // Info label
    JLabel lblLoaded = new JLabel(" ");

    JPanel editSection;
    String currentNumber = null;

    EditAccountForm(Bank bank) {
        this.bank = bank;
        setTitle("Edit Account");
        setSize(430, 580);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        fType.setFont(new Font("Dialog", Font.PLAIN, 13));
        fType.setBackground(FormHelper.FIELD_BG);
        fType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        fDob.setToolTipText("e.g. 1995-06-20");

        // ── Search bar ────────────────────────────────────────────────────────
        JPanel searchRow = new JPanel();
        searchRow.setLayout(new BoxLayout(searchRow, BoxLayout.Y_AXIS));
        searchRow.setBackground(Color.WHITE);
        searchRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JLabel searchLbl = FormHelper.fieldLabel("Enter Account Number to Edit");
        searchLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchInputRow = new JPanel(new BorderLayout(10, 0));
        searchInputRow.setBackground(Color.WHITE);
        searchInputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        searchInputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchInputRow.add(fSearch, BorderLayout.CENTER);
        searchInputRow.add(btnFind, BorderLayout.EAST);

        searchRow.add(searchLbl);
        searchRow.add(Box.createVerticalStrut(6));
        searchRow.add(searchInputRow);

        // ── Loaded account info chip ───────────────────────────────────────────
        lblLoaded.setFont(new Font("Dialog", Font.ITALIC, 11));
        lblLoaded.setForeground(new Color(37, 99, 235));
        lblLoaded.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Editable fields section ────────────────────────────────────────────
        editSection = new JPanel();
        editSection.setLayout(new BoxLayout(editSection, BoxLayout.Y_AXIS));
        editSection.setBackground(Color.WHITE);
        editSection.setVisible(false);

        FormHelper.addField(editSection, "Full Name  *",    fName,   4,  0);
        FormHelper.addField(editSection, "Phone Number",    fPhone,  14, 0);
        FormHelper.addField(editSection, "Email Address",   fEmail,  14, 0);
        FormHelper.addField(editSection, "Date of Birth  (YYYY-MM-DD)", fDob, 14, 0);
        FormHelper.addField(editSection, "Address",         fAddress,14, 0);
        FormHelper.addField(editSection, "Account Type",    fType,   14, 0);

        // ── Master content panel ───────────────────────────────────────────────
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        content.add(searchRow);
        content.add(Box.createVerticalStrut(8));
        content.add(lblLoaded);
        content.add(editSection);

        JScrollPane scroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        btnSave.setEnabled(false);

        add(FormHelper.dialogHeader("Edit Account",
                "Update account holder details"), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(FormHelper.btnBar(btnCancel, btnSave), BorderLayout.SOUTH);

        btnFind.addActionListener(this);
        fSearch.addActionListener(this);
        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        setVisible(true);
    }

    private void loadAccount() {
        String num = fSearch.getText().trim();
        Account a  = bank.get(num);
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Account not found.");
            editSection.setVisible(false);
            lblLoaded.setText(" ");
            btnSave.setEnabled(false);
            currentNumber = null;
            return;
        }
        currentNumber = a.number;
        lblLoaded.setText("Editing:  " + a.number + "  —  " + a.name);
        fName.setText(a.name);
        fPhone.setText(a.phone);
        fEmail.setText(a.email);
        fDob.setText(a.dob);
        fAddress.setText(a.address);
        fType.setSelectedItem(a.accType);
        editSection.setVisible(true);
        btnSave.setEnabled(true);
        revalidate();
        repaint();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel)                  { dispose(); return; }
        if (e.getSource() == btnFind || e.getSource() == fSearch) { loadAccount(); return; }

        if (e.getSource() == btnSave) {
            String name = fName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty.");
                return;
            }
            boolean ok = bank.edit(currentNumber, name,
                    fPhone.getText().trim(), fEmail.getText().trim(),
                    fAddress.getText().trim(), fDob.getText().trim(),
                    (String) fType.getSelectedItem());

            if (ok) { JOptionPane.showMessageDialog(this, "Account updated successfully!"); dispose(); }
            else    { JOptionPane.showMessageDialog(this, "Update failed. Please try again."); }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  PDF Statement Form
// ═══════════════════════════════════════════════════════════════════════════════
class StatementForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum    = FormHelper.styledField();
    JButton    btnLoad = FormHelper.primaryBtn("Load");
    JButton    btnPdf  = FormHelper.primaryBtn("Export PDF");
    JButton    btnClose= FormHelper.secondaryBtn("Close");

    JTextArea  preview  = new JTextArea();
    Account    currentAccount = null;
    Object[][] currentHistory = null;

    StatementForm(Bank bank) {
        this.bank = bank;
        setTitle("Account Statement");
        setSize(580, 620);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(true);

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setBackground(FormHelper.PAGE_BG);
        searchRow.setBorder(BorderFactory.createEmptyBorder(12, 22, 10, 22));
        JPanel searchLeft = new JPanel(new BorderLayout(0, 5));
        searchLeft.setBackground(FormHelper.PAGE_BG);
        searchLeft.add(FormHelper.fieldLabel("Account Number"), BorderLayout.NORTH);
        searchLeft.add(fNum, BorderLayout.CENTER);
        searchRow.add(searchLeft, BorderLayout.CENTER);
        searchRow.add(btnLoad,   BorderLayout.EAST);

        // Preview
        preview.setEditable(false);
        preview.setFont(new Font("Monospaced", Font.PLAIN, 11));
        preview.setBackground(new Color(252, 253, 255));
        preview.setMargin(new Insets(12, 14, 12, 14));

        JScrollPane previewScroll = new JScrollPane(preview);
        previewScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 14, 0, 14),
                BorderFactory.createLineBorder(new Color(210, 220, 245))
        ));

        btnPdf.setEnabled(false);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setBackground(FormHelper.PAGE_BG);
        center.add(searchRow,     BorderLayout.NORTH);
        center.add(previewScroll, BorderLayout.CENTER);

        add(FormHelper.dialogHeader("Account Statement",
                "View and export transaction history as PDF"), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(FormHelper.btnBar(btnClose, btnPdf), BorderLayout.SOUTH);

        fNum.addActionListener(this);
        btnLoad.addActionListener(this);
        btnPdf.addActionListener(this);
        btnClose.addActionListener(this);
        setVisible(true);
    }

    private void loadStatement() {
        String num = fNum.getText().trim();
        Account a  = bank.get(num);
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Account not found.");
            btnPdf.setEnabled(false);
            preview.setText("");
            currentAccount = null;
            return;
        }
        currentAccount = a;
        currentHistory = bank.getHistory(num);

        StringBuilder sb = new StringBuilder();
        String line = "─".repeat(60);
        sb.append("  BANKING SYSTEM — Account Statement\n");
        sb.append("  Generated : ")
                .append(new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date())).append("\n");
        sb.append(line).append("\n\n");
        sb.append(String.format("  %-18s %s%n", "Account No  :", a.number));
        sb.append(String.format("  %-18s %s%n", "Holder Name :", a.name));
        sb.append(String.format("  %-18s %s%n", "Account Type:", a.accType));
        sb.append(String.format("  %-18s %s%n", "Phone       :", a.phone.isEmpty() ? "—" : a.phone));
        sb.append(String.format("  %-18s %s%n", "Email       :", a.email.isEmpty() ? "—" : a.email));
        sb.append(String.format("  %-18s %s%n", "Address     :", a.address.isEmpty() ? "—" : a.address));
        sb.append(String.format("\n  %-18s Rs. %.2f%n%n", "Current Balance :", a.balance));
        sb.append(line).append("\n");
        sb.append(String.format("  %-22s %-14s %-12s %s%n",
                "Date & Time", "Type", "Amount", "Details"));
        sb.append(line).append("\n");

        if (currentHistory.length == 0) {
            sb.append("  No transactions found.\n");
        } else {
            for (Object[] row : currentHistory) {
                sb.append(String.format("  %-22s %-14s %-12s %s%n",
                        row[0], row[1], row[2], row[3]));
            }
        }
        sb.append(line).append("\n");
        preview.setText(sb.toString());
        preview.setCaretPosition(0);
        btnPdf.setEnabled(true);
    }

    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Statement_" + currentAccount.number + ".pdf"));
        chooser.setDialogTitle("Save PDF Statement");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf"))
            file = new File(file.getAbsolutePath() + ".pdf");

        try {
            generateHtmlFallback(file, currentAccount, currentHistory);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to generate statement:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateHtmlFallback(File pdfFile, Account a, Object[][] history)
            throws IOException {
        File htmlFile = new File(pdfFile.getAbsolutePath().replace(".pdf", ".html"));
        String gen = new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date());

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        sb.append("<title>Statement - ").append(a.number).append("</title>");
        sb.append("<style>");
        sb.append("*{box-sizing:border-box;margin:0;padding:0;}");
        sb.append("body{font-family:Arial,sans-serif;font-size:12px;color:#1e2a4a;padding:30px;}");
        sb.append(".header{background:linear-gradient(135deg,#17409c,#2563eb);color:white;");
        sb.append("padding:20px 26px;border-radius:8px;margin-bottom:22px;}");
        sb.append(".header h1{font-size:20px;margin-bottom:4px;}");
        sb.append(".header p{font-size:11px;color:#b4d2ff;}");
        sb.append(".info-grid{display:grid;grid-template-columns:1fr 1fr;gap:10px 24px;");
        sb.append("background:#f0f6ff;padding:16px 20px;border-radius:6px;margin-bottom:18px;}");
        sb.append(".lbl{color:#7890b8;font-size:10px;margin-bottom:2px;}");
        sb.append(".val{font-weight:bold;}");
        sb.append(".balance{font-size:15px;font-weight:bold;color:#17409c;");
        sb.append("background:#e8f0ff;padding:12px 20px;border-radius:6px;margin-bottom:20px;}");
        sb.append("table{width:100%;border-collapse:collapse;}");
        sb.append("thead tr{background:#e8f0ff;}");
        sb.append("th{padding:9px 11px;text-align:left;font-size:10px;color:#2563eb;");
        sb.append("border-bottom:2px solid #c8d8f5;}");
        sb.append("td{padding:8px 11px;border-bottom:1px solid #e8eef8;font-size:11px;}");
        sb.append("tr:nth-child(even){background:#f7f9ff;}");
        sb.append(".credit{color:#147832;font-weight:bold;}");
        sb.append(".debit{color:#b41e1e;font-weight:bold;}");
        sb.append(".footer{margin-top:26px;font-size:10px;color:#a0aac8;text-align:center;");
        sb.append("border-top:1px solid #dde5f5;padding-top:12px;}");
        sb.append("@media print{body{padding:10px;}");
        sb.append(".header,.info-grid,.balance{-webkit-print-color-adjust:exact;");
        sb.append("print-color-adjust:exact;}}");
        sb.append("</style></head><body>");

        sb.append("<div class='header'><h1>🏦 Simple Banking System</h1>");
        sb.append("<p>Account Statement &nbsp;|&nbsp; Generated: ").append(gen)
                .append("</p></div>");

        sb.append("<div class='info-grid'>");
        infoCell(sb, "Account Number",  a.number);
        infoCell(sb, "Account Type",    a.accType);
        infoCell(sb, "Holder Name",     a.name);
        infoCell(sb, "Phone",           a.phone.isEmpty()   ? "—" : a.phone);
        infoCell(sb, "Email",           a.email.isEmpty()   ? "—" : a.email);
        infoCell(sb, "Date of Birth",   a.dob.isEmpty()     ? "—" : a.dob);
        if (!a.address.isEmpty())   infoCell(sb, "Address",        a.address);
        if (!a.createdAt.isEmpty()) infoCell(sb, "Account Opened", a.createdAt);
        sb.append("</div>");

        sb.append("<div class='balance'>Current Balance : Rs. ")
                .append(String.format("%.2f", a.balance)).append("</div>");

        sb.append("<table><thead><tr>")
                .append("<th>Date &amp; Time</th><th>Type</th>")
                .append("<th>Amount</th><th>Details</th>")
                .append("</tr></thead><tbody>");

        if (history.length == 0) {
            sb.append("<tr><td colspan='4' style='text-align:center;color:#aaa;padding:16px;'>")
                    .append("No transactions found.</td></tr>");
        } else {
            for (Object[] row : history) {
                String type = row[1].toString();
                String cls  = (type.equals("DEPOSIT") || type.equals("TRANSFER IN"))
                        ? "credit" : "debit";
                sb.append("<tr>")
                        .append("<td>").append(row[0]).append("</td>")
                        .append("<td class='").append(cls).append("'>").append(type).append("</td>")
                        .append("<td class='").append(cls).append("'>").append(row[2]).append("</td>")
                        .append("<td>").append(row[3]).append("</td>")
                        .append("</tr>");
            }
        }
        sb.append("</tbody></table>");
        sb.append("<div class='footer'>© 2025 Simple Banking System &nbsp;•&nbsp; All rights reserved</div>");
        sb.append("</body></html>");

        try (FileWriter fw = new FileWriter(htmlFile)) { fw.write(sb.toString()); }

        if (Desktop.isDesktopSupported())
            Desktop.getDesktop().browse(htmlFile.toURI());

        JOptionPane.showMessageDialog(this,
                "Statement opened in your browser.\n" +
                        "Use  File → Print → 'Save as PDF'  to export.\n\n" +
                        "Saved at:\n" + htmlFile.getAbsolutePath(),
                "Statement Ready", JOptionPane.INFORMATION_MESSAGE);
    }

    private void infoCell(StringBuilder sb, String label, String value) {
        sb.append("<div><div class='lbl'>").append(label).append("</div>")
                .append("<div class='val'>").append(value).append("</div></div>");
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose)                          { dispose();        return; }
        if (e.getSource() == btnLoad || e.getSource() == fNum)  { loadStatement();  return; }
        if (e.getSource() == btnPdf)                              exportPdf();
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Check Balance Form
// ═══════════════════════════════════════════════════════════════════════════════
class CheckBalanceForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum = FormHelper.styledField();
    JButton    ok   = FormHelper.primaryBtn("Check");
    JButton  close  = FormHelper.secondaryBtn("Close");

    JLabel lblAccNo  = new JLabel("—");
    JLabel lblName   = new JLabel("—");
    JLabel lblBal    = new JLabel("—");
    JLabel lblType   = new JLabel("—");
    JLabel lblPhone  = new JLabel("—");
    JLabel lblEmail  = new JLabel("—");

    String[] cols = {"Date & Time", "Type", "Amount", "Details"};
    DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable histTable = new JTable(tableModel);

    CheckBalanceForm(Bank bank) {
        this.bank = bank;
        setTitle("Check Balance");
        setSize(660, 520);
        setModal(true);
        setLocationRelativeTo(null);

        fNum.setPreferredSize(new Dimension(200, 34));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(FormHelper.PAGE_BG);
        searchBar.add(FormHelper.fieldLabel("Account Number:"));
        searchBar.add(fNum);
        searchBar.add(ok);

        // Summary panel
        JPanel summary = new JPanel(new GridLayout(3, 4, 10, 6));
        summary.setBackground(new Color(235, 242, 255));
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(200, 215, 245)),
                        "Account Summary", 0, 0,
                        new Font("Dialog", Font.BOLD, 11),
                        new Color(37, 99, 235)),
                BorderFactory.createEmptyBorder(6, 14, 8, 14)));

        Font lf = new Font("Dialog", Font.BOLD, 10);
        Font vf = new Font("Monospaced", Font.PLAIN, 11);
        Color lc = new Color(110, 132, 180);

        for (JLabel l : new JLabel[]{lblAccNo, lblName, lblBal, lblType, lblPhone, lblEmail})
            l.setFont(vf);
        lblBal.setForeground(new Color(0, 115, 0));

        summary.add(mkL("Account No",  lf, lc)); summary.add(lblAccNo);
        summary.add(mkL("Holder Name", lf, lc)); summary.add(lblName);
        summary.add(mkL("Balance",     lf, lc)); summary.add(lblBal);
        summary.add(mkL("Acc Type",    lf, lc)); summary.add(lblType);
        summary.add(mkL("Phone",       lf, lc)); summary.add(lblPhone);
        summary.add(mkL("Email",       lf, lc)); summary.add(lblEmail);

        // History table
        histTable.setFont(new Font("Monospaced", Font.PLAIN, 11));
        histTable.setRowHeight(23);
        histTable.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 11));
        histTable.setGridColor(new Color(220, 228, 245));
        histTable.setSelectionBackground(new Color(173, 214, 255));
        histTable.getColumnModel().getColumn(0).setPreferredWidth(155);
        histTable.getColumnModel().getColumn(1).setPreferredWidth(108);
        histTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        histTable.getColumnModel().getColumn(3).setPreferredWidth(215);
        histTable.getColumnModel().getColumn(1).setCellRenderer(
                new DefaultTableCellRenderer() {
                    public Component getTableCellRendererComponent(JTable t, Object v,
                                                                   boolean s, boolean f, int r, int c) {
                        super.getTableCellRendererComponent(t, v, s, f, r, c);
                        if (!s) {
                            String tp = v == null ? "" : v.toString();
                            switch (tp) {
                                case "DEPOSIT":      setBackground(new Color(220, 255, 220)); break;
                                case "WITHDRAW":     setBackground(new Color(255, 220, 220)); break;
                                case "TRANSFER OUT": setBackground(new Color(255, 235, 205)); break;
                                case "TRANSFER IN":  setBackground(new Color(205, 235, 255)); break;
                                default:             setBackground(Color.WHITE);
                            }
                        }
                        return this;
                    }
                });

        JScrollPane tScroll = new JScrollPane(histTable);
        tScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 215, 245)),
                "Transaction History", 0, 0,
                new Font("Dialog", Font.BOLD, 11),
                new Color(37, 99, 235)));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(FormHelper.PAGE_BG);
        center.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        center.add(summary, BorderLayout.NORTH);
        center.add(tScroll, BorderLayout.CENTER);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        btnP.setBackground(FormHelper.PAGE_BG);
        btnP.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, FormHelper.DIV_C));
        btnP.add(close);

        add(FormHelper.dialogHeader("Check Balance",
                "View account details and transaction history"), BorderLayout.NORTH);
        JPanel main = new JPanel(new BorderLayout());
        main.add(searchBar, BorderLayout.NORTH);
        main.add(center,    BorderLayout.CENTER);
        add(main,  BorderLayout.CENTER);
        add(btnP,  BorderLayout.SOUTH);

        ok.addActionListener(this);
        close.addActionListener(this);
        fNum.addActionListener(this);
        setVisible(true);
    }

    private JLabel mkL(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == close) { dispose(); return; }

        Account a = bank.get(fNum.getText().trim());
        if (a == null) {
            lblAccNo.setText("—"); lblName.setText("—"); lblBal.setText("—");
            lblType.setText("—"); lblPhone.setText("—"); lblEmail.setText("—");
            tableModel.setRowCount(0);
            JOptionPane.showMessageDialog(this, "Account not found.");
            return;
        }
        lblAccNo.setText(a.number);
        lblName.setText(a.name);
        lblBal.setText(String.format("Rs. %.2f", a.balance));
        lblType.setText(a.accType);
        lblPhone.setText(a.phone.isEmpty() ? "—" : a.phone);
        lblEmail.setText(a.email.isEmpty() ? "—" : a.email);
        tableModel.setRowCount(0);
        Object[][] rows = bank.getHistory(a.number);
        for (Object[] row : rows) tableModel.addRow(row);
        if (rows.length == 0)
            tableModel.addRow(new Object[]{"—", "No transactions", "—", "—"});
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Remove Account Form
// ═══════════════════════════════════════════════════════════════════════════════
class RemoveAccountForm extends JDialog implements ActionListener {

    Bank bank;
    JTextField fNum = FormHelper.styledField();
    JButton ok      = FormHelper.primaryBtn("Remove");
    JButton cancel  = FormHelper.secondaryBtn("Cancel");

    RemoveAccountForm(Bank bank) {
        this.bank = bank;
        setTitle("Remove Account");
        setSize(400, 300);
        setModal(true);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(6, 24, 16, 24));

        FormHelper.addField(content, "Account Number", fNum, 20, 0);

        ok.setBackground(new Color(196, 30, 30));

        add(FormHelper.dialogHeader("Remove Account",
                "Permanently delete an account"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(FormHelper.btnBar(cancel, ok), BorderLayout.SOUTH);

        ok.addActionListener(this);
        cancel.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancel) { dispose(); return; }

        Account a = bank.get(fNum.getText().trim());
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Account not found.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Permanently remove this account?\n\n" +
                        "Account No : " + a.number + "\n" +
                        "Name       : " + a.name   + "\n" +
                        "Balance    : Rs." + String.format("%.2f", a.balance),
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            bank.remove(a.number);
            JOptionPane.showMessageDialog(this, "Account removed successfully.");
            dispose();
        }
    }
}
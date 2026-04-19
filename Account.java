import java.sql.*;

// ── Account model ─────────────────────────────────────────────────────────────
class Account {
    String number, name, phone, email, address, accType, dob, createdAt;
    double balance;

    Account(String number, String name, double balance,
            String phone, String email, String address,
            String dob, String accType, String createdAt) {
        this.number    = number;
        this.name      = name;
        this.balance   = balance;
        this.phone     = phone     == null ? "" : phone;
        this.email     = email     == null ? "" : email;
        this.address   = address   == null ? "" : address;
        this.dob       = dob       == null ? "" : dob;
        this.accType   = accType   == null ? "Savings" : accType;
        this.createdAt = createdAt == null ? "" : createdAt;
    }

    // Backward-compat constructor
    Account(String number, String name, double balance) {
        this(number, name, balance, "", "", "", "", "Savings", "");
    }
}


// ── Bank — all DB operations ──────────────────────────────────────────────────
class Bank {

    private void log(Connection con, String accNo, String type,
                     double amount, String note) {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO transactions (account_number,type,amount,note,txn_time) " +
                            "VALUES (?,?,?,?,NOW())"
            );
            ps.setString(1, accNo);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, note);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    // GET
    Account get(String number) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT number,name,balance,phone,email,address,dob,acc_type,created_at " +
                            "FROM accounts WHERE number=?"
            );
            ps.setString(1, number);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(
                        rs.getString("number"), rs.getString("name"),
                        rs.getDouble("balance"), rs.getString("phone"),
                        rs.getString("email"),   rs.getString("address"),
                        rs.getString("dob"),     rs.getString("acc_type"),
                        rs.getString("created_at")
                );
            }
        } catch (Exception ignored) {}
        return null;
    }

    // CREATE
    boolean create(String number, String name, double balance,
                   String phone, String email, String address,
                   String dob, String accType) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO accounts " +
                            "(number,name,balance,phone,email,address,dob,acc_type,created_at) " +
                            "VALUES (?,?,?,?,?,?,?,?,NOW())"
            );
            ps.setString(1, number);  ps.setString(2, name);
            ps.setDouble(3, balance); ps.setString(4, phone);
            ps.setString(5, email);   ps.setString(6, address);
            ps.setString(7, dob.isEmpty() ? null : dob);
            ps.setString(8, accType);
            ps.executeUpdate();
            log(con, number, "DEPOSIT", balance, "Account opened — initial deposit");
            return true;
        } catch (Exception e) { return false; }
    }

    // EDIT
    boolean edit(String number, String name, String phone,
                 String email, String address, String dob, String accType) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET name=?,phone=?,email=?,address=?,dob=?,acc_type=? " +
                            "WHERE number=?"
            );
            ps.setString(1, name);    ps.setString(2, phone);
            ps.setString(3, email);   ps.setString(4, address);
            ps.setString(5, dob.isEmpty() ? null : dob);
            ps.setString(6, accType); ps.setString(7, number);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    // DEPOSIT
    boolean deposit(String number, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET balance=balance+? WHERE number=?"
            );
            ps.setDouble(1, amount); ps.setString(2, number);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) log(con, number, "DEPOSIT", amount, "Cash deposit");
            return ok;
        } catch (Exception ignored) {}
        return false;
    }

    // WITHDRAW
    int withdraw(String number, double amount) {
        Account a = get(number);
        if (a == null)          return 1;
        if (amount > a.balance) return 2;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET balance=balance-? WHERE number=?"
            );
            ps.setDouble(1, amount); ps.setString(2, number);
            ps.executeUpdate();
            log(con, number, "WITHDRAW", amount, "Cash withdrawal");
            return 0;
        } catch (Exception ignored) { return 1; }
    }

    // TRANSFER
    int transfer(String from, String to, double amount) {
        Account a = get(from), b = get(to);
        if (a == null)          return 1;
        if (b == null)          return 2;
        if (amount > a.balance) return 3;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement p1 = con.prepareStatement(
                    "UPDATE accounts SET balance=balance-? WHERE number=?");
            p1.setDouble(1, amount); p1.setString(2, from); p1.executeUpdate();
            PreparedStatement p2 = con.prepareStatement(
                    "UPDATE accounts SET balance=balance+? WHERE number=?");
            p2.setDouble(1, amount); p2.setString(2, to); p2.executeUpdate();
            log(con, from, "TRANSFER OUT", amount, "Transferred to Acc# " + to);
            log(con, to,   "TRANSFER IN",  amount, "Received from Acc# " + from);
            return 0;
        } catch (Exception ignored) { return 1; }
    }

    // HISTORY
    Object[][] getHistory(String number) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT txn_time,type,amount,note FROM transactions " +
                            "WHERE account_number=? ORDER BY txn_time DESC"
            );
            ps.setString(1, number);
            ResultSet rs = ps.executeQuery();
            java.util.List<Object[]> list = new java.util.ArrayList<>();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("txn_time"), rs.getString("type"),
                        String.format("Rs. %.2f", rs.getDouble("amount")),
                        rs.getString("note")
                });
            }
            return list.toArray(new Object[0][]);
        } catch (Exception ignored) {}
        return new Object[0][4];
    }

    // REMOVE
    boolean remove(String number) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM accounts WHERE number=?"
            );
            ps.setString(1, number);
            return ps.executeUpdate() > 0;
        } catch (Exception ignored) {}
        return false;
    }
}

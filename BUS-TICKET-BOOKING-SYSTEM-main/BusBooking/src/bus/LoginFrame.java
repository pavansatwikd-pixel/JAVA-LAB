package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    JTextField userField;
    JPasswordField passField;
    Connection con;

    public LoginFrame() {

        setTitle("Luxury Bus Login");
        setSize(450, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(230, 220, 255));

        con = DBConnection.getConnection();

        JLabel title = new JLabel("WELCOME!", JLabel.CENTER);
        title.setBounds(0, 40, 450, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(102, 0, 204));
        add(title);

        addLabel("User ID / Username", 75, 110);
        userField = createStyledField(140);

        addLabel("Password", 75, 200);

        passField = new JPasswordField();
        passField.setBounds(75, 230, 300, 40);
        passField.setBackground(Color.WHITE);
        passField.setBorder(BorderFactory.createLineBorder(new Color(180,150,255)));
        passField.setEchoChar('*');
        add(passField);

        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setBounds(75, 270, 160, 20);
        showPass.setBackground(new Color(230,220,255));
        showPass.setForeground(new Color(155, 89, 182)); 
        showPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPass.addActionListener(e -> {
            if (showPass.isSelected()) {
                passField.setEchoChar((char) 0);
            } else {
                passField.setEchoChar('*');
            }
        });
        add(showPass);

        JButton loginBtn = createButton("LOGIN", new Color(155, 89, 182));
        loginBtn.setBounds(75, 320, 300, 50);
        add(loginBtn);

        JButton regBtn = createButton("CREATE ACCOUNT", new Color(200, 180, 255));
        regBtn.setBounds(75, 390, 300, 50);
        add(regBtn);

        JLabel forgotLabel = new JLabel("Forgot Password?");
        forgotLabel.setBounds(150, 460, 200, 30);
        forgotLabel.setForeground(new Color(102, 0, 204));
        forgotLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(forgotLabel);

        forgotLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                handleForgotPassword();
            }
        });

        loginBtn.addActionListener(e -> handleLogin());
        regBtn.addActionListener(e -> handleRegistration());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 200, 25);
        l.setForeground(new Color(120, 80, 200));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(l);
    }

    private JTextField createStyledField(int y) {
        JTextField f = new JTextField();
        f.setBounds(75, y, 300, 40);
        f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createLineBorder(new Color(180,150,255)));
        add(f);
        return f;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return btn;
    }

    void handleLogin() {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE user_id=? AND password=?");
            ps.setString(1, userField.getText());
            ps.setString(2, new String(passField.getPassword()));
            if (ps.executeQuery().next()) {
                new MainMenu();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Access Denied");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void handleRegistration() {
        try {
            PreparedStatement ps = con.prepareStatement("INSERT INTO users VALUES (?,?,?)");
            ps.setString(1, userField.getText());
            ps.setString(2, new String(passField.getPassword()));
            ps.setString(3, "user@example.com");
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account Created!");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: User might exist"); }
    }

    void handleForgotPassword() {
        JDialog dialog = new JDialog(this, "Reset Password", true);
        dialog.setSize(350, 330);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(new Color(230,220,255));

        JLabel userLbl = new JLabel("User ID:");
        userLbl.setBounds(30, 30, 100, 25);
        dialog.add(userLbl);

        JTextField userIdField = new JTextField();
        userIdField.setBounds(30, 55, 260, 30);
        dialog.add(userIdField);

        JLabel newLbl = new JLabel("New Password:");
        newLbl.setBounds(30, 95, 120, 25);
        dialog.add(newLbl);

        JPasswordField newPassField = new JPasswordField();
        newPassField.setBounds(30, 120, 260, 30);
        newPassField.setEchoChar('*');
        dialog.add(newPassField);

        JButton resetBtn = new JButton("RESET");
        resetBtn.setBounds(100, 240, 120, 30);
        resetBtn.setBackground(new Color(155,89,182));
        resetBtn.setForeground(Color.WHITE);
        dialog.add(resetBtn);

        resetBtn.addActionListener(e -> {
            try {
                PreparedStatement ps = con.prepareStatement("UPDATE users SET password=? WHERE user_id=?");
                ps.setString(1, new String(newPassField.getPassword()));
                ps.setString(2, userIdField.getText());
                if (ps.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(dialog, "Password Updated!");
                    dialog.dispose();
                } else { JOptionPane.showMessageDialog(dialog, "User not found!"); }
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
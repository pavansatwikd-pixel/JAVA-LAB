package bus;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SeatAvailabilityFrame extends JFrame {
    JComboBox<String> fromBox, toBox, busBox;
    JTextField dateField;
    JButton[] seatButtons = new JButton[20];
    Connection con;

    String[] cities = {"Hyderabad", "Bangalore", "Chennai", "Vijayawada", "Vizag", "Tirupati"};

    public SeatAvailabilityFrame() {
        setTitle("Live Seat Status");
        setSize(950, 550);
        setLayout(null);
        // Matching your theme: Purple/White
        getContentPane().setBackground(new Color(230, 220, 255));
        
        con = DBConnection.getConnection();

        // Title Header
        JLabel title = new JLabel("LIVE SEAT AVAILABILITY", JLabel.CENTER);
        title.setBounds(250, 10, 400, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(120, 80, 200));
        add(title);

        // --- LEFT PANEL CONTROLS ---
        addLabel("From:", 30, 70);
        fromBox = new JComboBox<>(cities);
        fromBox.setBounds(110, 70, 180, 25);
        add(fromBox);

        addLabel("To:", 30, 110);
        toBox = new JComboBox<>(cities);
        toBox.setBounds(110, 110, 180, 25);
        add(toBox);

        addLabel("Date:", 30, 150);
        dateField = new JTextField("2026-03-02"); // Default match for your other screens
        dateField.setBounds(110, 150, 180, 25);
        add(dateField);

        JButton findBtn = new JButton("FETCH BUSES");
        findBtn.setBounds(30, 190, 260, 35);
        findBtn.setBackground(new Color(155, 89, 182));
        findBtn.setForeground(Color.WHITE);
        findBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        add(findBtn);

        busBox = new JComboBox<>();
        busBox.setBounds(30, 240, 260, 30);
        add(busBox);

        // Legend
        JPanel legend = new JPanel(new GridLayout(2, 1));
        legend.setBounds(30, 300, 200, 60);
        legend.setOpaque(false);
        JLabel l1 = new JLabel("● Green = Available"); l1.setForeground(new Color(46, 204, 113));
        JLabel l2 = new JLabel("● Red = Booked"); l2.setForeground(Color.RED);
        legend.add(l1); legend.add(l2);
        add(legend);

        // --- RIGHT PANEL: BUS LAYOUT (2x2 Aisle) ---
        JPanel seatPanel = new JPanel(new GridLayout(5, 5, 10, 10));
        seatPanel.setBounds(380, 70, 520, 300);
        seatPanel.setBackground(Color.WHITE);
        seatPanel.setBorder(BorderFactory.createLineBorder(new Color(120, 80, 200), 2));

        int seatIndex = 0;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (col == 2) {
                    seatPanel.add(new JLabel("")); // Aisle
                } else {
                    seatButtons[seatIndex] = new JButton("S" + (seatIndex + 1));
                    seatButtons[seatIndex].setBackground(new Color(46, 204, 113)); // Default Green
                    seatButtons[seatIndex].setForeground(Color.WHITE);
                    seatButtons[seatIndex].setEnabled(false); // Only for viewing
                    seatButtons[seatIndex].setVisible(false); // Initially hidden for animation
                    seatPanel.add(seatButtons[seatIndex]);
                    seatIndex++;
                }
            }
        }
        add(seatPanel);

        // --- LOGIC ---
        findBtn.addActionListener(e -> loadBuses());
        
        busBox.addActionListener(e -> {
            if (busBox.getSelectedItem() != null) {
                updateLiveStatus();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 100, 25);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(120, 80, 200));
        add(label);
    }

    void loadBuses() {
        busBox.removeAllItems();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT bus_name FROM bus_routes WHERE source=? AND destination=?");
            ps.setString(1, fromBox.getSelectedItem().toString());
            ps.setString(2, toBox.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) busBox.addItem(rs.getString("bus_name"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    void updateLiveStatus() {
        // Reset all to Green
        for (JButton b : seatButtons) {
            b.setBackground(new Color(46, 204, 113));
            b.setVisible(false);
        }

        try {
            // Querying your exact 'bookings' table schema
            String sql = "SELECT seat_no FROM bookings WHERE bus_name = ? AND travel_date = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, busBox.getSelectedItem().toString());
            ps.setString(2, dateField.getText());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int sNo = rs.getInt("seat_no");
                if (sNo >= 1 && sNo <= 20) {
                    seatButtons[sNo - 1].setBackground(Color.RED); // Booked
                }
            }

            // Trigger Animation
            for (int i = 0; i < 20; i++) {
                final int idx = i;
                Timer t = new Timer(i * 30, e -> seatButtons[idx].setVisible(true));
                t.setRepeats(false);
                t.start();
            }

        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
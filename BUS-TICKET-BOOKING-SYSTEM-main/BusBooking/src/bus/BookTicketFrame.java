package bus;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashSet;

public class BookTicketFrame extends JFrame {

    JComboBox<String> fromBox, toBox, busBox;
    JLabel priceLabel;
    JTextField nameField, phoneField, dateField;
    JButton[] seatButtons = new JButton[20];
    HashSet<Integer> selectedSeats = new HashSet<>();
    Connection con;
    double pricePerSeat = 0; 

    String[] cities = {"Hyderabad", "Bangalore", "Chennai", "Vijayawada", "Vizag", "Tirupati"};

    public BookTicketFrame() {
        setTitle("Luxury Bus Booking");
        setSize(950, 650);
        setLayout(null);
        getContentPane().setBackground(new Color(230, 220, 255));

        con = DBConnection.getConnection();

        JLabel title = new JLabel("BOOK A TICKET", JLabel.CENTER);
        title.setBounds(250, 10, 400, 40);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(120, 80, 200));
        add(title);

        addLabel("From:", 30, 70);
        fromBox = new JComboBox<>(cities);
        fromBox.setBounds(130, 70, 180, 25);
        add(fromBox);

        addLabel("To:", 30, 110);
        toBox = new JComboBox<>(cities);
        toBox.setBounds(130, 110, 180, 25);
        add(toBox);

        addLabel("Date:", 30, 150);
        dateField = new JTextField("2026-03-02");
        dateField.setBounds(130, 150, 180, 25);
        add(dateField);

        JButton findBtn = new JButton("FIND BUSES");
        findBtn.setBounds(130, 190, 180, 30);
        findBtn.setBackground(new Color(155, 89, 182));
        findBtn.setForeground(Color.WHITE);
        add(findBtn);

        busBox = new JComboBox<>();
        busBox.setBounds(30, 270, 340, 30);
        
        // --- UPDATE: Refresh seats when bus is selected ---
        busBox.addActionListener(e -> {
            updateBusPrice();
            checkBookedSeats(); 
        });
        add(busBox);

        priceLabel = new JLabel("Total Price: ₹0");
        priceLabel.setBounds(30, 340, 300, 25);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        priceLabel.setForeground(new Color(0, 102, 0));
        add(priceLabel);

        // --- REAL BUS LAYOUT ---
        JPanel seatPanel = new JPanel(new GridLayout(5, 5, 10, 10)); 
        seatPanel.setBounds(400, 70, 500, 250);
        seatPanel.setBackground(Color.WHITE);
        seatPanel.setBorder(BorderFactory.createLineBorder(new Color(120, 80, 200), 2));

        int seatIndex = 0;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (col == 2) {
                    seatPanel.add(new JLabel("")); 
                } else {
                    int sNo = seatIndex + 1;
                    seatButtons[seatIndex] = new JButton("S" + sNo);
                    seatButtons[seatIndex].setBackground(new Color(180, 150, 255));
                    seatButtons[seatIndex].setForeground(Color.WHITE);
                    seatButtons[seatIndex].setFocusPainted(false);
                    
                    int finalIdx = seatIndex;
                    seatButtons[seatIndex].addActionListener(e -> toggleSeat(seatButtons[finalIdx], sNo));
                    
                    seatPanel.add(seatButtons[seatIndex]);
                    seatIndex++;
                    if (seatIndex >= 20) break; 
                }
            }
        }
        add(seatPanel);

        addLabel("Name:", 400, 340);
        nameField = new JTextField();
        nameField.setBounds(460, 340, 150, 25);
        add(nameField);

        addLabel("Phone:", 630, 340);
        phoneField = new JTextField();
        phoneField.setBounds(690, 340, 150, 25);
        add(phoneField);

        JButton bookBtn = new JButton("CONFIRM BOOKING");
        bookBtn.setBounds(400, 390, 500, 45);
        bookBtn.setBackground(new Color(155, 89, 182));
        bookBtn.setForeground(Color.WHITE);
        add(bookBtn);

        findBtn.addActionListener(e -> loadBuses());
        bookBtn.addActionListener(e -> processBooking());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 100, 25);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(120, 80, 200));
        add(label);
    }

    // --- NEW METHOD: This checks the DB and turns booked seats RED ---
    void checkBookedSeats() {
        if (busBox.getSelectedItem() == null) return;
        
        // Reset all buttons to purple/available first
        for (JButton btn : seatButtons) {
            btn.setEnabled(true);
            btn.setBackground(new Color(180, 150, 255));
            btn.setText(btn.getActionCommand()); 
        }
        selectedSeats.clear();
        updateTotalPrice();

        try {
            // Using your schema: travel_date, bus_name
            String query = "SELECT seat_no FROM bookings WHERE bus_name = ? AND travel_date = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, busBox.getSelectedItem().toString());
            ps.setString(2, dateField.getText());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int bookedSeat = rs.getInt("seat_no");
                if (bookedSeat > 0 && bookedSeat <= 20) {
                    JButton btn = seatButtons[bookedSeat - 1];
                    btn.setBackground(Color.RED); // Visually "Sold"
                    btn.setEnabled(false); // Can't click it
                    btn.setText("SOLD");
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void loadBuses() {
        busBox.removeAllItems();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT bus_name, price FROM bus_routes WHERE source=? AND destination=?");
            ps.setString(1, fromBox.getSelectedItem().toString());
            ps.setString(2, toBox.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                busBox.addItem(rs.getString("bus_name"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void updateBusPrice() {
        if (busBox.getSelectedItem() == null) return;
        try {
            PreparedStatement ps = con.prepareStatement("SELECT price FROM bus_routes WHERE bus_name=?");
            ps.setString(1, busBox.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                pricePerSeat = rs.getDouble("price");
                updateTotalPrice();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void updateTotalPrice() {
        double total = selectedSeats.size() * pricePerSeat;
        priceLabel.setText("Total Price: ₹" + total);
    }

    void toggleSeat(JButton btn, int sNo) {
        if (selectedSeats.contains(sNo)) {
            selectedSeats.remove(sNo);
            btn.setBackground(new Color(180, 150, 255));
        } else {
            selectedSeats.add(sNo);
            btn.setBackground(new Color(120, 80, 200));
        }
        updateTotalPrice();
    }

    void processBooking() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one seat!");
            return;
        }
        
        try {
            // Using your schema column names
            String query = "INSERT INTO bookings (seat_no, name, phone, travel_date, bus_name) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            
            for (int seat : selectedSeats) {
                ps.setInt(1, seat);
                ps.setString(2, nameField.getText());
                ps.setString(3, phoneField.getText());
                ps.setString(4, dateField.getText());
                ps.setString(5, busBox.getSelectedItem().toString());
                ps.addBatch();
            }
            ps.executeBatch();

            JOptionPane.showMessageDialog(this, "Ticket Booked Successfully!");
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }
}
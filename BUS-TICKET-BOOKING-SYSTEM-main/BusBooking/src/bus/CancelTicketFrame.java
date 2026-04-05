package bus;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CancelTicketFrame extends JFrame {
    JTable table;
    DefaultTableModel model;
    Connection con;

    public CancelTicketFrame() {
        setTitle("Cancel Ticket");
        setSize(1100, 500);
        con = DBConnection.getConnection();

        model = new DefaultTableModel(new String[]{"ID", "Name", "Route", "Bus", "Bus No", "Seat", "Date"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton cancelBtn = new JButton("CANCEL SELECTED TICKET");
        cancelBtn.setBackground(new Color(204, 0, 0)); cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setPreferredSize(new Dimension(0, 50));
        add(cancelBtn, BorderLayout.SOUTH);

        loadTable();

        cancelBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r == -1) return;
            try {
                int bookingId = (int)model.getValueAt(r, 0);
                PreparedStatement ps = con.prepareStatement("DELETE FROM bookings WHERE booking_id=?");
                ps.setInt(1, bookingId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Ticket Cancelled!");
                loadTable();
            } catch(Exception ex) { ex.printStackTrace(); }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadTable() {
        model.setRowCount(0);
        try {
            // Logic to join tables to show Route
            String sql = "SELECT b.booking_id, b.name, b.bus_name, b.bus_number, b.seat_no, b.travel_date, r.source, r.destination " +
                         "FROM bookings b JOIN bus_routes r ON b.bus_number = r.bus_number";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while(rs.next()) {
                String route = rs.getString("source") + " -> " + rs.getString("destination");
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), route, rs.getString(3), rs.getString(4), rs.getInt(5), rs.getDate(6)});
            }
        } catch(Exception e) { e.printStackTrace(); }
    }
}
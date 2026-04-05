package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Bus Ticket Booking System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2d.setColor(Color.WHITE);
                for (int i = 0; i < getWidth(); i += 50)
                    g2d.drawLine(i, 0, i, getHeight());
                g2d.dispose();
            }
        };

        mainPanel.setBackground(new Color(230, 220, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        BusAnimation animatedBus = new BusAnimation();
        animatedBus.setPreferredSize(new Dimension(800, 120));
        gbc.gridy = 0;
        mainPanel.add(animatedBus, gbc);

        JLabel title = new JLabel("BUS RESERVATION PORTAL", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(new Color(120, 80, 200));
        gbc.gridy = 1;
        mainPanel.add(title, gbc);

        JButton bookBtn = createBtn("Book Ticket");
        JButton cancelBtn = createBtn("Cancel Ticket");
        JButton viewBtn = createBtn("Seat Availability");

        gbc.gridy = 2;
        mainPanel.add(bookBtn, gbc);
        gbc.gridy = 3;
        mainPanel.add(cancelBtn, gbc);
        gbc.gridy = 4;
        mainPanel.add(viewBtn, gbc);

        // TRIGGER THE ANIMATION HERE
        bookBtn.addActionListener(e -> {
            new DiagonalBusTransition(this, () -> new BookTicketFrame());
        });

        cancelBtn.addActionListener(e -> new CancelTicketFrame());
        viewBtn.addActionListener(e -> new SeatAvailabilityFrame());

        add(mainPanel);
        setVisible(true);
        fadeIn();
    }

    private JButton createBtn(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(350, 60));
        button.setBackground(new Color(155, 89, 182));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(120, 80, 200), 2));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(130, 70, 200));
                button.setPreferredSize(new Dimension(370, 65));
                button.revalidate();
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(155, 89, 182));
                button.setPreferredSize(new Dimension(350, 60));
                button.revalidate();
            }
        });
        return button;
    }

    private void fadeIn() {
        setOpacity(0f);
        Timer timer = new Timer(20, null);
        timer.addActionListener(e -> {
            float opacity = getOpacity();
            opacity += 0.05f;
            setOpacity(Math.min(opacity, 1f));
            if (opacity >= 1f) timer.stop();
        });
        timer.start();
    }
}
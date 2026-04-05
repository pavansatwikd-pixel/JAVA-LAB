package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class DiagonalBusTransition extends JWindow {
    private double x = -300;
    private double y = 0;

    public DiagonalBusTransition(JFrame parent, Runnable onComplete) {
        setSize(parent.getSize());
        setLocation(parent.getLocation());
        setBackground(new Color(0, 0, 0, 0)); // Transparent overlay
        setAlwaysOnTop(true);

        y = getHeight() - 100;

        Timer timer = new Timer(10, e -> {
            x += 15; // Speed across
            y -= 8;  // Speed upward (diagonal)
            
            if (x > getWidth() + 200) {
                ((Timer)e.getSource()).stop();
                dispose();
                onComplete.run(); // Opens the BookTicketFrame
            }
            repaint();
        });
        timer.start();
        setVisible(true);
    }

    @Override
public void paint(Graphics g) {
    super.paint(g);
    Graphics2D g2d = (Graphics2D) g;
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    AffineTransform old = g2d.getTransform();
    g2d.translate(x, y);
    g2d.shear(-0.2, 0); 

    // Bus Shadow - NO labels like r: or g:
    g2d.setColor(new Color(0, 0, 0, 30));
    g2d.fillOval(20, 75, 180, 20);

    // 3D Bus Body
    g2d.setColor(new Color(102, 0, 204));
    g2d.fill(new RoundRectangle2D.Double(0, 0, 220, 70, 25, 25));
    
    // Windows
    g2d.setColor(new Color(200, 230, 255, 200));
    for(int i = 0; i < 4; i++) {
        g2d.fill(new RoundRectangle2D.Double(15 + (i * 50), 15, 40, 25, 10, 10));
    }

    // Wheels
    g2d.setColor(Color.BLACK);
    g2d.fillOval(30, 60, 35, 35);
    g2d.fillOval(150, 60, 35, 35);

    g2d.setTransform(old);
}
}
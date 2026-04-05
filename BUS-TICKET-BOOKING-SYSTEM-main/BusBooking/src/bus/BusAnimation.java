package bus;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class BusAnimation extends JPanel {
    private double x = -200; 

    public BusAnimation() {
        setOpaque(false);
        Timer timer = new Timer(16, e -> {
            x += 3.5;
            if (x > getWidth()) x = -220;
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval((int)x + 10, 65, 180, 15);

        GradientPaint bodyGrad = new GradientPaint((int)x, 20, new Color(52, 152, 219), (int)x, 70, new Color(41, 128, 185));
        g2d.setPaint(bodyGrad);
        g2d.fill(new RoundRectangle2D.Double(x, 20, 200, 50, 20, 20));

        g2d.setColor(new Color(44, 62, 80, 230));
        g2d.fill(new RoundRectangle2D.Double(x + 10, 25, 180, 20, 10, 10));
        
        g2d.setColor(new Color(255, 255, 255, 60));
        g2d.fillRect((int)x + 15, 28, 170, 5);

        g2d.setColor(new Color(30, 30, 30));
        g2d.fillOval((int)x + 35, 60, 25, 25);
        g2d.fillOval((int)x + 145, 60, 25, 25);
    }
}
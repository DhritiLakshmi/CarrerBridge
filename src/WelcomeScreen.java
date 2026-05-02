import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class WelcomeScreen extends JFrame {

    public WelcomeScreen() {
        setTitle("CareerBridge - Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                Color color1 = new Color(20, 30, 48);
                Color color2 = new Color(36, 59, 85);
                GradientPaint gp = new GradientPaint(0, 0, color1, width, height, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, width, height);
                
                // Add some decorative circles
                g2d.setColor(new Color(255, 255, 255, 10));
                g2d.fillOval(-50, -50, 200, 200);
                g2d.fillOval(width - 150, height - 100, 250, 250);
                
                g2d.dispose();
            }
        };
        headerPanel.setPreferredSize(new Dimension(850, 180));
        headerPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints headerGbc = new GridBagConstraints();
        headerGbc.gridx = 0; headerGbc.gridy = 0;
        
        JLabel titleLabel = new JLabel("CareerBridge");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 50));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, headerGbc);
        
        headerGbc.gridy = 1;
        headerGbc.insets = new Insets(10, 0, 0, 0);
        JLabel subtitleLabel = new JLabel("Your Gateway to Professional Success");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        subtitleLabel.setForeground(new Color(230, 240, 255));
        headerPanel.add(subtitleLabel, headerGbc);
        
        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(UIUtils.BACKGROUND_LIGHT);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 40, 30, 40);
        
        JPanel studentCard = createRoleCard("Student", "Apply for jobs, track applications, and build your resume.", "Student", "S");
        JPanel recruiterCard = createRoleCard("Recruiter", "Post placement drives, set criteria, and shortlist candidates.", "Recruiter", "R");

        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(studentCard, gbc);
        
        gbc.gridx = 1;
        centerPanel.add(recruiterCard, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(UIUtils.BACKGROUND_LIGHT);
        footerPanel.setBorder(new EmptyBorder(10, 10, 20, 10));
        JLabel footerLabel = new JLabel("© 2026 CareerBridge Placement Management System");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(Color.GRAY);
        footerPanel.add(footerLabel);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createRoleCard(String titleText, String descText, String role, String initial) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(320, 260));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        
        // Icon Circle
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(235, 240, 255));
                g2d.fillOval(0, 0, getWidth(), getHeight());
                g2d.setColor(UIUtils.PRIMARY_COLOR);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 36));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(initial)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(initial, x, y);
                g2d.dispose();
            }
        };
        iconPanel.setPreferredSize(new Dimension(80, 80));
        iconPanel.setOpaque(false);
        card.add(iconPanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(20, 0, 10, 0);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UIUtils.TEXT_DARK);
        card.add(title, gbc);
        
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel desc = new JLabel("<html><div style='text-align: center; color: #757575; line-height: 1.5;'>" + descText + "</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        card.add(desc, gbc);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIUtils.PRIMARY_COLOR, 2, true),
                    new EmptyBorder(29, 29, 29, 29)
                ));
                card.setBackground(new Color(250, 252, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    new EmptyBorder(30, 30, 30, 30)
                ));
                card.setBackground(Color.WHITE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new CareerBridgeLogin(role).setVisible(true);
            }
        });

        return card;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new WelcomeScreen().setVisible(true));
    }
}

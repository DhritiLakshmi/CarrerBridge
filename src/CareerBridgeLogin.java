import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class CareerBridgeLogin extends JFrame {

    private String userRole;
    private Color themeColor;
    private Color themeColorDark;

    public CareerBridgeLogin(String role) {
        this.userRole = role;
        if ("Student".equals(role)) {
            themeColor = new Color(67, 97, 238); // Modern Royal Blue
            themeColorDark = new Color(47, 77, 218);
        } else {
            themeColor = new Color(114, 9, 183); // Deep Modern Purple
            themeColorDark = new Color(86, 11, 146);
        }
        
        // Frame Settings
        setTitle("CareerBridge - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Main Split Panel
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // ---------------------------------------------------------
        // Left Side: Dynamic Theme Panel
        // ---------------------------------------------------------
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                
                GradientPaint gp = new GradientPaint(0, 0, themeColor, width, height, themeColorDark);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, width, height);

                // Draw a massive background decorative circle/icon
                g2d.setColor(new Color(255, 255, 255, 25));
                g2d.fillOval(-50, height - 200, 300, 300);
                g2d.fillOval(width - 100, -50, 200, 200);
                
                g2d.dispose();
            }
        };
        leftPanel.setLayout(new GridBagLayout());
        
        JLabel titleLabel = new JLabel("CareerBridge");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 46));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLeft = new JLabel(userRole + " Portal");
        subtitleLeft.setFont(new Font("Segoe UI", Font.BOLD, 18));
        subtitleLeft.setForeground(new Color(255, 255, 255, 220));

        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.gridx = 0;
        leftGbc.gridy = 0;
        leftGbc.insets = new Insets(0, 0, 200, 0); // Push up to make room for huge icon
        
        JPanel textWrapper = new JPanel(new GridLayout(2, 1));
        textWrapper.setOpaque(false);
        textWrapper.add(titleLabel);
        textWrapper.add(subtitleLeft);
        
        leftPanel.add(textWrapper, leftGbc);

        // ---------------------------------------------------------
        // Right Side: White Card with Login Form
        // ---------------------------------------------------------
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(245, 247, 250)); 

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setOpaque(false);
        JButton backBtn = new JButton("< Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setForeground(new Color(120, 120, 120));
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            dispose();
            new WelcomeScreen().setVisible(true);
        });
        topBar.add(backBtn);
        rightPanel.add(topBar, BorderLayout.NORTH);

        JPanel centerFormPanel = new JPanel(new GridBagLayout());
        centerFormPanel.setOpaque(false);

        // Login Card Panel
        JPanel loginCard = new JPanel(new GridBagLayout());
        loginCard.setBackground(Color.WHITE);
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Login Title
        JLabel loginTitle = new JLabel("Welcome Back!");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        loginTitle.setForeground(new Color(33, 33, 33));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        loginCard.add(loginTitle, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Please enter your details to sign in");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(117, 117, 117));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        loginCard.add(subtitle, gbc);

        // Email Label
        gbc.insets = new Insets(0, 0, 8, 0);
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setForeground(new Color(80, 80, 80));
        loginCard.add(emailLabel, gbc);

        // Email Field
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 20, 0);
        JTextField emailField = new RoundedTextField(20);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginCard.add(emailField, gbc);

        // Password Header
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        JPanel passHeader = new JPanel(new BorderLayout());
        passHeader.setOpaque(false);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setForeground(new Color(80, 80, 80));
        
        JLabel forgotLbl = new JLabel("Forgot Password?");
        forgotLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        forgotLbl.setForeground(themeColor);
        forgotLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        passHeader.add(passwordLabel, BorderLayout.WEST);
        passHeader.add(forgotLbl, BorderLayout.EAST);
        loginCard.add(passHeader, gbc);

        // Password Field
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 25, 0);
        JPasswordField passwordField = new RoundedPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginCard.add(passwordField, gbc);

        // Login Button
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        JButton loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(themeColor);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBorder(new EmptyBorder(12, 0, 12, 0));
        
        loginButton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(c.getBackground());
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                super.paint(g2d, c);
                g2d.dispose();
            }
        });
        loginButton.setContentAreaFilled(false);

        // Hover Effect
        loginButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(themeColorDark);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(themeColor);
            }
        });

        // Event Handler
        loginButton.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(CareerBridgeLogin.this,
                    "Please enter both email and password.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 🔥 Load Oracle Driver
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // 🔥 Connect to DB
            Connection con = DBConnection.getConnection();


            // 🔥 SQL Query
            String query = "SELECT user_id, role FROM USERS WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int userId = rs.getInt("user_id");
                String dbRole = rs.getString("role");

                // 🔥 ROLE CHECK (IMPORTANT)
                if ((userRole.equals("Student") && dbRole.equalsIgnoreCase("STUDENT")) ||
                    (userRole.equals("Recruiter") && dbRole.equalsIgnoreCase("RECRUITER"))) {

                    JOptionPane.showMessageDialog(CareerBridgeLogin.this,
                            "Login Successful 🔥");

                    // 🔥 STORE SESSION
                    Session.userId = userId;
                    Session.role = dbRole;

                    dispose();

                    if ("Student".equals(userRole)) {
                        new StudentDashboard().setVisible(true);
                    } else {
                        new RecruiterDashboard().setVisible(true);
                    }

                } else {
                    JOptionPane.showMessageDialog(CareerBridgeLogin.this,
                            "Role mismatch ❌",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } else {
                JOptionPane.showMessageDialog(CareerBridgeLogin.this,
                        "Invalid Credentials ❌",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, ex.toString());
        }
    }
});
        loginCard.add(loginButton, gbc);

        centerFormPanel.add(loginCard);
        rightPanel.add(centerFormPanel, BorderLayout.CENTER);

        // Add both panels to main frame
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------
    // Custom UI Components for Rounded Borders
    // ---------------------------------------------------------

    class RoundedTextField extends JTextField {
        public RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new CompoundBorder(new RoundedBorder(), new EmptyBorder(10, 15, 10, 15)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            super.paintComponent(g2d);
            g2d.dispose();
        }
    }

    class RoundedPasswordField extends JPasswordField {
        public RoundedPasswordField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new CompoundBorder(new RoundedBorder(), new EmptyBorder(10, 15, 10, 15)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            super.paintComponent(g2d);
            g2d.dispose();
        }
    }

    class RoundedBorder implements Border {
        private int radius = 10;

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(200, 200, 200));
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }
    }

    public static void main(String[] args) {
        // Set System Look and Feel for better native OS integration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new WelcomeScreen().setVisible(true);
        });
    }
}

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RecruiterDashboard extends JFrame {
    private JPanel mainCardPanel;
    private CardLayout cardLayout;

    public RecruiterDashboard() {
        setTitle("CareerBridge - Recruiter Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = UIUtils.createGradientSidebar();
        sidebar.setPreferredSize(new Dimension(250, 0));
        
        JLabel logoLabel = new JLabel("CareerBridge", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(new EmptyBorder(30, 0, 30, 0));
        sidebar.add(logoLabel);

        // Navigation Buttons
        String[] menuItems = {"Dashboard", "Create Drive", "Criteria", "Applicants", "Notifications"};
        String[] icons = {"\u25A0", "\u271A", "\u2699", "\u2630", "\u25CF"};
        
        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);

        for (int i = 0; i < menuItems.length; i++) {
            String item = menuItems[i];
            JButton btn = UIUtils.createSidebarButton(icons[i] + "  " + item);
            btn.setMaximumSize(new Dimension(250, 50));
            btn.addActionListener(e -> cardLayout.show(mainCardPanel, item));
            sidebar.add(btn);
        }
        
        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = UIUtils.createSidebarButton("\u2190  Logout");
        logoutBtn.setMaximumSize(new Dimension(250, 50));
        logoutBtn.addActionListener(e -> {
            dispose();
            new WelcomeScreen().setVisible(true);
        });
        sidebar.add(logoutBtn);

        // Setup Cards
        mainCardPanel.add(createDashboardPanel(), "Dashboard");
        mainCardPanel.add(createCreateDrivePanel(), "Create Drive");
        mainCardPanel.add(createCriteriaPanel(), "Criteria");
        mainCardPanel.add(createApplicantsPanel(), "Applicants");
        mainCardPanel.add(createNotificationsPanel(), "Notifications");

        add(sidebar, BorderLayout.WEST);
        add(mainCardPanel, BorderLayout.CENTER);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JLabel title = new JLabel("Welcome back, Recruiter!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(UIUtils.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);
        
        // Add some placeholder stats or info
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(20, 0, 30, 0));
        
        statsPanel.add(createStatCard("Active Drives", "2"));
        statsPanel.add(createStatCard("Total Applicants", "145"));
        statsPanel.add(createStatCard("Shortlisted", "28"));
        
        centerWrapper.add(statsPanel, BorderLayout.NORTH);

        // Recent Activity Section
        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setOpaque(false);
        
        JLabel activityTitle = new JLabel("Recent Activity");
        activityTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        activityTitle.setForeground(UIUtils.TEXT_DARK);
        activityPanel.add(activityTitle, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        listPanel.add(createActivityItem("Alice Smith applied for Software Engineer at Tech Corp", "2 hours ago"));
        listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        listPanel.add(createActivityItem("New drive DataSys scheduled for 2026-05-15", "1 day ago"));
        listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        listPanel.add(createActivityItem("Charlie Brown was rejected for Electronics", "2 days ago"));

        activityPanel.add(listPanel, BorderLayout.CENTER);
        centerWrapper.add(activityPanel, BorderLayout.CENTER);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActivityItem(String text, String time) {
        JPanel item = new JPanel(new BorderLayout());
        item.setOpaque(false);
        JLabel lblText = new JLabel("• " + text);
        lblText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblText.setForeground(UIUtils.TEXT_DARK);
        
        JLabel lblTime = new JLabel(time);
        lblTime.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblTime.setForeground(Color.GRAY);
        
        item.add(lblText, BorderLayout.WEST);
        item.add(lblTime, BorderLayout.EAST);
        return item;
    }

    private JPanel createStatCard(String titleText, String valueText) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        title.setForeground(Color.GRAY);
        
        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Segoe UI", Font.BOLD, 48));
        value.setForeground(UIUtils.PRIMARY_COLOR);
        
        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCreateDrivePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(40, 50, 40, 50)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Create New Drive");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 20, 10);
        formPanel.add(title, gbc);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);

        // Column 1
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 5, 10);
        
        JLabel roleLbl = new JLabel("Job Role:"); roleLbl.setFont(labelFont);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(roleLbl, gbc);
        gbc.gridy = 2; formPanel.add(UIUtils.createRoundedTextField(20), gbc);

        JLabel pkgLbl = new JLabel("Package (LPA):"); pkgLbl.setFont(labelFont);
        gbc.gridy = 3; formPanel.add(pkgLbl, gbc);
        gbc.gridy = 4; formPanel.add(UIUtils.createRoundedTextField(20), gbc);

        JLabel locLbl = new JLabel("Location:"); locLbl.setFont(labelFont);
        gbc.gridy = 5; formPanel.add(locLbl, gbc);
        gbc.gridy = 6; formPanel.add(UIUtils.createRoundedTextField(20), gbc);

        // Column 2
        JLabel typeLbl = new JLabel("Job Type:"); typeLbl.setFont(labelFont);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(typeLbl, gbc);
        gbc.gridy = 2; 
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Full-time", "Internship", "Contract"});
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeCombo.setBackground(Color.WHITE);
        formPanel.add(typeCombo, gbc);

        JLabel dateLbl = new JLabel("Drive Date (YYYY-MM-DD):"); dateLbl.setFont(labelFont);
        gbc.gridy = 3; formPanel.add(dateLbl, gbc);
        gbc.gridy = 4; formPanel.add(UIUtils.createRoundedTextField(20), gbc);

        // Submit Button
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2; 
        gbc.insets = new Insets(30, 10, 10, 10);
        JButton submitBtn = UIUtils.createPrimaryButton("Create Drive");
        formPanel.add(submitBtn, gbc);

        panel.add(formPanel);
        return panel;
    }

    private JPanel createCriteriaPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(40, 50, 40, 50)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Set Eligibility Criteria");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 20, 10);
        formPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 5, 10);
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);

        JLabel cgpaLbl = new JLabel("Minimum CGPA:"); cgpaLbl.setFont(labelFont);
        gbc.gridy = 1; formPanel.add(cgpaLbl, gbc);
        gbc.gridy = 2; formPanel.add(UIUtils.createRoundedTextField(25), gbc);

        JLabel tenthLbl = new JLabel("Minimum 10th %:"); tenthLbl.setFont(labelFont);
        gbc.gridy = 3; formPanel.add(tenthLbl, gbc);
        gbc.gridy = 4; formPanel.add(UIUtils.createRoundedTextField(25), gbc);

        JLabel twelfthLbl = new JLabel("Minimum 12th %:"); twelfthLbl.setFont(labelFont);
        gbc.gridy = 5; formPanel.add(twelfthLbl, gbc);
        gbc.gridy = 6; formPanel.add(UIUtils.createRoundedTextField(25), gbc);

        JCheckBox backlogsCheck = new JCheckBox("Allow Active Backlogs?");
        backlogsCheck.setFont(labelFont);
        backlogsCheck.setBackground(Color.WHITE);
        gbc.gridy = 7; formPanel.add(backlogsCheck, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(30, 10, 10, 10);
        JButton submitBtn = UIUtils.createPrimaryButton("Save Criteria");
        formPanel.add(submitBtn, gbc);

        panel.add(formPanel);
        return panel;
    }

    private JPanel createApplicantsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel title = new JLabel("Applicants List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);
        JLabel filterLbl = new JLabel("Filter:");
        filterLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterPanel.add(filterLbl);
        filterPanel.add(UIUtils.createRoundedTextField(15));
        topPanel.add(filterPanel, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Student Name", "Roll No", "Branch", "CGPA", "Status"};
        Object[][] data = {
            {"Alice Smith", "CS101", "Computer Science", "8.9", "Pending"},
            {"Bob Jones", "CS102", "Information Tech", "8.2", "Pending"},
            {"Charlie Brown", "EC201", "Electronics", "7.5", "Rejected"}
        };
        DefaultTableModel model = new DefaultTableModel(data, columns);
        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(UIUtils.createPrimaryButton("Reject"));
        bottomPanel.add(UIUtils.createPrimaryButton("Shortlist"));
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(Color.GRAY);
        panel.add(label);
        return panel;
    }

    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JLabel title = new JLabel("Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(UIUtils.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UIUtils.BACKGROUND_LIGHT);

        listPanel.add(createNotificationCard("System Alert", "Platform maintenance scheduled for this weekend.", "2026-04-20 10:00 AM"));
        listPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        listPanel.add(createNotificationCard("New Applicant", "David Lee applied for the Data Analyst role.", "2026-04-21 09:30 AM"));
        listPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        listPanel.add(createNotificationCard("Drive Update", "DataSys drive details have been updated successfully.", "2026-04-21 11:15 AM"));

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNotificationCard(String titleText, String descText, String timeText) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UIUtils.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(title, gbc);
        
        JLabel time = new JLabel(timeText);
        time.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        time.setForeground(Color.GRAY);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.EAST;
        card.add(time, gbc);
        
        JLabel desc = new JLabel(descText);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        desc.setForeground(UIUtils.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        card.add(desc, gbc);
        
        // Wrap in a panel with max height so they don't stretch
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.CENTER);
        wrapper.setMaximumSize(new Dimension(1000, 120));
        return wrapper;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new RecruiterDashboard().setVisible(true));
    }
}

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    private JPanel mainCardPanel;
    private CardLayout cardLayout;
    private JTable drivesTable;
    private DefaultTableModel drivesModel;
    private JTable applicationsTable;
    private DefaultTableModel applicationsModel;

    public StudentDashboard() {
        setTitle("CareerBridge - Student Dashboard");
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
        String[] menuItems = {"Dashboard", "Drives", "Applications", "Resume", "Notifications"};
        String[] icons = {"\u25A0", "\u25B6", "\u2630", "\u270E", "\u25CF"};
        
        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);

        for (int i = 0; i < menuItems.length; i++) {
            String item = menuItems[i];
            JButton btn = UIUtils.createSidebarButton(icons[i] + "  " + item);
            btn.setMaximumSize(new Dimension(250, 50));
            final String cardName = item;
            btn.addActionListener(e -> {
                cardLayout.show(mainCardPanel, cardName);
                if (cardName.equals("Applications")) {
                    refreshApplicationsPanel();
                } else if (cardName.equals("Drives")) {
                    refreshDrivesPanel();
                }
            });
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
        mainCardPanel.add(createDrivesPanel(), "Drives");
        mainCardPanel.add(createApplicationsPanel(), "Applications");
        mainCardPanel.add(createResumePanel(), "Resume");
        mainCardPanel.add(createNotificationsPanel(), "Notifications");

        add(sidebar, BorderLayout.WEST);
        add(mainCardPanel, BorderLayout.CENTER);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        // Get student name from database
        String studentName = "Student";
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT u.name FROM USERS u WHERE u.user_id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Session.userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                studentName = rs.getString("name");
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        
        JLabel title = new JLabel("Welcome back, " + studentName + "!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(UIUtils.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);

        // Get real stats from database
        int activeDrives = 0;
        int applicationsCount = 0;
        int offersCount = 0;
        
        try {
            Connection con = DBConnection.getConnection();
            
            // Active drives count
            Statement stmt = con.createStatement();
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM DRIVE WHERE drive_date >= SYSDATE");
            if (rs1.next()) activeDrives = rs1.getInt(1);
            
            // Applications count
            PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM APPLICATION WHERE user_id = ?");
            ps.setInt(1, Session.userId);
            ResultSet rs2 = ps.executeQuery();
            if (rs2.next()) applicationsCount = rs2.getInt(1);
            
            // Offers count
            PreparedStatement ps2 = con.prepareStatement("SELECT COUNT(*) FROM OFFER WHERE user_id = ?");
            ps2.setInt(1, Session.userId);
            ResultSet rs3 = ps2.executeQuery();
            if (rs3.next()) offersCount = rs3.getInt(1);
            
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(20, 0, 30, 0));
        
        statsPanel.add(createStatCard("Active Drives", String.valueOf(activeDrives)));
        statsPanel.add(createStatCard("My Applications", String.valueOf(applicationsCount)));
        statsPanel.add(createStatCard("Offers Received", String.valueOf(offersCount)));
        
        centerWrapper.add(statsPanel, BorderLayout.NORTH);

        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setOpaque(false);
        
        JLabel activityTitle = new JLabel("Recent Updates");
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

        // Load recent notifications from database
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT message, created_at FROM NOTIFICATION WHERE user_id = ? ORDER BY created_at DESC FETCH FIRST 3 ROWS ONLY";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Session.userId);
            ResultSet rs = ps.executeQuery();
            
            boolean hasNotifications = false;
            while (rs.next()) {
                hasNotifications = true;
                String message = rs.getString("message");
                Timestamp createdAt = rs.getTimestamp("created_at");
                String timeAgo = getTimeAgo(createdAt);
                listPanel.add(createActivityItem(message, timeAgo));
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            if (!hasNotifications) {
                listPanel.add(createActivityItem("No new notifications", ""));
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            listPanel.add(createActivityItem("Welcome to CareerBridge!", "Just now"));
        }

        activityPanel.add(listPanel, BorderLayout.CENTER);
        centerWrapper.add(activityPanel, BorderLayout.CENTER);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private String getTimeAgo(Timestamp timestamp) {
        long diff = System.currentTimeMillis() - timestamp.getTime();
        long minutes = diff / (60 * 1000);
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) return days + " day(s) ago";
        if (hours > 0) return hours + " hour(s) ago";
        if (minutes > 0) return minutes + " minute(s) ago";
        return "Just now";
    }

    private JPanel createActivityItem(String text, String time) {
        JPanel item = new JPanel(new BorderLayout());
        item.setOpaque(false);
        JLabel lblText = new JLabel("• " + text);
        lblText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblText.setForeground(UIUtils.TEXT_DARK);
        
        JLabel lblTime = new JLabel(time);
        lblTime.setFont(new Font("Segoe UI", Font.ITALIC, 12));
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

    private JPanel createDrivesPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JLabel title = new JLabel("Available Placement Drives");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Drive ID", "Company", "Role", "Package (LPA)", "Location", "Date"};
        drivesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        drivesTable = new JTable(drivesModel);
        UIUtils.styleTable(drivesTable);
        
        loadDrivesData();
        
        JScrollPane scrollPane = new JScrollPane(drivesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottomPanel.setOpaque(false);
        
        JButton viewBtn = UIUtils.createPrimaryButton("View Details");
        JButton applyBtn = UIUtils.createPrimaryButton("Apply for Drive");
        JButton refreshBtn = UIUtils.createPrimaryButton("Refresh");

        // FIXED VIEW BUTTON
        viewBtn.addActionListener(e -> {
            int row = drivesTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Please select a drive first");
                return;
            }
            
            String company = (String) drivesTable.getValueAt(row, 1);
            String role = (String) drivesTable.getValueAt(row, 2);
            String package_ = drivesTable.getValueAt(row, 3).toString();
            String location = (String) drivesTable.getValueAt(row, 4);
            String date = drivesTable.getValueAt(row, 5).toString();
            
            JOptionPane.showMessageDialog(null,
                "🏢 Company: " + company + 
                "\n💼 Role: " + role + 
                "\n💰 Package: " + package_ + " LPA" +
                "\n📍 Location: " + location +
                "\n📅 Date: " + date,
                "Drive Details",
                JOptionPane.INFORMATION_MESSAGE);
        });

        // FIXED APPLY BUTTON
        applyBtn.addActionListener(e -> {
            int selectedRow = drivesTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(null, "Please select a drive first");
                return;
            }
            
            try {
                int driveId = (int) drivesTable.getValueAt(selectedRow, 0);
                String company = (String) drivesTable.getValueAt(selectedRow, 1);
                String role = (String) drivesTable.getValueAt(selectedRow, 2);
                
                Connection con = DBConnection.getConnection();
                
                // Check if already applied
                String checkQuery = "SELECT COUNT(*) FROM APPLICATION WHERE user_id = ? AND drive_id = ?";
                PreparedStatement checkPs = con.prepareStatement(checkQuery);
                checkPs.setInt(1, Session.userId);
                checkPs.setInt(2, driveId);
                ResultSet rs = checkPs.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "You have already applied for this drive!");
                    con.close();
                    return;
                }
                
                // Check eligibility
                String eligibilityQuery = "SELECT s.cgpa, s.backlogs, c.min_cgpa, c.max_backlogs " +
                                         "FROM STUDENT s, CRITERIA c " +
                                         "WHERE s.user_id = ? AND c.drive_id = ?";
                PreparedStatement eligPs = con.prepareStatement(eligibilityQuery);
                eligPs.setInt(1, Session.userId);
                eligPs.setInt(2, driveId);
                ResultSet eligRs = eligPs.executeQuery();
                
                if (eligRs.next()) {
                    double studentCgpa = eligRs.getDouble("cgpa");
                    int studentBacklogs = eligRs.getInt("backlogs");
                    double minCgpa = eligRs.getDouble("min_cgpa");
                    int maxBacklogs = eligRs.getInt("max_backlogs");
                    
                    if (studentCgpa < minCgpa || studentBacklogs > maxBacklogs) {
                        JOptionPane.showMessageDialog(null, 
                            "You do not meet the eligibility criteria!\n\n" +
                            "Required CGPA: " + minCgpa + " (Your CGPA: " + studentCgpa + ")\n" +
                            "Max Backlogs: " + maxBacklogs + " (Your Backlogs: " + studentBacklogs + ")",
                            "Not Eligible",
                            JOptionPane.WARNING_MESSAGE);
                        con.close();
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Eligibility criteria not set for this drive yet.");
                    con.close();
                    return;
                }
                
                // Insert application
                String insertQuery = "INSERT INTO APPLICATION (user_id, drive_id, applied_date, status) VALUES (?, ?, SYSDATE, 'APPLIED')";
                PreparedStatement ps = con.prepareStatement(insertQuery);
                ps.setInt(1, Session.userId);
                ps.setInt(2, driveId);
                ps.executeUpdate();
                
                // Add notification
                String notifQuery = "INSERT INTO NOTIFICATION (user_id, message, is_read, created_at) VALUES (?, ?, 'N', SYSDATE)";
                PreparedStatement notifPs = con.prepareStatement(notifQuery);
                notifPs.setInt(1, Session.userId);
                notifPs.setString(2, "You successfully applied for " + role + " at " + company);
                notifPs.executeUpdate();
                
                JOptionPane.showMessageDialog(null, "Application submitted successfully! 🎉");
                con.close();
                
                // Refresh both panels
                refreshDrivesPanel();
                refreshApplicationsPanel();
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error applying: " + ex.getMessage());
            }
        });
        
        refreshBtn.addActionListener(e -> refreshDrivesPanel());

        bottomPanel.add(viewBtn);
        bottomPanel.add(applyBtn);
        bottomPanel.add(refreshBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }
    
    private void loadDrivesData() {
        drivesModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT d.drive_id, c.company_name, d.job_role, d.package, d.location, d.drive_date " +
                           "FROM DRIVE d JOIN COMPANY c ON d.company_id = c.company_id " +
                           "WHERE d.drive_date >= SYSDATE ORDER BY d.drive_date ASC";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                drivesModel.addRow(new Object[]{
                    rs.getInt("drive_id"),
                    rs.getString("company_name"),
                    rs.getString("job_role"),
                    rs.getInt("package"),
                    rs.getString("location"),
                    rs.getDate("drive_date")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading drives: " + ex.getMessage());
        }
    }
    
    private void refreshDrivesPanel() {
        loadDrivesData();
        JOptionPane.showMessageDialog(this, "Drives refreshed!");
    }

    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JLabel title = new JLabel("My Applications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Company", "Role", "Applied Date", "Status"};
        applicationsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        applicationsTable = new JTable(applicationsModel);
        UIUtils.styleTable(applicationsTable);
        
        loadApplicationsData();
        
        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = UIUtils.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshApplicationsPanel());
        bottomPanel.add(refreshBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }
    
    private void loadApplicationsData() {
        applicationsModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT c.company_name, d.job_role, a.applied_date, a.status " +
                           "FROM APPLICATION a " +
                           "JOIN DRIVE d ON a.drive_id = d.drive_id " +
                           "JOIN COMPANY c ON d.company_id = c.company_id " +
                           "WHERE a.user_id = ? " +
                           "ORDER BY a.applied_date DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Session.userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                applicationsModel.addRow(new Object[]{
                    rs.getString("company_name"),
                    rs.getString("job_role"),
                    rs.getDate("applied_date"),
                    rs.getString("status")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage());
        }
    }
    
    private void refreshApplicationsPanel() {
        loadApplicationsData();
        JOptionPane.showMessageDialog(this, "Applications refreshed!");
    }

    private JPanel createResumePanel() {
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

        JLabel title = new JLabel("My Profile & Resume");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtils.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 20, 10);
        formPanel.add(title, gbc);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);

        // Create text fields
        JTextField nameField = UIUtils.createRoundedTextField(20);
        JTextField emailField = UIUtils.createRoundedTextField(20);
        JTextField phoneField = UIUtils.createRoundedTextField(20);
        JTextField rollField = UIUtils.createRoundedTextField(20);
        JTextField branchField = UIUtils.createRoundedTextField(20);
        JTextField cgpaField = UIUtils.createRoundedTextField(20);
        JTextField backlogsField = UIUtils.createRoundedTextField(20);
        JTextField skillsField = UIUtils.createRoundedTextField(20);
        JTextField resumePathField = UIUtils.createRoundedTextField(40);
        
        // Load existing data
        try {
            Connection con = DBConnection.getConnection();
            
            // Load user data
            String userQuery = "SELECT name, email FROM USERS WHERE user_id = ?";
            PreparedStatement userPs = con.prepareStatement(userQuery);
            userPs.setInt(1, Session.userId);
            ResultSet userRs = userPs.executeQuery();
            if (userRs.next()) {
                nameField.setText(userRs.getString("name"));
                emailField.setText(userRs.getString("email"));
            }
            
            // Load student data
            String studentQuery = "SELECT roll_no, branch, cgpa, phone, backlogs FROM STUDENT WHERE user_id = ?";
            PreparedStatement studentPs = con.prepareStatement(studentQuery);
            studentPs.setInt(1, Session.userId);
            ResultSet studentRs = studentPs.executeQuery();
            if (studentRs.next()) {
                rollField.setText(studentRs.getString("roll_no"));
                branchField.setText(studentRs.getString("branch"));
                cgpaField.setText(String.valueOf(studentRs.getDouble("cgpa")));
                phoneField.setText(studentRs.getString("phone"));
                backlogsField.setText(String.valueOf(studentRs.getInt("backlogs")));
            }
            
            // Load skills
            String skillsQuery = "SELECT LISTAGG(skill, ', ') WITHIN GROUP (ORDER BY skill) as skills FROM STUDENT_SKILL WHERE user_id = ?";
            PreparedStatement skillsPs = con.prepareStatement(skillsQuery);
            skillsPs.setInt(1, Session.userId);
            ResultSet skillsRs = skillsPs.executeQuery();
            if (skillsRs.next() && skillsRs.getString("skills") != null) {
                skillsField.setText(skillsRs.getString("skills"));
            }
            
            // Load resume
            String resumeQuery = "SELECT file_path FROM RESUME WHERE user_id = ? ORDER BY upload_date DESC FETCH FIRST 1 ROWS ONLY";
            PreparedStatement resumePs = con.prepareStatement(resumeQuery);
            resumePs.setInt(1, Session.userId);
            ResultSet resumeRs = resumePs.executeQuery();
            if (resumeRs.next()) {
                resumePathField.setText(resumeRs.getString("file_path"));
            }
            
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Column 1
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 5, 10);
        
        JLabel nameLbl = new JLabel("Full Name:"); nameLbl.setFont(labelFont);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(nameLbl, gbc);
        gbc.gridy = 2; formPanel.add(nameField, gbc);

        JLabel phoneLbl = new JLabel("Phone:"); phoneLbl.setFont(labelFont);
        gbc.gridy = 3; formPanel.add(phoneLbl, gbc);
        gbc.gridy = 4; formPanel.add(phoneField, gbc);

        JLabel branchLbl = new JLabel("Branch:"); branchLbl.setFont(labelFont);
        gbc.gridy = 5; formPanel.add(branchLbl, gbc);
        gbc.gridy = 6; formPanel.add(branchField, gbc);

        JLabel backlogsLbl = new JLabel("Active Backlogs:"); backlogsLbl.setFont(labelFont);
        gbc.gridy = 7; formPanel.add(backlogsLbl, gbc);
        gbc.gridy = 8; formPanel.add(backlogsField, gbc);

        // Column 2
        JLabel emailLbl = new JLabel("Email Address:"); emailLbl.setFont(labelFont);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(emailLbl, gbc);
        gbc.gridy = 2; formPanel.add(emailField, gbc);

        JLabel rollLbl = new JLabel("Roll No:"); rollLbl.setFont(labelFont);
        gbc.gridy = 3; formPanel.add(rollLbl, gbc);
        gbc.gridy = 4; formPanel.add(rollField, gbc);

        JLabel cgpaLbl = new JLabel("CGPA:"); cgpaLbl.setFont(labelFont);
        gbc.gridy = 5; formPanel.add(cgpaLbl, gbc);
        gbc.gridy = 6; formPanel.add(cgpaField, gbc);
        
        JLabel skillsLbl = new JLabel("Skills (Comma Separated):"); skillsLbl.setFont(labelFont);
        gbc.gridy = 7; formPanel.add(skillsLbl, gbc);
        gbc.gridy = 8; formPanel.add(skillsField, gbc);

        // Resume Path
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 5, 10);
        JLabel resumeLbl = new JLabel("Resume File Path:"); resumeLbl.setFont(labelFont);
        formPanel.add(resumeLbl, gbc);
        
        JPanel resumePanel = new JPanel(new BorderLayout(10, 0));
        resumePanel.setOpaque(false);
        resumePanel.add(resumePathField, BorderLayout.CENTER);
        
        JButton browseBtn = new JButton("Browse");
        browseBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        browseBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                resumePathField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });
        resumePanel.add(browseBtn, BorderLayout.EAST);
        
        gbc.gridy = 10; gbc.insets = new Insets(0, 10, 10, 10);
        formPanel.add(resumePanel, gbc);

        // Submit Button
        gbc.gridy = 11; 
        gbc.insets = new Insets(30, 10, 10, 10);
        JButton submitBtn = UIUtils.createPrimaryButton("Save Profile");
        submitBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                
                // Update USERS table
                String updateUserQuery = "UPDATE USERS SET name = ?, email = ? WHERE user_id = ?";
                PreparedStatement userPs = con.prepareStatement(updateUserQuery);
                userPs.setString(1, nameField.getText());
                userPs.setString(2, emailField.getText());
                userPs.setInt(3, Session.userId);
                userPs.executeUpdate();
                
                // Update STUDENT table
                String updateStudentQuery = "UPDATE STUDENT SET roll_no = ?, branch = ?, cgpa = ?, phone = ?, backlogs = ? WHERE user_id = ?";
                PreparedStatement studentPs = con.prepareStatement(updateStudentQuery);
                studentPs.setString(1, rollField.getText());
                studentPs.setString(2, branchField.getText());
                studentPs.setDouble(3, Double.parseDouble(cgpaField.getText()));
                studentPs.setString(4, phoneField.getText());
                studentPs.setInt(5, Integer.parseInt(backlogsField.getText()));
                studentPs.setInt(6, Session.userId);
                studentPs.executeUpdate();
                
                // Update skills - delete old and insert new
                String deleteSkillsQuery = "DELETE FROM STUDENT_SKILL WHERE user_id = ?";
                PreparedStatement deletePs = con.prepareStatement(deleteSkillsQuery);
                deletePs.setInt(1, Session.userId);
                deletePs.executeUpdate();
                
                String[] skills = skillsField.getText().split(",");
                String insertSkillQuery = "INSERT INTO STUDENT_SKILL (user_id, skill) VALUES (?, ?)";
                PreparedStatement skillPs = con.prepareStatement(insertSkillQuery);
                for (String skill : skills) {
                    skillPs.setInt(1, Session.userId);
                    skillPs.setString(2, skill.trim());
                    skillPs.executeUpdate();
                }
                
                // Update resume
                if (!resumePathField.getText().isEmpty()) {
                    String insertResumeQuery = "INSERT INTO RESUME (resume_id, user_id, file_path, upload_date) VALUES (resume_seq.NEXTVAL, ?, ?, SYSDATE)";
                    PreparedStatement resumePs = con.prepareStatement(insertResumeQuery);
                    resumePs.setInt(1, Session.userId);
                    resumePs.setString(2, resumePathField.getText());
                    resumePs.executeUpdate();
                }
                
                JOptionPane.showMessageDialog(this, "Profile Saved Successfully!");
                con.close();
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving profile: " + ex.getMessage());
            }
        });
        formPanel.add(submitBtn, gbc);

        panel.add(formPanel);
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

        // Load notifications from database
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT message, created_at FROM NOTIFICATION WHERE user_id = ? ORDER BY created_at DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Session.userId);
            ResultSet rs = ps.executeQuery();
            
            boolean hasNotifications = false;
            while (rs.next()) {
                hasNotifications = true;
                String message = rs.getString("message");
                Timestamp createdAt = rs.getTimestamp("created_at");
                listPanel.add(createNotificationCard("CareerBridge Update", message, createdAt.toString()));
                listPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }
            
            if (!hasNotifications) {
                listPanel.add(createNotificationCard("Welcome!", "Start exploring placement drives and build your career!", new java.util.Date().toString()));
            }
            
            // Mark notifications as read
            String updateQuery = "UPDATE NOTIFICATION SET is_read = 'Y' WHERE user_id = ?";
            PreparedStatement updatePs = con.prepareStatement(updateQuery);
            updatePs.setInt(1, Session.userId);
            updatePs.executeUpdate();
            
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            listPanel.add(createNotificationCard("Welcome to CareerBridge!", "Start applying for placement drives today!", new java.util.Date().toString()));
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UIUtils.BACKGROUND_LIGHT);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = UIUtils.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> {
            // Refresh the notifications panel
            mainCardPanel.remove(panel);
            mainCardPanel.add(createNotificationsPanel(), "Notifications");
            cardLayout.show(mainCardPanel, "Notifications");
        });
        bottomPanel.add(refreshBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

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
        
        JLabel time = new JLabel(timeText.substring(0, Math.min(19, timeText.length())));
        time.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        time.setForeground(Color.GRAY);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.EAST;
        card.add(time, gbc);
        
        JLabel desc = new JLabel("<html><div style='width: 500px;'>" + descText + "</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(UIUtils.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        card.add(desc, gbc);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.CENTER);
        wrapper.setMaximumSize(new Dimension(1000, 150));
        return wrapper;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new StudentDashboard().setVisible(true));
    }
}
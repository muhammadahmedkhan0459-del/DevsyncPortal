package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.List;
import javax.swing.table.*;
import chatbot.Chatbot;
import chatbot.ChatGPTBot;

public class DevSyncPortalGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private Connection connection;
    private String currentUserID;
    private String currentRole;
    private String currentUsername;
    private Chatbot chatbot;
    private JButton chatbotButton;

    // Enhanced color scheme
    private Color primaryColor = new Color(41, 128, 185);     // Blue
    private Color secondaryColor = new Color(52, 152, 219);   // Light Blue
    private Color accentColor = new Color(46, 204, 113);      // Green
    private Color dangerColor = new Color(231, 76, 60);       // Red
    private Color warningColor = new Color(241, 196, 15);     // Yellow
    private Color infoColor = new Color(155, 89, 182);        // Purple
    private Color darkColor = new Color(44, 62, 80);          // Dark Blue
    private Color lightColor = new Color(236, 240, 241);      // Light Gray
    private Color panelBg = new Color(100, 250, 250);         // Panel Background

    public DevSyncPortalGUI() {
        initializeDatabase();
        initializeChatbot();
        setupGUI();
        showLoginScreen();
    }

    private void initializeDatabase() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String url = "jdbc:sqlserver://FAIZAN:1433;databaseName=model;encrypt=true;trustServerCertificate=true";
            String username = "sa";
            String password = "123";
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed. Running in offline mode.\nError: " + e.getMessage(),
                    "Connection Warning", JOptionPane.WARNING_MESSAGE);
            e.printStackTrace();
        }
    }

    private void initializeChatbot() {
        try {
            String apiKey = System.getenv("OPENAI_API_KEY");
            if (apiKey == null || apiKey.trim().isEmpty()) {
                apiKey = "your-api-key-here";
            }
            if (apiKey != null && !apiKey.equals("https://api.openai.com/v1/chat/completions") && !apiKey.trim().isEmpty()) {
                chatbot = new ChatGPTBot(apiKey);
                System.out.println("ChatGPT Bot initialized");
            } else {
                chatbot = ChatGPTBot.getFallbackBot();
                System.out.println("Using fallback chatbot");
            }
        } catch (Exception e) {
            chatbot = ChatGPTBot.getFallbackBot();
            System.out.println("Chatbot initialization failed, using fallback");
        }
    }

    private void setupGUI() {
        setTitle("DevSync Project Management Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);

        // Set application icon
        try {
            setIconImage(Toolkit.getDefaultToolkit().getImage("software.png"));
        } catch (Exception e) {
        }

        chatbotButton = createChatbotButton();
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        JPanel loginPanel = createLoginPanel();
        loginPanel.setName("LOGIN");
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(chatbotButton, "CHATBOT");

//        JPanel signupPanel = createSignupPanel();
//        signupPanel.setName("SIGNUP");
//        mainPanel.add(signupPanel, "SIGNUP");

        // Add other dashboards
        mainPanel.add(createAdminDashboard(), "ADMIN_DASHBOARD");
        mainPanel.add(createClientDashboard(), "CLIENT_DASHBOARD");
        mainPanel.add(createManagerDashboard(), "MANAGER_DASHBOARD");
        mainPanel.add(createCoderDashboard(), "CODER_DASHBOARD");
        mainPanel.add(createQADashboard(), "QA_DASHBOARD");
        mainPanel.add(createBackendEngineerDashboard(), "BACKEND_DASHBOARD");
        mainPanel.add(createFrontendEngineerDashboard(), "FRONTEND_DASHBOARD");
        mainPanel.add(createUIDashboard(), "UI_DASHBOARD");

        add(mainPanel);

        // Initially show login
        cardLayout.show(mainPanel, "LOGIN");
        cardLayout.show(mainPanel,  "CHATBOT");
    }

    private JButton createChatbotButton() {
        JButton button = new JButton("🤖") {
            @Override
            protected void paintComponent(Graphics g) {
                // Make button perfectly circular
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fill circular background
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());

                // Draw border
                if (getBorder() != null) {
                    getBorder().paintBorder(this, g2, 0, 0, getWidth(), getHeight());
                }

                // Draw text/emoji
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(text, x, y);

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(60, 60);
            }
        };

        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        button.setBackground(infoColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add shadow effect
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(infoColor.darker(), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(infoColor.brighter());
                button.setToolTipText("Ask AI Assistant - Click to open chat");
                // Add subtle shadow on hover
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(infoColor.darker(), 2),
                        BorderFactory.createEmptyBorder(4, 4, 4, 4)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(infoColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(infoColor.darker(), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(infoColor.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(infoColor.brighter());
            }
        });

        button.addActionListener(e -> showChatbotWindow());

        return button;
    }

    private void showChatbotWindow() {
        ChatbotWindow chatbotWindow = new ChatbotWindow(this, chatbot, currentRole, currentUserID);
        chatbotWindow.setVisible(true);
    }

    // ==================== LOGIN SCREEN ====================
    private JPanel createLoginPanel() {
        JPanel panel = new GradientPanel(darkColor, panelBg);
        panel.setLayout(new BorderLayout());
        panel.setName("LOGIN");

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JLabel header = new JLabel("DevSync Portal", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 42));
        header.setForeground(Color.white);

        JLabel subHeader = new JLabel("Project Management System", SwingConstants.CENTER);
        subHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        subHeader.setForeground(Color.BLACK);

        headerPanel.add(header, BorderLayout.CENTER);
        headerPanel.add(subHeader, BorderLayout.SOUTH);

        // Center form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 150, 0, 150));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username field
        JLabel userLabel = createStyledLabel("Username:", true);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        JTextField usernameField = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(usernameField, gbc);

        // Password field
        JLabel passLabel = createStyledLabel("Password:", true);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);

        JPasswordField passwordField = createStyledPasswordField();
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(passwordField, gbc);

        // Role selection
        JLabel roleLabel = createStyledLabel("Role:", true);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(roleLabel, gbc);

        String[] roles = {"Admin", "Client", "Project Manager", "Coder", "QA Engineer",
                "Backend Engineer", "Frontend Engineer", "UI/UX Designer",
                "Data Scientist", "Machine Learning Engineer"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        styleComboBox(roleCombo);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(roleCombo, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 25));
        buttonPanel.setOpaque(false);

        JButton loginBtn = createStyledButton("Login", accentColor, 160, 50);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                showErrorDialog("Please fill all fields!");
                return;
            }

            if (authenticateUser(username, password, role)) {
                JOptionPane.showMessageDialog(this,
                        "Login Successful!\nWelcome " + username + " (" + role + ")",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                navigateToDashboard(role);
            } else {
                showErrorDialog("Invalid credentials! Please try again.");
            }
        });

        JButton signupBtn = createStyledButton("Sign Up", secondaryColor, 160, 50);
        signupBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        signupBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "SIGNUP");
        });

        JButton resetBtn = createStyledButton("Forgot Password?", warningColor, 160, 50);
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        resetBtn.addActionListener(e -> showPasswordResetDialog());

        buttonPanel.add(loginBtn);
        buttonPanel.add(signupBtn);
        buttonPanel.add(resetBtn);

        // Footer
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel footerLabel = new JLabel("© 2024 DevSync Portal v2.0", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(220, 220, 220));
        footer.add(footerLabel);

        // Add components to main panel
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(footer, BorderLayout.PAGE_END);

        // Add keyboard shortcuts
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ENTER"), "login");
        panel.getActionMap().put("login", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginBtn.doClick();
            }
        });

        return panel;
    }

    // ==================== ADMIN DASHBOARD ====================
    private JPanel createAdminDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("ADMIN_DASHBOARD");
        chatbotButton = createChatbotButton();
        chatbotButton.setVisible(true);
        // Header
        JPanel headerPanel = createHeaderPanel("Administrator Dashboard", "admin_icon.png");

        // Sidebar
        JPanel sidebar = createAdminSidebar();

        // Main content area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dashboard content with tabs
        JTabbedPane dashboardTabs = new JTabbedPane(JTabbedPane.TOP);
        dashboardTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        dashboardTabs.addTab("📊 Overview", createAdminOverviewPanel());
        dashboardTabs.addTab("👥 User Management", createUserManagementPanel());
        dashboardTabs.addTab("🏗️ Project Management", createProjectManagementPanel());
        dashboardTabs.addTab("📋 Task Management", createTaskManagementPanel());
        dashboardTabs.addTab("📢 Announcements", createAnnouncementsPanel());
        dashboardTabs.addTab("📈 Reports", createReportsPanel());

        contentPanel.add(dashboardTabs, BorderLayout.CENTER);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(sidebar, BorderLayout.WEST);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAdminOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Statistics Cards
        JPanel statsPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        statsPanel.setBackground(Color.WHITE);

        Map<String, Object[]> statsData = getSystemStatistics();
        String[] statNames = {"Total Users", "Active Projects", "Completed Tasks", "Pending Tasks",
                "Total Bugs", "Active Teams", "Messages Today", "System Uptime"};
        Color[] statColors = {primaryColor, accentColor, warningColor, dangerColor,
                infoColor, secondaryColor, new Color(26, 188, 156), new Color(149, 165, 166)};

        for (int i = 0; i < statNames.length; i++) {
            statsPanel.add(createStatCard(statNames[i], statsData.get(statNames[i])[0],
                    (String) statsData.get(statNames[i])[1], statColors[i]));
        }

        // Recent Activities
        JPanel activitiesPanel = new JPanel(new BorderLayout());
        activitiesPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(secondaryColor, 2), "Recent Activities",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), primaryColor));

        JTable activitiesTable = createActivitiesTable();
        JScrollPane scrollPane = new JScrollPane(activitiesTable);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        activitiesPanel.add(scrollPane, BorderLayout.CENTER);

        // Quick Stats
        JPanel quickStatsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        quickStatsPanel.setBorder(BorderFactory.createTitledBorder("Quick Stats"));

        quickStatsPanel.add(createQuickStatPanel("Project Status",
                new String[]{"Planning", "In Progress", "Completed"},
                new int[]{2, 3, 1}, new Color[]{warningColor, accentColor, primaryColor}));

        quickStatsPanel.add(createQuickStatPanel("Task Priority",
                new String[]{"High", "Medium", "Low"},
                new int[]{5, 8, 3}, new Color[]{dangerColor, warningColor, accentColor}));

        quickStatsPanel.add(createQuickStatPanel("Bug Severity",
                new String[]{"Critical", "High", "Medium"},
                new int[]{1, 3, 5}, new Color[]{dangerColor, warningColor, infoColor}));

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(activitiesPanel, BorderLayout.CENTER);
        panel.add(quickStatsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        String[] buttonNames = {"Add User", "Edit User", "Deactivate", "Reset Password", "Export", "Refresh"};
        Color[] buttonColors = {accentColor, primaryColor, dangerColor, warningColor, infoColor, secondaryColor};

        for (int i = 0; i < buttonNames.length; i++) {
            JButton btn = createStyledButton(buttonNames[i], buttonColors[i], 120, 35);
            final String action = buttonNames[i];
            btn.addActionListener(e -> handleUserManagementAction(action));
            buttonPanel.add(btn);
        }

        // User table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("All Users"));

        String[] columns = {"User ID", "Username", "Email", "Role", "Status", "Created Date"};
        JTable userTable = new JTable(getUsersData(), columns) {
            @Override
            public Class<?> getColumnClass(int column) {
                return String.class;
            }
        };

        // Style table
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userTable.setRowHeight(35);
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        userTable.getTableHeader().setBackground(primaryColor);
        userTable.getTableHeader().setForeground(Color.WHITE);
        userTable.setSelectionBackground(secondaryColor);
        userTable.setSelectionForeground(Color.WHITE);
        userTable.setGridColor(new Color(230, 230, 230));

        // Add renderer for status column
        userTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value.equals("Active")) {
                    c.setForeground(accentColor);
                    setText("● " + value);
                } else {
                    c.setForeground(dangerColor);
                    setText("● " + value);
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(userTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);

        JTextField searchField = createStyledTextField();
        searchField.setPreferredSize(new Dimension(300, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Search users...");

        JButton searchBtn = createStyledButton("Search", primaryColor, 100, 35);
        searchBtn.addActionListener(e -> searchUsers(searchField.getText(), userTable));

        searchPanel.add(new JLabel("🔍"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProjectManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top controls
        JPanel controlsPanel = new JPanel(new BorderLayout());
        controlsPanel.setBackground(Color.WHITE);

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        leftControls.setBackground(Color.WHITE);

        JButton createProjectBtn = createStyledButton("➕ Create Project", accentColor, 150, 40);
        createProjectBtn.addActionListener(e -> showCreateProjectDialog());

        JButton assignManagerBtn = createStyledButton("👨‍💼 Assign Manager", primaryColor, 150, 40);
        assignManagerBtn.addActionListener(e -> showAssignManagerDialog());

        JButton assignTeamBtn = createStyledButton("👥 Assign Team", secondaryColor, 150, 40);
        assignTeamBtn.addActionListener(e -> showAssignTeamDialog());

        leftControls.add(createProjectBtn);
        leftControls.add(assignManagerBtn);
        leftControls.add(assignTeamBtn);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rightControls.setBackground(Color.WHITE);

        JComboBox<String> filterCombo = new JComboBox<>(new String[]{"All Projects", "Active", "Completed", "Planning"});
        styleComboBox(filterCombo);

        JButton filterBtn = createStyledButton("Filter", warningColor, 100, 35);
        filterBtn.addActionListener(e -> filterProjects(filterCombo.getSelectedItem().toString()));

        rightControls.add(new JLabel("Filter:"));
        rightControls.add(filterCombo);
        rightControls.add(filterBtn);

        controlsPanel.add(leftControls, BorderLayout.WEST);
        controlsPanel.add(rightControls, BorderLayout.EAST);

        // Project cards
        JPanel projectsPanel = new JPanel(new GridBagLayout());
        projectsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;

        // Get projects from database
        List<Map<String, String>> projects = getProjectsData();

        for (int i = 0; i < projects.size(); i++) {
            Map<String, String> project = projects.get(i);
            JPanel card = createProjectCard(
                    project.get("id"),
                    project.get("name"),
                    project.get("description"),
                    project.get("status"),
                    project.get("progress"),
                    project.get("manager"),
                    project.get("client"),
                    project.get("startDate"),
                    project.get("endDate")
            );

            gbc.gridx = i % 3;
            gbc.gridy = i / 3;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            projectsPanel.add(card, gbc);
        }

        JScrollPane scrollPane = new JScrollPane(projectsPanel);
        scrollPane.setBorder(null);

        panel.add(controlsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTaskManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Task table with more details
        String[] columns = {"Task ID", "Project", "Title", "Assigned To", "Status", "Priority", "Progress", "Due Date", "Actions"};
        Object[][] data = getTasksData();

        JTable taskTable = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Only Actions column is editable
            }
        };

        // Style table
        styleTable(taskTable);

        // Add renderer for priority column
        taskTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String priority = value.toString();
                switch (priority) {
                    case "High": c.setForeground(dangerColor); break;
                    case "Medium": c.setForeground(warningColor); break;
                    case "Low": c.setForeground(accentColor); break;
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        // Add renderer for progress column
        taskTable.getColumnModel().getColumn(6).setCellRenderer(new ProgressBarRenderer());

        // Add button renderer for Actions column
        taskTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        taskTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(taskTable);

        // Add task controls
        JPanel taskControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        taskControls.setBackground(Color.WHITE);

        JButton createTaskBtn = createStyledButton("➕ Create Task", accentColor, 140, 40);
        createTaskBtn.addActionListener(e -> showCreateTaskDialog());

        JButton assignTaskBtn = createStyledButton("👤 Assign Task", primaryColor, 140, 40);
        assignTaskBtn.addActionListener(e -> showAssignTaskDialog());

        JButton updateProgressBtn = createStyledButton("📊 Update Progress", secondaryColor, 160, 40);
        updateProgressBtn.addActionListener(e -> showUpdateProgressDialog());

        taskControls.add(createTaskBtn);
        taskControls.add(assignTaskBtn);
        taskControls.add(updateProgressBtn);

        panel.add(taskControls, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAnnouncementsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel createPanel = new JPanel(new GridBagLayout());
        createPanel.setBackground(Color.WHITE);
        createPanel.setBorder(BorderFactory.createTitledBorder("Create New Announcement"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        createPanel.add(new JLabel("Title:"), gbc);

        gbc.gridx = 1;
        JTextField titleField = createStyledTextField();
        titleField.setPreferredSize(new Dimension(300, 35));
        createPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        createPanel.add(new JLabel("Content:"), gbc);

        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(5, 40);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentArea.setBorder(BorderFactory.createLineBorder(secondaryColor));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        createPanel.add(contentScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton postBtn = createStyledButton("📢 Post Announcement", accentColor, 200, 40);
        postBtn.addActionListener(e -> {
            if (!titleField.getText().trim().isEmpty() && !contentArea.getText().trim().isEmpty()) {
                postAnnouncement(titleField.getText().trim(), contentArea.getText().trim());
                titleField.setText("");
                contentArea.setText("");
            } else {
                showErrorDialog("Please fill both title and content!");
            }
        });
        createPanel.add(postBtn, gbc);

        // Existing announcements
        JPanel announcementsPanel = new JPanel(new BorderLayout());
        announcementsPanel.setBackground(Color.WHITE);
        announcementsPanel.setBorder(BorderFactory.createTitledBorder("Recent Announcements"));

        DefaultListModel<String> announcementModel = new DefaultListModel<>();
        // Add sample announcements
        announcementModel.addElement("[2024-03-01] System Maintenance: Scheduled for Saturday 2-6 AM");
        announcementModel.addElement("[2024-02-28] New Feature: AI Assistant now available!");
        announcementModel.addElement("[2024-02-25] Security Update: Please enable 2FA");

        JList<String> announcementList = new JList<>(announcementModel);
        announcementList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        announcementList.setBackground(new Color(250, 250, 250));
        announcementList.setSelectionBackground(secondaryColor);
        announcementList.setSelectionForeground(Color.WHITE);

        JScrollPane listScroll = new JScrollPane(announcementList);
        announcementsPanel.add(listScroll, BorderLayout.CENTER);

        panel.add(createPanel, BorderLayout.NORTH);
        panel.add(announcementsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Report type selection
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        typePanel.setBackground(Color.WHITE);

        String[] reportTypes = {"Project Progress", "Team Performance", "Financial", "Bug Reports",
                "User Activity", "System Usage"};
        ButtonGroup group = new ButtonGroup();

        for (String type : reportTypes) {
            JRadioButton radio = new JRadioButton(type);
            radio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            radio.setBackground(Color.WHITE);
            group.add(radio);
            typePanel.add(radio);

            if (type.equals("Project Progress")) {
                radio.setSelected(true);
            }
        }

        // Generate button
        JPanel generatePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        generatePanel.setBackground(Color.WHITE);

        JButton generateBtn = createStyledButton("📊 Generate Report", accentColor, 180, 45);
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        generateBtn.addActionListener(e -> generateReport());

        JButton exportBtn = createStyledButton("📥 Export to PDF", infoColor, 150, 45);
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exportBtn.addActionListener(e -> exportReport());

        generatePanel.add(generateBtn);
        generatePanel.add(exportBtn);

        // Report preview
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBackground(Color.WHITE);
        previewPanel.setBorder(BorderFactory.createTitledBorder("Report Preview"));

        JTextArea reportArea = new JTextArea(15, 60);
        reportArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        reportArea.setText(generateReportPreview());
        reportArea.setEditable(false);

        JScrollPane reportScroll = new JScrollPane(reportArea);
        previewPanel.add(reportScroll, BorderLayout.CENTER);

        panel.add(typePanel, BorderLayout.NORTH);
        panel.add(generatePanel, BorderLayout.CENTER);
        panel.add(previewPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAdminSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(darkColor);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

        // User info panel
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(52, 73, 94));
        userPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(secondaryColor, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel userIcon = new JLabel("👑", SwingConstants.CENTER);
        userIcon.setFont(new Font("Segoe UI", Font.PLAIN, 36));

        JLabel userName = new JLabel(currentUsername != null ? currentUsername : "Admin", SwingConstants.CENTER);
        userName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userName.setForeground(Color.darkGray);

        JLabel userRoleLabel = new JLabel("System Administrator", SwingConstants.CENTER);
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userRoleLabel.setForeground(Color.black);

        JPanel userInfo = new JPanel(new GridLayout(2, 1, 5, 5));
        userInfo.setBackground(new Color(52, 73, 94));
        userInfo.add(userName);
        userInfo.add(userRoleLabel);

        userPanel.add(userIcon, BorderLayout.NORTH);
        userPanel.add(userInfo, BorderLayout.CENTER);

        sidebar.add(userPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        // Menu items
        String[] menuItems = {
                "📊 Dashboard",
                "👥 User Management",
                "🏗️ Project Management",
                "📋 Task Management",
                "💬 Communication",
                "📢 Announcements",
                "🐛 Bug Tracking",
                "📈 Analytics",
                "⚙ System Settings",
                "🔐 Security",
                "📊 Reports",
                "❓ Help",
                "🚪 Logout"
        };

        String[] icons = {"📊", "👥", "🏗️", "📋", "💬", "📢", "🐛", "📈", "⚙", "🔐", "📊", "❓", "🚪"};

        for (int i = 0; i < menuItems.length; i++) {
            JButton btn = createSidebarButton(icons[i] + " " + menuItems[i]);
            final String item = menuItems[i];
            btn.addActionListener(e -> handleAdminMenu(item));
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Add footer
        JLabel versionLabel = new JLabel("v2.1.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segue UI", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(150, 150, 150));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        sidebar.add(versionLabel);

        return sidebar;
    }

    private JPanel createClientDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("CLIENT_DASHBOARD");

        JPanel header = createHeaderPanel("Client Dashboard", "client_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("📊 My Projects", createClientProjectsPanel());
        tabbedPane.addTab("📋 Project Details", createClientProjectDetailsPanel());
        tabbedPane.addTab("💬 Messages", createClientMessagesPanel());
        tabbedPane.addTab("📈 Progress Reports", createClientReportsPanel());
        tabbedPane.addTab("⚙ Account Settings", createClientSettingsPanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClientProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel projectsGrid = new JPanel(new GridBagLayout());
        projectsGrid.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;

        // Get client's projects from database
        List<Map<String, String>> projects = getClientProjects();

        for (int i = 0; i < projects.size(); i++) {
            Map<String, String> project = projects.get(i);
            JPanel card = createProjectCard(
                    project.get("id"),
                    project.get("name"),
                    project.get("description"),
                    project.get("status"),
                    project.get("progress"),
                    project.get("manager"),
                    "You",
                    project.get("startDate"),
                    project.get("endDate")
            );

            gbc.gridx = i % 2;
            gbc.gridy = i / 2;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            projectsGrid.add(card, gbc);
        }

        JScrollPane scrollPane = new JScrollPane(projectsGrid);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createClientProjectDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if (currentUserID == null) {
            panel.add(new JLabel("Please select a project to view details", SwingConstants.CENTER), BorderLayout.CENTER);
            return panel;
        }

        // Project selection
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        selectionPanel.setBackground(Color.WHITE);

        selectionPanel.add(new JLabel("Select Project:"));
        String[] projectNames = getClientProjectNames();
        JComboBox<String> projectCombo = new JComboBox<>(projectNames);
        styleComboBox(projectCombo);
        selectionPanel.add(projectCombo);

        // Details display area
        JTextArea detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setEditable(false);
        detailsArea.setText("Select a project from the dropdown to view detailed information.");

        projectCombo.addActionListener(e -> {
            String selectedProject = (String) projectCombo.getSelectedItem();
            if (selectedProject != null && !selectedProject.isEmpty()) {
                loadProjectDetails(selectedProject, detailsArea);
            }
        });

        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Project Details"));

        panel.add(selectionPanel, BorderLayout.NORTH);
        panel.add(detailsScroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadProjectDetails(String projectName, JTextArea detailsArea){
        String details = """
        Project: """ + projectName + """
        
        Status: In Progress
        Progress: 75%
        Start Date: 15 Jan 2024
        End Date: 30 Jun 2024
        Budget: $50,000
        Spent: $45,000
        Team Size: 8 members
        Manager: pm_david
        
        Description:
        Develop a full-featured online shopping platform with payment 
        integration, inventory management, and user accounts.
        
        Recent Updates:
        • User authentication module completed
        • Product catalog UI in progress
        • Database optimization completed
        • Shopping cart development started
        
        Next Milestones:
        • Payment gateway integration (Due: 10 Apr 2024)
        • User acceptance testing (Due: 15 May 2024)
        • Deployment preparation (Due: 20 Jun 2024)
        
        Contact:
        • Project Manager: david@devsync.com
        • Support: support@devsync.com
        """;

        detailsArea.setText(details);
    }

    private String[] getClientProjectNames() {
        List<Map<String, String>> projects = getClientProjects();
        String[] names = new String[projects.size()];
        for (int i = 0; i < projects.size(); i++) {
            names[i] = projects.get(i).get("name");
        }
        return names;
    }

    private JPanel createClientMessagesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Messages list
        String[] columns = {"From", "Subject", "Date", "Status"};
        Object[][] data = {
                {"pm_david", "Project Update Request", "10 Mar 2024", "📨 Unread"},
                {"admin_john", "System Maintenance", "01 Mar 2024", "✅ Read"},
                {"qa_lucas", "Bug Report Review", "28 Feb 2024", "✅ Read"},
                {"backend_jack", "API Documentation", "25 Feb 2024", "✅ Read"},
                {"frontend_noah", "UI Design Approval", "20 Feb 2024", "✅ Read"}
        };

        JTable messagesTable = new JTable(data, columns);
        styleTable(messagesTable);
        messagesTable.setRowHeight(40);

        JScrollPane scrollPane = new JScrollPane(messagesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Messages"));

        // Compose message panel
        JPanel composePanel = new JPanel(new GridBagLayout());
        composePanel.setBackground(Color.WHITE);
        composePanel.setBorder(BorderFactory.createTitledBorder("Compose New Message"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        composePanel.add(new JLabel("To:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> toCombo = new JComboBox<>(new String[]{"pm_david", "admin_john", "qa_lucas"});
        styleComboBox(toCombo);
        composePanel.add(toCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        composePanel.add(new JLabel("Subject:"), gbc);

        gbc.gridx = 1;
        JTextField subjectField = createStyledTextField();
        composePanel.add(subjectField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        composePanel.add(new JLabel("Message:"), gbc);

        gbc.gridx = 1;
        JTextArea messageArea = new JTextArea(4, 30);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createLineBorder(secondaryColor));
        JScrollPane messageScroll = new JScrollPane(messageArea);
        composePanel.add(messageScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton sendBtn = createStyledButton("✉️ Send Message", accentColor, 150, 40);
        sendBtn.addActionListener(e -> {
            String to = (String) toCombo.getSelectedItem();
            String subject = subjectField.getText();
            String message = messageArea.getText();

            if (subject.trim().isEmpty() || message.trim().isEmpty()) {
                showErrorDialog("Please fill both subject and message!");
                return;
            }

            JOptionPane.showMessageDialog(panel,
                    "✅ Message Sent!\n\n" +
                            "To: " + to + "\n" +
                            "Subject: " + subject + "\n\n" +
                            "Your message has been sent successfully.",
                    "Message Sent", JOptionPane.INFORMATION_MESSAGE);

            subjectField.setText("");
            messageArea.setText("");
        });
        composePanel.add(sendBtn, gbc);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(composePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createClientReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Report cards
        JPanel reportsPanel = new JPanel(new GridLayout(2, 2, 15, 15));

        String[] reportNames = {"Weekly Progress", "Budget Status", "Timeline Update", "Quality Metrics"};
        String[] reportStatus = {"Updated Today", "On Track", "1 Week Delay", "95% Pass"};
        Color[] statusColors = {Color.GREEN.darker(), Color.GREEN.darker(), Color.ORANGE, Color.BLUE};

        for (int i = 0; i < reportNames.length; i++) {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
            card.setBackground(Color.WHITE);

            JLabel nameLabel = new JLabel(reportNames[i]);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

            JLabel statusLabel = new JLabel(reportStatus[i]);
            statusLabel.setForeground(statusColors[i]);

            JButton viewBtn = new JButton("View");
            viewBtn.setFont(new Font("Arial", Font.PLAIN, 12));

            JPanel content = new JPanel(new BorderLayout(5, 5));
            content.add(nameLabel, BorderLayout.NORTH);
            content.add(statusLabel, BorderLayout.CENTER);
            content.add(viewBtn, BorderLayout.SOUTH);

            card.add(content, BorderLayout.CENTER);
            reportsPanel.add(card);
        }

        panel.add(new JLabel("Progress Reports", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(reportsPanel, BorderLayout.CENTER);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh All Reports");
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createClientSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel settingsPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        // Notification settings
        settingsPanel.add(new JLabel("Email Notifications:"));
        JComboBox<String> emailFreq = new JComboBox<>(new String[]{"Daily", "Weekly", "Important Only", "Never"});
        settingsPanel.add(emailFreq);

        settingsPanel.add(new JLabel("Report Frequency:"));
        JComboBox<String> reportFreq = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "On Demand"});
        settingsPanel.add(reportFreq);

        // Display preferences
        settingsPanel.add(new JLabel("Preferred Theme:"));
        JComboBox<String> themeCombo = new JComboBox<>(new String[]{"Light", "Dark", "System Default"});
        settingsPanel.add(themeCombo);

        settingsPanel.add(new JLabel("Timezone:"));
        JComboBox<String> timezoneCombo = new JComboBox<>(new String[]{"EST", "PST", "GMT", "IST"});
        settingsPanel.add(timezoneCombo);

        // Security
        JButton changePassBtn = new JButton("Change Password");
        settingsPanel.add(new JLabel("Password:"));
        settingsPanel.add(changePassBtn);

        panel.add(new JLabel("Account Settings", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(settingsPanel, BorderLayout.CENTER);

        // Save button
        JPanel buttonPanel = new JPanel();
        JButton saveBtn = new JButton("Save Settings");
        JButton cancelBtn = new JButton("Cancel");
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== PROJECT MANAGER DASHBOARD ====================
    private JPanel createManagerDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("MANAGER_DASHBOARD");

        JPanel header = createHeaderPanel("Project Manager Dashboard", "manager_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("📊 My Projects", createManagerProjectsPanel());
        tabbedPane.addTab("📋 Task Management", createManagerTasksPanel());
        tabbedPane.addTab("👥 Team Management", createTeamManagementPanel());
        tabbedPane.addTab("📈 Progress Tracking", createProgressTrackingPanel());
        tabbedPane.addTab("💬 Client Communication", createClientCommPanel());
        tabbedPane.addTab("📝 Reports", createManagerReportsPanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createManagerProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Project list
        String[] columnNames = {"Project ID", "Project Name", "Status", "Deadline", "Progress"};
        Object[][] data = {
                {"PRJ001", "Website Redesign", "Active", "2024-12-15", "65%"},
                {"PRJ002", "Mobile App", "Planning", "2024-11-30", "15%"},
                {"PRJ003", "Database Migration", "Completed", "2024-10-20", "100%"}
        };
        JTable projectTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(projectTable);

        // Control buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("+ New Project");
        JButton editBtn = new JButton("Edit Project");
        JButton deleteBtn = new JButton("Delete Project");
        JButton viewBtn = new JButton("View Details");

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewBtn);

        panel.add(new JLabel("My Projects", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createManagerTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Task list with checkboxes
        DefaultListModel<String> taskListModel = new DefaultListModel<>();
        taskListModel.addElement("✓ Design homepage layout");
        taskListModel.addElement("☐ Implement user authentication");
        taskListModel.addElement("☐ Write API documentation");
        taskListModel.addElement("✓ Setup database schema");

        JList<String> taskList = new JList<>(taskListModel);
        JScrollPane scrollPane = new JScrollPane(taskList);

        // Task management buttons
        JPanel controlPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton addTaskBtn = new JButton("Add Task");
        JButton assignTaskBtn = new JButton("Assign Task");
        JButton setPriorityBtn = new JButton("Set Priority");
        JButton setDeadlineBtn = new JButton("Set Deadline");

        controlPanel.add(addTaskBtn);
        controlPanel.add(assignTaskBtn);
        controlPanel.add(setPriorityBtn);
        controlPanel.add(setDeadlineBtn);

        panel.add(new JLabel("Task Management", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTeamManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Team member table
        String[] columns = {"Name", "Role", "Projects", "Availability"};
        Object[][] teamData = {
                {"John Smith", "Developer", 3, "High"},
                {"Sarah Lee", "Designer", 2, "Medium"},
                {"Mike Chen", "QA Engineer", 2, "High"},
                {"Emma Davis", "Developer", 4, "Low"}
        };
        JTable teamTable = new JTable(teamData, columns);

        // Team controls
        JPanel teamControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addMemberBtn = new JButton("Add Member");
        JButton removeMemberBtn = new JButton("Remove Member");
        JButton assignRoleBtn = new JButton("Change Role");
        JButton sendMessageBtn = new JButton("Message Team");

        teamControls.add(addMemberBtn);
        teamControls.add(removeMemberBtn);
        teamControls.add(assignRoleBtn);
        teamControls.add(sendMessageBtn);

        panel.add(new JLabel("Team Management", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(teamTable), BorderLayout.CENTER);
        panel.add(teamControls, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProgressTrackingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Progress visualization
        JPanel chartPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Simulated progress bars
        JPanel progressBars = new JPanel(new GridLayout(4, 1, 5, 10));
        progressBars.setBorder(BorderFactory.createTitledBorder("Project Progress"));

        String[] projects = {"Website Redesign", "Mobile App", "Database Migration", "API Development"};
        int[] progressValues = {65, 15, 100, 40};

        for (int i = 0; i < projects.length; i++) {
            JPanel projectPanel = new JPanel(new BorderLayout(5, 5));
            projectPanel.add(new JLabel(projects[i]), BorderLayout.WEST);
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(progressValues[i]);
            progressBar.setString(progressValues[i] + "%");
            progressBar.setStringPainted(true);
            projectPanel.add(progressBar, BorderLayout.CENTER);
            progressBars.add(projectPanel);
        }

        // Milestones
        DefaultListModel<String> milestones = new DefaultListModel<>();
        milestones.addElement("✓ Project kickoff meeting");
        milestones.addElement("✓ Design approval");
        milestones.addElement("☐ Development completion");
        milestones.addElement("☐ Testing phase");
        milestones.addElement("☐ Project delivery");

        JList<String> milestoneList = new JList<>(milestones);
        JScrollPane milestoneScroll = new JScrollPane(milestoneList);
        milestoneScroll.setBorder(BorderFactory.createTitledBorder("Milestones"));

        chartPanel.add(progressBars);
        chartPanel.add(milestoneScroll);

        panel.add(new JLabel("Progress Tracking", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh Progress");
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createClientCommPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Message area
        JTextArea messageArea = new JTextArea(10, 40);
        messageArea.setText("Client: Hello, how is the project going?\n\nManager: We're on track! Currently at 65% completion.\n\nClient: Great! Can we schedule a demo?\n\nManager: Sure, how about next Friday?");
        messageArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(messageArea);

        // Message input and controls
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JTextArea inputArea = new JTextArea(3, 30);
        JButton sendBtn = new JButton("Send Message");
        JButton attachBtn = new JButton("Attach File");
        JButton scheduleBtn = new JButton("Schedule Meeting");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(sendBtn);
        buttonPanel.add(attachBtn);
        buttonPanel.add(scheduleBtn);

        inputPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(new JLabel("Client Communication", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createManagerReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Report options
        JPanel reportOptions = new JPanel(new GridLayout(4, 2, 10, 10));
        reportOptions.setBorder(BorderFactory.createTitledBorder("Generate Reports"));

        String[] reportTypes = {
                "Project Status Report",
                "Team Performance Report",
                "Financial Summary",
                "Timeline Analysis",
                "Risk Assessment",
                "Client Feedback Summary",
                "Resource Utilization",
                "Quality Metrics"
        };

        for (String reportType : reportTypes) {
            JCheckBox checkBox = new JCheckBox(reportType);
            reportOptions.add(checkBox);
        }

        // Format and export options
        JPanel formatPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formatPanel.add(new JLabel("Export Format:"));
        JComboBox<String> formatCombo = new JComboBox<>(new String[]{"PDF", "Excel", "HTML", "Word"});
        JButton generateBtn = new JButton("Generate Report");
        JButton previewBtn = new JButton("Preview");
        JButton saveTemplateBtn = new JButton("Save Template");

        formatPanel.add(formatCombo);
        formatPanel.add(generateBtn);
        formatPanel.add(previewBtn);
        formatPanel.add(saveTemplateBtn);

        // Recent reports
        DefaultListModel<String> recentReports = new DefaultListModel<>();
        recentReports.addElement("Weekly Status Report - Nov 10, 2024");
        recentReports.addElement("Team Performance - Nov 3, 2024");
        recentReports.addElement("Financial Q3 Report - Oct 27, 2024");

        JList<String> recentList = new JList<>(recentReports);
        JScrollPane recentScroll = new JScrollPane(recentList);
        recentScroll.setBorder(BorderFactory.createTitledBorder("Recent Reports"));

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        contentPanel.add(reportOptions);
        contentPanel.add(recentScroll);

        panel.add(new JLabel("Reports Dashboard", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        panel.add(formatPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== CODER DASHBOARD ====================
    private JPanel createCoderDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("CODER_DASHBOARD");

        JPanel header = createHeaderPanel("Coder Dashboard", "coder_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("📋 My Tasks", createCoderTasksPanel());
        tabbedPane.addTab("💻 Code Work", createCodeWorkPanel());
        tabbedPane.addTab("📤 Upload Work", createCoderUploadPanel());
        tabbedPane.addTab("💪 My Skills", createCoderSkillsPanel());
        tabbedPane.addTab("📊 Performance", createCoderPerformancePanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCoderTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Task table
        String[] columns = {"Task ID", "Description", "Priority", "Deadline", "Status"};
        Object[][] data = {
                {"T001", "Fix login bug", "High", "Today", "In Progress"},
                {"T002", "Add user profile", "Medium", "Tomorrow", "Assigned"},
                {"T003", "Optimize queries", "Low", "Next Week", "Completed"}
        };
        JTable taskTable = new JTable(data, columns);

        // Task actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton startBtn = new JButton("Start Task");
        JButton completeBtn = new JButton("Mark Complete");
        JButton requestHelpBtn = new JButton("Request Help");
        actionPanel.add(startBtn);
        actionPanel.add(completeBtn);
        actionPanel.add(requestHelpBtn);

        panel.add(new JLabel("My Tasks", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCodeWorkPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Code editor simulation
        JTextArea codeArea = new JTextArea(20, 50);
        codeArea.setText("// Write your code here\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello World!\");\n    }\n}");
        codeArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        // Editor tools
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton runBtn = new JButton("Run Code");
        JButton debugBtn = new JButton("Debug");
        JButton formatBtn = new JButton("Format");
        JComboBox<String> langCombo = new JComboBox<>(new String[]{"Java", "Python", "JavaScript", "C++"});

        toolPanel.add(new JLabel("Language:"));
        toolPanel.add(langCombo);
        toolPanel.add(runBtn);
        toolPanel.add(debugBtn);
        toolPanel.add(formatBtn);

        panel.add(new JLabel("Code Work", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(codeArea), BorderLayout.CENTER);
        panel.add(toolPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCoderUploadPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel uploadPanel = new JPanel(new GridLayout(4, 1, 10, 10));

        // File selection
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField fileField = new JTextField(30);
        JButton browseBtn = new JButton("Browse...");
        filePanel.add(new JLabel("Select File:"));
        filePanel.add(fileField);
        filePanel.add(browseBtn);

        // Task selection
        JPanel taskPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> taskCombo = new JComboBox<>(new String[]{"T001 - Fix login bug", "T002 - Add user profile"});
        taskPanel.add(new JLabel("For Task:"));
        taskPanel.add(taskCombo);

        // Description
        JPanel descPanel = new JPanel(new BorderLayout(5, 5));
        descPanel.add(new JLabel("Description:"), BorderLayout.NORTH);
        descPanel.add(new JScrollPane(new JTextArea(3, 40)), BorderLayout.CENTER);

        // Upload button
        JButton uploadBtn = new JButton("📤 Upload Work");
        uploadBtn.setFont(new Font("Arial", Font.BOLD, 14));

        uploadPanel.add(filePanel);
        uploadPanel.add(taskPanel);
        uploadPanel.add(descPanel);
        uploadPanel.add(uploadBtn);

        panel.add(new JLabel("Upload Your Work", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(uploadPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCoderSkillsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel skillsPanel = new JPanel(new GridLayout(4, 2, 15, 15));

        // Skill progress bars
        String[] skills = {"Java", "Python", "JavaScript", "SQL", "Git", "Spring Boot", "React", "Docker"};
        int[] skillLevels = {90, 80, 70, 85, 75, 65, 60, 55};

        for (int i = 0; i < skills.length; i++) {
            JPanel skillPanel = new JPanel(new BorderLayout(5, 5));
            skillPanel.add(new JLabel(skills[i]), BorderLayout.WEST);
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(skillLevels[i]);
            progressBar.setString(skillLevels[i] + "%");
            progressBar.setStringPainted(true);
            skillPanel.add(progressBar, BorderLayout.CENTER);
            skillsPanel.add(skillPanel);
        }

        // Add skill button
        JButton addSkillBtn = new JButton("+ Add New Skill");

        panel.add(new JLabel("My Skills", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(skillsPanel), BorderLayout.CENTER);
        panel.add(addSkillBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCoderPerformancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel metricsPanel = new JPanel(new GridLayout(3, 2, 20, 20));

        // Performance metrics
        String[] metrics = {"Tasks Completed", "Code Quality", "On-time Delivery", "Peer Reviews", "Bugs Fixed", "Learning Progress"};
        String[] values = {"42/50", "A+", "95%", "4.8/5", "127", "+15% this month"};

        for (int i = 0; i < metrics.length; i++) {
            JPanel metricPanel = new JPanel(new BorderLayout());
            JLabel metricLabel = new JLabel(metrics[i], SwingConstants.CENTER);
            metricLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            JLabel valueLabel = new JLabel(values[i], SwingConstants.CENTER);
            valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
            valueLabel.setForeground(Color.BLUE);

            metricPanel.add(metricLabel, BorderLayout.NORTH);
            metricPanel.add(valueLabel, BorderLayout.CENTER);
            metricPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            metricsPanel.add(metricPanel);
        }

        // Performance chart placeholder
        JPanel chartPanel = new JPanel();
        chartPanel.setBorder(BorderFactory.createTitledBorder("Performance Trend"));
        chartPanel.add(new JLabel("📈 Performance Chart Here"));

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        mainPanel.add(metricsPanel);
        mainPanel.add(chartPanel);

        panel.add(new JLabel("My Performance", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(mainPanel, BorderLayout.CENTER);

        return panel;
    }

    // ==================== QA ENGINEER DASHBOARD ====================
    private JPanel createQADashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("QA_DASHBOARD");

        JPanel header = createHeaderPanel("QA Engineer Dashboard", "qa_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("🐛 Bug Reports", createQABugReportsPanel());
        tabbedPane.addTab("✅ Test Cases", createQATestCasesPanel());
        tabbedPane.addTab("📊 Test Results", createQATestResultsPanel());
        tabbedPane.addTab("⚙ QA Settings", createQASettingsPanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createQABugReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Bug reports table
        String[] columns = {"Bug ID", "Severity", "Status", "Assigned To", "Date"};
        Object[][] data = {
                {"BUG001", "Critical", "Open", "Dev Team", "Today"},
                {"BUG002", "High", "In Progress", "John", "Yesterday"},
                {"BUG003", "Medium", "Resolved", "Sarah", "2 days ago"}
        };
        JTable bugTable = new JTable(data, columns);

        // Bug actions
        JPanel actionPanel = new JPanel();
        actionPanel.add(new JButton("Report Bug"));
        actionPanel.add(new JButton("Assign"));
        actionPanel.add(new JButton("Mark Resolved"));

        panel.add(new JScrollPane(bugTable), BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createQATestCasesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Test cases list
        DefaultListModel<String> testCaseModel = new DefaultListModel<>();
        testCaseModel.addElement("✓ Login functionality");
        testCaseModel.addElement("✓ User registration");
        testCaseModel.addElement("☐ Payment processing");
        testCaseModel.addElement("☐ Search feature");

        JList<String> testCaseList = new JList<>(testCaseModel);

        // Test case controls
        JPanel controlPanel = new JPanel();
        controlPanel.add(new JButton("Add Test Case"));
        controlPanel.add(new JButton("Run Selected"));
        controlPanel.add(new JButton("Edit"));

        panel.add(new JScrollPane(testCaseList), BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createQATestResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Results table
        String[] columns = {"Test", "Result", "Date", "Tester"};
        Object[][] data = {
                {"Login Test", "PASS", "Today", "Alice"},
                {"Payment Test", "FAIL", "Today", "Bob"},
                {"Search Test", "PASS", "Yesterday", "Alice"}
        };
        JTable resultsTable = new JTable(data, columns);

        // Results summary
        JLabel summary = new JLabel("Summary: 8 Passed, 2 Failed, 1 Pending");

        panel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        panel.add(summary, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createQASettingsPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        // Settings options
        panel.add(new JCheckBox("Auto-report bugs"));
        panel.add(new JCheckBox("Email notifications"));
        panel.add(new JCheckBox("Detailed logging"));

        JPanel envPanel = new JPanel(new FlowLayout());
        envPanel.add(new JLabel("Environment:"));
        envPanel.add(new JComboBox<>(new String[]{"Development", "Staging", "Production"}));

        panel.add(envPanel);
        panel.add(new JButton("Save Settings"));

        return panel;
    }

    // ==================== OTHER DASHBOARDS ====================
    private JPanel createBackendEngineerDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("BACKEND_DASHBOARD");

        JPanel header = createHeaderPanel("Backend Engineer Dashboard", "backend_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("📋 API Tasks", createBackendTasksPanel());
        tabbedPane.addTab("💻 Database", createDatabasePanel());
        tabbedPane.addTab("⚙ Server Config", createServerConfigPanel());
        tabbedPane.addTab("📊 Performance", createBackendPerformancePanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBackendTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"API Endpoint", "Method", "Status", "Priority", "Assigned"};
        Object[][] data = {
                {"/api/users", "GET", "Completed", "High", "You"},
                {"/api/auth", "POST", "In Progress", "High", "You"},
                {"/api/products", "GET", "Pending", "Medium", "Team"},
                {"/api/orders", "POST", "Testing", "High", "You"}
        };
        JTable taskTable = new JTable(data, columns);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDatabasePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea dbArea = new JTextArea(15, 50);
        dbArea.setText("Database Connection Status: ✅ Connected\n\n" +
                "Active Connections: 12\n" +
                "Query Performance: 95ms average\n" +
                "Database Size: 2.4 GB\n" +
                "Backup Status: Last backup 2 hours ago");
        dbArea.setEditable(false);

        panel.add(new JScrollPane(dbArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createServerConfigPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Server IP:"));
        panel.add(new JTextField("192.168.1.100"));

        panel.add(new JLabel("Port:"));
        panel.add(new JTextField("8080"));

        panel.add(new JLabel("Max Connections:"));
        panel.add(new JTextField("1000"));

        panel.add(new JLabel("SSL Enabled:"));
        panel.add(new JCheckBox("Yes", true));

        return panel;
    }

    private JPanel createBackendPerformancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel metricsLabel = new JLabel(
                "<html><div style='text-align: center;'>" +
                        "<h3>Performance Metrics</h3>" +
                        "<p>Response Time: 85ms</p>" +
                        "<p>Uptime: 99.9%</p>" +
                        "<p>Error Rate: 0.2%</p>" +
                        "<p>Throughput: 1200 req/sec</p>" +
                        "</div></html>"
        );
        metricsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(metricsLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFrontendEngineerDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("FRONTEND_DASHBOARD");

        JPanel header = createHeaderPanel("Frontend Engineer Dashboard", "frontend_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("🎨 UI Tasks", createFrontendTasksPanel());
        tabbedPane.addTab("📱 Responsive", createResponsivePanel());
        tabbedPane.addTab("🎯 Components", createComponentsPanel());
        tabbedPane.addTab("⚡ Performance", createFrontendPerformancePanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFrontendTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Component", "Framework", "Status", "Browser Support"};
        Object[][] data = {
                {"Login Form", "React", "Completed", "Chrome, Firefox"},
                {"Dashboard", "Vue.js", "In Progress", "All"},
                {"Navigation", "React", "Pending", "Chrome"},
                {"Profile Page", "Angular", "Testing", "All"}
        };
        JTable taskTable = new JTable(data, columns);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createResponsivePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea responsiveArea = new JTextArea(10, 40);
        responsiveArea.setText("Responsive Breakpoints:\n\n" +
                "• Mobile: < 768px\n" +
                "• Tablet: 768px - 1024px\n" +
                "• Desktop: > 1024px\n\n" +
                "Supported Devices:\n" +
                "✓ iPhone/iPad\n" +
                "✓ Android\n" +
                "✓ Windows/Mac");
        responsiveArea.setEditable(false);

        panel.add(new JScrollPane(responsiveArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createComponentsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] components = {"Button", "Input", "Modal", "Dropdown", "Table", "Card"};
        for (String comp : components) {
            JCheckBox checkBox = new JCheckBox(comp + " Component");
            checkBox.setSelected(true);
            panel.add(checkBox);
        }

        return panel;
    }

    private JPanel createFrontendPerformancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel metricsLabel = new JLabel(
                "<html><div style='text-align: center;'>" +
                        "<h3>Frontend Performance</h3>" +
                        "<p>Load Time: 1.2s</p>" +
                        "<p>First Paint: 0.8s</p>" +
                        "<p>Bundle Size: 450KB</p>" +
                        "<p>Lighthouse Score: 92</p>" +
                        "</div></html>"
        );
        metricsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(metricsLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUIDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBg);
        panel.setName("UI_DASHBOARD");

        JPanel header = createHeaderPanel("UI/UX Designer Dashboard", "ui_icon.png");

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("🎨 Designs", createDesignsPanel());
        tabbedPane.addTab("📐 Wireframes", createWireframesPanel());
        tabbedPane.addTab("🎯 Prototypes", createPrototypesPanel());
        tabbedPane.addTab("🌈 Style Guide", createStyleGuidePanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDesignsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultListModel<String> designModel = new DefaultListModel<>();
        designModel.addElement("✓ Login Page Design");
        designModel.addElement("✓ Dashboard Layout");
        designModel.addElement("☐ Profile Page Redesign");
        designModel.addElement("☐ Mobile App UI");

        JList<String> designList = new JList<>(designModel);
        panel.add(new JScrollPane(designList), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createWireframesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea wireframeArea = new JTextArea(10, 40);
        wireframeArea.setText("Wireframe Projects:\n\n" +
                "1. E-commerce Flow\n" +
                "   - Homepage\n" +
                "   - Product Listing\n" +
                "   - Cart & Checkout\n\n" +
                "2. Admin Dashboard\n" +
                "   - Overview\n" +
                "   - User Management\n" +
                "   - Analytics");
        wireframeArea.setEditable(false);

        panel.add(new JScrollPane(wireframeArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPrototypesPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] prototypes = {"Web App", "Mobile App", "Admin Panel", "Landing Page"};
        for (String proto : prototypes) {
            JButton btn = new JButton(proto + " Prototype");
            panel.add(btn);
        }

        return panel;
    }

    private JPanel createStyleGuidePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea styleArea = new JTextArea(12, 40);
        styleArea.setText("Style Guide v1.0\n\n" +
                "Primary Colors:\n" +
                "• #2980B9 (Primary)\n" +
                "• #3498DB (Secondary)\n\n" +
                "Typography:\n" +
                "• Heading: Segoe UI, 24px\n" +
                "• Body: Segoe UI, 14px\n\n" +
                "Spacing:\n" +
                "• Padding: 16px\n" +
                "• Margin: 8px");
        styleArea.setEditable(false);

        panel.add(new JScrollPane(styleArea), BorderLayout.CENTER);
        return panel;
    }

    // ==================== HELPER METHODS ====================
    private JPanel createHeaderPanel(String title, String iconName) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(primaryColor);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // Left side: Title and user info
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setBackground(primaryColor);

        // Icon
        JLabel iconLabel = new JLabel(getIconForRole(currentRole));
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconLabel.setForeground(Color.WHITE);

        // Title and user info
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setBackground(primaryColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Welcome, " + (currentUsername != null ? currentUsername : currentUserID) +
                " | " + currentRole + " | " + getCurrentDateTime());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(220, 220, 220));

        textPanel.add(titleLabel);
        textPanel.add(userLabel);

        leftPanel.add(iconLabel);
        leftPanel.add(textPanel);

        // Right side: Quick actions and logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setBackground(primaryColor);

        // Notification button
        JButton notificationBtn = createIconButton("🔔", secondaryColor, "Notifications");
        notificationBtn.addActionListener(e -> showNotifications());

        // Settings button
        JButton settingsBtn = createIconButton("⚙", warningColor, "Settings");
        settingsBtn.addActionListener(e -> showSettings());

        // Logout button
        JButton logoutBtn = createStyledButton("🚪 Logout", dangerColor, 120, 35);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                logActivity(currentUserID, "LOGOUT", "User logged out");
                showLoginScreen();
            }
        });

        rightPanel.add(notificationBtn);
        rightPanel.add(settingsBtn);
        rightPanel.add(logoutBtn);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private String getIconForRole(String role) {
        if (role == null) return "👤";
        switch (role) {
            case "Admin": return "👑";
            case "Client": return "💼";
            case "Project Manager": return "📋";
            case "Coder": return "💻";
            case "QA Engineer": return "✅";
            case "Backend Engineer": return "⚙";
            case "Frontend Engineer": return "🎨";
            case "UI/UX Designer": return "🎯";
            default: return "👤";
        }
    }
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
        return sdf.format(new Date());
    }

    private JButton createIconButton(String icon, Color bgColor, String tooltip) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JButton createStyledButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(25, bgColor.darker()));
        button.setPreferredSize(new Dimension(width, height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(250, 48));
        button.setBackground(new Color(52, 73, 94));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 110), 1),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(secondaryColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(secondaryColor.darker(), 1),
                        BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(52, 73, 94));
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(70, 90, 110), 1),
                        BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
            }
        });

        return button;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        styleTextField(field);
        return field;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new RoundedBorder(20, secondaryColor));
        field.setBackground(new Color(249, 249, 249));
        field.setForeground(darkColor);
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        styleTextField(field);
        return field;
    }

    private JLabel createStyledLabel(String text, boolean whiteText) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(whiteText ? Color.WHITE : darkColor);
        return label;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setBorder(new RoundedBorder(20, secondaryColor));
        combo.setForeground(darkColor);
    }

    private JPanel createProjectCard(String id, String title, String description, String status,
                                     String progress, String manager, String client,
                                     String startDate, String endDate) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(350, 220));

        // Status indicator
        Color statusColor;
        switch (status) {
            case "In Progress": statusColor = accentColor; break;
            case "Completed": statusColor = primaryColor; break;
            case "Planning": statusColor = warningColor; break;
            case "On Hold": statusColor = dangerColor; break;
            default: statusColor = infoColor;
        }

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(darkColor);

        JLabel statusLabel = new JLabel("● " + status);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(statusColor);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.EAST);

        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        infoPanel.setBackground(Color.WHITE);

        infoPanel.add(createInfoRow("📋 ID:", id));
        infoPanel.add(createInfoRow("👨‍💼 Manager:", manager));
        infoPanel.add(createInfoRow("👤 Client:", client));
        infoPanel.add(createInfoRow("📅 Timeline:", startDate + " - " + endDate));

        // Progress bar
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(Color.WHITE);

        JLabel progressLabel = new JLabel("Progress: " + progress);
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(Integer.parseInt(progress.replace("%", "")));
        progressBar.setString(progress);
        progressBar.setStringPainted(true);
        progressBar.setForeground(statusColor);
        progressBar.setBackground(new Color(240, 240, 240));

        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        infoPanel.add(progressPanel);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton viewBtn = createStyledButton("View Details", secondaryColor, 120, 32);
        viewBtn.addActionListener(e -> showProjectDetails(id, title));

        JButton tasksBtn = createStyledButton("Tasks", primaryColor, 80, 32);
        tasksBtn.addActionListener(e -> showProjectTasks(id));

        buttonPanel.add(viewBtn);
        buttonPanel.add(tasksBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelLbl.setForeground(new Color(100, 100, 100));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        valueLbl.setForeground(darkColor);

        row.add(labelLbl, BorderLayout.WEST);
        row.add(valueLbl, BorderLayout.CENTER);

        return row;
    }

    private JPanel createStatCard(String title, Object value, String change, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(100, 100, 100));

        JLabel valueLabel = new JLabel(value.toString());
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        JLabel changeLabel = new JLabel(change);
        changeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        changeLabel.setForeground(change.startsWith("+") ? accentColor :
                change.startsWith("-") ? dangerColor :
                        new Color(100, 100, 100));

        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setBackground(Color.WHITE);
        valuePanel.add(valueLabel, BorderLayout.WEST);
        valuePanel.add(changeLabel, BorderLayout.EAST);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private Map<String, Object[]> getSystemStatistics() {
        Map<String, Object[]> stats = new LinkedHashMap<>();

        if (connection != null) {
            try {
                // Total Users
                PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM USERS");
                ResultSet rs = stmt.executeQuery();
                rs.next();
                stats.put("Total Users", new Object[]{rs.getInt(1), "+5%"});

                // Active Projects
                stmt = connection.prepareStatement("SELECT COUNT(*) FROM PROJECTS WHERE Status = 'In Progress'");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Active Projects", new Object[]{rs.getInt(1), "+2"});

                // Completed Tasks
                stmt = connection.prepareStatement("SELECT COUNT(*) FROM TASKS WHERE Status = 'Completed'");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Completed Tasks", new Object[]{rs.getInt(1), "+12%"});

                // Pending Tasks
                stmt = connection.prepareStatement("SELECT COUNT(*) FROM TASKS WHERE Status = 'Pending'");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Pending Tasks", new Object[]{rs.getInt(1), "-3"});

                // Total Bugs
                stmt = connection.prepareStatement("SELECT COUNT(*) FROM BUG_REPORTS");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Total Bugs", new Object[]{rs.getInt(1), "+2"});

                // Active Teams
                stmt = connection.prepareStatement("SELECT COUNT(DISTINCT ProjectID) FROM PROJECT_TEAM");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Active Teams", new Object[]{rs.getInt(1), "0%"});

                // Messages Today
                stmt = connection.prepareStatement("SELECT COUNT(*) FROM MESSAGES WHERE CONVERT(DATE, SentAt) = CONVERT(DATE, GETDATE())");
                rs = stmt.executeQuery();
                rs.next();
                stats.put("Messages Today", new Object[]{rs.getInt(1), "+8"});

                // System Uptime
                stats.put("System Uptime", new Object[]{"99.8%", "0.1%"});

            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // Demo data
            stats.put("Total Users", new Object[]{25, "+5%"});
            stats.put("Active Projects", new Object[]{3, "+2"});
            stats.put("Completed Tasks", new Object[]{12, "+12%"});
            stats.put("Pending Tasks", new Object[]{8, "-3"});
            stats.put("Total Bugs", new Object[]{9, "+2"});
            stats.put("Active Teams", new Object[]{3, "0%"});
            stats.put("Messages Today", new Object[]{15, "+8"});
            stats.put("System Uptime", new Object[]{"99.8%", "0.1%"});
        }

        return stats;
    }

    private JTable createActivitiesTable() {
        String[] columns = {"Time", "User", "Activity", "Details"};
        Object[][] data = getRecentActivities();

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        styleTable(table);
        table.setRowHeight(35);

        return table;
    }

    private Object[][] getRecentActivities() {
        List<Object[]> activities = new ArrayList<>();

        if (connection != null) {
            try {
                String query = "SELECT TOP 10 a.LoggedAt, u.Username, a.ActivityType, a.Description " +
                        "FROM ACTIVITY_LOGS a " +
                        "JOIN USERS u ON a.UserID = u.UserID " +
                        "ORDER BY a.LoggedAt DESC";

                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

                while (rs.next()) {
                    activities.add(new Object[]{
                            sdf.format(rs.getTimestamp("LoggedAt")),
                            rs.getString("Username"),
                            rs.getString("ActivityType"),
                            rs.getString("Description")
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // If no data or error, use demo data
        if (activities.isEmpty()) {
            activities.add(new Object[]{"10:30", "admin_john", "LOGIN", "User logged into system"});
            activities.add(new Object[]{"09:45", "pm_david", "TASK_CREATE", "Created new task TASK004"});
            activities.add(new Object[]{"09:15", "coder_alex", "WORK_UPLOAD", "Uploaded code for authentication"});
            activities.add(new Object[]{"Yesterday", "qa_lucas", "BUG_REPORT", "Reported login bug"});
            activities.add(new Object[]{"Yesterday", "client_mike", "PROJECT_VIEW", "Viewed project details"});
        }

        return activities.toArray(new Object[0][]);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(secondaryColor);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 230));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
    }

    private JPanel createQuickStatPanel(String title, String[] labels, int[] values, Color[] colors) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(darkColor);

        JPanel statsPanel = new JPanel(new GridLayout(labels.length, 1, 8, 8));
        statsPanel.setBackground(Color.WHITE);

        for (int i = 0; i < labels.length; i++) {
            JPanel statRow = new JPanel(new BorderLayout());
            statRow.setBackground(Color.WHITE);

            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setForeground(colors[i]);

            JLabel value = new JLabel(String.valueOf(values[i]));
            value.setFont(new Font("Segoe UI", Font.BOLD, 14));
            value.setForeground(darkColor);

            statRow.add(label, BorderLayout.WEST);
            statRow.add(value, BorderLayout.EAST);
            statsPanel.add(statRow);
        }

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }
    // ==================== USER REGISTRATION ====================
    public boolean registerUser(String username, String password, String email, String role) {
        if (connection == null) {
            showErrorDialog("Database connection not available. Please connect to database first.");
            return false;
        }

        try {
            // Pehle check karo ki username ya email already exists to nahi
            if (isUserExists(username, email)) {
                showErrorDialog("Username or Email already exists!");
                return false;
            }

            // RoleID get karo based on role name
            String roleId = getRoleIdByName(role);
            if (roleId == null) {
                showErrorDialog("Invalid role selected!");
                return false;
            }

            // Generate unique UserID
            String userId = generateUserId(role);

            // Insert query
            String query = "INSERT INTO USERS (UserID, Username, Password, Email, RoleID, IsActive, CreatedAt) " +
                    "VALUES (?, ?, ?, ?, ?, 1, GETDATE())";

            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, userId);
            stmt.setString(2, username);
            stmt.setString(3, password); // In production, encrypt password!
            stmt.setString(4, email);
            stmt.setString(5, roleId);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                logActivity(userId, "REGISTRATION", "New user registered: " + username);
                showErrorDialog("Registration successful! Your UserID: " + userId);
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorDialog("Registration failed: " + e.getMessage());
        }
        return false;
    }

    // Check if user already exists
    private boolean isUserExists(String username, String email) throws SQLException {
        String query = "SELECT COUNT(*) as count FROM USERS WHERE Username = ? OR Email = ?";
        PreparedStatement stmt = connection.prepareStatement(query);
        stmt.setString(1, username);
        stmt.setString(2, email);

        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("count") > 0;
        }
        return false;
    }

    // Get RoleID from RoleName
    private String getRoleIdByName(String roleName) throws SQLException {
        String query = "SELECT RoleID FROM ROLES WHERE RoleName = ?";
        PreparedStatement stmt = connection.prepareStatement(query);
        stmt.setString(1, roleName);

        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getString("RoleID");
        }
        return null;
    }

    // Generate unique UserID based on role
    private String generateUserId(String role) throws SQLException {
        String prefix = "";

        switch(role) {
            case "Admin": prefix = "ADM"; break;
            case "Client": prefix = "CLT"; break;
            case "Project Manager": prefix = "PM"; break;
            case "Coder": prefix = "CDR"; break;
            case "QA Engineer": prefix = "QA"; break;
            case "Backend Engineer": prefix = "BE"; break;
            case "Frontend Engineer": prefix = "FE"; break;
            case "UI/UX Designer": prefix = "UX"; break;
            default: prefix = "USR";
        }

        // Get latest sequence number for this role
        String query = "SELECT COUNT(*) as count FROM USERS u " +
                "JOIN ROLES r ON u.RoleID = r.RoleID " +
                "WHERE r.RoleName = ?";

        PreparedStatement stmt = connection.prepareStatement(query);
        stmt.setString(1, role);
        ResultSet rs = stmt.executeQuery();

        int count = 1;
        if (rs.next()) {
            count = rs.getInt("count") + 1;
        }

        // Format: Prefix + 3 digit number (e.g., ADM001, CLT023)
        return prefix + String.format("%03d", count);
    }
    private Object[][] getUsersData() {
        List<Object[]> users = new ArrayList<>();

        if (connection != null) {
            try {
                String query = "SELECT u.UserID, u.Username, u.Email, r.RoleName, " +
                        "CASE WHEN u.IsActive = 1 THEN 'Active' ELSE 'Inactive' END as Status, " +
                        "CONVERT(VARCHAR, u.CreatedAt, 106) as CreatedDate " +
                        "FROM USERS u " +
                        "JOIN ROLES r ON u.RoleID = r.RoleID " +
                        "ORDER BY u.CreatedAt DESC";

                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    users.add(new Object[]{
                            rs.getString("UserID"),
                            rs.getString("Username"),
                            rs.getString("Email"),
                            rs.getString("RoleName"),
                            rs.getString("Status"),
                            rs.getString("CreatedDate")
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Demo data if no database
        if (users.isEmpty()) {
            users.add(new Object[]{"ADM001", "admin_john", "john@devsync.com", "Admin", "Active", "01 Jan 2024"});
            users.add(new Object[]{"CLT001", "client_mike", "mike@techcorp.com", "Client", "Active", "15 Jan 2024"});
            users.add(new Object[]{"PM001", "pm_david", "david@devsync.com", "Project Manager", "Active", "20 Jan 2024"});
            users.add(new Object[]{"CDR001", "coder_alex", "alex@devsync.com", "Coder", "Active", "25 Jan 2024"});
            users.add(new Object[]{"QA001", "qa_lucas", "lucas@devsync.com", "QA Engineer", "Active", "28 Jan 2024"});
            users.add(new Object[]{"BE001", "backend_jack", "jack@devsync.com", "Backend Engineer", "Active", "01 Feb 2024"});
            users.add(new Object[]{"FE001", "frontend_noah", "noah@devsync.com", "Frontend Engineer", "Active", "05 Feb 2024"});
            users.add(new Object[]{"UX001", "ux_benjamin", "benjamin@devsync.com", "UI/UX Designer", "Active", "10 Feb 2024"});
        }

        return users.toArray(new Object[0][]);
    }

    private List<Map<String, String>> getProjectsData() {
        List<Map<String, String>> projects = new ArrayList<>();

        if (connection != null) {
            try {
                String query = "SELECT p.ProjectID, p.ProjectName, p.Description, p.Status, " +
                        "u.Username as ManagerName, c.Username as ClientName, " +
                        "CONVERT(VARCHAR, p.StartDate, 106) as StartDate, " +
                        "CONVERT(VARCHAR, p.EndDate, 106) as EndDate " +
                        "FROM PROJECTS p " +
                        "LEFT JOIN USERS u ON p.ManagerID = u.UserID " +
                        "LEFT JOIN USERS c ON p.ClientID = c.UserID " +
                        "ORDER BY p.CreatedAt DESC";

                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Map<String, String> project = new HashMap<>();
                    project.put("id", rs.getString("ProjectID"));
                    project.put("name", rs.getString("ProjectName"));
                    project.put("description", rs.getString("Description"));
                    project.put("status", rs.getString("Status"));
                    project.put("progress", getProjectProgress(rs.getString("ProjectID")));
                    project.put("manager", rs.getString("ManagerName"));
                    project.put("client", rs.getString("ClientName"));
                    project.put("startDate", rs.getString("StartDate"));
                    project.put("endDate", rs.getString("EndDate"));
                    projects.add(project);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Demo data
        if (projects.isEmpty()) {
            Map<String, String> proj1 = new HashMap<>();
            proj1.put("id", "PROJ001");
            proj1.put("name", "E-Commerce Platform");
            proj1.put("description", "Online shopping platform development");
            proj1.put("status", "In Progress");
            proj1.put("progress", "75%");
            proj1.put("manager", "pm_david");
            proj1.put("client", "client_mike");
            proj1.put("startDate", "15 Jan 2024");
            proj1.put("endDate", "30 Jun 2024");
            projects.add(proj1);

            Map<String, String> proj2 = new HashMap<>();
            proj2.put("id", "PROJ002");
            proj2.put("name", "Mobile Banking App");
            proj2.put("description", "Secure mobile banking application");
            proj2.put("status", "In Progress");
            proj2.put("progress", "60%");
            proj2.put("manager", "pm_lisa");
            proj2.put("client", "client_emma");
            proj2.put("startDate", "01 Feb 2024");
            proj2.put("endDate", "31 Aug 2024");
            projects.add(proj2);

            Map<String, String> proj3 = new HashMap<>();
            proj3.put("id", "PROJ003");
            proj3.put("name", "Healthcare System");
            proj3.put("description", "Healthcare management platform");
            proj3.put("status", "Planning");
            proj3.put("progress", "25%");
            proj3.put("manager", "pm_robert");
            proj3.put("client", "client_ali");
            proj3.put("startDate", "01 Mar 2024");
            proj3.put("endDate", "30 Sep 2024");
            projects.add(proj3);
        }

        return projects;
    }

    private String getProjectProgress(String projectId) {
        if (connection != null) {
            try {
                String query = "SELECT AVG(Progress) as AvgProgress FROM TASKS WHERE ProjectID = ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, projectId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int progress = rs.getInt("AvgProgress");
                    return progress + "%";
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return "50%";
    }

    private Object[][] getTasksData() {
        List<Object[]> tasks = new ArrayList<>();

        if (connection != null) {
            try {
                String query = "SELECT t.TaskID, p.ProjectName, t.TaskTitle, " +
                        "u.Username as AssignedTo, t.Status, t.Priority, " +
                        "t.Progress, CONVERT(VARCHAR, t.DueDate, 106) as DueDate " +
                        "FROM TASKS t " +
                        "JOIN PROJECTS p ON t.ProjectID = p.ProjectID " +
                        "LEFT JOIN USERS u ON t.AssignedTo = u.UserID " +
                        "ORDER BY t.Priority DESC, t.DueDate ASC";

                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    tasks.add(new Object[]{
                            rs.getString("TaskID"),
                            rs.getString("ProjectName"),
                            rs.getString("TaskTitle"),
                            rs.getString("AssignedTo"),
                            rs.getString("Status"),
                            rs.getString("Priority"),
                            rs.getInt("Progress"),
                            rs.getString("DueDate"),
                            "Actions"
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Demo data
        if (tasks.isEmpty()) {
            tasks.add(new Object[]{"TASK001", "E-Commerce Platform", "Design Database Schema", "arch_sam", "Completed", "High", 100, "10 Feb 2024", "Actions"});
            tasks.add(new Object[]{"TASK002", "E-Commerce Platform", "Develop Authentication", "backend_jack", "In Progress", "High", 75, "15 Mar 2024", "Actions"});
            tasks.add(new Object[]{"TASK003", "E-Commerce Platform", "Create Product UI", "frontend_noah", "In Progress", "Medium", 60, "20 Mar 2024", "Actions"});
            tasks.add(new Object[]{"TASK004", "E-Commerce Platform", "Shopping Cart", "coder_alex", "Pending", "Medium", 0, "31 Mar 2024", "Actions"});
            tasks.add(new Object[]{"TASK005", "Mobile Banking App", "Mobile App UI", "ux_benjamin", "Completed", "High", 100, "28 Feb 2024", "Actions"});
            tasks.add(new Object[]{"TASK006", "Mobile Banking App", "Backend APIs", "backend_jack", "In Progress", "High", 80, "15 Apr 2024", "Actions"});
        }

        return tasks.toArray(new Object[0][]);
    }

    private List<Map<String, String>> getClientProjects() {
        List<Map<String, String>> projects = new ArrayList<>();

        if (connection != null && currentUserID != null) {
            try {
                String query = "SELECT p.ProjectID, p.ProjectName, p.Description, p.Status, " +
                        "u.Username as ManagerName, " +
                        "CONVERT(VARCHAR, p.StartDate, 106) as StartDate, " +
                        "CONVERT(VARCHAR, p.EndDate, 106) as EndDate " +
                        "FROM PROJECTS p " +
                        "LEFT JOIN USERS u ON p.ManagerID = u.UserID " +
                        "WHERE p.ClientID = ? " +
                        "ORDER BY p.CreatedAt DESC";

                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, currentUserID);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Map<String, String> project = new HashMap<>();
                    project.put("id", rs.getString("ProjectID"));
                    project.put("name", rs.getString("ProjectName"));
                    project.put("description", rs.getString("Description"));
                    project.put("status", rs.getString("Status"));
                    project.put("progress", getProjectProgress(rs.getString("ProjectID")));
                    project.put("manager", rs.getString("ManagerName"));
                    project.put("startDate", rs.getString("StartDate"));
                    project.put("endDate", rs.getString("EndDate"));
                    projects.add(project);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Demo data for client
        if (projects.isEmpty() && currentUserID != null && currentUserID.startsWith("CLT")) {
            Map<String, String> proj1 = new HashMap<>();
            proj1.put("id", "PROJ001");
            proj1.put("name", "E-Commerce Platform");
            proj1.put("description", "Online shopping platform development");
            proj1.put("status", "In Progress");
            proj1.put("progress", "75%");
            proj1.put("manager", "pm_david");
            proj1.put("startDate", "15 Jan 2024");
            proj1.put("endDate", "30 Jun 2024");
            projects.add(proj1);

            Map<String, String> proj2 = new HashMap<>();
            proj2.put("id", "PROJ004");
            proj2.put("name", "Social Media Analytics");
            proj2.put("description", "Social media trend analysis platform");
            proj2.put("status", "Completed");
            proj2.put("progress", "100%");
            proj2.put("manager", "pm_david");
            proj2.put("startDate", "01 Nov 2023");
            proj2.put("endDate", "28 Feb 2024");
            projects.add(proj2);
        }

        return projects;
    }

    private String generateReportPreview() {
        return """
               ====================================
               DEV SYNC PORTAL - SYSTEM REPORT
               ====================================
               Generated: """ + new SimpleDateFormat("dd MMM yyyy HH:mm").format(new Date()) + """
               
               📊 SYSTEM OVERVIEW
               ------------------
               • Total Users: 25
               • Active Projects: 3
               • Completed Tasks: 12
               • Pending Tasks: 8
               • System Uptime: 99.8%
               
               🏗️ PROJECT STATUS
               -----------------
               E-Commerce Platform
                 - Status: In Progress (75%)
                 - Tasks: 4/6 completed
                 - Team: 8 members
                 - Budget: $45,000/$50,000
               
               Mobile Banking App
                 - Status: In Progress (60%)
                 - Tasks: 2/5 completed
                 - Team: 8 members
                 - Budget: $30,000/$40,000
               
               Healthcare System
                 - Status: Planning (25%)
                 - Tasks: 0/3 completed
                 - Team: 6 members
                 - Budget: $5,000/$60,000
               
               🐛 QUALITY METRICS
               ------------------
               • Total Bugs Reported: 9
               • Critical Bugs: 1
               • High Priority: 3
               • Medium Priority: 5
               • Bug Resolution Rate: 78%
               
               📈 PERFORMANCE INDICATORS
               -------------------------
               • Task Completion Rate: 65%
               • On-time Delivery: 72%
               • Client Satisfaction: 88%
               • Team Productivity: 85%
               
               ⚠️ AREAS FOR IMPROVEMENT
               ------------------------
               1. Bug resolution time needs improvement
               2. Need more QA resources
               3. Documentation needs updating
               
               ====================================
               Report generated by DevSync Portal
               ====================================
               """;
    }

    // ==================== DATABASE OPERATIONS ====================
    private boolean authenticateUser(String username, String password, String role) {
        if (connection == null) {
            // Demo mode authentication
            if (username.equals("admin_john") && password.equals("admin123") && role.equals("Admin")) {
                currentUserID = "ADM001";
                currentUsername = "admin_john";
                currentRole = "Admin";
                return true;
            } else if (username.equals("client_mike") && password.equals("mike123") && role.equals("Client")) {
                currentUserID = "CLT001";
                currentUsername = "client_mike";
                currentRole = "Client";
                return true;
            } else if (username.equals("pm_david") && password.equals("david123") && role.equals("Project Manager")) {
                currentUserID = "PM001";
                currentUsername = "pm_david";
                currentRole = "Project Manager";
                return true;
            } else if (username.equals("coder_alex") && password.equals("alex123") && role.equals("Coder")) {
                currentUserID = "CDR001";
                currentUsername = "coder_alex";
                currentRole = "Coder";
                return true;
            } else if (username.equals("qa_lucas") && password.equals("lucas123") && role.equals("QA Engineer")) {
                currentUserID = "QA001";
                currentUsername = "qa_lucas";
                currentRole = "QA Engineer";
                return true;
            }
            return false;
        }

        try {
            String query = "SELECT u.UserID, u.Username, r.RoleName FROM USERS u " +
                    "JOIN ROLES r ON u.RoleID = r.RoleID " +
                    "WHERE u.Username = ? AND u.Password = ? AND r.RoleName = ? AND u.IsActive = 1";

            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                currentUserID = rs.getString("UserID");
                currentUsername = rs.getString("Username");
                currentRole = rs.getString("RoleName");
                logActivity(currentUserID, "LOGIN", "User logged into system");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private String getRolePrefix(String role) {
        switch(role.toLowerCase()) {
            case "manager":
                return "MNG";
            case "coder":
            case "developer":
                return "DEV";
            case "qa":
            case "tester":
                return "QA";
            case "admin":
                return "ADM";
            case "client":
                return "CLT";
            default:
                return "USR";
        }
    }
    private String generateUserID(String role) {
        String prefix = getRolePrefix(role);

        if (connection != null) {
            try {
                String query = "SELECT MAX(UserID) FROM USERS WHERE UserID LIKE ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, prefix + "%");

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    String lastID = rs.getString(1);
                    if (lastID == null) {
                        return prefix + "001";
                    } else {
                        int num = Integer.parseInt(lastID.substring(prefix.length())) + 1;
                        return prefix + String.format("%03d", num);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return prefix + "001";
    }

    private int getRoleID(String roleName) {
        Map<String, Integer> roleMap = new HashMap<>();
        roleMap.put("Admin", 1);
        roleMap.put("Client", 2);
        roleMap.put("Project Manager", 3);
        roleMap.put("Coder", 4);
        roleMap.put("Software Architect", 5);
        roleMap.put("Backend Engineer", 6);
        roleMap.put("Frontend Engineer", 7);
        roleMap.put("Fullstack Engineer", 8);
        roleMap.put("Mobile Developer", 9);
        roleMap.put("Site Reliability Engineer", 10);
        roleMap.put("QA Engineer", 11);
        roleMap.put("Automation Test Engineer", 12);
        roleMap.put("UI/UX Designer", 13);
        roleMap.put("Data Engineer", 14);
        roleMap.put("Data Scientist", 15);
        roleMap.put("Machine Learning Engineer", 16);

        return roleMap.getOrDefault(roleName, 2); // Default to Client
    }

    private void logActivity(String userID, String type, String description) {
        if (connection != null) {
            try {
                String query = "INSERT INTO ACTIVITY_LOGS (UserID, ActivityType, Description, LoggedAt) " +
                        "VALUES (?, ?, ?, GETDATE())";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, userID);
                stmt.setString(2, type);
                stmt.setString(3, description);
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==================== ACTION HANDLERS ====================
    private void handleAdminMenu(String menuItem) {
        switch (menuItem) {
            case "Dashboard":
                // Already on dashboard
                break;
            case "User Management":
                // User management tab already open
                break;
            case "Project Management":
                // Project management tab already open
                break;
            case "Task Management":
                // Task management tab already open
                break;
            case "Announcements":
                // Announcements tab already open
                break;
            case "Reports":
                // Reports tab already open
                break;
            case "Logout":
                showLoginScreen();
                break;
            default:
                JOptionPane.showMessageDialog(this,
                        "Feature: " + menuItem + "\n\nThis feature will be implemented in the next update.",
                        "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
                break;
        }
    }

    private void handleUserManagementAction(String action) {
        switch (action) {
            case "Add User":
                showAddUserDialog();
                break;
            case "Edit User":
                showEditUserDialog();
                break;
            case "Deactivate":
                showDeactivateUserDialog();
                break;
            case "Reset Password":
                showResetPasswordDialog();
                break;
            case "Export":
                exportUsers();
                break;
            case "Refresh":
                refreshUsers();
                break;
        }
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add New User", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("➕ Add New User", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        String[] labels = {"Full Name:", "Username:", "Email:", "Password:", "Confirm Password:", "Role:", "Department:"};
        JComponent[] fields = new JComponent[labels.length];

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i+1; gbc.gridwidth = 1;
            panel.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            if (i == 4 || i == 3) {
                fields[i] = createStyledPasswordField();
            } else if (i == 5) {
                fields[i] = new JComboBox<>(new String[]{"Coder", "QA Engineer", "Backend Engineer",
                        "Frontend Engineer", "UI/UX Designer", "Project Manager"});
                styleComboBox((JComboBox<String>)fields[i]);
            } else if (i == 6) {
                fields[i] = new JComboBox<>(new String[]{"Development", "QA", "Design", "Management", "Support"});
                styleComboBox((JComboBox<String>)fields[i]);
            } else {
                fields[i] = createStyledTextField();
            }
            panel.add(fields[i], gbc);
        }

        gbc.gridx = 0; gbc.gridy = labels.length + 1; gbc.gridwidth = 2;
        JButton createBtn = createStyledButton("Create User", accentColor, 200, 45);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        createBtn.addActionListener(e -> {
            // Validate and create user
            if (validateUserFields(fields)) {
                String role = (String)((JComboBox<String>)fields[5]).getSelectedItem();
                String department = (String)((JComboBox<String>)fields[6]).getSelectedItem();

                JOptionPane.showMessageDialog(dialog,
                        "✅ User Created Successfully!\n\n" +
                                "Name: " + ((JTextField)fields[0]).getText() + "\n" +
                                "Role: " + role + "\n" +
                                "Department: " + department + "\n\n" +
                                "User will receive login credentials via email.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                dialog.dispose();
            }
        });
        panel.add(createBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private boolean validateUserFields(JComponent[] fields) {
        for (JComponent field : fields) {
            if (field instanceof JTextField) {
                if (((JTextField)field).getText().trim().isEmpty()) {
                    showErrorDialog("All fields are required!");
                    return false;
                }
            } else if (field instanceof JPasswordField) {
                if (((JPasswordField)field).getPassword().length == 0) {
                    showErrorDialog("All fields are required!");
                    return false;
                }
            }
        }

        String password = new String(((JPasswordField)fields[3]).getPassword());
        String confirmPassword = new String(((JPasswordField)fields[4]).getPassword());

        if (!password.equals(confirmPassword)) {
            showErrorDialog("Passwords don't match!");
            return false;
        }

        return true;
    }

    private void showCreateProjectDialog() {
        JDialog dialog = new JDialog(this, "Create New Project", true);
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("🏗️ Create New Project", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        String[] labels = {"Project ID:", "Project Name:", "Description:",
                "Start Date:", "End Date:", "Budget ($):",
                "Client:", "Project Manager:", "Priority:"};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i+1; gbc.gridwidth = 1;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            panel.add(label, gbc);

            gbc.gridx = 1;
            if (i == 2) {
                JTextArea textArea = new JTextArea(4, 30);
                textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setBorder(BorderFactory.createLineBorder(secondaryColor));
                panel.add(new JScrollPane(textArea), gbc);
            } else if (i == 3 || i == 4) {
                JTextField dateField = createStyledTextField();
                dateField.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
                panel.add(dateField, gbc);
            } else if (i == 6 || i == 7) {
                JComboBox<String> combo = new JComboBox<>(getUserList(i == 6 ? "Client" : "Project Manager"));
                styleComboBox(combo);
                panel.add(combo, gbc);
            } else if (i == 8) {
                JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
                styleComboBox(priorityCombo);
                panel.add(priorityCombo, gbc);
            } else {
                panel.add(createStyledTextField(), gbc);
            }
        }

        // Team selection
        gbc.gridx = 0; gbc.gridy = labels.length + 1; gbc.gridwidth = 2;
        JLabel teamLabel = new JLabel("Select Team Members:");
        teamLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(teamLabel, gbc);

        gbc.gridx = 0; gbc.gridy = labels.length + 2; gbc.gridwidth = 2;
        JPanel teamPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        teamPanel.setBackground(Color.WHITE);

        String[] teamMembers = {"coder_alex", "backend_jack", "frontend_noah",
                "qa_lucas", "ux_benjamin", "arch_sam"};

        for (String member : teamMembers) {
            JCheckBox checkBox = new JCheckBox(member);
            checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            checkBox.setBackground(Color.WHITE);
            teamPanel.add(checkBox);
        }

        panel.add(teamPanel, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = labels.length + 3; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton createBtn = createStyledButton("Create Project", accentColor, 180, 45);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        createBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "✅ Project Created Successfully!\n\n" +
                            "The project has been created and the team has been notified.\n" +
                            "You can now assign tasks and start project activities.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "PROJECT_CREATE", "Created new project");
            dialog.dispose();
        });

        JButton cancelBtn = createStyledButton("Cancel", dangerColor, 120, 45);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private String[] getUserList(String role) {
        if (role.equals("Client")) {
            return new String[]{"client_mike", "client_emma", "client_ali"};
        } else if (role.equals("Project Manager")) {
            return new String[]{"pm_david", "pm_lisa", "pm_robert"};
        }
        return new String[]{};
    }

    private void showAssignManagerDialog() {
        JDialog dialog = new JDialog(this, "Assign Project Manager", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("👨‍💼 Assign Project Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Select Project:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> projectCombo = new JComboBox<>(new String[]{
                "PROJ001 - E-Commerce Platform",
                "PROJ002 - Mobile Banking App",
                "PROJ003 - Healthcare System"
        });
        styleComboBox(projectCombo);
        panel.add(projectCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Select Manager:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> managerCombo = new JComboBox<>(getUserList("Project Manager"));
        styleComboBox(managerCombo);
        panel.add(managerCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton assignBtn = createStyledButton("Assign Manager", accentColor, 200, 45);
        assignBtn.addActionListener(e -> {
            String project = (String) projectCombo.getSelectedItem();
            String manager = (String) managerCombo.getSelectedItem();

            JOptionPane.showMessageDialog(dialog,
                    "✅ Manager Assigned Successfully!\n\n" +
                            "Project: " + project + "\n" +
                            "Manager: " + manager + "\n\n" +
                            "The manager has been notified and can now access the project.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "MANAGER_ASSIGN", "Assigned manager to project");
            dialog.dispose();
        });
        panel.add(assignBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showAssignTeamDialog() {
        JDialog dialog = new JDialog(this, "Assign Team Members", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("👥 Assign Team Members", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(new JLabel("Select Project:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> projectCombo = new JComboBox<>(new String[]{
                "PROJ001 - E-Commerce Platform",
                "PROJ002 - Mobile Banking App"
        });
        styleComboBox(projectCombo);
        content.add(projectCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JLabel teamLabel = new JLabel("Available Team Members:");
        teamLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        content.add(teamLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH;
        JPanel teamPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        teamPanel.setBackground(Color.WHITE);
        teamPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] members = {
                "👨‍💻 coder_alex (Coder)", "⚙ backend_jack (Backend)",
                "🎨 frontend_noah (Frontend)", "✅ qa_lucas (QA)",
                "🎯 ux_benjamin (UI/UX)", "🏗 arch_sam (Architect)",
                "📱 mobile_ethan (Mobile)", "🔧 sre_mason (SRE)"
        };

        for (String member : members) {
            JCheckBox checkBox = new JCheckBox(member);
            checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            checkBox.setBackground(Color.WHITE);
            teamPanel.add(checkBox);
        }

        JScrollPane teamScroll = new JScrollPane(teamPanel);
        teamScroll.setPreferredSize(new Dimension(400, 200));
        content.add(teamScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton assignBtn = createStyledButton("Assign Selected Team", accentColor, 250, 45);
        assignBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        assignBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "✅ Team Assigned Successfully!\n\n" +
                            "The selected team members have been assigned to the project.\n" +
                            "They will receive notifications about project access.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "TEAM_ASSIGN", "Assigned team to project");
            dialog.dispose();
        });
        content.add(assignBtn, gbc);

        panel.add(title, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showCreateTaskDialog() {
        JDialog dialog = new JDialog(this, "Create New Task", true);
        dialog.setSize(550, 650);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📋 Create New Task", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        String[] labels = {"Task ID:", "Task Title:", "Description:",
                "Project:", "Assigned To:", "Priority:",
                "Due Date:", "Estimated Hours:"};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i+1;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            panel.add(label, gbc);

            gbc.gridx = 1;
            if (i == 2) {
                JTextArea textArea = new JTextArea(4, 30);
                textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setBorder(BorderFactory.createLineBorder(secondaryColor));
                panel.add(new JScrollPane(textArea), gbc);
            } else if (i == 3) {
                JComboBox<String> projectCombo = new JComboBox<>(new String[]{
                        "PROJ001 - E-Commerce Platform",
                        "PROJ002 - Mobile Banking App"
                });
                styleComboBox(projectCombo);
                panel.add(projectCombo, gbc);
            } else if (i == 4) {
                JComboBox<String> userCombo = new JComboBox<>(new String[]{
                        "coder_alex", "backend_jack", "frontend_noah",
                        "qa_lucas", "ux_benjamin"
                });
                styleComboBox(userCombo);
                panel.add(userCombo, gbc);
            } else if (i == 5) {
                JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
                styleComboBox(priorityCombo);
                panel.add(priorityCombo, gbc);
            } else if (i == 6) {
                JTextField dateField = createStyledTextField();
                dateField.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
                panel.add(dateField, gbc);
            } else {
                panel.add(createStyledTextField(), gbc);
            }
        }

        gbc.gridx = 0; gbc.gridy = labels.length + 1; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton createBtn = createStyledButton("Create Task", accentColor, 150, 45);
        createBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "✅ Task Created Successfully!\n\n" +
                            "The task has been created and assigned.\n" +
                            "The assignee will receive a notification.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "TASK_CREATE", "Created new task");
            dialog.dispose();
        });

        JButton cancelBtn = createStyledButton("Cancel", dangerColor, 120, 45);
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showAssignTaskDialog() {
        JDialog dialog = new JDialog(this, "Assign Task", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("👤 Assign Task", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Select Task:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> taskCombo = new JComboBox<>(new String[]{
                "TASK004 - Shopping Cart Implementation",
                "TASK005 - Payment Gateway Integration",
                "TASK006 - Unit Testing - Backend"
        });
        styleComboBox(taskCombo);
        panel.add(taskCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Assign To:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> userCombo = new JComboBox<>(new String[]{
                "coder_alex", "backend_jack", "frontend_noah"
        });
        styleComboBox(userCombo);
        panel.add(userCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton assignBtn = createStyledButton("Assign Task", accentColor, 200, 45);
        assignBtn.addActionListener(e -> {
            String task = (String) taskCombo.getSelectedItem();
            String user = (String) userCombo.getSelectedItem();

            JOptionPane.showMessageDialog(dialog,
                    "✅ Task Assigned Successfully!\n\n" +
                            "Task: " + task + "\n" +
                            "Assigned to: " + user + "\n\n" +
                            "The user has been notified about the task assignment.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "TASK_ASSIGN", "Assigned task to user");
            dialog.dispose();
        });
        panel.add(assignBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showUpdateProgressDialog() {
        JDialog dialog = new JDialog(this, "Update Task Progress", true);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📊 Update Task Progress", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Select Task:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> taskCombo = new JComboBox<>(new String[]{
                "TASK002 - Develop Authentication",
                "TASK003 - Create Product UI",
                "TASK006 - Backend APIs"
        });
        styleComboBox(taskCombo);
        panel.add(taskCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Progress (%):"), gbc);

        gbc.gridx = 1;
        JSlider progressSlider = new JSlider(0, 100, 50);
        progressSlider.setMajorTickSpacing(25);
        progressSlider.setMinorTickSpacing(5);
        progressSlider.setPaintTicks(true);
        progressSlider.setPaintLabels(true);
        progressSlider.setBackground(Color.WHITE);
        panel.add(progressSlider, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                "Pending", "In Progress", "Completed", "On Hold"
        });
        styleComboBox(statusCombo);
        panel.add(statusCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton updateBtn = createStyledButton("Update Progress", accentColor, 200, 45);
        updateBtn.addActionListener(e -> {
            int progress = progressSlider.getValue();
            String status = (String) statusCombo.getSelectedItem();

            JOptionPane.showMessageDialog(dialog,
                    "✅ Progress Updated!\n\n" +
                            "Progress: " + progress + "%\n" +
                            "Status: " + status + "\n\n" +
                            "The task progress has been updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "PROGRESS_UPDATE", "Updated task progress to " + progress + "%");
            dialog.dispose();
        });
        panel.add(updateBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void postAnnouncement(String title, String content) {
        if (connection != null) {
            try {
                String query = "INSERT INTO ANNOUNCEMENTS (Title, Content, PostedBy, PostedAt, IsActive) " +
                        "VALUES (?, ?, ?, GETDATE(), 1)";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, title);
                stmt.setString(2, content);
                stmt.setString(3, currentUserID);
                stmt.executeUpdate();

                logActivity(currentUserID, "ANNOUNCEMENT", "Posted announcement: " + title);

                JOptionPane.showMessageDialog(this,
                        "📢 Announcement Posted!\n\n" +
                                "Title: " + title + "\n" +
                                "The announcement has been posted and is visible to all users.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                showErrorDialog("Failed to post announcement: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "📢 Announcement Posted!\n\n" +
                            "Title: " + title + "\n" +
                            "In offline mode, the announcement is displayed locally.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void generateReport() {
        JOptionPane.showMessageDialog(this,
                "📊 Report Generated!\n\n" +
                        "The system report has been generated successfully.\n" +
                        "You can view it in the preview area or export it to PDF.",
                "Report Generated", JOptionPane.INFORMATION_MESSAGE);

        logActivity(currentUserID, "REPORT_GENERATE", "Generated system report");
    }

    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Report");
        fileChooser.setSelectedFile(new File("DevSync_Report_" +
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            JOptionPane.showMessageDialog(this,
                    "📥 Report Exported!\n\n" +
                            "Location: " + fileToSave.getAbsolutePath() + "\n" +
                            "The report has been exported successfully.",
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);

            logActivity(currentUserID, "REPORT_EXPORT", "Exported report to PDF");
        }
    }

    private void searchUsers(String query, JTable userTable) {
        if (query.trim().isEmpty()) {
            userTable.setModel(new DefaultTableModel(getUsersData(),
                    new String[]{"User ID", "Username", "Email", "Role", "Status", "Created Date"}));
        } else {
            JOptionPane.showMessageDialog(this,
                    "🔍 Search Results\n\n" +
                            "Search query: " + query + "\n" +
                            "Search functionality will be fully implemented in the next update.",
                    "Search", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void filterProjects(String filter) {
        JOptionPane.showMessageDialog(this,
                "Filter Applied: " + filter + "\n\n" +
                        "Filtering projects by status: " + filter + "\n" +
                        "The project list has been filtered.",
                "Filter Applied", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEditUserDialog() {
        JOptionPane.showMessageDialog(this,
                "👤 Edit User\n\n" +
                        "Edit user functionality will be implemented in the next update.",
                "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDeactivateUserDialog() {
        JOptionPane.showMessageDialog(this,
                "⚠ Deactivate User\n\n" +
                        "Deactivate user functionality will be implemented in the next update.",
                "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showResetPasswordDialog() {
        JOptionPane.showMessageDialog(this,
                "🔐 Reset Password\n\n" +
                        "Password reset functionality will be implemented in the next update.",
                "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportUsers() {
        JOptionPane.showMessageDialog(this,
                "📥 Export Users\n\n" +
                        "Export users to CSV functionality will be implemented in the next update.",
                "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshUsers() {
        JOptionPane.showMessageDialog(this,
                "🔄 Refreshing user list...\n\n" +
                        "User list has been refreshed with latest data.",
                "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showProjectDetails(String projectId, String projectName) {
        JDialog dialog = new JDialog(this, "Project Details: " + projectName, true);
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("📋 " + projectName, SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(primaryColor);

        JLabel idLabel = new JLabel("ID: " + projectId, SwingConstants.RIGHT);
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        idLabel.setForeground(new Color(100, 100, 100));

        header.add(title, BorderLayout.WEST);
        header.add(idLabel, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Overview tab
        JPanel overviewPanel = new JPanel(new BorderLayout());
        overviewPanel.setBackground(Color.WHITE);

        JTextArea overview = new JTextArea();
        overview.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        overview.setLineWrap(true);
        overview.setWrapStyleWord(true);
        overview.setEditable(false);
        overview.setText("Project: " + projectName + "\n\n" +
                "Status: In Progress\n" +
                "Progress: 75%\n" +
                "Start Date: 15 Jan 2024\n" +
                "End Date: 30 Jun 2024\n" +
                "Budget: $50,000\n" +
                "Spent: $45,000\n" +
                "Manager: pm_david\n" +
                "Client: client_mike\n\n" +
                "Description:\n" +
                "Develop a full-featured online shopping platform with payment integration, " +
                "inventory management, and user accounts. The platform will support multiple " +
                "payment gateways, real-time inventory tracking, and advanced analytics.");

        JScrollPane overviewScroll = new JScrollPane(overview);
        overviewPanel.add(overviewScroll, BorderLayout.CENTER);

        // Team tab
        JPanel teamPanel = new JPanel(new BorderLayout());
        teamPanel.setBackground(Color.WHITE);

        String[] teamColumns = {"Member", "Role", "Email", "Joined Date"};
        Object[][] teamData = {
                {"pm_david", "Project Manager", "david@devsync.com", "20 Jan 2024"},
                {"arch_sam", "Software Architect", "sam@devsync.com", "22 Jan 2024"},
                {"backend_jack", "Backend Engineer", "jack@devsync.com", "25 Jan 2024"},
                {"frontend_noah", "Frontend Engineer", "noah@devsync.com", "26 Jan 2024"},
                {"coder_alex", "Coder", "alex@devsync.com", "28 Jan 2024"},
                {"qa_lucas", "QA Engineer", "lucas@devsync.com", "30 Jan 2024"},
                {"ux_benjamin", "UI/UX Designer", "benjamin@devsync.com", "01 Feb 2024"}
        };

        JTable teamTable = new JTable(teamData, teamColumns);
        styleTable(teamTable);
        JScrollPane teamScroll = new JScrollPane(teamTable);
        teamPanel.add(teamScroll, BorderLayout.CENTER);

        // Tasks tab
        JPanel tasksPanel = new JPanel(new BorderLayout());
        tasksPanel.setBackground(Color.WHITE);

        String[] taskColumns = {"Task ID", "Title", "Assigned To", "Status", "Progress", "Due Date"};
        Object[][] taskData = {
                {"TASK001", "Design Database Schema", "arch_sam", "Completed", "100%", "10 Feb 2024"},
                {"TASK002", "Develop Authentication", "backend_jack", "In Progress", "75%", "15 Mar 2024"},
                {"TASK003", "Create Product UI", "frontend_noah", "In Progress", "60%", "20 Mar 2024"},
                {"TASK004", "Shopping Cart", "coder_alex", "Pending", "0%", "31 Mar 2024"},
                {"TASK005", "Payment Gateway", "backend_jack", "Pending", "0%", "10 Apr 2024"},
                {"TASK006", "Unit Testing", "coder_alex", "In Progress", "40%", "25 Mar 2024"}
        };

        JTable taskTable = new JTable(taskData, taskColumns);
        styleTable(taskTable);
        JScrollPane taskScroll = new JScrollPane(taskTable);
        tasksPanel.add(taskScroll, BorderLayout.CENTER);

        tabs.addTab("Overview", overviewPanel);
        tabs.addTab("Team", teamPanel);
        tabs.addTab("Tasks", tasksPanel);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton closeBtn = createStyledButton("Close", primaryColor, 120, 40);
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(closeBtn);

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showProjectTasks(String projectId) {
        JOptionPane.showMessageDialog(this,
                "📋 Project Tasks\n\n" +
                        "Viewing tasks for project: " + projectId + "\n" +
                        "Task management interface will open in a new window.",
                "Project Tasks", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showNotifications() {
        JOptionPane.showMessageDialog(this,
                "🔔 Notifications\n\n" +
                        "You have 3 new notifications:\n" +
                        "1. Task TASK002 updated\n" +
                        "2. New bug reported\n" +
                        "3. Project meeting at 3 PM",
                "Notifications", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSettings() {
        JDialog dialog = new JDialog(this, "Settings", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("⚙ Settings", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(primaryColor);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JTabbedPane settingsTabs = new JTabbedPane();
        settingsTabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Account settings
        JPanel accountPanel = new JPanel(new GridBagLayout());
        accountPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] accountLabels = {"Change Password:", "Email Notifications:", "Theme:", "Language:"};
        for (int i = 0; i < accountLabels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            accountPanel.add(new JLabel(accountLabels[i]), gbc);

            gbc.gridx = 1;
            if (i == 0) {
                JButton changePassBtn = createStyledButton("Change", secondaryColor, 100, 30);
                accountPanel.add(changePassBtn, gbc);
            } else if (i == 1) {
                JCheckBox emailCheck = new JCheckBox("Receive email notifications");
                emailCheck.setSelected(true);
                emailCheck.setBackground(Color.WHITE);
                accountPanel.add(emailCheck, gbc);
            } else if (i == 2) {
                JComboBox<String> themeCombo = new JComboBox<>(new String[]{"Light", "Dark", "Blue"});
                styleComboBox(themeCombo);
                accountPanel.add(themeCombo, gbc);
            } else {
                JComboBox<String> langCombo = new JComboBox<>(new String[]{"English", "Spanish", "French"});
                styleComboBox(langCombo);
                accountPanel.add(langCombo, gbc);
            }
        }

        // Notification settings
        JPanel notificationPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        notificationPanel.setBackground(Color.WHITE);
        notificationPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] notifications = {
                "🔔 Task Assignments",
                "📅 Project Updates",
                "🐛 Bug Reports",
                "💬 Messages",
                "📊 Progress Reports"
        };

        for (String notification : notifications) {
            JCheckBox checkBox = new JCheckBox(notification);
            checkBox.setSelected(true);
            checkBox.setBackground(Color.WHITE);
            notificationPanel.add(checkBox);
        }

        settingsTabs.addTab("Account", accountPanel);
        settingsTabs.addTab("Notifications", notificationPanel);

        // Save button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveBtn = createStyledButton("Save Settings", accentColor, 150, 40);
        saveBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "✅ Settings Saved!\n\n" +
                            "Your settings have been updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        buttonPanel.add(saveBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(settingsTabs, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // ==================== NAVIGATION ====================
    private void navigateToDashboard(String role) {
        switch (role) {
            case "Admin":
                cardLayout.show(mainPanel, "ADMIN_DASHBOARD");
                break;
            case "Client":
                cardLayout.show(mainPanel, "CLIENT_DASHBOARD");
                break;
            case "Project Manager":
                cardLayout.show(mainPanel, "MANAGER_DASHBOARD");
                break;
            case "Coder":
                cardLayout.show(mainPanel, "CODER_DASHBOARD");
                break;
            case "QA Engineer":
                cardLayout.show(mainPanel, "QA_DASHBOARD");
                break;
            case "Backend Engineer":
                cardLayout.show(mainPanel, "BACKEND_DASHBOARD");
                break;
            case "Frontend Engineer":
                cardLayout.show(mainPanel, "FRONTEND_DASHBOARD");
                break;
            case "UI/UX Designer":
                cardLayout.show(mainPanel, "UI_DASHBOARD");
                break;
            default:
                cardLayout.show(mainPanel, "CODER_DASHBOARD");
                break;
        }

        // Reposition chatbot button
        SwingUtilities.invokeLater(() -> {
            chatbotButton.setBounds(mainPanel.getWidth() - 80, mainPanel.getHeight() - 100, 60, 60);
        });
    }

    private void showLoginScreen() {
        cardLayout.show(mainPanel, "LOGIN");
        currentUserID = null;
        currentUsername = null;
        currentRole = null;
    }

    private void showPasswordResetDialog() {
        JDialog dialog = new JDialog(this, "Reset Password", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔐 Reset Password", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        String[] labels = {"Username:", "Email:", "New Password:"};
        JComponent[] fields = new JComponent[labels.length];

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i+1;
            panel.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            if (i == 2) {
                fields[i] = createStyledPasswordField();
            } else {
                fields[i] = createStyledTextField();
            }
            panel.add(fields[i], gbc);
        }

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton resetBtn = createStyledButton("Reset Password", accentColor, 200, 40);
        resetBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "✅ Password Reset!\n\n" +
                            "Instructions to reset your password have been sent to your email.\n" +
                            "Please check your inbox and follow the instructions.",
                    "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        panel.add(resetBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ==================== CUSTOM RENDERERS ====================
    class ProgressBarRenderer extends JProgressBar implements TableCellRenderer {
        public ProgressBarRenderer() {
            super(0, 100);
            setStringPainted(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            int progress = (value instanceof Integer) ? (Integer)value : 0;
            setValue(progress);

            if (progress < 30) {
                setForeground(dangerColor);
            } else if (progress < 70) {
                setForeground(warningColor);
            } else {
                setForeground(accentColor);
            }

            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }

            return this;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Actions");
            setBackground(primaryColor);
            setForeground(Color.WHITE);
            setBorder(new RoundedBorder(15, primaryColor.darker()));
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = "Actions";
            button.setText(label);
            button.setBackground(accentColor);
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                JOptionPane.showMessageDialog(button,
                        "Task Actions:\n\n" +
                                "1. View Details\n" +
                                "2. Update Progress\n" +
                                "3. Assign to User\n" +
                                "4. Mark Complete\n\n" +
                                "Select an action from the task management panel.",
                        "Task Actions", JOptionPane.INFORMATION_MESSAGE);
            }
            isPushed = false;
            return label;
        }
    }

    // ==================== MAIN METHOD ====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                // Set custom fonts
                Font segoeUI = new Font("Segoe UI", Font.PLAIN, 12);
                UIManager.put("Button.font", segoeUI);
                UIManager.put("Label.font", segoeUI);
                UIManager.put("TextField.font", segoeUI);
                UIManager.put("ComboBox.font", segoeUI);
                UIManager.put("Table.font", segoeUI);
                UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 12));
                UIManager.put("TitledBorder.font", new Font("Segoe UI", Font.BOLD, 12));

                // Custom colors
                UIManager.put("Button.background", new Color(41, 128, 185));
                UIManager.put("Button.foreground", Color.WHITE);
                UIManager.put("Panel.background", new Color(250, 250, 250));

            } catch (Exception e) {
                e.printStackTrace();
            }

            DevSyncPortalGUI portal = new DevSyncPortalGUI();
            portal.setVisible(true);
        });
    }
}

// ==================== CUSTOM BORDER CLASS ====================
class RoundedBorder implements Border {
    private int radius;
    private Color color;

    public RoundedBorder(int radius, Color color) {
        this.radius = radius;
        this.color = color;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(this.radius+1, this.radius+1, this.radius+1, this.radius+1);
    }

    @Override
    public boolean isBorderOpaque() {
        return true;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
    }
}

// ==================== GRADIENT PANEL CLASS ====================
class GradientPanel extends JPanel {
    private Color color1;
    private Color color2;

    public GradientPanel(Color color1, Color color2) {
        this.color1 = color1;
        this.color2 = color2;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        GradientPaint gradient = new GradientPaint(
                0, 0, color1,
                width, height, color2
        );

        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);
    }
}

// ==================== CHATBOT WINDOW CLASS ====================
class ChatbotWindow extends JDialog {
    private Chatbot chatbot;
    private String userRole;
    private String userID;
    private JTextArea chatArea;
    private JTextField inputField;
    private DefaultListModel<String> chatHistory;
    private JButton minimizeButton;
    private boolean isMinimized = false;
    private int originalHeight;

    public ChatbotWindow(JFrame parent, Chatbot chatbot, String userRole, String userID) {
        super(parent, "🤖 DevSync AI Assistant", false); // Non-modal dialog
        this.chatbot = chatbot;
        this.userRole = userRole != null ? userRole : "User";
        this.userID = userID != null ? userID : "Guest";

        setupGUI();
        setSize(500, 600);
        setLocation(parent.getX() + parent.getWidth() - 520, parent.getY() + 50);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Always on top
        setAlwaysOnTop(true);

        originalHeight = getHeight();

        // Send welcome message
        SwingUtilities.invokeLater(() -> {
            addMessage("🤖 AI", "Hello " + userRole + "! I'm your DevSync AI Assistant. How can I help you today?");
        });
    }

    private void setupGUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 242, 245));

        // Header with minimize button
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("🤖 DevSync AI Assistant");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel("Role: " + userRole);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(new Color(220, 220, 220));

        // Minimize button
        minimizeButton = new JButton(isMinimized ? "🔽" : "🔼");
        minimizeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        minimizeButton.setBackground(new Color(41, 128, 185));
        minimizeButton.setForeground(Color.WHITE);
        minimizeButton.setFocusPainted(false);
        minimizeButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        minimizeButton.addActionListener(e -> toggleMinimize());

        header.add(title, BorderLayout.WEST);
        header.add(roleLabel, BorderLayout.CENTER);
        header.add(minimizeButton, BorderLayout.EAST);

        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(250, 250, 250));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(Color.WHITE);

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(new RoundedBorder(20, new Color(52, 152, 219)));
        inputField.addActionListener(e -> sendMessage());

        JButton sendButton = new JButton("Send");
        sendButton.setBackground(new Color(46, 204, 113));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setFocusPainted(false);
        sendButton.setBorder(new RoundedBorder(20, new Color(46, 204, 113).darker()));
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendButton.addActionListener(e -> sendMessage());

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.add(sendButton, BorderLayout.CENTER);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        // Quick action buttons
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        quickActions.setBackground(Color.WHITE);
        quickActions.setBorder(BorderFactory.createTitledBorder("Quick Actions"));

        Map<String, String> quickQuestions = new LinkedHashMap<>();
        quickQuestions.put("Create project", "How to create a new project?");
        quickQuestions.put("Assign task", "How to assign tasks to team members?");
        quickQuestions.put("View progress", "How to check project progress?");
        quickQuestions.put("Report bug", "How to report a bug?");
        quickQuestions.put("Generate report", "How to generate project reports?");
        quickQuestions.put("Team management", "How to manage project team?");

        for (Map.Entry<String, String> entry : quickQuestions.entrySet()) {
            JButton quickBtn = new JButton(entry.getKey());
            quickBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            quickBtn.setBackground(new Color(240, 240, 240));
            quickBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            quickBtn.addActionListener(e -> {
                inputField.setText(entry.getValue());
                sendMessage();
            });
            quickActions.add(quickBtn);
        }

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(quickActions, BorderLayout.SOUTH);
        add(inputPanel, BorderLayout.AFTER_LAST_LINE);

        // Add Enter key shortcut
        inputField.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "send");
        inputField.getActionMap().put("send", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
    }

    private void toggleMinimize() {
        isMinimized = !isMinimized;
        minimizeButton.setText(isMinimized ? "🔽" : "🔼");

        if (isMinimized) {
            setSize(500, 150);
        } else {
            setSize(500, originalHeight);
        }
    }

    private void sendMessage() {
        String message = inputField.getText().trim();
        if (message.isEmpty()) return;

        // Add user message to chat
        addMessage("👤 You", message);
        inputField.setText("");

        // Show typing indicator
        addMessage("🤖 AI", "Thinking...");

        // Get response in background thread
        new Thread(() -> {
            try {
                String response = chatbot.getResponse(
                        "User role: " + userRole + ". User ID: " + userID +
                                ". Question: " + message + "\n\n" +
                                "Context: DevSync Project Management Portal. " +
                                "Provide helpful, concise responses about project management, " +
                                "task assignment, team management, bug tracking, and progress reporting."
                );

                SwingUtilities.invokeLater(() -> {
                    // Remove typing indicator
                    String text = chatArea.getText();
                    int lastNewLine = text.lastIndexOf("\n");
                    if (lastNewLine != -1) {
                        chatArea.setText(text.substring(0, lastNewLine));
                    }

                    // Add actual response
                    addMessage("🤖 AI", response);

                    // Scroll to bottom
                    chatArea.setCaretPosition(chatArea.getDocument().getLength());
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    String text = chatArea.getText();
                    int lastNewLine = text.lastIndexOf("\n");
                    if (lastNewLine != -1) {
                        chatArea.setText(text.substring(0, lastNewLine));
                    }
                    addMessage("🤖 AI", "I apologize, but I encountered an error. Please try again or contact support.");
                });
            }
        }).start();
    }

    private void addMessage(String sender, String message) {
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        String formattedMessage = String.format("[%s] %s:\n%s\n\n", timestamp, sender, message);
        chatArea.append(formattedMessage);
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}

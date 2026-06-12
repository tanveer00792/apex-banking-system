package com.bank.ui.gui;

import com.bank.model.*;
import com.bank.service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BankingGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // Color Palette
    private static final Color COLOR_BG_DARK = new Color(15, 23, 42);      // slate-900
    private static final Color COLOR_CARD_BG = new Color(30, 41, 59);      // slate-800
    private static final Color COLOR_CARD_HOVER = new Color(51, 65, 85);   // slate-700
    private static final Color COLOR_PRIMARY = new Color(59, 130, 246);    // blue-500
    private static final Color COLOR_PRIMARY_HOVER = new Color(37, 99, 235);// blue-600
    private static final Color COLOR_TEXT_LIGHT = new Color(248, 250, 252);// slate-50
    private static final Color COLOR_TEXT_MUTED = new Color(148, 163, 184);// slate-400
    private static final Color COLOR_SUCCESS = new Color(16, 185, 129);    // green-500
    private static final Color COLOR_DANGER = new Color(239, 68, 68);      // red-500
    private static final Color COLOR_BORDER = new Color(71, 85, 105);      // slate-600

    private final BankService bankService;
    private final CardLayout mainCardLayout;
    private final JPanel mainContainer;

    // User State
    private Account loggedInAccount = null;
    private boolean isAdmin = false;

    // GUI Components needing updates
    private JLabel lblDashboardBalance;
    private JLabel lblDashboardHolder;
    private JLabel lblDashboardAccNum;
    private JLabel lblDashboardType;
    private JLabel lblDashboardStatus;
    private DefaultTableModel transactionTableModel;
    private DefaultTableModel adminTableModel;
    
    private JPanel sidebarPanel;
    private JPanel contentContainerPanel;
    private CardLayout contentCardLayout;

    public BankingGUI(BankService bankService) {
        this.bankService = bankService;
        this.mainCardLayout = new CardLayout();
        this.mainContainer = new JPanel(mainCardLayout);

        setTitle("Apex Banking System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        // Build Login Screen
        JPanel loginPanel = createLoginPanel();
        mainContainer.add(loginPanel, "LOGIN");

        // Build Portal Structure (Dashboard + Sidebar)
        JPanel portalPanel = createPortalPanel();
        mainContainer.add(portalPanel, "PORTAL");

        add(mainContainer);
        mainCardLayout.show(mainContainer, "LOGIN");
    }

    // ==========================================
    // LOGIN & REGISTER PANEL
    // ==========================================
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setBackground(COLOR_BG_DARK);

        // Left Panel - Branding
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 58, 138), getWidth(), getHeight(), COLOR_BG_DARK);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        JLabel lblLogo = new JLabel("APEX BANK");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblLogo.setForeground(COLOR_TEXT_LIGHT);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("Secure, Seamless, State-of-the-Art Wealth Management");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTagline.setForeground(COLOR_TEXT_MUTED);
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblLogo);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        leftPanel.add(lblTagline);
        leftPanel.add(Box.createVerticalGlue());

        // Right Panel - Login Forms (CardLayout to switch between Customer Login, Admin Login, Register)
        CardLayout loginCardLayout = new CardLayout();
        JPanel loginCards = new JPanel(loginCardLayout);
        loginCards.setBackground(COLOR_BG_DARK);

        JPanel customerLoginCard = createCustomerLoginCard(loginCardLayout, loginCards);
        JPanel adminLoginCard = createAdminLoginCard(loginCardLayout, loginCards);
        JPanel registerCard = createRegisterCard(loginCardLayout, loginCards);

        loginCards.add(customerLoginCard, "CUST_LOGIN");
        loginCards.add(adminLoginCard, "ADMIN_LOGIN");
        loginCards.add(registerCard, "REGISTER");

        panel.add(leftPanel);
        panel.add(loginCards);

        return panel;
    }

    private JPanel createCustomerLoginCard(CardLayout cardLayout, JPanel parent) {
        JPanel card = new JPanel();
        card.setBackground(COLOR_BG_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(80, 50, 50, 50));

        JLabel title = new JLabel("Access Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_LIGHT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter your banking credentials to continue");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAcc = new JLabel("ACCOUNT NUMBER");
        lblAcc.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblAcc.setForeground(COLOR_PRIMARY);
        lblAcc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfAcc = createStyledTextField();
        tfAcc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfAcc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPin = new JLabel("4-DIGIT PIN");
        lblPin.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPin.setForeground(COLOR_PRIMARY);
        lblPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfPin = createStyledPasswordField();
        pfPin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(COLOR_DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = new RoundedButton("LOG IN", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            String accNum = tfAcc.getText().trim();
            String pin = new String(pfPin.getPassword()).trim();
            Account acc = bankService.authenticate(accNum, pin);
            if (acc != null) {
                if (acc.getStatus() == AccountStatus.BLOCKED) {
                    lblError.setText("Account is blocked. Contact administrator.");
                } else {
                    lblError.setText(" ");
                    loggedInAccount = acc;
                    isAdmin = false;
                    tfAcc.setText("");
                    pfPin.setText("");
                    refreshDashboardData();
                    setupPortalSidebar();
                    mainCardLayout.show(mainContainer, "PORTAL");
                }
            } else {
                lblError.setText("Invalid account number or PIN.");
            }
        });

        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linkPanel.setBackground(COLOR_BG_DARK);
        linkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblNoAcc = new JLabel("New customer? ");
        lblNoAcc.setForeground(COLOR_TEXT_MUTED);
        lblNoAcc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel lblRegisterLink = new JLabel("Register here");
        lblRegisterLink.setForeground(COLOR_PRIMARY);
        lblRegisterLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRegisterLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblRegisterLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(parent, "REGISTER");
            }
        });

        linkPanel.add(lblNoAcc);
        linkPanel.add(lblRegisterLink);

        JPanel adminLinkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        adminLinkPanel.setBackground(COLOR_BG_DARK);
        adminLinkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAdminLink = new JLabel("Administrator portal login");
        lblAdminLink.setForeground(COLOR_TEXT_MUTED);
        lblAdminLink.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblAdminLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblAdminLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(parent, "ADMIN_LOGIN");
            }
        });
        adminLinkPanel.add(lblAdminLink);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        card.add(lblAcc);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(tfAcc);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblPin);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(pfPin);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblError);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(btnLogin);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(linkPanel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(adminLinkPanel);

        return card;
    }

    private JPanel createAdminLoginCard(CardLayout cardLayout, JPanel parent) {
        JPanel card = new JPanel();
        card.setBackground(COLOR_BG_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(80, 50, 50, 50));

        JLabel title = new JLabel("Admin Portal Access");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_LIGHT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Authorized personnel only");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("ADMIN USERNAME");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblUser.setForeground(COLOR_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfUser = createStyledTextField();
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("PASSWORD");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPass.setForeground(COLOR_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfPass = createStyledPasswordField();
        pfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(COLOR_DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = new RoundedButton("LOG IN AS ADMIN", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            String user = tfUser.getText().trim();
            String pass = new String(pfPass.getPassword()).trim();
            if (user.equals("admin") && pass.equals("admin123")) {
                lblError.setText(" ");
                loggedInAccount = null;
                isAdmin = true;
                tfUser.setText("");
                pfPass.setText("");
                refreshAdminData();
                setupPortalSidebar();
                mainCardLayout.show(mainContainer, "PORTAL");
            } else {
                lblError.setText("Invalid administrator credentials.");
            }
        });

        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linkPanel.setBackground(COLOR_BG_DARK);
        linkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCustLink = new JLabel("Go back to Customer login");
        lblCustLink.setForeground(COLOR_PRIMARY);
        lblCustLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCustLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblCustLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(parent, "CUST_LOGIN");
            }
        });
        linkPanel.add(lblCustLink);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        card.add(lblUser);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(tfUser);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblPass);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(pfPass);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblError);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(btnLogin);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(linkPanel);

        return card;
    }

    private JPanel createRegisterCard(CardLayout cardLayout, JPanel parent) {
        JPanel card = new JPanel();
        card.setBackground(COLOR_BG_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel title = new JLabel("Register Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_LIGHT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfName = createStyledTextField();
        tfName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tfName.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblName = new JLabel("FULL NAME");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblName.setForeground(COLOR_PRIMARY);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfEmail = createStyledTextField();
        tfEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tfEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblEmail = new JLabel("EMAIL ADDRESS");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblEmail.setForeground(COLOR_PRIMARY);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfPhone = createStyledTextField();
        tfPhone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tfPhone.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblPhone = new JLabel("PHONE NUMBER");
        lblPhone.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblPhone.setForeground(COLOR_PRIMARY);
        lblPhone.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfPin = createStyledTextField();
        tfPin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tfPin.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblPin = new JLabel("CREATE 4-DIGIT PIN");
        lblPin.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblPin.setForeground(COLOR_PRIMARY);
        lblPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cbType = new JComboBox<>(new String[]{"SAVINGS ($100 min)", "CURRENT ($500 min)"});
        cbType.setBackground(COLOR_CARD_BG);
        cbType.setForeground(COLOR_TEXT_LIGHT);
        cbType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        cbType.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblType = new JLabel("ACCOUNT TYPE");
        lblType.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblType.setForeground(COLOR_PRIMARY);
        lblType.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfDeposit = createStyledTextField();
        tfDeposit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tfDeposit.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblDeposit = new JLabel("INITIAL DEPOSIT AMOUNT ($)");
        lblDeposit.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblDeposit.setForeground(COLOR_PRIMARY);
        lblDeposit.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblError.setForeground(COLOR_DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnRegister = new RoundedButton("SUBMIT & CREATE", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> {
            String name = tfName.getText().trim();
            String email = tfEmail.getText().trim();
            String phone = tfPhone.getText().trim();
            String pin = tfPin.getText().trim();
            AccountType type = cbType.getSelectedIndex() == 1 ? AccountType.CURRENT : AccountType.SAVINGS;
            
            double depositAmt;
            try {
                depositAmt = Double.parseDouble(tfDeposit.getText().trim());
            } catch (NumberFormatException nfe) {
                lblError.setText("Error: Deposit amount must be numeric.");
                return;
            }

            try {
                Account createdAcc = bankService.createAccount(name, email, phone, pin, type, depositAmt);
                lblError.setText(" ");
                JOptionPane.showMessageDialog(this, 
                    "Account Created Successfully!\n\nYour Account Number is: " + createdAcc.getAccountNumber() + 
                    "\n\nPlease write this down to log in.", 
                    "Registration Successful", 
                    JOptionPane.INFORMATION_MESSAGE);

                // Clear fields
                tfName.setText("");
                tfEmail.setText("");
                tfPhone.setText("");
                tfPin.setText("");
                tfDeposit.setText("");
                
                cardLayout.show(parent, "CUST_LOGIN");
            } catch (Exception ex) {
                lblError.setText("Error: " + ex.getMessage());
            }
        });

        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linkPanel.setBackground(COLOR_BG_DARK);
        linkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHaveAcc = new JLabel("Already registered? ");
        lblHaveAcc.setForeground(COLOR_TEXT_MUTED);
        lblHaveAcc.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblLoginLink = new JLabel("Login here");
        lblLoginLink.setForeground(COLOR_PRIMARY);
        lblLoginLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLoginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblLoginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(parent, "CUST_LOGIN");
            }
        });
        linkPanel.add(lblHaveAcc);
        linkPanel.add(lblLoginLink);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(lblName);
        card.add(tfName);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblEmail);
        card.add(tfEmail);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblPhone);
        card.add(tfPhone);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblPin);
        card.add(tfPin);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblType);
        card.add(cbType);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblDeposit);
        card.add(tfDeposit);
        card.add(Box.createRigidArea(new Dimension(0, 3)));
        card.add(lblError);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(btnRegister);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(linkPanel);

        return card;
    }

    // ==========================================
    // PORTAL INTERFACE (SIDEBAR + CARD SWITCHER)
    // ==========================================
    private JPanel createPortalPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BG_DARK);

        // Sidebar Panel
        sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBackground(COLOR_BG_DARK);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_BORDER));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        // Content Area Container
        contentCardLayout = new CardLayout();
        contentContainerPanel = new JPanel(contentCardLayout);
        contentContainerPanel.setBackground(COLOR_BG_DARK);

        // Build Inner Panels
        JPanel pnlDashboard = buildDashboardPanel();
        JPanel pnlDepositWithdraw = buildDepositWithdrawPanel();
        JPanel pnlTransfer = buildTransferPanel();
        JPanel pnlProfile = buildProfilePanel();
        JPanel pnlAdmin = buildAdminPanel();

        contentContainerPanel.add(pnlDashboard, "DASHBOARD");
        contentContainerPanel.add(pnlDepositWithdraw, "DEP_WITH");
        contentContainerPanel.add(pnlTransfer, "TRANSFER");
        contentContainerPanel.add(pnlProfile, "PROFILE");
        contentContainerPanel.add(pnlAdmin, "ADMIN");

        panel.add(sidebarPanel, BorderLayout.WEST);
        panel.add(contentContainerPanel, BorderLayout.CENTER);

        return panel;
    }

    private void setupPortalSidebar() {
        sidebarPanel.removeAll();
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel lblBrand = new JLabel("  APEX PORTAL");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(COLOR_PRIMARY);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(lblBrand);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        if (isAdmin) {
            addSidebarButton("Admin Panel", "ADMIN");
        } else {
            addSidebarButton("Overview Dashboard", "DASHBOARD");
            addSidebarButton("Deposit & Withdraw", "DEP_WITH");
            addSidebarButton("Transfer Funds", "TRANSFER");
            addSidebarButton("Profile & PIN Settings", "PROFILE");
        }

        sidebarPanel.add(Box.createVerticalGlue());

        // Logout Button
        JButton btnLogout = new RoundedButton("Log Out", COLOR_DANGER, COLOR_DANGER.darker());
        btnLogout.setMaximumSize(new Dimension(180, 35));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            loggedInAccount = null;
            isAdmin = false;
            mainCardLayout.show(mainContainer, "LOGIN");
        });
        sidebarPanel.add(btnLogout);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private void addSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(COLOR_TEXT_LIGHT);
        btn.setBackground(COLOR_BG_DARK);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(COLOR_PRIMARY);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(COLOR_TEXT_LIGHT);
            }
        });

        btn.addActionListener(e -> contentCardLayout.show(contentContainerPanel, cardName));

        sidebarPanel.add(btn);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    // ==========================================
    // SIDEBAR TAB 1: OVERVIEW DASHBOARD
    // ==========================================
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(COLOR_BG_DARK);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        lblDashboardHolder = new JLabel("Welcome back, User");
        lblDashboardHolder.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblDashboardHolder.setForeground(COLOR_TEXT_LIGHT);

        JLabel lblTime = new JLabel("Apex Securities Protected Branch Operations");
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTime.setForeground(COLOR_TEXT_MUTED);

        headerPanel.add(lblDashboardHolder, BorderLayout.NORTH);
        headerPanel.add(lblTime, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Center Panel: Layout grid for Stats and Recent Transactions
        JPanel centerGrid = new JPanel(new GridBagLayout());
        centerGrid.setBackground(COLOR_BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Card 1: Balance Details Card
        JPanel cardBalance = new RoundedPanel(15, COLOR_CARD_BG);
        cardBalance.setLayout(new BoxLayout(cardBalance, BoxLayout.Y_AXIS));
        cardBalance.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblBalTitle = new JLabel("AVAILABLE BALANCE");
        lblBalTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBalTitle.setForeground(COLOR_TEXT_MUTED);

        lblDashboardBalance = new JLabel("$0.00");
        lblDashboardBalance.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblDashboardBalance.setForeground(COLOR_SUCCESS);

        lblDashboardAccNum = new JLabel("A/C Number: 0000000000");
        lblDashboardAccNum.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDashboardAccNum.setForeground(COLOR_TEXT_LIGHT);

        lblDashboardType = new JLabel("Account Type: -");
        lblDashboardType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDashboardType.setForeground(COLOR_TEXT_MUTED);

        lblDashboardStatus = new JLabel("Status: ACTIVE");
        lblDashboardStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDashboardStatus.setForeground(COLOR_SUCCESS);

        cardBalance.add(lblBalTitle);
        cardBalance.add(Box.createRigidArea(new Dimension(0, 10)));
        cardBalance.add(lblDashboardBalance);
        cardBalance.add(Box.createRigidArea(new Dimension(0, 15)));
        cardBalance.add(lblDashboardAccNum);
        cardBalance.add(Box.createRigidArea(new Dimension(0, 5)));
        cardBalance.add(lblDashboardType);
        cardBalance.add(Box.createRigidArea(new Dimension(0, 5)));
        cardBalance.add(lblDashboardStatus);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 0.3;
        gbc.insets = new Insets(0, 0, 15, 0);
        centerGrid.add(cardBalance, gbc);

        // Card 2: Recent Transactions Table Card
        JPanel cardTransactions = new RoundedPanel(15, COLOR_CARD_BG);
        cardTransactions.setLayout(new BorderLayout());
        cardTransactions.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblTxTitle = new JLabel("RECENT TRANSACTIONS");
        lblTxTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTxTitle.setForeground(COLOR_TEXT_LIGHT);
        lblTxTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        cardTransactions.add(lblTxTitle, BorderLayout.NORTH);

        // Transactions Table Setup
        String[] columnNames = {"ID", "Type", "Amount", "Timestamp", "Description"};
        transactionTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable txTable = new JTable(transactionTableModel);
        txTable.setBackground(COLOR_CARD_BG);
        txTable.setForeground(COLOR_TEXT_LIGHT);
        txTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txTable.setRowHeight(30);
        txTable.setShowGrid(false);
        txTable.setSelectionBackground(COLOR_CARD_HOVER);

        JTableHeader tableHeader = txTable.getTableHeader();
        tableHeader.setBackground(COLOR_CARD_BG);
        tableHeader.setForeground(COLOR_PRIMARY);
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));

        // Format alternating column renderers
        txTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? COLOR_CARD_BG : new Color(38, 50, 68));
                c.setForeground(COLOR_TEXT_LIGHT);
                if (column == 2) { // Amount formatting
                    String val = (String) value;
                    if (val.startsWith("-")) {
                        c.setForeground(COLOR_DANGER);
                    } else {
                        c.setForeground(COLOR_SUCCESS);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(txTable);
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);
        scrollPane.setBorder(null);
        cardTransactions.add(scrollPane, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weighty = 0.7;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerGrid.add(cardTransactions, gbc);

        panel.add(centerGrid, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDashboardData() {
        if (loggedInAccount == null) return;
        
        // Fetch fresh copy from service in case of state updates
        Account current = bankService.getAccount(loggedInAccount.getAccountNumber());
        if (current == null) return;
        loggedInAccount = current;

        // Header labels
        lblDashboardHolder.setText("Welcome back, " + current.getHolderName());
        lblDashboardBalance.setText(String.format("$%,.2f", current.getBalance()));
        lblDashboardAccNum.setText("A/C Number: " + current.getAccountNumber());
        lblDashboardType.setText("Account Type: " + current.getAccountType());
        lblDashboardStatus.setText("Status: " + current.getStatus());
        lblDashboardStatus.setForeground(current.getStatus() == AccountStatus.ACTIVE ? COLOR_SUCCESS : COLOR_DANGER);

        // Update transaction table
        transactionTableModel.setRowCount(0);
        List<Transaction> transactions = current.getTransactions();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        // Print newest transactions first
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction t = transactions.get(i);
            String formattedAmt = String.format("%.2f", t.getAmount());
            if (t.getType() == TransactionType.WITHDRAW || t.getType() == TransactionType.TRANSFER_OUT) {
                formattedAmt = "-" + formattedAmt;
            } else {
                formattedAmt = "+" + formattedAmt;
            }
            transactionTableModel.addRow(new Object[]{
                t.getId(),
                t.getType().toString(),
                formattedAmt,
                t.getTimestamp().format(formatter),
                t.getDescription()
            });
        }
    }

    // ==========================================
    // SIDEBAR TAB 2: DEPOSIT & WITHDRAW PANEL
    // ==========================================
    private JPanel buildDepositWithdrawPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBackground(COLOR_BG_DARK);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // LEFT: DEPOSIT CARD
        JPanel pnlDeposit = new RoundedPanel(15, COLOR_CARD_BG);
        pnlDeposit.setLayout(new BoxLayout(pnlDeposit, BoxLayout.Y_AXIS));
        pnlDeposit.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblDepTitle = new JLabel("DEPOSIT FUNDS");
        lblDepTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblDepTitle.setForeground(COLOR_TEXT_LIGHT);
        lblDepTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDepDesc = new JLabel("Instantly credit funds directly into your account.");
        lblDepDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDepDesc.setForeground(COLOR_TEXT_MUTED);
        lblDepDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDepAmt = new JLabel("DEPOSIT AMOUNT ($)");
        lblDepAmt.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblDepAmt.setForeground(COLOR_PRIMARY);
        lblDepAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfDepAmt = createStyledTextField();
        tfDepAmt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfDepAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDepFeedback = new JLabel(" ");
        lblDepFeedback.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDepFeedback.setForeground(COLOR_SUCCESS);
        lblDepFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Pre-set amounts buttons panel
        JPanel pnlPreSets = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        pnlPreSets.setBackground(COLOR_CARD_BG);
        pnlPreSets.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] preSetAmts = {"$100", "$500", "$1000"};
        for (String amt : preSetAmts) {
            JButton preSetBtn = new RoundedButton(amt, COLOR_BORDER, COLOR_BORDER.brighter());
            preSetBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            preSetBtn.addActionListener(e -> tfDepAmt.setText(amt.replace("$", "")));
            pnlPreSets.add(preSetBtn);
            pnlPreSets.add(Box.createRigidArea(new Dimension(5, 0)));
        }

        JButton btnDeposit = new RoundedButton("DEPOSIT", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnDeposit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnDeposit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDeposit.addActionListener(e -> {
            String amtStr = tfDepAmt.getText().trim();
            try {
                double amt = Double.parseDouble(amtStr);
                if (bankService.deposit(loggedInAccount.getAccountNumber(), amt)) {
                    lblDepFeedback.setForeground(COLOR_SUCCESS);
                    lblDepFeedback.setText("Deposit of $" + String.format("%.2f", amt) + " successful.");
                    tfDepAmt.setText("");
                    refreshDashboardData();
                }
            } catch (NumberFormatException nfe) {
                lblDepFeedback.setForeground(COLOR_DANGER);
                lblDepFeedback.setText("Error: Invalid numeric value.");
            } catch (Exception ex) {
                lblDepFeedback.setForeground(COLOR_DANGER);
                lblDepFeedback.setText("Error: " + ex.getMessage());
            }
        });

        pnlDeposit.add(lblDepTitle);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlDeposit.add(lblDepDesc);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 30)));
        pnlDeposit.add(lblDepAmt);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlDeposit.add(tfDepAmt);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlDeposit.add(pnlPreSets);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlDeposit.add(lblDepFeedback);
        pnlDeposit.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlDeposit.add(btnDeposit);
        pnlDeposit.add(Box.createVerticalGlue());

        // RIGHT: WITHDRAW CARD
        JPanel pnlWithdraw = new RoundedPanel(15, COLOR_CARD_BG);
        pnlWithdraw.setLayout(new BoxLayout(pnlWithdraw, BoxLayout.Y_AXIS));
        pnlWithdraw.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblWithTitle = new JLabel("WITHDRAW FUNDS");
        lblWithTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWithTitle.setForeground(COLOR_TEXT_LIGHT);
        lblWithTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblWithDesc = new JLabel("Instantly withdraw cash. Requires current PIN.");
        lblWithDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblWithDesc.setForeground(COLOR_TEXT_MUTED);
        lblWithDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblWithAmt = new JLabel("WITHDRAWAL AMOUNT ($)");
        lblWithAmt.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblWithAmt.setForeground(COLOR_PRIMARY);
        lblWithAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfWithAmt = createStyledTextField();
        tfWithAmt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfWithAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblWithPin = new JLabel("4-DIGIT SECURITY PIN");
        lblWithPin.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblWithPin.setForeground(COLOR_PRIMARY);
        lblWithPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfWithPin = createStyledPasswordField();
        pfWithPin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfWithPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblWithFeedback = new JLabel(" ");
        lblWithFeedback.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblWithFeedback.setForeground(COLOR_SUCCESS);
        lblWithFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnWithdraw = new RoundedButton("WITHDRAW", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnWithdraw.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnWithdraw.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnWithdraw.addActionListener(e -> {
            String amtStr = tfWithAmt.getText().trim();
            String pinStr = new String(pfWithPin.getPassword()).trim();
            try {
                double amt = Double.parseDouble(amtStr);
                if (bankService.withdraw(loggedInAccount.getAccountNumber(), amt, pinStr)) {
                    lblWithFeedback.setForeground(COLOR_SUCCESS);
                    lblWithFeedback.setText("Withdrawal of $" + String.format("%.2f", amt) + " successful.");
                    tfWithAmt.setText("");
                    pfWithPin.setText("");
                    refreshDashboardData();
                }
            } catch (NumberFormatException nfe) {
                lblWithFeedback.setForeground(COLOR_DANGER);
                lblWithFeedback.setText("Error: Invalid numeric value.");
            } catch (Exception ex) {
                lblWithFeedback.setForeground(COLOR_DANGER);
                lblWithFeedback.setText("Error: " + ex.getMessage());
            }
        });

        pnlWithdraw.add(lblWithTitle);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlWithdraw.add(lblWithDesc);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 30)));
        pnlWithdraw.add(lblWithAmt);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlWithdraw.add(tfWithAmt);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlWithdraw.add(lblWithPin);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlWithdraw.add(pfWithPin);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlWithdraw.add(lblWithFeedback);
        pnlWithdraw.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlWithdraw.add(btnWithdraw);
        pnlWithdraw.add(Box.createVerticalGlue());

        panel.add(pnlDeposit);
        panel.add(pnlWithdraw);

        return panel;
    }

    // ==========================================
    // SIDEBAR TAB 3: TRANSFER FUNDS PANEL
    // ==========================================
    private JPanel buildTransferPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BG_DARK);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel formCard = new RoundedPanel(15, COLOR_CARD_BG);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("TRANSFER FUNDS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(COLOR_TEXT_LIGHT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("Securely transfer money to another account holder in real-time.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(COLOR_TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRec = new JLabel("RECIPIENT ACCOUNT NUMBER (10 DIGITS)");
        lblRec.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblRec.setForeground(COLOR_PRIMARY);
        lblRec.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfRec = createStyledTextField();
        tfRec.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfRec.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAmt = new JLabel("TRANSFER AMOUNT ($)");
        lblAmt.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblAmt.setForeground(COLOR_PRIMARY);
        lblAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tfAmt = createStyledTextField();
        tfAmt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfAmt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPin = new JLabel("CONFIRM YOUR 4-DIGIT PIN");
        lblPin.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPin.setForeground(COLOR_PRIMARY);
        lblPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfPin = createStyledPasswordField();
        pfPin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFeedback = new JLabel(" ");
        lblFeedback.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFeedback.setForeground(COLOR_SUCCESS);
        lblFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnTransfer = new RoundedButton("INITIATE TRANSFER", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnTransfer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnTransfer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTransfer.addActionListener(e -> {
            String recipient = tfRec.getText().trim();
            String amtStr = tfAmt.getText().trim();
            String pinStr = new String(pfPin.getPassword()).trim();

            try {
                double amt = Double.parseDouble(amtStr);
                if (bankService.transfer(loggedInAccount.getAccountNumber(), recipient, amt, pinStr)) {
                    lblFeedback.setForeground(COLOR_SUCCESS);
                    lblFeedback.setText("Successfully transferred $" + String.format("%.2f", amt) + " to account " + recipient);
                    tfRec.setText("");
                    tfAmt.setText("");
                    pfPin.setText("");
                    refreshDashboardData();
                }
            } catch (NumberFormatException nfe) {
                lblFeedback.setForeground(COLOR_DANGER);
                lblFeedback.setText("Error: Invalid numeric value for amount.");
            } catch (Exception ex) {
                lblFeedback.setForeground(COLOR_DANGER);
                lblFeedback.setText("Error: " + ex.getMessage());
            }
        });

        formCard.add(title);
        formCard.add(Box.createRigidArea(new Dimension(0, 5)));
        formCard.add(desc);
        formCard.add(Box.createRigidArea(new Dimension(0, 30)));
        formCard.add(lblRec);
        formCard.add(Box.createRigidArea(new Dimension(0, 5)));
        formCard.add(tfRec);
        formCard.add(Box.createRigidArea(new Dimension(0, 15)));
        formCard.add(lblAmt);
        formCard.add(Box.createRigidArea(new Dimension(0, 5)));
        formCard.add(tfAmt);
        formCard.add(Box.createRigidArea(new Dimension(0, 15)));
        formCard.add(lblPin);
        formCard.add(Box.createRigidArea(new Dimension(0, 5)));
        formCard.add(pfPin);
        formCard.add(Box.createRigidArea(new Dimension(0, 10)));
        formCard.add(lblFeedback);
        formCard.add(Box.createRigidArea(new Dimension(0, 10)));
        formCard.add(btnTransfer);
        formCard.add(Box.createVerticalGlue());

        panel.add(formCard, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // SIDEBAR TAB 4: PROFILE & SETTINGS
    // ==========================================
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBackground(COLOR_BG_DARK);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // LEFT: PROFILE DETAILS
        JPanel pnlDetails = new RoundedPanel(15, COLOR_CARD_BG);
        pnlDetails.setLayout(new BoxLayout(pnlDetails, BoxLayout.Y_AXIS));
        pnlDetails.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("PROFILE DETAILS");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_TEXT_LIGHT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlDetails.add(lblTitle);
        pnlDetails.add(Box.createRigidArea(new Dimension(0, 25)));

        addProfileField(pnlDetails, "ACCOUNT HOLDER", () -> loggedInAccount == null ? "" : loggedInAccount.getHolderName());
        addProfileField(pnlDetails, "EMAIL ADDRESS", () -> loggedInAccount == null ? "" : loggedInAccount.getEmail());
        addProfileField(pnlDetails, "PHONE NUMBER", () -> loggedInAccount == null ? "" : loggedInAccount.getPhone());
        addProfileField(pnlDetails, "ACCOUNT CREATED", () -> {
            if (loggedInAccount == null) return "";
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return loggedInAccount.getCreatedAt().format(dtf);
        });

        // RIGHT: CHANGE SECURITY PIN
        JPanel pnlSecurity = new RoundedPanel(15, COLOR_CARD_BG);
        pnlSecurity.setLayout(new BoxLayout(pnlSecurity, BoxLayout.Y_AXIS));
        pnlSecurity.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblSecTitle = new JLabel("CHANGE SECURITY PIN");
        lblSecTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblSecTitle.setForeground(COLOR_TEXT_LIGHT);
        lblSecTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSecDesc = new JLabel("For security, do not share your PIN with anyone.");
        lblSecDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSecDesc.setForeground(COLOR_TEXT_MUTED);
        lblSecDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblOld = new JLabel("CURRENT 4-DIGIT PIN");
        lblOld.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblOld.setForeground(COLOR_PRIMARY);
        lblOld.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfOld = createStyledPasswordField();
        pfOld.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfOld.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNew = new JLabel("NEW 4-DIGIT PIN");
        lblNew.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNew.setForeground(COLOR_PRIMARY);
        lblNew.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pfNew = createStyledPasswordField();
        pfNew.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfNew.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFeedback = new JLabel(" ");
        lblFeedback.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFeedback.setForeground(COLOR_SUCCESS);
        lblFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnChangePin = new RoundedButton("UPDATE PIN", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnChangePin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnChangePin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnChangePin.addActionListener(e -> {
            String oldPin = new String(pfOld.getPassword()).trim();
            String newPin = new String(pfNew.getPassword()).trim();

            try {
                if (bankService.changePin(loggedInAccount.getAccountNumber(), oldPin, newPin)) {
                    lblFeedback.setForeground(COLOR_SUCCESS);
                    lblFeedback.setText("PIN code updated successfully.");
                    pfOld.setText("");
                    pfNew.setText("");
                    refreshDashboardData();
                }
            } catch (Exception ex) {
                lblFeedback.setForeground(COLOR_DANGER);
                lblFeedback.setText("Error: " + ex.getMessage());
            }
        });

        pnlSecurity.add(lblSecTitle);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlSecurity.add(lblSecDesc);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 25)));
        pnlSecurity.add(lblOld);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlSecurity.add(pfOld);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlSecurity.add(lblNew);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 5)));
        pnlSecurity.add(pfNew);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlSecurity.add(lblFeedback);
        pnlSecurity.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlSecurity.add(btnChangePin);
        pnlSecurity.add(Box.createVerticalGlue());

        panel.add(pnlDetails);
        panel.add(pnlSecurity);

        return panel;
    }

    private void addProfileField(JPanel panel, String title, java.util.concurrent.Callable<String> valueFetcher) {
        JLabel labelTitle = new JLabel(title);
        labelTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        labelTitle.setForeground(COLOR_PRIMARY);
        labelTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelVal = new JLabel() {
            @Override
            public String getText() {
                try {
                    return valueFetcher.call();
                } catch (Exception e) {
                    return "";
                }
            }
        };
        labelVal.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        labelVal.setForeground(COLOR_TEXT_LIGHT);
        labelVal.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelVal.setBorder(new EmptyBorder(5, 5, 15, 5));

        panel.add(labelTitle);
        panel.add(labelVal);
    }

    // ==========================================
    // SIDEBAR TAB 5: ADMINISTRATIVE PANEL
    // ==========================================
    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(COLOR_BG_DARK);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_BG_DARK);

        JLabel title = new JLabel("ADMIN CONTROL PANEL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(COLOR_TEXT_LIGHT);

        JLabel subtitle = new JLabel("Audit database records, freeze accounts, or monitor bank-wide balance metrics.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(COLOR_TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        // Grid contents
        JPanel mainGrid = new JPanel(new GridBagLayout());
        mainGrid.setBackground(COLOR_BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Search and Stats bar
        JPanel statsBar = new RoundedPanel(12, COLOR_CARD_BG);
        statsBar.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        statsBar.setBorder(new EmptyBorder(5, 5, 5, 5));

        JTextField tfSearch = createStyledTextField();
        tfSearch.setPreferredSize(new Dimension(200, 30));
        JButton btnSearch = new RoundedButton("Search Account", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        btnSearch.setPreferredSize(new Dimension(130, 30));

        JButton btnToggleBlock = new RoundedButton("Toggle Block/Unblock", COLOR_DANGER, COLOR_DANGER.darker());
        btnToggleBlock.setPreferredSize(new Dimension(170, 30));

        statsBar.add(new JLabel("Search: "));
        statsBar.getComponent(statsBar.getComponentCount() - 1).setForeground(COLOR_TEXT_LIGHT);
        statsBar.add(tfSearch);
        statsBar.add(btnSearch);
        statsBar.add(btnToggleBlock);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 0.15;
        gbc.insets = new Insets(0, 0, 15, 0);
        mainGrid.add(statsBar, gbc);

        // Account list table
        JPanel tablePanel = new RoundedPanel(12, COLOR_CARD_BG);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"A/C Number", "Holder Name", "Email Address", "Type", "Balance", "Status"};
        adminTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(adminTableModel);
        table.setBackground(COLOR_CARD_BG);
        table.setForeground(COLOR_TEXT_LIGHT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setSelectionBackground(COLOR_CARD_HOVER);

        JTableHeader headerObj = table.getTableHeader();
        headerObj.setBackground(COLOR_CARD_BG);
        headerObj.setForeground(COLOR_PRIMARY);
        headerObj.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerObj.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? COLOR_CARD_BG : new Color(38, 50, 68));
                c.setForeground(COLOR_TEXT_LIGHT);

                if (column == 5) { // Status formatting
                    String status = (String) value;
                    if ("BLOCKED".equals(status)) {
                        c.setForeground(COLOR_DANGER);
                    } else {
                        c.setForeground(COLOR_SUCCESS);
                    }
                }
                return c;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(COLOR_CARD_BG);
        sp.setBorder(null);
        tablePanel.add(sp, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weighty = 0.85;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainGrid.add(tablePanel, gbc);

        // Actions
        btnSearch.addActionListener(e -> {
            String query = tfSearch.getText().trim();
            if (query.isEmpty()) {
                refreshAdminData();
            } else {
                adminTableModel.setRowCount(0);
                List<Account> list = bankService.getAllAccounts();
                for (Account a : list) {
                    if (a.getAccountNumber().contains(query) || a.getHolderName().toLowerCase().contains(query.toLowerCase())) {
                        adminTableModel.addRow(new Object[]{
                            a.getAccountNumber(),
                            a.getHolderName(),
                            a.getEmail(),
                            a.getAccountType().toString(),
                            String.format("$%.2f", a.getBalance()),
                            a.getStatus().toString()
                        });
                    }
                }
            }
        });

        btnToggleBlock.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an account from the table first.", "Selection Needed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String accNum = (String) adminTableModel.getValueAt(selectedRow, 0);
            try {
                bankService.toggleAccountStatus(accNum);
                refreshAdminData();
                JOptionPane.showMessageDialog(this, "Account status toggled successfully.", "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Operation Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(mainGrid, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAdminData() {
        adminTableModel.setRowCount(0);
        List<Account> accounts = bankService.getAllAccounts();
        for (Account a : accounts) {
            adminTableModel.addRow(new Object[]{
                a.getAccountNumber(),
                a.getHolderName(),
                a.getEmail(),
                a.getAccountType().toString(),
                String.format("$%.2f", a.getBalance()),
                a.getStatus().toString()
            });
        }
    }

    // ==========================================
    // COMPONENT BUILDER HELPERS (STYLED)
    // ==========================================
    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(COLOR_CARD_BG);
        tf.setForeground(COLOR_TEXT_LIGHT);
        tf.setCaretColor(COLOR_TEXT_LIGHT);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return tf;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setBackground(COLOR_CARD_BG);
        pf.setForeground(COLOR_TEXT_LIGHT);
        pf.setCaretColor(COLOR_TEXT_LIGHT);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return pf;
    }

    // Custom Flat Button with Hover Animations
    private static class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color baseColor;
        private final Color hoverColor;

        public RoundedButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(COLOR_TEXT_LIGHT);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (getModel().isPressed()) {
                g2d.setColor(hoverColor.darker());
            } else if (getModel().isRollover()) {
                g2d.setColor(hoverColor);
            } else {
                g2d.setColor(baseColor);
            }
            
            g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            
            // Draw text manually to guarantee centering
            g2d.setColor(getForeground());
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(getText(), x, y);
            
            g2d.dispose();
        }
    }

    // Custom Rounded Panel
    private static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int cornerRadius;
        private final Color bgColor;

        public RoundedPanel(int radius, Color bg) {
            this.cornerRadius = radius;
            this.bgColor = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(bgColor);
            g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));
            g2d.dispose();
        }
    }
}

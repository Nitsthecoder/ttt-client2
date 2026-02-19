package ui;

import backend.User;
import backend.UserManager;
import backend.GameMode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModeSelectionUI extends JFrame {

    private final UserManager userManager;
    private final User currentUser;

    public ModeSelectionUI(UserManager userManager, User currentUser) {
        this.userManager = userManager;
        this.currentUser = currentUser;

        setTitle("Tic Tac Toe - Select Mode");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 18, 18));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(18, 18, 18));
        headerPanel.setBorder(new EmptyBorder(30, 40, 20, 40));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Select Mode");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(new Color(99, 102, 241));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Choose how you want to play");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(156, 163, 175));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(new EmptyBorder(10, 0, 0, 0));

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(new Color(18, 18, 18));
        buttonsPanel.setBorder(new EmptyBorder(20, 40, 20, 40));
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));

        JButton pvpBtn = createStyledButton("Player vs Player (Local)", new Color(16, 185, 129), new Color(5, 150, 105));
        JButton pvcBtn = createStyledButton("Player vs Computer", new Color(251, 191, 36), new Color(245, 158, 11));
        JButton createMatchBtn = createStyledButton("Create a Match (Online)", new Color(99, 102, 241), new Color(79, 70, 229));
        JButton joinMatchBtn = createStyledButton("Join a Match (Online)", new Color(139, 92, 246), new Color(124, 58, 237));

        pvpBtn.addActionListener(e -> {
            dispose();
            new GameUI(userManager, currentUser, GameMode.LOCAL_PVP, null);
        });

        pvcBtn.addActionListener(e -> {
            dispose();
            new DifficultySelectionUI(userManager, currentUser);
        });

        createMatchBtn.addActionListener(e -> {
            dispose();
            new CreateMatchUI(userManager, currentUser);
        });

        joinMatchBtn.addActionListener(e -> {
            dispose();
            new JoinMatchUI(userManager, currentUser);
        });

        buttonsPanel.add(pvpBtn);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        buttonsPanel.add(pvcBtn);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        buttonsPanel.add(createMatchBtn);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        buttonsPanel.add(joinMatchBtn);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(18, 18, 18));
        bottomPanel.setBorder(new EmptyBorder(10, 40, 40, 40));
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        JButton backBtn = createStyledButton("Back to Dashboard", new Color(55, 65, 81), new Color(75, 85, 99));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        backBtn.addActionListener(e -> {
            dispose();
            new DashboardUI(userManager, currentUser);
        });

        bottomPanel.add(backBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonsPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        button.setPreferredSize(new Dimension(350, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(hoverColor); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(bgColor); }
        });

        return button;
    }
}


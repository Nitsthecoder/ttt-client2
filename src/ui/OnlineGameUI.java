package ui;

import backend.OnlineClient;
import backend.User;
import backend.UserManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

public class OnlineGameUI extends JFrame {

    private final JButton[] buttons = new JButton[9];

    private boolean boardEnabled = true;

    private final UserManager userManager;
    private final User currentUser;

    private final OnlineClient online;
    private final String sessionId;
    private final char mySymbol; // 'X' or 'O'

    private JLabel statusLabel;
    private JLabel modeLabel;

    private String matchName = "";
    private String matchCode = "";

    // Latest server state
    private char turn = 'X';
    private char winner = ' '; // 'X','O','D',' '
    private String boardStr = "         "; // 9 chars

    public OnlineGameUI(UserManager userManager,
                        User currentUser,
                        OnlineClient online,
                        String sessionId,
                        char mySymbol) {

        this.userManager = userManager;
        this.currentUser = currentUser;
        this.online = online;
        this.sessionId = sessionId;
        this.mySymbol = mySymbol;

        setTitle("Tic Tac Toe - Online PvP");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 18, 18));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(18, 18, 18));
        headerPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Tic Tac Toe");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(new Color(99, 102, 241));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        modeLabel = new JLabel("Online PvP • You are " + mySymbol);
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        modeLabel.setForeground(new Color(99, 102, 241));
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        modeLabel.setBorder(new EmptyBorder(5, 0, 5, 0));

        statusLabel = new JLabel("Waiting for opponent / state...");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        statusLabel.setForeground(new Color(156, 163, 175));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(modeLabel);
        headerPanel.add(statusLabel);

        // Grid
        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        gridPanel.setBackground(new Color(18, 18, 18));
        gridPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        for (int i = 0; i < 9; i++) {
            JButton btn = new JButton("");
            btn.setFont(new Font("SansSerif", Font.BOLD, 60));
            btn.setFocusPainted(false);
            btn.setBackground(new Color(31, 41, 55));
            btn.setForeground(new Color(229, 231, 235));
            btn.setBorder(BorderFactory.createLineBorder(new Color(55, 65, 81), 2));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            int index = i;

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (canClick(index)) btn.setBackground(new Color(45, 55, 72));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (btn.getText().equals("")) btn.setBackground(new Color(31, 41, 55));
                }
            });

            btn.addActionListener(e -> {
                if (!canClick(index)) return;
                online.sendMove(sessionId, index);
            });

            buttons[i] = btn;
            gridPanel.add(btn);
        }

        // Bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottomPanel.setBackground(new Color(18, 18, 18));
        bottomPanel.setBorder(new EmptyBorder(10, 30, 30, 30));

        JButton backBtn = createStyledButton("Back", new Color(239, 68, 68), new Color(220, 38, 38));
        backBtn.addActionListener(e -> {
            dispose();
            new ModeSelectionUI(userManager, currentUser);
        });

        bottomPanel.add(backBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(gridPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);

        // Hook client listener so STATE updates this UI
        attachListener();

        // If window closed manually, return to mode selection
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                // no-op, we just don't want app to exit
            }
        });
    }

    // ---------------- Online wiring ----------------

    private void attachListener() {
        // OnlineClient already invokes listener on Swing thread (invokeLater),
        // but we keep UI updates safe regardless.
        // We cannot "set" a listener on your OnlineClient as-written, so:
        // The correct pattern is: create OnlineClient with a listener that calls OnlineGameUI.onState(...)
        // If you already did that, call onlineGameUI.onState(state) from there.
        //
        // So this method is intentionally empty.
        //
        // IMPORTANT: Use the helper methods below from your CreateMatchUI/JoinMatchUI listener:
        //   onlineGameUI.onState(state);
        //   onlineGameUI.onError(message);
    }

    /** Call this from OnlineClient.Listener.onState(...) */
    public void onState(Map<String, Object> state) {
        // state keys coming from server: board (String), turn (String), winner (String),
        // matchName, code, xUsername, oUsername ...
        Object b = state.get("board");
        if (b != null) boardStr = String.valueOf(b);

        Object t = state.get("turn");
        if (t != null && !String.valueOf(t).isEmpty()) turn = String.valueOf(t).charAt(0);

        Object w = state.get("winner");
        if (w != null && !String.valueOf(w).isEmpty()) winner = String.valueOf(w).charAt(0);

        Object mn = state.get("matchName");
        if (mn != null) matchName = String.valueOf(mn);

        Object cd = state.get("code");
        if (cd != null) matchCode = String.valueOf(cd);

        Object xU = state.get("xUsername");
        Object oU = state.get("oUsername");
        String xName = xU == null ? "" : String.valueOf(xU);
        String oName = oU == null ? "" : String.valueOf(oU);

        // Update header
        if (!matchName.isEmpty() && !matchCode.isEmpty()) {
            modeLabel.setText("Online PvP • You are " + mySymbol + " • " + matchName + " (" + matchCode + ")");
        } else {
            modeLabel.setText("Online PvP • You are " + mySymbol);
        }

        // Paint board
        paintBoardFromString(boardStr);

        // Update status text
        statusLabel.setText(buildStatusText(xName, oName));

        // End game dialog
        if (winner == 'X' || winner == 'O') {
            showEndDialog("Game Over", "Player " + winner + " wins!", new Color(16, 185, 129));
            disableBoard();
        } else if (winner == 'D') {
            showEndDialog("Draw", "It's a draw!", new Color(251, 191, 36));
            disableBoard();
        } else {
            // game ongoing
            setBoardEnabled(true);
        }
    }

    /** Call this from OnlineClient.Listener.onError(...) */
    public void onError(String message) {
        JOptionPane.showMessageDialog(this, message, "Online Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText(message);
    }

    // ---------------- Board logic ----------------

    private boolean canClick(int index) {
        if (!isDisplayable()) return false;
        if (!isMyTurn()) return false;
        if (winner == 'X' || winner == 'O' || winner == 'D') return false;
        if (index < 0 || index > 8) return false;

        char cell = (boardStr != null && boardStr.length() >= 9) ? boardStr.charAt(index) : ' ';
        return cell == ' ' && buttons[index].isEnabled();
    }

    private boolean isMyTurn() {
        return turn == mySymbol;
    }

    private void paintBoardFromString(String b) {
        if (b == null) return;
        if (b.length() < 9) return;

        for (int i = 0; i < 9; i++) {
            char ch = b.charAt(i);
            JButton btn = buttons[i];

            if (ch == 'X') {
                btn.setText("X");
                btn.setForeground(new Color(99, 102, 241));
                btn.setBackground(new Color(31, 41, 55));
                btn.setEnabled(false);
            } else if (ch == 'O') {
                btn.setText("O");
                btn.setForeground(new Color(239, 68, 68));
                btn.setBackground(new Color(31, 41, 55));
                btn.setEnabled(false);
            } else {
                btn.setText("");
                btn.setForeground(new Color(229, 231, 235));
                btn.setBackground(new Color(31, 41, 55));
                btn.setEnabled(true); // may be disabled by setBoardEnabled()
            }
        }

        // Respect turn / end-state
        setBoardEnabled(true);
    }

    private void setBoardEnabled(boolean enabled) {
        boolean allowClicks = enabled && winner == ' ' && isMyTurn();

        for (int i = 0; i < 9; i++) {
            // only enable empty cells if it's your turn
            char cell = (boardStr != null && boardStr.length() >= 9) ? boardStr.charAt(i) : ' ';
            if (cell == ' ') {
                buttons[i].setEnabled(allowClicks);
            } else {
                buttons[i].setEnabled(false);
            }
        }

        boardEnabled = allowClicks;
    }

    private void disableBoard() {
        for (JButton btn : buttons) btn.setEnabled(false);
        boardEnabled = false;
    }

    private String buildStatusText(String xName, String oName) {
        String whoX = xName == null || xName.isEmpty() ? "X" : ("X (" + xName + ")");
        String whoO = oName == null || oName.isEmpty() ? "O" : ("O (" + oName + ")");

        if (winner == 'X') return whoX + " wins!";
        if (winner == 'O') return whoO + " wins!";
        if (winner == 'D') return "Draw!";

        if (xName.isEmpty() || oName.isEmpty()) return "Waiting for opponent to join...";

        if (isMyTurn()) return "Your turn - Place " + mySymbol;
        return "Opponent's turn...";
    }

    // ---------------- Dialog + Buttons ----------------

    private void showEndDialog(String title, String message, Color accentColor) {
        // Avoid spamming dialog multiple times on repeated STATE updates
        if (!isDisplayable()) return;
        if (!boardEnabled && (winner == 'X' || winner == 'O' || winner == 'D')) return;

        Timer timer = new Timer(400, e -> {
            JDialog dialog = new JDialog(this, title, true);
            dialog.setSize(420, 260);
            dialog.setLocationRelativeTo(this);
            dialog.setResizable(false);

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(new Color(18, 18, 18));
            mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBackground(new Color(18, 18, 18));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
            titleLabel.setForeground(accentColor);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel messageLabel = new JLabel(message);
            messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
            messageLabel.setForeground(new Color(156, 163, 175));
            messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            messageLabel.setBorder(new EmptyBorder(15, 0, 0, 0));

            contentPanel.add(titleLabel);
            contentPanel.add(messageLabel);

            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
            buttonsPanel.setBackground(new Color(18, 18, 18));

            JButton ok = createDialogButton("OK", new Color(99, 102, 241), new Color(79, 70, 229));
            ok.addActionListener(ev -> dialog.dispose());

            JButton modes = createDialogButton("Modes", new Color(55, 65, 81), new Color(75, 85, 99));
            modes.addActionListener(ev -> {
                dialog.dispose();
                dispose();
                new ModeSelectionUI(userManager, currentUser);
            });

            buttonsPanel.add(ok);
            buttonsPanel.add(modes);

            mainPanel.add(contentPanel, BorderLayout.CENTER);
            mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private JButton createDialogButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(140, 45));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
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

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(150, 45));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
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

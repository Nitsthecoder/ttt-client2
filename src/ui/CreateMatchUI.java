package ui;

import backend.OnlineClient;
import backend.ServerConfig;
import backend.User;
import backend.UserManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

public class CreateMatchUI extends JFrame {

    private final UserManager userManager;
    private final User currentUser;

    private static final Color BG = new Color(18,18,18);
    private static final Color FIELD_BG = new Color(31,41,55);
    private static final Color BORDER = new Color(55,65,81);
    private static final Color TEXT = new Color(229,231,235);
    private static final Color MUTED = new Color(156,163,175);

    private static final Color PURPLE = new Color(99,102,241);
    private static final Color PURPLE_HOVER = new Color(79,70,229);
    private static final Color PURPLE_PRESSED = new Color(67,56,202);

    private static final Color RED = new Color(239,68,68);
    private static final Color GREEN = new Color(16,185,129);

    public CreateMatchUI(UserManager userManager, User currentUser) {
        this.userManager = userManager;
        this.currentUser = currentUser;

        setTitle("Tic Tac Toe - Create Match");
        setSize(450,420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG);

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(BG);
        header.setBorder(new EmptyBorder(35,40,10,40));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create Match");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(PURPLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Pick a name and invite your friend.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(new EmptyBorder(10,0,0,0));

        header.add(title);
        header.add(sub);

        // FORM
        JPanel form = new JPanel();
        form.setBackground(BG);
        form.setBorder(new EmptyBorder(20,40,30,40));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel matchLabel = new JLabel("Match Name");
        matchLabel.setForeground(TEXT);
        matchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        matchLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField matchField = createStyledTextField();
        matchField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton createBtn = createStyledButton("Create Match", PURPLE, PURPLE_HOVER, PURPLE_PRESSED);
        JButton backBtn = createStyledButton("Back", new Color(31,41,55), new Color(55,65,81), new Color(17,24,39));

        // IMPORTANT: Center align buttons in BoxLayout
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        backBtn.addActionListener(e -> {
            dispose();
            new ModeSelectionUI(userManager,currentUser);
        });

        createBtn.addActionListener(e -> {
            String matchName = matchField.getText().trim();
            if(matchName.isEmpty()){
                showStyledDialog(this,"Error","Match name cannot be empty.",RED);
                return;
            }

            OnlineGameUI[] gameHolder = new OnlineGameUI[1];
            OnlineClient[] clientHolder = new OnlineClient[1];

            clientHolder[0] = new OnlineClient(new OnlineClient.Listener() {
                @Override public void onHello(String wsId){}

                @Override
                public void onMatchCreated(String sessionId,String mName,String code,String symbol) {

                    showStyledDialog(CreateMatchUI.this,
                            "✓ Match created!",
                            "Name: " + mName +
                                    "\nCode: " + code +
                                    "\n\nShare name + code with your friend.",
                            GREEN
                    );

                    gameHolder[0] = new OnlineGameUI(userManager,currentUser,clientHolder[0],sessionId,symbol.charAt(0));
                }

                @Override public void onMatchJoined(String a,String b,String c,String d){}

                @Override
                public void onState(Map<String,Object> state){
                    if(gameHolder[0]!=null) gameHolder[0].onState(state);
                }

                @Override
                public void onError(String message){
                    showStyledDialog(CreateMatchUI.this,"Online Error",message,RED);
                    dispose();
                    new ModeSelectionUI(userManager,currentUser);
                }
            });

            clientHolder[0].connect(ServerConfig.WS_URL);
            clientHolder[0].createMatch(matchName,currentUser.getUsername());
        });

        form.add(matchLabel);
        form.add(Box.createRigidArea(new Dimension(0,8)));
        form.add(matchField);
        form.add(Box.createRigidArea(new Dimension(0,24)));
        form.add(createBtn);
        form.add(Box.createRigidArea(new Dimension(0,12)));
        form.add(backBtn);

        mainPanel.add(header,BorderLayout.NORTH);
        mainPanel.add(form,BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }

    // Styled Text Field
    private JTextField createStyledTextField(){
        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        f.setFont(new Font("SansSerif",Font.PLAIN,14));
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER,1),
                BorderFactory.createEmptyBorder(8,12,8,12)
        ));
        // Center in BoxLayout rows
        f.setAlignmentX(Component.CENTER_ALIGNMENT);
        return f;
    }

    // Styled Button with hover + press
    private JButton createStyledButton(String text, Color bg, Color hover, Color pressed){
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        b.setFont(new Font("SansSerif",Font.BOLD,14));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Center in BoxLayout rows
        b.setAlignmentX(Component.CENTER_ALIGNMENT);

        b.getModel().addChangeListener(e -> {
            ButtonModel m = b.getModel();
            if(m.isPressed()) b.setBackground(pressed);
            else if(m.isRollover()) b.setBackground(hover);
            else b.setBackground(bg);
        });
        return b;
    }

    // Dialog
    private void showStyledDialog(Component parent,String title,String message,Color accent){
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(parent),title,true);
        dialog.setSize(420,260);
        dialog.setLocationRelativeTo(parent);
        dialog.setResizable(false);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(22,22,22,22));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif",Font.BOLD,22));
        titleLabel.setForeground(accent);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JTextArea msg = new JTextArea(message);
        msg.setFont(new Font("SansSerif",Font.PLAIN,14));
        msg.setForeground(TEXT);
        msg.setBackground(BG);
        msg.setEditable(false);
        msg.setLineWrap(true);
        msg.setWrapStyleWord(true);
        msg.setBorder(new EmptyBorder(16,10,10,10));

        JButton ok = createStyledButton("OK",PURPLE,PURPLE_HOVER,PURPLE_PRESSED);
        ok.setPreferredSize(new Dimension(140,42));
        ok.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(BG);
        btnPanel.add(ok);

        main.add(titleLabel,BorderLayout.NORTH);
        main.add(msg,BorderLayout.CENTER);
        main.add(btnPanel,BorderLayout.SOUTH);

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }
}

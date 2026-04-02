import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

@SuppressWarnings("PrintStackTrace")
public class StudentLogin extends JPanel {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginBtn, registerBtn;

    private final MainFrame parent;

    private float hue = 0f;
    private float glow = 0f;
    private boolean glowUp = true;

    private int shimmerX = -200;

    private int[] px = new int[40];
    private int[] py = new int[40];

    private final Timer animationTimer;

    public StudentLogin(MainFrame parent) {

        this.parent = parent;

        setLayout(new GridBagLayout());

        for (int i = 0; i < 40; i++) {
            px[i] = (int) (Math.random() * 800);
            py[i] = (int) (Math.random() * 600);
        }

        animationTimer = new Timer(40, e -> {
            hue += 0.002f;

            if (glowUp) glow += 0.03;
            else glow -= 0.03;

            if (glow > 1) {
                glow = 1;
                glowUp = false;
            }
            if (glow < 0) {
                glow = 0;
                glowUp = true;
            }

            shimmerX += 6;
            if (shimmerX > 700) shimmerX = -200;

            for (int i = 0; i < 40; i++) {
                py[i]--;

                if (py[i] < 0) {
                    py[i] = getHeight();
                    px[i] = (int) (Math.random() * getWidth());
                }
            }

            repaint();
        });

        animationTimer.start();

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) animationTimer.start();
                else animationTimer.stop();
            }
        });

        JPanel card = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // GLASS EFFECT
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(255, 255, 255, 240),
                        0, h, new Color(220, 235, 255, 220));

                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 25, 25);

                g2.setStroke(new BasicStroke(3));
                g2.setColor(new Color(52, 152, 219, (int) (120 + glow * 120)));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 25, 25);

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(520, 360));
        card.setLayout(new BorderLayout());

        JPanel header = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(44, 62, 80),
                        getWidth(), 0, new Color(52, 152, 219));

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                GradientPaint shine = new GradientPaint(
                        shimmerX, 0, new Color(255, 255, 255, 0),
                        shimmerX + 140, 0, new Color(255, 255, 255, 160),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JLabel title = new JLabel("Student Login");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        header.add(title);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;

        usernameField = createTextField();
        passwordField = createPasswordField();

        JLabel emailLabel = new JLabel("Email");
        JLabel passLabel = new JLabel("Password");

        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(emailLabel, gbc);

        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(passLabel, gbc);

        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        JButton backBtn = createShimmerButton("Back",
                new Color(231, 76, 60),
                new Color(192, 57, 43));

        loginBtn = createShimmerButton("Login",
                new Color(52, 152, 219),
                new Color(41, 128, 185));

        registerBtn = createShimmerButton("Register",
                new Color(46, 204, 113),
                new Color(39, 174, 96));

        buttons.add(backBtn);
        buttons.add(loginBtn);
        buttons.add(registerBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        add(card);

        loginBtn.addActionListener(e -> login());
        backBtn.addActionListener(e -> parent.showMainMenu());
        registerBtn.addActionListener(e -> parent.showStudentRegistration());
    }

    private JTextField createTextField() {

        JTextField tf = new JTextField(12);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        tf.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 2, true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));
            }

        });

        return tf;
    }

    private JPasswordField createPasswordField() {

        JPasswordField pf = new JPasswordField(12);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        pf.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                pf.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 2, true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                pf.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));
            }

        });

        return pf;
    }

    private JButton createShimmerButton(String text, Color normal, Color hover) {

        JButton btn = new JButton(text) {

            int shine = -200;
            final Timer shineTimer;

            {
                shineTimer = new Timer(40, e -> {
                    shine += 6;
                    if (shine > 500) shine = -200;
                    repaint();
                });
                shineTimer.start();

                addHierarchyListener(e -> {
                    if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                        if (isShowing()) shineTimer.start();
                        else shineTimer.stop();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                GradientPaint shinePaint = new GradientPaint(
                        shine, 0, new Color(255, 255, 255, 0),
                        shine + 120, 0, new Color(255, 255, 255, 120),
                        true);

                g2.setPaint(shinePaint);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                super.paintComponent(g);
            }
        };

        btn.setBackground(normal);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(normal);
            }

        });

        return btn;
    }

    private void login() {

        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter credentials");
            return;
        }

        try {
            int studentId = StudentDAO.authenticate(user, pass);

            if (studentId > 0) {
                parent.showStudentDashboard(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email/password");
            }

        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        Color c1 = Color.getHSBColor(hue, 0.6f, 1f);
        Color c2 = Color.getHSBColor(hue + 0.3f, 0.6f, 1f);

        GradientPaint gp = new GradientPaint(
                0, 0, c1,
                getWidth(), getHeight(), c2);

        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(255, 255, 255, 120));

        for (int i = 0; i < 40; i++) {
            g2.fillOval(px[i], py[i], 5, 5);
        }
    }
}
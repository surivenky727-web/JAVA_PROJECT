import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JPanel {

    @SuppressWarnings("unused")
    private final MainFrame parent;

    private final DefaultTableModel model;
    private final JTable table;
    private final JButton backBtn;

    private float hue = 0f;
    private int shimmerX = -300;

    private final int[] px = new int[35];
    private final int[] py = new int[35];

    private final Timer animationTimer;

    public AdminDashboard(MainFrame parent, String adminName) {

        this.parent = parent;

        setLayout(new BorderLayout());

        for (int i = 0; i < 35; i++) {
            px[i] = (int) (Math.random() * 800);
            py[i] = (int) (Math.random() * 600);
        }

        animationTimer = new Timer(40, e -> {
            hue += 0.002f;

            shimmerX += 6;
            if (shimmerX > getWidth()) shimmerX = -300;

            for (int i = 0; i < 35; i++) {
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

        // HEADER
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(20, 20, 20),
                        getWidth(), 0, new Color(0, 120, 90));

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                GradientPaint shine = new GradientPaint(
                        shimmerX, 0, new Color(255, 255, 255, 0),
                        shimmerX + 150, 0, new Color(255, 255, 255, 150),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        header.setLayout(new BorderLayout());
        header.setPreferredSize(new Dimension(900, 70));

        JLabel adminLabel = new JLabel("Admin Dashboard - Logged in as: " + adminName);
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        adminLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        backBtn = createShimmerButton("Logout",
                new Color(231, 76, 60),
                new Color(192, 57, 43));

        header.add(adminLabel, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // TABLE
        String[] columns = {"Request ID", "Student ID", "Reason", "Start Date", "End Date", "Status", "Action"};

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.getTableHeader().setBackground(new Color(30, 30, 30));
        table.getTableHeader().setForeground(new Color(46, 204, 113));

        table.setBackground(new Color(40, 40, 40));
        table.setForeground(Color.WHITE);

        table.setSelectionBackground(new Color(46, 204, 113));
        table.setSelectionForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);

        loadRequests();

        // LOGOUT
        backBtn.addActionListener(e -> parent.showMainMenu());

        // APPROVE / REJECT
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int row = table.rowAtPoint(evt.getPoint());

                if (row >= 0) {

                    int requestId = Integer.parseInt(table.getValueAt(row, 0).toString());
                    String status = table.getValueAt(row, 5).toString();

                    if (status.equalsIgnoreCase("Pending")) {
                        String[] options = {"Approve", "Reject"};

                        int choice = JOptionPane.showOptionDialog(
                                AdminDashboard.this,
                                "Approve or Reject this request?",
                                "Action",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.QUESTION_MESSAGE,
                                null,
                                options,
                                options[0]);

                        if (choice == 0) updateStatus(requestId, "Approved");
                        else if (choice == 1) updateStatus(requestId, "Rejected");
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this,
                                "This request is already " + status);
                    }
                }
            }
        });
    }

    private void loadRequests() {
        model.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement pst = conn.prepareStatement(
                     "SELECT request_id, student_id, reason, start_date, end_date, status FROM outpass_requests");
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getInt("student_id"),
                        rs.getString("reason"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getString("status"),
                        "Click"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading requests!");
        }
    }

    private void updateStatus(int requestId, String newStatus) {
        try (Connection conn = DatabaseConnection.getConnectionOrThrow();
             PreparedStatement pst = conn.prepareStatement(
                     "UPDATE outpass_requests SET status=? WHERE request_id=?")) {

            pst.setString(1, newStatus);
            pst.setInt(2, requestId);
            pst.executeUpdate();

            loadRequests();

            JOptionPane.showMessageDialog(this, "Request " + newStatus + " successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating request!");
        }
    }

    // SHIMMER BUTTON
    private JButton createShimmerButton(String text, Color normal, Color hover) {

        JButton btn = new JButton(text) {

            int shine = -200;
            final Timer shineTimer;

            {
                shineTimer = new Timer(40, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        shine += 6;
                        if (shine > 500) shine = -200;
                        repaint();
                    }
                });
                shineTimer.start();

                addHierarchyListener(new HierarchyListener() {
                    @Override
                    public void hierarchyChanged(HierarchyEvent e) {
                        if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                            if (isShowing()) shineTimer.start();
                            else shineTimer.stop();
                        }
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
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        Color c1 = Color.getHSBColor(hue, 0.3f, 0.25f);
        Color c2 = Color.getHSBColor(hue + 0.2f, 0.3f, 0.15f);

        GradientPaint gp = new GradientPaint(
                0, 0, c1,
                getWidth(), getHeight(), c2);

        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(46, 204, 113, 120));

        for (int i = 0; i < 35; i++) {
            g2.fillOval(px[i], py[i], 5, 5);
        }
    }
}
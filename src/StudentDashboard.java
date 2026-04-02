import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

@SuppressWarnings("PrintStackTrace")
public class StudentDashboard extends JPanel {

    private JPanel sidebar;
    private JButton applyBtn, viewBtn, logoutBtn;

    private float hue = 0f;
    private int headerShimmer = -300;

    private int[] px = new int[30];
    private int[] py = new int[30];

    public StudentDashboard(MainFrame parent, int studentId) {

        setLayout(new BorderLayout());

        for(int i=0;i<30;i++){
            px[i]=(int)(Math.random()*800);
            py[i]=(int)(Math.random()*600);
        }

        Timer animation = new Timer(40,e->{

            hue += 0.002f;

            headerShimmer += 6;
            if(headerShimmer > getWidth()) headerShimmer = -300;

            for(int i=0;i<30;i++){

                py[i]--;

                if(py[i]<0){
                    py[i]=getHeight();
                    px[i]=(int)(Math.random()*getWidth());
                }
            }

            repaint();

        });

        animation.start();


        // HEADER
        JPanel header = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0,0,new Color(52,152,219),
                        getWidth(),0,new Color(155,89,182));

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                GradientPaint shine = new GradientPaint(
                        headerShimmer,0,new Color(255,255,255,0),
                        headerShimmer+150,0,new Color(255,255,255,160),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        header.setPreferredSize(new Dimension(900,60));

        JLabel title = new JLabel("Hostel Outpass Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,20));

        header.add(title);

        add(header,BorderLayout.NORTH);


        // SIDEBAR
        sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(3,1,10,10));
        sidebar.setBackground(new Color(44,62,80));
        sidebar.setPreferredSize(new Dimension(200,0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20,10,20,10));

        applyBtn = new ShimmerButton("Apply Outpass");
        viewBtn = new ShimmerButton("View Requests");
        logoutBtn = new ShimmerButton("Logout");

        styleSidebarButton(applyBtn);
        styleSidebarButton(viewBtn);
        styleSidebarButton(logoutBtn);

        sidebar.add(applyBtn);
        sidebar.add(viewBtn);
        sidebar.add(logoutBtn);

        add(sidebar,BorderLayout.WEST);


        // CENTER WRAPPER
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);


        // DASHBOARD CARD
        JPanel dashboardCard = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w=getWidth();
                int h=getHeight();

                GradientPaint gp = new GradientPaint(
                        0,0,new Color(255,255,255),
                        w,h,new Color(230,240,255));

                g2.setPaint(gp);
                g2.fillRoundRect(0,0,w,h,25,25);

                g2.setStroke(new BasicStroke(3));
                g2.setColor(new Color(120,160,255,120));
                g2.drawRoundRect(0,0,w-1,h-1,25,25);

                super.paintComponent(g);
            }
        };

        dashboardCard.setOpaque(false);
        dashboardCard.setPreferredSize(new Dimension(420,220));
        dashboardCard.setLayout(new BorderLayout());


        String studentName = "";

        try {
            studentName = StudentDAO.getStudentName(studentId);
        } catch (java.sql.SQLException e) {
        }

        JLabel welcome = new JLabel(
                "Welcome " + (studentName != null ? studentName : "") + "!",
                SwingConstants.CENTER);

        welcome.setFont(new Font("Segoe UI",Font.BOLD,24));

        JLabel subtitle = new JLabel(
                "Manage your hostel outpass requests easily",
                SwingConstants.CENTER);

        subtitle.setFont(new Font("Segoe UI",Font.PLAIN,14));
        subtitle.setForeground(new Color(120,120,120));

        JPanel textPanel = new JPanel(new GridLayout(2,1));
        textPanel.setOpaque(false);
        textPanel.add(welcome);
        textPanel.add(subtitle);

        dashboardCard.add(textPanel,BorderLayout.CENTER);

        centerWrapper.add(dashboardCard);

        add(centerWrapper,BorderLayout.CENTER);


        // BUTTON ACTIONS
        applyBtn.addActionListener(e -> parent.showApplyOutpass(studentId));
        viewBtn.addActionListener(e -> parent.showViewRequests(studentId));
        logoutBtn.addActionListener(e -> parent.showMainMenu());

        slideSidebar();
    }


    // SIDEBAR BUTTON STYLE
    private void styleSidebarButton(JButton btn){

        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);

        final float[] hueValue = {(float)Math.random()};

        Timer colorAnim = new Timer(50,e->{

            if(!btn.getModel().isRollover()){

                hueValue[0]+=0.01f;

                btn.setBackground(Color.getHSBColor(hueValue[0],0.6f,0.8f));

                btn.repaint();
            }

        });

        colorAnim.start();

        btn.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent e){

                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.setBackground(btn.getBackground().brighter());

            }

            @Override
            public void mouseExited(MouseEvent e){

                btn.setBackground(btn.getBackground().darker());

            }
        });
    }


    // SIDEBAR SLIDE ANIMATION
    private void slideSidebar(){

        sidebar.setLocation(-200,0);

        Timer timer = new Timer(5,null);

        timer.addActionListener(e -> {

            int x = sidebar.getX();

            if(x < 0){
                sidebar.setLocation(x+5,sidebar.getY());
            } else {
                timer.stop();
            }
        });

        timer.start();
    }


    @Override
    protected void paintComponent(Graphics g){

        super.paintComponent(g);

        Graphics2D g2=(Graphics2D)g;

        Color c1 = Color.getHSBColor(hue,0.3f,1f);
        Color c2 = Color.getHSBColor(hue+0.2f,0.3f,1f);

        GradientPaint gp = new GradientPaint(
                0,0,c1,
                getWidth(),getHeight(),c2);

        g2.setPaint(gp);
        g2.fillRect(0,0,getWidth(),getHeight());

        g2.setColor(new Color(255,255,255,120));

        for(int i=0;i<30;i++){
            g2.fillOval(px[i],py[i],4,4);
        }
    }


    // SHIMMER BUTTON CLASS
    class ShimmerButton extends JButton{

        int shine = -200;

        public ShimmerButton(String text){

            super(text);

            Timer t = new Timer(40,e->{

                shine+=6;

                if(shine>400) shine=-200;

                repaint();

            });

            t.start();
        }

        @Override
        protected void paintComponent(Graphics g){

            Graphics2D g2=(Graphics2D)g;

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);

            GradientPaint shinePaint = new GradientPaint(
                    shine,0,new Color(255,255,255,0),
                    shine+120,0,new Color(255,255,255,150),
                    true);

            g2.setPaint(shinePaint);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);

            super.paintComponent(g);
        }
    }
}
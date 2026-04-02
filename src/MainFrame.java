import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel container;

    public MainFrame(){

        setTitle("Digital Outpass System");
        setSize(900,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        add(container);

        showMainMenu();

        setVisible(true);
    }

    public final void showMainMenu(){

        JPanel panel = new JPanel(){

            float hue = 0f;

            int titleShine = -200;
            int btn1Shine = -150;
            int btn2Shine = 500;
            int btn3Shine = -300;

            int[] px = new int[40];
            int[] py = new int[40];

            {
                setLayout(new GridBagLayout());

                for(int i=0;i<40;i++){
                    px[i]=(int)(Math.random()*800);
                    py[i]=(int)(Math.random()*600);
                }

                Timer animation = new Timer(40,e->{

                    hue+=0.002f;

                    titleShine += 6;
                    btn1Shine += 5;
                    btn2Shine -= 5;
                    btn3Shine += 4;

                    if(titleShine>1000) titleShine=-200;
                    if(btn1Shine>1000) btn1Shine=-200;
                    if(btn2Shine<-200) btn2Shine=900;
                    if(btn3Shine>1000) btn3Shine=-200;

                    for(int i=0;i<40;i++){

                        py[i]--;

                        if(py[i]<0){
                            py[i]=getHeight();
                            px[i]=(int)(Math.random()*getWidth());
                        }
                    }

                    repaint();
                });

                animation.start();
            }

            @Override
            protected void paintComponent(Graphics g){

                super.paintComponent(g);

                Graphics2D g2=(Graphics2D)g;

                Color c1 = Color.getHSBColor(hue,0.6f,1f);
                Color c2 = Color.getHSBColor(hue+0.25f,0.6f,1f);

                GradientPaint gp = new GradientPaint(
                        0,0,c1,
                        getWidth(),getHeight(),c2);

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                g2.setColor(new Color(255,255,255,120));

                for(int i=0;i<40;i++){
                    g2.fillOval(px[i],py[i],5,5);
                }
            }
        };


        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15,15,15,15);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // TITLE WITH SHIMMER
        JLabel title = new JLabel("Digital Hostel Outpass System"){
            int shineX = -200;

            {
                Timer t = new Timer(40,e->{
                    shineX+=6;
                    if(shineX>800) shineX=-200;
                    repaint();
                });
                t.start();
            }

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());

                FontMetrics fm=g2.getFontMetrics();
                int x=(getWidth()-fm.stringWidth(getText()))/2;
                int y=fm.getAscent();

                g2.drawString(getText(),x,y);

                GradientPaint shine = new GradientPaint(
                        shineX,0,new Color(255,255,255,0),
                        shineX+120,0,new Color(255,255,255,180),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        title.setFont(new Font("Segoe UI",Font.BOLD,32));
        title.setForeground(Color.WHITE);

        gbc.gridy = 0;
        panel.add(title,gbc);


        JButton studentLogin = createAnimatedButton(
                "Student Login",
                new Color(52,152,219),
                new Color(41,128,185),
                5
        );

        JButton register = createAnimatedButton(
                "Student Register",
                new Color(46,204,113),
                new Color(39,174,96),
                -4
        );

        JButton adminLogin = createAnimatedButton(
                "Admin Login",
                new Color(231,76,60),
                new Color(192,57,43),
                6
        );


        gbc.gridy = 1;
        panel.add(studentLogin,gbc);

        gbc.gridy = 2;
        panel.add(register,gbc);

        gbc.gridy = 3;
        panel.add(adminLogin,gbc);


        container.add(panel,"menu");

        studentLogin.addActionListener(e -> showStudentLogin());
        register.addActionListener(e -> showStudentRegistration());
        adminLogin.addActionListener(e -> showAdminLogin());

        cardLayout.show(container,"menu");
    }



    // SHIMMER BUTTON
    private JButton createAnimatedButton(String text, Color normal, Color hover, int direction){

        JButton btn = new JButton(text){

            int shine = -200;

            {
                Timer timer = new Timer(40,e->{

                    shine += direction;

                    if(shine > 800) shine = -200;
                    if(shine < -200) shine = 800;

                    repaint();
                });

                timer.start();
            }

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setColor(getBackground());
                g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);

                GradientPaint shinePaint = new GradientPaint(
                        shine,0,new Color(255,255,255,0),
                        shine+120,0,new Color(255,255,255,120),
                        true);

                g2.setPaint(shinePaint);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);

                super.paintComponent(g);
            }
        };

        btn.setBackground(normal);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,18));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(250,50));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);

        btn.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent e){
                btn.setBackground(hover);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e){
                btn.setBackground(normal);
            }
        });

        return btn;
    }



    public final void showStudentLogin(){

        StudentLogin panel = new StudentLogin(this);
        container.add(panel,"studentLogin");
        cardLayout.show(container,"studentLogin");
    }

    public final void showStudentRegistration(){

        StudentRegistration panel = new StudentRegistration(this);
        container.add(panel,"register");
        cardLayout.show(container,"register");
    }

    public final void showAdminLogin(){

        AdminLogin panel = new AdminLogin(this);
        container.add(panel,"adminLogin");
        cardLayout.show(container,"adminLogin");
    }

    public final void showStudentDashboard(int studentId){

        StudentDashboard panel = new StudentDashboard(this,studentId);
        container.add(panel,"studentDash");
        cardLayout.show(container,"studentDash");
    }

    public final void showApplyOutpass(int studentId){

        ApplyOutpass panel = new ApplyOutpass(this,studentId);
        container.add(panel,"apply");
        cardLayout.show(container,"apply");
    }

    public final void showViewRequests(int studentId){

        ViewRequests panel = new ViewRequests(this,studentId);
        container.add(panel,"viewReq");
        cardLayout.show(container,"viewReq");
    }

    public final void showAdminDashboard(String adminName){

        AdminDashboard panel = new AdminDashboard(this, adminName);
        container.add(panel,"adminDash");
        cardLayout.show(container,"adminDash");
    }
}
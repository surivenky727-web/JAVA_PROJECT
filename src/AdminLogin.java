import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

@SuppressWarnings({"PrintStackTrace","ResultOfObjectAllocationIgnored"})
public class AdminLogin extends JPanel {

    private final JTextField userField;
    private final JPasswordField passField;
    private final JButton loginBtn;

    private float hue = 0f;
    private float glow = 0f;
    private boolean glowUp = true;

    private int shimmerX = -200;

    private int[] px = new int[40];
    private int[] py = new int[40];

    public AdminLogin(MainFrame parent){

        setLayout(new GridBagLayout());

        for(int i=0;i<40;i++){
            px[i]=(int)(Math.random()*800);
            py[i]=(int)(Math.random()*600);
        }

        Timer timer = new Timer(40,e->{

            hue += 0.002f;

            if(glowUp) glow+=0.03;
            else glow-=0.03;

            if(glow>1) glowUp=false;
            if(glow<0) glowUp=true;

            shimmerX += 6;
            if(shimmerX > 700) shimmerX = -200;

            for(int i=0;i<40;i++){
                py[i]--;
                if(py[i]<0){
                    py[i]=getHeight();
                    px[i]=(int)(Math.random()*getWidth());
                }
            }

            repaint();
        });

        timer.start();


        // CARD PANEL
        JPanel card = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w=getWidth();
                int h=getHeight();

                // GLASS EFFECT INSIDE CARD
                GradientPaint gp = new GradientPaint(
                        0,0,new Color(255,255,255,240),
                        0,h,new Color(220,235,255,220));

                g2.setPaint(gp);
                g2.fillRoundRect(0,0,w,h,25,25);

                g2.setStroke(new BasicStroke(3));
                g2.setColor(new Color(52,152,219,(int)(120+glow*120)));
                g2.drawRoundRect(1,1,w-2,h-2,25,25);

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        // INCREASED CARD SIZE
        card.setPreferredSize(new Dimension(520,340));

        card.setLayout(new BorderLayout());


        // HEADER
        JPanel header = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                GradientPaint gp=new GradientPaint(
                        0,0,new Color(44,62,80),
                        getWidth(),0,new Color(52,152,219));

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                GradientPaint shine = new GradientPaint(
                        shimmerX,0,new Color(255,255,255,0),
                        shimmerX+140,0,new Color(255,255,255,160),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        JLabel title = new JLabel("Admin Login");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,22));

        header.add(title);


        // FORM
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(25,40,20,40));
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.anchor = GridBagConstraints.WEST;

        userField = createTextField();
        passField = createPasswordField();

        JLabel userLabel = new JLabel("Username");
        JLabel passLabel = new JLabel("Password");

        userLabel.setFont(new Font("Segoe UI",Font.BOLD,14));
        passLabel.setFont(new Font("Segoe UI",Font.BOLD,14));

        gbc.gridx=0; gbc.gridy=0;
        form.add(userLabel,gbc);

        gbc.gridx=1;
        form.add(userField,gbc);

        gbc.gridx=0; gbc.gridy=1;
        form.add(passLabel,gbc);

        gbc.gridx=1;
        form.add(passField,gbc);


        // BUTTON PANEL
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        JButton backBtn = createShimmerButton("Back",
                new Color(231,76,60),
                new Color(192,57,43));

        loginBtn = createShimmerButton("Login",
                new Color(52,152,219),
                new Color(41,128,185));

        buttons.add(backBtn);
        buttons.add(loginBtn);


        // ACTIONS
        backBtn.addActionListener(e -> parent.showMainMenu());

        loginBtn.addActionListener(e -> {

            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this,"Enter credentials");
                return;
            }

            try{

                int adminId = AdminDAO.authenticate(user,pass);

                if(adminId>0){
                    parent.showAdminDashboard(user);
                }else{
                    JOptionPane.showMessageDialog(this,"Invalid admin credentials");
                }

            }catch(java.sql.SQLException ex){

                JOptionPane.showMessageDialog(this,"Login error: "+ex.getMessage());

            }

        });


        card.add(header,BorderLayout.NORTH);
        card.add(form,BorderLayout.CENTER);
        card.add(buttons,BorderLayout.SOUTH);

        add(card);
    }


    private JTextField createTextField(){

        JTextField tf = new JTextField(10);
        tf.setFont(new Font("Segoe UI",Font.PLAIN,14));

        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180,180,180),1,true),
                BorderFactory.createEmptyBorder(5,8,5,8)
        ));

        tf.addFocusListener(new FocusAdapter(){

            @Override
            public void focusGained(FocusEvent e){
                tf.setBorder(BorderFactory.createLineBorder(new Color(52,152,219),2,true));
            }

            @Override
            public void focusLost(FocusEvent e){
                tf.setBorder(BorderFactory.createLineBorder(new Color(180,180,180),1,true));
            }

        });

        return tf;
    }


    private JPasswordField createPasswordField(){

        JPasswordField pf = new JPasswordField(10);
        pf.setFont(new Font("Segoe UI",Font.PLAIN,14));

        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180,180,180),1,true),
                BorderFactory.createEmptyBorder(5,8,5,8)
        ));

        return pf;
    }


    // SHIMMER BUTTON
    private JButton createShimmerButton(String text, Color normal, Color hover){

        JButton btn = new JButton(text){

            int shine=-200;

            {
                Timer t = new Timer(40,e->{
                    shine+=6;
                    if(shine>500) shine=-200;
                    repaint();
                });
                t.start();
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
        btn.setFont(new Font("Segoe UI",Font.BOLD,14));
        btn.setFocusPainted(false);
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


    @Override
    protected void paintComponent(Graphics g){

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        Color c1 = Color.getHSBColor(hue,0.6f,1f);
        Color c2 = Color.getHSBColor(hue+0.3f,0.6f,1f);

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
}
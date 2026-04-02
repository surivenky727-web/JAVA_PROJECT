import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ViewRequests extends JPanel {

    private float hue = 0f;
    private float glow = 0f;
    private boolean glowUp = true;

    private int shimmerX = -200;

    private int[] px = new int[40];
    private int[] py = new int[40];

    public ViewRequests(MainFrame parent, int studentId){

        setLayout(new GridBagLayout());

        for(int i=0;i<40;i++){
            px[i]=(int)(Math.random()*800);
            py[i]=(int)(Math.random()*600);
        }

        Timer animation = new Timer(40,e->{

            hue+=0.002f;

            if(glowUp) glow+=0.03;
            else glow-=0.03;

            if(glow>1) glowUp=false;
            if(glow<0) glowUp=true;

            shimmerX+=6;
            if(shimmerX>800) shimmerX=-200;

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


        // MAIN CARD
        JPanel card = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w=getWidth();
                int h=getHeight();

                // NEW GRADIENT GLASS EFFECT
                GradientPaint gp = new GradientPaint(
                        0,0,new Color(255,255,255,230),
                        0,h,new Color(240,240,255,220));

                g2.setPaint(gp);
                g2.fillRoundRect(0,0,w,h,20,20);

                // Glow border
                g2.setStroke(new BasicStroke(3));
                g2.setColor(new Color(52,152,219,(int)(120+glow*120)));
                g2.drawRoundRect(1,1,w-2,h-2,20,20);

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(800,440));
        card.setLayout(new BorderLayout());


        // HEADER WITH SHIMMER
        JPanel header = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                GradientPaint gp=new GradientPaint(
                        0,0,new Color(44,62,80),
                        getWidth(),0,new Color(52,152,219));

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                // SHIMMER EFFECT
                GradientPaint shine = new GradientPaint(
                        shimmerX,0,new Color(255,255,255,0),
                        shimmerX+150,0,new Color(255,255,255,160),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        JLabel title = new JLabel("My Outpass Requests");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,20));

        header.add(title);


        // TABLE DATA
        String[] columns={"ID","Reason","From","To","Status"};

        java.util.List<OutpassRequest> requests;

        try {
            requests = OutpassDAO.getRequestsByStudent(studentId);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(null,"Unable to load requests: "+ex.getMessage());
            requests = new java.util.ArrayList<>();
        }

        Object[][] data = new Object[requests.size()][];

        for (int i = 0; i < requests.size(); i++) {

            OutpassRequest r = requests.get(i);

            data[i] = new Object[]{
                    r.getRequestId(),
                    r.getReason(),
                    r.getStartDate(),
                    r.getEndDate(),
                    r.getStatus()
            };
        }


        JTable table = new JTable(data,columns);

        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI",Font.PLAIN,14));

        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,14));
        table.getTableHeader().setBackground(new Color(44,62,80));
        table.getTableHeader().setForeground(Color.WHITE);

        table.setGridColor(new Color(220,220,220));
        table.setSelectionBackground(new Color(52,152,219));
        table.setSelectionForeground(Color.WHITE);


        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));


        // BUTTON
        JButton backBtn = createShimmerButton("Back",
                new Color(231,76,60),
                new Color(192,57,43));

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(backBtn);

        backBtn.addActionListener(e -> parent.showStudentDashboard(studentId));


        card.add(header,BorderLayout.NORTH);
        card.add(scroll,BorderLayout.CENTER);
        card.add(bottom,BorderLayout.SOUTH);

        add(card);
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
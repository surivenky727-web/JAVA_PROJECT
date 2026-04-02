import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.Date;
import javax.swing.*;

@SuppressWarnings("PrintStackTrace")
public class ApplyOutpass extends JPanel {

    private JTextArea reasonField;
    private JSpinner fromDate, toDate;
    private JButton submitBtn;

    private MainFrame parentFrame;
    private int studentIdValue;

    private float hue = 0f;
    private float glow = 0f;
    private boolean glowUp = true;

    private int shimmerX = -200;

    private int[] px = new int[35];
    private int[] py = new int[35];

    public ApplyOutpass(MainFrame parent, int studentId){

        this.parentFrame = parent;
        this.studentIdValue = studentId;

        setLayout(new GridBagLayout());

        for(int i=0;i<35;i++){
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
            if(shimmerX>600) shimmerX=-200;

            for(int i=0;i<35;i++){

                py[i]--;

                if(py[i]<0){
                    py[i]=getHeight();
                    px[i]=(int)(Math.random()*getWidth());
                }
            }

            repaint();

        });

        animation.start();


        // CARD PANEL
        JPanel card = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w=getWidth();
                int h=getHeight();

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0,0,w,h,20,20);

                g2.setStroke(new BasicStroke(3));
                g2.setColor(new Color(155,89,182,(int)(120+glow*120)));
                g2.drawRoundRect(1,1,w-2,h-2,20,20);

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(450,340));
        card.setLayout(new BorderLayout());


        // HEADER
        JPanel header = new JPanel(){

            @Override
            protected void paintComponent(Graphics g){

                Graphics2D g2=(Graphics2D)g;

                GradientPaint gp=new GradientPaint(
                        0,0,new Color(142,68,173),
                        getWidth(),0,new Color(52,152,219));

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                GradientPaint shine = new GradientPaint(
                        shimmerX,0,new Color(255,255,255,0),
                        shimmerX+120,0,new Color(255,255,255,160),
                        true);

                g2.setPaint(shine);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        JLabel title = new JLabel("Apply Outpass");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,20));

        header.add(title);


        // FORM PANEL
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20,25,10,25));
        form.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.anchor = GridBagConstraints.WEST;


        // REASON BOX (LARGE)
        reasonField = new JTextArea(4,18);
        reasonField.setFont(new Font("Segoe UI",Font.PLAIN,14));
        reasonField.setLineWrap(true);
        reasonField.setWrapStyleWord(true);

        JScrollPane reasonScroll = new JScrollPane(reasonField);
        reasonScroll.setPreferredSize(new Dimension(220,90));


        // DATE PICKERS
        fromDate = new JSpinner(new SpinnerDateModel());
        toDate = new JSpinner(new SpinnerDateModel());

        JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromDate,"yyyy-MM-dd");
        JSpinner.DateEditor toEditor = new JSpinner.DateEditor(toDate,"yyyy-MM-dd");

        fromDate.setEditor(fromEditor);
        toDate.setEditor(toEditor);


        JLabel reasonLabel = new JLabel("Reason");
        JLabel fromLabel = new JLabel("From Date");
        JLabel toLabel = new JLabel("To Date");

        reasonLabel.setFont(new Font("Segoe UI",Font.BOLD,14));
        fromLabel.setFont(new Font("Segoe UI",Font.BOLD,14));
        toLabel.setFont(new Font("Segoe UI",Font.BOLD,14));


        gbc.gridx=0; gbc.gridy=0;
        form.add(reasonLabel,gbc);
        gbc.gridx=1;
        form.add(reasonScroll,gbc);

        gbc.gridx=0; gbc.gridy=1;
        form.add(fromLabel,gbc);
        gbc.gridx=1;
        form.add(fromDate,gbc);

        gbc.gridx=0; gbc.gridy=2;
        form.add(toLabel,gbc);
        gbc.gridx=1;
        form.add(toDate,gbc);


        // BUTTON PANEL
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);

        JButton backBtn = createShimmerButton("Back",
                new Color(231,76,60),
                new Color(192,57,43));

        submitBtn = createShimmerButton("Submit Request",
                new Color(155,89,182),
                new Color(142,68,173));

        buttonPanel.add(backBtn);
        buttonPanel.add(submitBtn);


        backBtn.addActionListener(e -> parentFrame.showStudentDashboard(studentIdValue));


        submitBtn.addActionListener(e -> {

            String reason = reasonField.getText().trim();

            if (reason.isEmpty()) {
                JOptionPane.showMessageDialog(this,"Reason is required");
                return;
            }

            try {

                Date fromValue = (Date) fromDate.getValue();
                Date toValue = (Date) toDate.getValue();

                LocalDate start = fromValue.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate();

                LocalDate end = toValue.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate();

                boolean ok = OutpassDAO.applyOutpass(studentIdValue,reason,start,end);

                if(ok){
                    JOptionPane.showMessageDialog(this,"Request Submitted Successfully");
                    parentFrame.showStudentDashboard(studentIdValue);
                }else{
                    JOptionPane.showMessageDialog(this,"Failed to submit request");
                }

            } catch (java.sql.SQLException ex) {

                JOptionPane.showMessageDialog(this,"Database Error: "+ex.getMessage());
            }

        });


        card.add(header,BorderLayout.NORTH);
        card.add(form,BorderLayout.CENTER);
        card.add(buttonPanel,BorderLayout.SOUTH);

        add(card);
    }


    // SHIMMER BUTTON
    private JButton createShimmerButton(String text, Color normal, Color hover){

        JButton btn = new JButton(text){

            int shine=-200;

            {
                Timer t = new Timer(40,e->{
                    shine+=6;
                    if(shine>600) shine=-200;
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

        Color c1 = Color.getHSBColor(hue,0.5f,1f);
        Color c2 = Color.getHSBColor(hue+0.25f,0.5f,1f);

        GradientPaint gp = new GradientPaint(
                0,0,c1,
                getWidth(),getHeight(),c2);

        g2.setPaint(gp);
        g2.fillRect(0,0,getWidth(),getHeight());

        g2.setColor(new Color(255,255,255,120));

        for(int i=0;i<35;i++){
            g2.fillOval(px[i],py[i],5,5);
        }
    }
}
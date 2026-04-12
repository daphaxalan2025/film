package parent;

import config.activitylogger;
import config.config;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import session.UserSession;

public class pticket extends javax.swing.JFrame {
 
    private config db;
    private int movieId;
    private int screeningId;

    // ✅ FIX: declare these properly
    private String screeningDate = "";
    private String screeningStartTime = "";
    private String screeningEndTime = "";

    private JLabel[] seatLabels;
    private String[] seatNumbers;
    private String selectedSeat = "";

    private double moviePrice = 0;
    private boolean isInitializing = true;
    
    public pticket(int movieId, int screeningId) {
    //if (!UserSession.requireLogin(this))return;
    initComponents();
        this.db = new config();
        this.movieId = movieId;
        this.screeningId = screeningId;
  
        initializeSeats();
        setupComboBoxItems();
        setupTicketTypeListener();

        loadCinemas();
        setupCinemaListener();
        setupScreeningSelectors();

        loadMovieDetails();
        loadSeatAvailability();

        u_id.setText(String.valueOf(UserSession.getCurrentUserId()));
        mid.setText(String.valueOf(movieId));

        tCode.setText("TIX-" + movieId + "-" + System.currentTimeMillis());

        seatnum.setEditable(false);
        tv.setVisible(true); // ALWAYS visible

        isInitializing = false;
        
    }
    
    public pticket() {
       //if (!UserSession.requireLogin(this))return;  
        initComponents();
         this.db = new config();

        initializeSeats();
        setupComboBoxItems();

        loadCinemas();
        setupCinemaListener();
        setupScreeningSelectors();

        tv.setVisible(true);

        isInitializing = false;

    }
    
    private void setupComboBoxItems() {
        ticket_type.removeAllItems();
        ticket_type.addItem("Physical");
        ticket_type.addItem("Online");

        cine_name.removeAllItems();
        hall_num.removeAllItems();
        screening_date.removeAllItems();
        start_time.removeAllItems();
    }

    private void initializeSeats() {
        seatLabels = new JLabel[]{a1,a2,a3,a4,a5,a6,a7,a8,a9,b1,b2,b3,b4,b5,b6,b7,b8,b9};
        seatNumbers = new String[]{"A1","A2","A3","A4","A5","A6","A7","A8","A9","B1","B2","B3","B4","B5","B6","B7","B8","B9"};
    }

    private void loadSeatAvailability() {
        try {
            if (screeningId == 0) return;

            String sql = "SELECT seatnum FROM tbl_tickets WHERE sid=? AND status!='Cancelled'";
            List<Map<String, Object>> booked = db.fetchRecords(sql, screeningId);

            for (int i = 0; i < seatLabels.length; i++) {
                String s = seatNumbers[i];
                boolean taken = false;

                for (Map<String, Object> m : booked) {
                    if (s.equals(m.get("seatnum"))) {
                        taken = true;
                        break;
                    }
                }

                for (MouseListener ml : seatLabels[i].getMouseListeners()) {
                    seatLabels[i].removeMouseListener(ml);
                }

                if (taken) {
                    seatLabels[i].setEnabled(false);
                } else {
                    seatLabels[i].setEnabled(true);
                    seatLabels[i].addMouseListener(getSeatMouseListener());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private MouseAdapter getSeatMouseListener() {
        return new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JLabel clicked = (JLabel) e.getSource();

                for (int i = 0; i < seatLabels.length; i++) {
                    if (seatLabels[i] == clicked) {
                        selectedSeat = seatNumbers[i];
                        seatnum.setText(selectedSeat);
                    }
                }
            }
        };
    }

    private void setSeatsEnabled(boolean enabled) {
        for (JLabel seat : seatLabels) {
            if (seat == null) continue;

            for (MouseListener ml : seat.getMouseListeners()) {
                seat.removeMouseListener(ml);
            }

            if (enabled && seat.isEnabled()) {
                seat.addMouseListener(getSeatMouseListener());
                seat.setCursor(new Cursor(Cursor.HAND_CURSOR));
            } else {
                seat.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }
    
       private void loadCinemas() {
        try {
            cine_name.removeAllItems();

            String sql = "SELECT cine_name FROM tbl_cinema WHERE status='Active'";
            List<Map<String, Object>> res = db.fetchRecords(sql);

            for (Map<String, Object> row : res) {
                cine_name.addItem(row.get("cine_name").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupCinemaListener() {
        cine_name.addActionListener(e -> {
            if (isInitializing) return;

            loadCinemaLocation();
            loadHallNumbers();
        });
    }

    private void loadCinemaLocation() {
        try {
            if (cine_name.getSelectedItem() == null) return;

            String cname = cine_name.getSelectedItem().toString();

            String sql = "SELECT location FROM tbl_cinema WHERE cine_name=?";
            List<Map<String, Object>> res = db.fetchRecords(sql, cname);

            if (!res.isEmpty()) {
                location.setText(res.get(0).get("location").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadHallNumbers() {
        try {
            hall_num.removeAllItems();
            screening_date.removeAllItems();
            start_time.removeAllItems();

            if (cine_name.getSelectedItem() == null) return;

            String cname = cine_name.getSelectedItem().toString();

            String sql = "SELECT DISTINCT s.hall_num " +
                    "FROM tbl_screening s " +
                    "JOIN tbl_cinema c ON s.cid = c.cid " +
                    "WHERE s.mid=? AND c.cine_name=?";

            List<Map<String, Object>> res = db.fetchRecords(sql, movieId, cname);

            for (Map<String, Object> row : res) {
                hall_num.addItem(row.get("hall_num").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

        private void setupScreeningSelectors() {
        hall_num.addActionListener(e -> loadDates());
        screening_date.addActionListener(e -> loadTimes());
        start_time.addActionListener(e -> loadSelectedScreening());
    }

    private void loadDates() {
        try {
            screening_date.removeAllItems();
            start_time.removeAllItems();

            if (hall_num.getSelectedItem() == null || cine_name.getSelectedItem() == null) return;

            int hall = Integer.parseInt(hall_num.getSelectedItem().toString());
            String cname = cine_name.getSelectedItem().toString();

            String sql = "SELECT DISTINCT s.screening_date " +
                    "FROM tbl_screening s " +
                    "JOIN tbl_cinema c ON s.cid = c.cid " +
                    "WHERE s.mid=? AND s.hall_num=? AND c.cine_name=?";

            List<Map<String, Object>> res = db.fetchRecords(sql, movieId, hall, cname);

            for (Map<String, Object> row : res) {
                screening_date.addItem(row.get("screening_date").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTimes() {
        try {
            start_time.removeAllItems();

            if (hall_num.getSelectedItem() == null || screening_date.getSelectedItem() == null) return;

            int hall = Integer.parseInt(hall_num.getSelectedItem().toString());
            String date = screening_date.getSelectedItem().toString();
            String cname = cine_name.getSelectedItem().toString();

            String sql = "SELECT DISTINCT s.start_time " +
                    "FROM tbl_screening s " +
                    "JOIN tbl_cinema c ON s.cid = c.cid " +
                    "WHERE s.mid=? AND s.hall_num=? AND s.screening_date=? AND c.cine_name=?";

            List<Map<String, Object>> res = db.fetchRecords(sql, movieId, hall, date, cname);

            for (Map<String, Object> row : res) {
                start_time.addItem(row.get("start_time").toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadSelectedScreening() {
        try {
            if (hall_num.getSelectedItem() == null ||
                screening_date.getSelectedItem() == null ||
                start_time.getSelectedItem() == null) return;

            int hall = Integer.parseInt(hall_num.getSelectedItem().toString());
            screeningDate = screening_date.getSelectedItem().toString();
            screeningStartTime = start_time.getSelectedItem().toString();
            String cname = cine_name.getSelectedItem().toString();

            String sql = "SELECT s.sid, s.end_time " +
                    "FROM tbl_screening s " +
                    "JOIN tbl_cinema c ON s.cid = c.cid " +
                    "WHERE s.mid=? AND s.hall_num=? AND s.screening_date=? " +
                    "AND s.start_time=? AND c.cine_name=?";

            List<Map<String, Object>> res = db.fetchRecords(
                    sql, movieId, hall, screeningDate, screeningStartTime, cname);

            if (!res.isEmpty()) {
                Map<String, Object> row = res.get(0);

                screeningId = Integer.parseInt(row.get("sid").toString());
                screeningEndTime = row.get("end_time") != null
                        ? row.get("end_time").toString()
                        : "";

                end_time.setText(screeningEndTime);

                loadSeatAvailability();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
        private void loadMovieDetails() {
        try {
            String sql = "SELECT price FROM tbl_movies WHERE mid = ?";
            List<Map<String, Object>> res = db.fetchRecords(sql, movieId);

            if (!res.isEmpty()) {
                moviePrice = Double.parseDouble(res.get(0).get("price").toString());
                price.setText(String.valueOf(moviePrice));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupTicketTypeListener() {
        ticket_type.addActionListener(e -> {
            if (isInitializing) return;

            String type = ticket_type.getSelectedItem().toString();

            if (type.equals("Online")) {
                setSeatsEnabled(false);
                seatnum.setText("");

                JOptionPane.showMessageDialog(this,
                        "Date: " + screeningDate +
                        "\nStart: " + screeningStartTime +
                        "\nEnd: " + screeningEndTime);
            } else {
                setSeatsEnabled(true);
            }
        });
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel38 = new javax.swing.JPanel();
        jLabel77 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        b1 = new javax.swing.JLabel();
        a7 = new javax.swing.JLabel();
        a3 = new javax.swing.JLabel();
        b3 = new javax.swing.JLabel();
        a2 = new javax.swing.JLabel();
        a4 = new javax.swing.JLabel();
        b8 = new javax.swing.JLabel();
        b7 = new javax.swing.JLabel();
        b6 = new javax.swing.JLabel();
        a5 = new javax.swing.JLabel();
        a1 = new javax.swing.JLabel();
        b4 = new javax.swing.JLabel();
        a6 = new javax.swing.JLabel();
        a8 = new javax.swing.JLabel();
        b2 = new javax.swing.JLabel();
        b5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        ticket_type = new javax.swing.JComboBox<>();
        seatnum = new javax.swing.JTextField();
        tv = new javax.swing.JLabel();
        a9 = new javax.swing.JLabel();
        b9 = new javax.swing.JLabel();
        payment = new javax.swing.JButton();
        tCode = new javax.swing.JLabel();
        u_id = new javax.swing.JLabel();
        mid = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        price = new javax.swing.JLabel();
        start_time = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jLabel75 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        hall_num = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        screening_date = new javax.swing.JComboBox<>();
        end_time = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        cine_name = new javax.swing.JComboBox<>();
        jLabel16 = new javax.swing.JLabel();
        location = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel38.setBackground(new java.awt.Color(215, 173, 79));
        jPanel38.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel77.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel77.setForeground(new java.awt.Color(255, 255, 255));
        jLabel77.setText("User ID:");
        jPanel38.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 100, 50, -1));

        jLabel78.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel78.setForeground(new java.awt.Color(255, 255, 255));
        jLabel78.setText("Movie ID:");
        jPanel38.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 160, -1, -1));

        jLabel79.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(255, 255, 255));
        jLabel79.setText("Screening Date:");
        jPanel38.add(jLabel79, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 100, -1, -1));

        jLabel80.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel80.setForeground(new java.awt.Color(255, 255, 255));
        jLabel80.setText("Seat Number:");
        jPanel38.add(jLabel80, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 160, -1, -1));

        jLabel81.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel81.setForeground(new java.awt.Color(255, 255, 255));
        jLabel81.setText("Ticket Type:");
        jPanel38.add(jLabel81, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 100, -1, -1));

        b1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b1, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 430, -1, -1));

        a7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a7, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 400, -1, -1));

        a3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a3, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 400, -1, -1));

        b3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b3, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 430, -1, -1));

        a2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a2, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 400, -1, -1));

        a4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a4, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 400, -1, -1));

        b8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b8, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 430, -1, -1));

        b7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b7, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 430, -1, -1));

        b6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b6, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 430, -1, -1));

        a5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a5, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 400, -1, -1));

        a1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a1, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 400, -1, -1));

        b4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b4, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 430, -1, -1));

        a6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a6, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 400, -1, -1));

        a8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a8, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 400, -1, -1));

        b2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b2, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 430, -1, -1));

        b5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b5, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 430, -1, -1));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Ticket Code:");
        jPanel38.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 290, -1, -1));

        ticket_type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel38.add(ticket_type, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 120, 90, 30));
        jPanel38.add(seatnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 180, 90, 30));

        tv.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/TV200.png"))); // NOI18N
        jPanel38.add(tv, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 230, -1, 150));

        a9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(a9, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 400, -1, -1));

        b9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chair.png"))); // NOI18N
        jPanel38.add(b9, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 430, -1, -1));

        payment.setText("Proceed to payment");
        payment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                paymentActionPerformed(evt);
            }
        });
        jPanel38.add(payment, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 490, -1, -1));

        tCode.setOpaque(true);
        jPanel38.add(tCode, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 310, 210, 40));

        u_id.setOpaque(true);
        jPanel38.add(u_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 120, 50, 30));

        mid.setOpaque(true);
        jPanel38.add(mid, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 180, 50, 30));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Price:");
        jPanel38.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 100, -1, -1));

        price.setOpaque(true);
        jPanel38.add(price, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 120, 70, 30));

        start_time.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel38.add(start_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 120, 90, 30));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Start Time:");
        jPanel38.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 100, -1, -1));

        jLabel75.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel75.setOpaque(true);
        jLabel75.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel75MouseClicked(evt);
            }
        });
        jPanel38.add(jLabel75, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        jLabel3.setOpaque(true);
        jPanel38.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 40, -1, -1));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 10)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("SEAT IS AVAILABLE");
        jLabel6.setToolTipText("");
        jPanel38.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 320, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 10)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("SEAT IS ALREADY TAKEN");
        jPanel38.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 370, -1, -1));

        jPanel1.setBackground(new java.awt.Color(102, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setForeground(new java.awt.Color(102, 102, 102));
        jLabel8.setText(".");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        jPanel38.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 360, 40, 30));

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jLabel9.setText(".");
        jPanel2.add(jLabel9);

        jPanel38.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 310, 40, 30));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Hall Number:");
        jPanel38.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 160, -1, -1));

        hall_num.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel38.add(hall_num, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 180, 100, 30));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 3, 11)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("*Do not forget the ticketcode.List it down or");
        jPanel38.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 350, 210, 20));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 3, 11)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Take a picture or a screenshot to save it.");
        jPanel38.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 370, 200, 20));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 3, 11)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 102, 102));
        jLabel13.setText("*This is a ONE-TIME CODE, avoid sharing it with others!");
        jPanel38.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 270, -1, -1));

        screening_date.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel38.add(screening_date, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 120, 100, 30));

        end_time.setOpaque(true);
        jPanel38.add(end_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 180, 90, 30));

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("End Time:");
        jPanel38.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 160, -1, -1));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Cinema Name:");
        jPanel38.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 100, -1, -1));

        cine_name.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel38.add(cine_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 120, 90, 30));

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("Cinema Location:");
        jPanel38.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 160, -1, -1));

        location.setOpaque(true);
        jPanel38.add(location, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 180, 90, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel38.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void paymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_paymentActionPerformed
                                     
    String type = ticket_type.getSelectedItem().toString();
    String seat = seatnum.getText();

    if (type.equals("Physical") && seat.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Select seat first!");
        return;
    }

    // ✅ generate ticket code (STRING, not int)
    String ticketCode = "TIX-" + movieId + "-" + System.currentTimeMillis();

    // ✅ pass STRING seat, not int
    ppay pay = new ppay(
            movieId,
            screeningId,
            type,
            ticketCode,
            moviePrice,
            type.equals("Online") ? null : seat   // ✅ THIS IS THE FIX
    );

                                 activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "PURCHASING IN PROCESS",
    "Filling up the details"
);
    pay.setVisible(true);
    this.dispose();

                              
    }//GEN-LAST:event_paymentActionPerformed

    private void jLabel75MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel75MouseClicked
        pbuytic pbuytic = new pbuytic(movieId);
        pbuytic.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel75MouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(pticket.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(pticket.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(pticket.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(pticket.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new pticket().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel a1;
    private javax.swing.JLabel a2;
    private javax.swing.JLabel a3;
    private javax.swing.JLabel a4;
    private javax.swing.JLabel a5;
    private javax.swing.JLabel a6;
    private javax.swing.JLabel a7;
    private javax.swing.JLabel a8;
    private javax.swing.JLabel a9;
    private javax.swing.JLabel b1;
    private javax.swing.JLabel b2;
    private javax.swing.JLabel b3;
    private javax.swing.JLabel b4;
    private javax.swing.JLabel b5;
    private javax.swing.JLabel b6;
    private javax.swing.JLabel b7;
    private javax.swing.JLabel b8;
    private javax.swing.JLabel b9;
    private javax.swing.JComboBox<String> cine_name;
    private javax.swing.JLabel end_time;
    private javax.swing.JComboBox<String> hall_num;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JLabel location;
    private javax.swing.JLabel mid;
    private javax.swing.JButton payment;
    private javax.swing.JLabel price;
    private javax.swing.JComboBox<String> screening_date;
    private javax.swing.JTextField seatnum;
    private javax.swing.JComboBox<String> start_time;
    private javax.swing.JLabel tCode;
    private javax.swing.JComboBox<String> ticket_type;
    private javax.swing.JLabel tv;
    private javax.swing.JLabel u_id;
    // End of variables declaration//GEN-END:variables
}

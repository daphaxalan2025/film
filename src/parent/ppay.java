
package parent;

import admin.payman;
import admin.ticketman;
import config.activitylogger;
import config.config;
import java.io.File;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import kid.kmytic;
import session.UserSession;

public class ppay extends javax.swing.JFrame {
    
    private config db;
    private boolean isInitializing = true;
    private int movieId, screeningId;
    private String seatNum;              // ✅ STRING now
    private String ticketType;
    private String ticketCode;           // ✅ STRING now
    private double basePrice, totalAmount;
    private final double FEE = 150.0;
    private byte[] proofBytes = null;
    
    public ppay(int mid, int sid, String type, String tCode, double price, String seat) {
        if (!UserSession.requireLogin(this)) return;
        initComponents();
        setupProofChooser();
        setupComboBoxes();

        this.db = new config();
        this.movieId = mid;
        this.screeningId = sid;
        this.seatNum = seat;          // ✅ FIX
        this.ticketType = type;       // ✅ FIX
        this.ticketCode = tCode;      // ✅ FIX
        this.basePrice = price;

        loadSummary();
        loadMoviePoster();
    }

public ppay(){   
    initComponents();
    setupProofChooser();
    setupComboBoxes();
    }

private void setupProofChooser() {
        proofofpay.setEditable(false);

        proofofpay.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!proofofpay.isEnabled()) return;
                chooseImage();
            }
        });
    }

    private void chooseImage() {
        JFileChooser fc = new JFileChooser();
        int result = fc.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fc.getSelectedFile();
                proofofpay.setText(file.getName());

                FileInputStream fis = new FileInputStream(file);
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();

                byte[] buffer = new byte[1024];
                int read;

                while ((read = fis.read(buffer)) != -1) {
                    bos.write(buffer, 0, read);
                }

                proofBytes = bos.toByteArray();

                fis.close();
                bos.close();

                if (proofBytes.length > 5_000_000) {
                    JOptionPane.showMessageDialog(this, "Image too large!");
                    proofBytes = null;
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error loading image");
            }
        }
    }

private void setupComboBoxes() {
    isInitializing = true;

    paymet.removeAllItems();
    paymet.addItem("GCash");
    paymet.addItem("Credit Card");
    paymet.addItem("Online Banking");
    paymet.addItem("Cash");

    isInitializing = false;
}

private void loadMoviePoster() {
    try {
        String sql = "SELECT mpic FROM tbl_movies WHERE mid=?";
        List<Map<String, Object>> result = db.fetchRecords(sql, movieId);

        if (!result.isEmpty() && result.get(0).get("mpic") != null) {
            byte[] imgBytes = (byte[]) result.get(0).get("mpic");

            ImageIcon icon = new ImageIcon(imgBytes);

            // ✅ SCALE IMAGE TO FIT LABEL
            java.awt.Image img = icon.getImage().getScaledInstance(
                    moviepic.getWidth(),
                    moviepic.getHeight(),
                    java.awt.Image.SCALE_SMOOTH
            );

            moviepic.setIcon(new ImageIcon(img));
        }
    } catch (Exception e) {
        System.out.println("Poster load error");
    }
}

    private void loadSummary() {
        try {
            String sql = "SELECT m.title, m.price, s.screening_date, s.start_time, s.end_time, " +
                         "c.cine_name, c.location, s.hall_num " +
                         "FROM tbl_screening s " +
                         "JOIN tbl_movies m ON s.mid = m.mid " +
                         "JOIN tbl_cinema c ON s.cid = c.cid " +
                         "WHERE s.sid=?";

            List<Map<String, Object>> res = db.fetchRecords(sql, screeningId);

            if (res.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No screening found!");
                return;
            }

            Map<String, Object> row = res.get(0);

            movie_title.setText(row.get("title").toString());
            screening_date.setText(row.get("screening_date").toString());
            start_time.setText(row.get("start_time").toString());
            end_time.setText(row.get("end_time").toString());
            cine_name.setText(row.get("cine_name").toString());
            location.setText(row.get("location").toString());
            hall_num.setText(row.get("hall_num").toString());

            ticketcode.setText(ticketCode);
            ticket_type.setText(ticketType);

            // ✅ FIX seat display
            seatnum.setText(seatNum == null ? "N/A" : seatNum);

            price.setText(String.valueOf(basePrice));
            processing_amt.setText(String.valueOf(FEE));

            totalAmount = basePrice + FEE;
            ttl_amt.setText(String.valueOf(totalAmount));

            u_id.setText(String.valueOf(UserSession.getCurrentUserId()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

/**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        paymet = new javax.swing.JComboBox<>();
        generate_ticket = new javax.swing.JButton();
        date = new javax.swing.JLabel();
        moviepic = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        movie_title = new javax.swing.JLabel();
        cine_name = new javax.swing.JLabel();
        location = new javax.swing.JLabel();
        hall_num = new javax.swing.JLabel();
        ticket_type = new javax.swing.JLabel();
        seatnum = new javax.swing.JLabel();
        ticketcode = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        processing_amt = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        ttl_amt = new javax.swing.JLabel();
        u_id = new javax.swing.JLabel();
        tid = new javax.swing.JLabel();
        price = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        refresh = new javax.swing.JLabel();
        transactionnum = new javax.swing.JTextField();
        proofofpay = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        screening_date = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        start_time = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        end_time = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("User ID:");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 110, -1, -1));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Ticket ID:");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 150, -1, -1));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Amount:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 190, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Payment Method:");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 310, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Date:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 350, -1, -1));

        paymet.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        paymet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                paymetActionPerformed(evt);
            }
        });
        jPanel3.add(paymet, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 300, 160, 30));

        generate_ticket.setText("Generate Ticket");
        generate_ticket.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                generate_ticketActionPerformed(evt);
            }
        });
        jPanel3.add(generate_ticket, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 500, 160, -1));

        date.setOpaque(true);
        jPanel3.add(date, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 340, 160, 30));

        moviepic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/world war z-202-300.jpg"))); // NOI18N
        jPanel3.add(moviepic, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 200, 300));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Title:");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 110, -1, 10));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText(" Cinema Name:");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 150, -1, -1));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Location:");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 190, -1, -1));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Hall Number:");
        jPanel3.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 310, -1, -1));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Ticket Type:");
        jPanel3.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 350, -1, -1));

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("Seat Number:");
        jPanel3.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 390, -1, -1));

        movie_title.setOpaque(true);
        jPanel3.add(movie_title, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 100, 190, 30));

        cine_name.setOpaque(true);
        jPanel3.add(cine_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 140, 190, 30));

        location.setOpaque(true);
        jPanel3.add(location, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 180, 190, 30));

        hall_num.setOpaque(true);
        jPanel3.add(hall_num, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 300, 190, 30));

        ticket_type.setOpaque(true);
        jPanel3.add(ticket_type, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 340, 190, 30));

        seatnum.setOpaque(true);
        jPanel3.add(seatnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 380, 190, 30));

        ticketcode.setOpaque(true);
        jPanel3.add(ticketcode, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 420, 190, 30));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Ticket Code:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 430, -1, -1));

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("Processing Amt.");
        jPanel3.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 230, -1, -1));

        processing_amt.setOpaque(true);
        jPanel3.add(processing_amt, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 220, 160, 30));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Total Amount");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 270, -1, -1));

        ttl_amt.setOpaque(true);
        jPanel3.add(ttl_amt, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 260, 160, 30));

        u_id.setOpaque(true);
        jPanel3.add(u_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 100, 160, 30));

        tid.setOpaque(true);
        jPanel3.add(tid, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 140, 160, 30));

        price.setOpaque(true);
        jPanel3.add(price, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 180, 160, 30));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, -1, -1));

        refresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        refresh.setOpaque(true);
        refresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                refreshMouseClicked(evt);
            }
        });
        jPanel3.add(refresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 20, -1, -1));
        jPanel3.add(transactionnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 380, 160, 30));
        jPanel3.add(proofofpay, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 420, 160, 30));

        jLabel18.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("Transaction Num.:");
        jPanel3.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 390, -1, -1));

        jLabel19.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("Proof of Payment");
        jPanel3.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 430, -1, -1));

        jLabel20.setFont(new java.awt.Font("Times New Roman", 3, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(204, 255, 204));
        jLabel20.setText("*DOUBLE CHECK EVERYTHING BEFORE GENERATING THE TICKET!");
        jPanel3.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 40, -1, -1));

        screening_date.setOpaque(true);
        jPanel3.add(screening_date, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 220, 190, 30));

        jLabel22.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setText("Screening Date:");
        jPanel3.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 230, -1, -1));

        start_time.setOpaque(true);
        jPanel3.add(start_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 260, 60, 30));

        jLabel24.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(255, 255, 255));
        jLabel24.setText("Start Time/End Time:");
        jPanel3.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 270, -1, -1));

        end_time.setOpaque(true);
        jPanel3.add(end_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 260, 60, 30));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void refreshMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_refreshMouseClicked
            loadSummary();
    }//GEN-LAST:event_refreshMouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        pbrowse pb = new pbrowse();
        pb.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

    private void paymetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_paymetActionPerformed
           if (isInitializing) return; // 🔥 THIS PREVENTS CRASH

    if (paymet.getSelectedItem() == null) return;

    String method = paymet.getSelectedItem().toString();

        if (method.equalsIgnoreCase("Cash")) {
            transactionnum.setEnabled(false);
            proofofpay.setEnabled(false);
            transactionnum.setText("");
            proofofpay.setText("");
            proofBytes = null;
        } else {
            transactionnum.setEnabled(true);
            proofofpay.setEnabled(true);
        }
    }//GEN-LAST:event_paymetActionPerformed

    private void generate_ticketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generate_ticketActionPerformed
        try {
            String method = paymet.getSelectedItem().toString();

            if (!method.equalsIgnoreCase("Cash")) {
                if (transactionnum.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Enter Transaction Number!");
                    return;
                }

                if (proofBytes == null) {
                    JOptionPane.showMessageDialog(this, "Upload Proof!");
                    return;
                }
            }

            int u_idVal = UserSession.getCurrentUserId();

        String status;

        if (method.equalsIgnoreCase("Cash")) {
            status = "Pending";
        } else {
            status = "Paid";
        }

            // ✅ seat is STRING now
String seatValue = ticketType.equalsIgnoreCase("Online") ? "N/A" : seatNum;

            // INSERT TICKET
            String ticketSql = "INSERT INTO tbl_tickets (ticketcode, u_id, mid, sid, seatnum, ticket_type, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

            db.addRecord(ticketSql,
                    ticketCode,
                    u_idVal,
                    movieId,
                    screeningId,
                    seatValue,
                    ticketType,
                    "Unused"
            );

            // GET TID
            String getTid = "SELECT tid FROM tbl_tickets WHERE ticketcode=?";
            List<Map<String, Object>> res = db.fetchRecords(getTid, ticketCode);
            int tidVal = Integer.parseInt(res.get(0).get("tid").toString());

            // INSERT PAYMENT
            String paySql = "INSERT INTO tbl_payments (u_id, tid, amt, process_fee, total_amt, pay_met, pay_stat, pay_date, transactionnum, proofofpay) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

            db.addRecord(paySql,
                    u_idVal,
                    tidVal,
                    basePrice,
                    FEE,
                    totalAmount,
                    method,
                    status,
                    today,
                    method.equalsIgnoreCase("Cash") ? "N/A" : transactionnum.getText(),
                    method.equalsIgnoreCase("Cash") ? "N/A".getBytes() : proofBytes
            );

            // ONLINE TABLE
            if (ticketType.equalsIgnoreCase("Online")) {
                String onlineSql = "INSERT INTO tbl_online (u_id, mid, sid, tid, status) VALUES (?, ?, ?, ?, ?)";
                db.addRecord(onlineSql, u_idVal, movieId, screeningId, tidVal, "Unused");
            }

            JOptionPane.showMessageDialog(this, "Payment Submitted!");
            
            activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "BUY TICKET",
    "purchased movie ticket"
);
            // GET USER TYPE
        String userSql = "SELECT utype FROM tbl_users WHERE u_id=?";
        List<Map<String, Object>> userRes = db.fetchRecords(userSql, u_idVal);

        if (!userRes.isEmpty()) {
            String utype = userRes.get(0).get("utype").toString();

            // 🔀 REDIRECTION BASED ON USER TYPE
            if (utype.equalsIgnoreCase("parent")) {
                new pmytics().setVisible(true);
            } 
            else if (utype.equalsIgnoreCase("kid")) {
                new kmytic().setVisible(true);
            } else if (utype.equalsIgnoreCase("admin")) {
    
            String[] options = {"Ticket Management", "Payment Management"};

            int choice = JOptionPane.showOptionDialog(
                this,
                "Where do you want to go?",
                "Admin Navigation",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0) {
                new ticketman().setVisible(true);
            } else if (choice == 1) {
                new payman().setVisible(true);
            }

            } 
            else {
                JOptionPane.showMessageDialog(this, "Unknown user type!");
            }

            this.dispose(); // close current window
        } else {
            JOptionPane.showMessageDialog(this, "User not found!");
        }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    
    }//GEN-LAST:event_generate_ticketActionPerformed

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
            java.util.logging.Logger.getLogger(ppay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ppay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ppay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ppay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ppay().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel cine_name;
    private javax.swing.JLabel date;
    private javax.swing.JLabel end_time;
    private javax.swing.JButton generate_ticket;
    private javax.swing.JLabel hall_num;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel location;
    private javax.swing.JLabel movie_title;
    private javax.swing.JLabel moviepic;
    private javax.swing.JComboBox<String> paymet;
    private javax.swing.JLabel price;
    private javax.swing.JLabel processing_amt;
    private javax.swing.JTextField proofofpay;
    private javax.swing.JLabel refresh;
    private javax.swing.JLabel screening_date;
    private javax.swing.JLabel seatnum;
    private javax.swing.JLabel start_time;
    private javax.swing.JLabel ticket_type;
    private javax.swing.JLabel ticketcode;
    private javax.swing.JLabel tid;
    private javax.swing.JTextField transactionnum;
    private javax.swing.JLabel ttl_amt;
    private javax.swing.JLabel u_id;
    // End of variables declaration//GEN-END:variables
}

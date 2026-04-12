
package parent;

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

public class ppayonline extends javax.swing.JFrame {

    private config db;
    private int movieId, screeningId;
    private String ticketType;
    private int ticketCode;
    private double basePrice, totalAmount;

    private final double FEE = 150.0;
    private byte[] proofBytes = null;
    
    public ppayonline(int mid, int sid, String type, int tCode, double price) {
        initComponents();
        db = new config();

        movieId = mid;
        screeningId = sid;
        ticketType = type;
        ticketCode = tCode;
        basePrice = price;
        totalAmount = price + FEE;

        u_id.setText(String.valueOf(UserSession.getCurrentUserId()));
        paydate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

        setupCombo();
        setupProofChooser();
        loadDetails();
        loadMoviePoster();
    }
    
     public ppayonline() {
        initComponents();
        setupProofChooser();
    }
   
    private void setupCombo() {
        paymet.removeAllItems();
        paymet.addItem("GCash");
        paymet.addItem("Credit Card");
        paymet.addItem("Online Banking");
    }

    private void setupProofChooser() {
        proofofpay.setEditable(false);
        proofofpay.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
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
                JOptionPane.showMessageDialog(this, "Error loading image");
            }
        }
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

    private void loadDetails() {
        try {
            String sql = "SELECT m.title, s.screening_date, s.start_time, s.end_time " +
                         "FROM tbl_screening s " +
                         "JOIN tbl_movies m ON s.mid = m.mid " +
                         "WHERE s.sid = ?";

            List<Map<String, Object>> details = db.fetchRecords(sql, screeningId);

            if (!details.isEmpty()) {
                Map<String, Object> data = details.get(0);

                title.setText(data.get("title").toString());
                ticketcode.setText(String.valueOf(ticketCode));
                ticket_type.setText(ticketType);

                screening_date.setText(data.get("screening_date").toString());
                start_time.setText(data.get("start_time").toString());
                end_time.setText(data.get("end_time").toString());

                amount.setText(String.valueOf(basePrice));
                processing_amt.setText(String.valueOf(FEE));
                ttl_amt.setText(String.valueOf(totalAmount));
            }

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
        paydate = new javax.swing.JLabel();
        moviepic = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        start_time = new javax.swing.JLabel();
        end_time = new javax.swing.JLabel();
        ticket_type = new javax.swing.JLabel();
        ticketcode = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        processing_amt = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        ttl_amt = new javax.swing.JLabel();
        u_id = new javax.swing.JLabel();
        tid = new javax.swing.JLabel();
        amount = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        refresh = new javax.swing.JLabel();
        transactionnum = new javax.swing.JTextField();
        proofofpay = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        screening_date = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("User ID:");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 110, -1, -1));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Ticket ID:");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 150, -1, -1));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Amount:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 190, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Payment Method:");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 310, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Date:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 350, -1, -1));

        paymet.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        paymet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                paymetActionPerformed(evt);
            }
        });
        jPanel3.add(paymet, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 300, 160, 30));

        generate_ticket.setText("Generate Ticket");
        generate_ticket.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                generate_ticketMouseClicked(evt);
            }
        });
        jPanel3.add(generate_ticket, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 500, 160, -1));

        paydate.setOpaque(true);
        jPanel3.add(paydate, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 340, 160, 30));

        moviepic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/world war z-202-300.jpg"))); // NOI18N
        jPanel3.add(moviepic, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 100, 200, 300));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Title:");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 170, -1, 10));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Start Time:");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 250, -1, -1));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("End Time:");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 290, -1, -1));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Ticket Type:");
        jPanel3.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 330, -1, -1));

        title.setOpaque(true);
        jPanel3.add(title, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 160, 190, 30));

        start_time.setOpaque(true);
        jPanel3.add(start_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 240, 190, 30));

        end_time.setOpaque(true);
        jPanel3.add(end_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 280, 190, 30));

        ticket_type.setOpaque(true);
        jPanel3.add(ticket_type, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 320, 190, 30));

        ticketcode.setOpaque(true);
        jPanel3.add(ticketcode, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 360, 190, 30));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Ticket Code:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 370, -1, -1));

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("Processing Amt.");
        jPanel3.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 230, -1, -1));

        processing_amt.setOpaque(true);
        jPanel3.add(processing_amt, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 220, 160, 30));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Total Amount");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 270, -1, -1));

        ttl_amt.setOpaque(true);
        jPanel3.add(ttl_amt, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 260, 160, 30));

        u_id.setOpaque(true);
        jPanel3.add(u_id, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 100, 160, 30));

        tid.setOpaque(true);
        jPanel3.add(tid, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 140, 160, 30));

        amount.setOpaque(true);
        jPanel3.add(amount, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 180, 160, 30));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, -1, -1));

        refresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        refresh.setOpaque(true);
        refresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                refreshMouseClicked(evt);
            }
        });
        jPanel3.add(refresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 30, -1, -1));
        jPanel3.add(transactionnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 380, 160, 30));

        proofofpay.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                proofofpayMouseClicked(evt);
            }
        });
        jPanel3.add(proofofpay, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 420, 160, 30));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Transaction Num.:");
        jPanel3.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 390, -1, -1));

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Proof of Payment");
        jPanel3.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 430, -1, -1));

        screening_date.setOpaque(true);
        jPanel3.add(screening_date, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 200, 190, 30));

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("Screening Date:");
        jPanel3.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 210, -1, -1));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 570));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void refreshMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_refreshMouseClicked
         loadDetails();
    }//GEN-LAST:event_refreshMouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        pbrowse pb = new pbrowse();
        pb.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

    private void paymetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_paymetActionPerformed

    }//GEN-LAST:event_paymetActionPerformed

    private void proofofpayMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_proofofpayMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_proofofpayMouseClicked

    private void generate_ticketMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_generate_ticketMouseClicked
try {
            if (transactionnum.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Transaction Number!");
                return;
            }

            if (proofBytes == null) {
                JOptionPane.showMessageDialog(this, "Upload Proof of Payment!");
                return;
            }

            int u_idVal = UserSession.getCurrentUserId();
            String status = "Paid";

            // INSERT TICKET (NO SEAT)
            String ticketSql = "INSERT INTO tbl_tickets (ticketcode, u_id, mid, sid, seatnum, ticket_type, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

            db.addRecord(ticketSql,
                    ticketCode,
                    u_idVal,
                    movieId,
                    screeningId,
                    "\"N/A\"",
                    ticketType,
                    "Unused"
            );

            // GET LAST INSERTED TID
            String getTid = "SELECT last_insert_rowid() AS tid";
            List<Map<String, Object>> res = db.fetchRecords(getTid);
            int tidVal = Integer.parseInt(res.get(0).get("tid").toString());

            tid.setText(String.valueOf(tidVal));

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

            // INSERT PAYMENT
            String paySql = "INSERT INTO tbl_payments (u_id, tid, amt, process_fee, total_amt, pay_met, pay_stat, pay_date, transactionnum, proofofpay) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            db.addRecord(paySql,
                    u_idVal,
                    tidVal,
                    basePrice,
                    FEE,
                    totalAmount,
                    paymet.getSelectedItem().toString(),
                    status,
                    today,
                    transactionnum.getText(),
                    proofBytes
            );

            // INSERT ONLINE
            String onlineSql = "INSERT INTO tbl_online (u_id, mid, sid, tid, status) VALUES (?, ?, ?, ?, ?)";

            db.addRecord(onlineSql,
                    u_idVal,
                    movieId,
                    screeningId,
                    tidVal,
                    "Unused"
            );

            JOptionPane.showMessageDialog(this, "Online Payment Submitted!");
    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "BUY TICKET",
    "purchased movie online ticket"
);
        String userSql = "SELECT utype FROM tbl_users WHERE u_id=?";
        List<Map<String, Object>> userRes = db.fetchRecords(userSql, u_id);

        if (!userRes.isEmpty()) {
            String utype = userRes.get(0).get("utype").toString();

            // 🔀 REDIRECTION BASED ON USER TYPE
            if (utype.equalsIgnoreCase("parent")) {
                new pmytics().setVisible(true);
            } 
            else if (utype.equalsIgnoreCase("kid")) {
                new kmytic().setVisible(true);
            } 
            else if (utype.equalsIgnoreCase("admin")) {
                new ticketman().setVisible(true);
            } 
            else {
                JOptionPane.showMessageDialog(this, "Unknown user type!");
            }

            this.dispose(); // close current window
        } else {
            JOptionPane.showMessageDialog(this, "User not found!");
        }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    
    }//GEN-LAST:event_generate_ticketMouseClicked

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
            java.util.logging.Logger.getLogger(ppayonline.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ppayonline.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ppayonline.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ppayonline.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ppayonline().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel amount;
    private javax.swing.JLabel end_time;
    private javax.swing.JButton generate_ticket;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel moviepic;
    private javax.swing.JLabel paydate;
    private javax.swing.JComboBox<String> paymet;
    private javax.swing.JLabel processing_amt;
    private javax.swing.JTextField proofofpay;
    private javax.swing.JLabel refresh;
    private javax.swing.JLabel screening_date;
    private javax.swing.JLabel start_time;
    private javax.swing.JLabel ticket_type;
    private javax.swing.JLabel ticketcode;
    private javax.swing.JLabel tid;
    private javax.swing.JLabel title;
    private javax.swing.JTextField transactionnum;
    private javax.swing.JLabel ttl_amt;
    private javax.swing.JLabel u_id;
    // End of variables declaration//GEN-END:variables
}

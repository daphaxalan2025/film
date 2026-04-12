package kid;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import config.activitylogger;
import config.config;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import static java.awt.print.Printable.NO_SUCH_PAGE;
import static java.awt.print.Printable.PAGE_EXISTS;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import session.UserSession;

public class kticketdesign extends javax.swing.JFrame {

    private String ticketcode;
    private config db;
    
    public kticketdesign(String ticketcod) {
        initComponents();
        this.ticketcode = ticketcode;
        this.db = new config();
        loadTicketDetails();
        
        // Setup print button
        print_ticket.addActionListener(e -> printTicket());
    }
    
    public kticketdesign() {
       initComponents();
    }

    private void loadTicketDetails() {
        // FIXED: Updated column names to match database schema
        String sql = "SELECT t.*, m.title, m.rating, s.screening_date, s.start_time, s.end_time, s.hall_num, c.cine_name, c.location, p.exdate, p.pay_stat " +
                     "FROM tbl_tickets t " +
                     "JOIN tbl_movies m ON t.mid = m.mid " +
                     "JOIN tbl_screening s ON t.sid = s.sid " +
                     "JOIN tbl_cinema c ON s.cid = c.cid " +
                     "LEFT JOIN tbl_payments p ON t.tid = p.tid " +
                     "WHERE t.ticketcode = ?";

        List<Map<String, Object>> data = db.fetchRecords(sql, ticketcode);
        if (!data.isEmpty()) {
            Map<String, Object> row = data.get(0);
            
            if (row.get("pay_stat") != null && !row.get("pay_stat").toString().equals("Paid")) {
                JOptionPane.showMessageDialog(this, "Ticket not ready - Payment Pending");
                return;
            }
            
            // Set labels
            title.setText(row.get("title").toString());
            date.setText(row.get("screening_date").toString());
            hall_num.setText("Hall " + row.get("hall_num").toString());
            Ticketcode.setText(row.get("ticketcode").toString());
            ticketcode2.setText(row.get("ticketcode").toString());
            expirydate.setText(row.get("exdate") != null ? row.get("exdate").toString() : "N/A");
            tickettype.setText(row.get("ticket_type").toString());
            
            // Set start and end times
            start_time.setText(row.get("start_time") != null ? row.get("start_time").toString() : "N/A");
            end_time.setText(row.get("end_time") != null ? row.get("end_time").toString() : "N/A");
            
            // Handle Seat logic
            if (row.get("ticket_type").toString().equals("Online")) {
                seatnum.setText("ONLINE ACCESS");
                location.setText("Virtual Cinema");
                cine_name.setText("Online Ticket");
            } else {
                seatnum.setText("Seat: " + (row.get("seatnum") != null ? row.get("seatnum").toString() : "N/A"));
                location.setText(row.get("location").toString());
                cine_name.setText(row.get("cine_name").toString());
            }

            // Generate QR Code on both labels
            generateQRCode(row.get("ticketcode").toString(), qrcode);
            generateQRCode(row.get("ticketcode").toString(), qrcode2);
        }
    }

    private void generateQRCode(String text, javax.swing.JLabel label) {
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix matrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, label.getWidth(), label.getHeight());
            
            BufferedImage img = new BufferedImage(label.getWidth(), label.getHeight(), BufferedImage.TYPE_INT_RGB);
            
            for (int x = 0; x < label.getWidth(); x++) {
                for (int y = 0; y < label.getHeight(); y++) {
                    img.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            label.setIcon(new ImageIcon(img));
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

private void hideTicketUI() {
    print_ticket.setVisible(false);
    jLabel12.setVisible(false);
}

private void showTicketUI() {
    print_ticket.setVisible(true);
    jLabel12.setVisible(true);
}

private void printTicket() {
    hideTicketUI(); // hide before printing

    PrinterJob job = PrinterJob.getPrinterJob();
    job.setPrintable(new Printable() {
        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            double scaleX = pageFormat.getImageableWidth() / jPanel1.getWidth();
            double scaleY = pageFormat.getImageableHeight() / jPanel1.getHeight();
            double scale = Math.min(scaleX, scaleY);
            g2d.scale(scale, scale);

            jPanel1.printAll(g2d);
            return PAGE_EXISTS;
        }
    });

        if (job.printDialog()) {
            try {
                hideTicketUI(); // hide ONLY when confirmed
                job.print();
                JOptionPane.showMessageDialog(this, "Ticket sent to printer!");
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error printing: " + ex.getMessage());
            } finally {
                showTicketUI(); // ALWAYS restore
            }
        }

    // 🔥 IMPORTANT: SHOW BUTTONS AGAIN AFTER PRINT
    showTicketUI();
}
   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        qrcode = new javax.swing.JLabel();
        qrcode2 = new javax.swing.JLabel();
        seatnum = new javax.swing.JLabel();
        Ticketcode = new javax.swing.JLabel();
        tickettype = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        ticketcode2 = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        date = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        location = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        cine_name = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        expirydate = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        hall_num = new javax.swing.JLabel();
        print_ticket = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        start_time = new javax.swing.JLabel();
        end_time = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(218, 175, 99));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel6.setBackground(new java.awt.Color(0, 0, 0));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 50, 10, 240));

        jPanel5.setBackground(new java.awt.Color(0, 0, 0));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 240, 10, 60));

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 180, 10, 50));

        jPanel3.setBackground(new java.awt.Color(0, 0, 0));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 120, 10, 50));

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 60, 10, 50));
        jPanel1.add(qrcode, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 130, 130, 150));
        jPanel1.add(qrcode2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, 90, 90));

        seatnum.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        seatnum.setForeground(new java.awt.Color(255, 255, 255));
        seatnum.setOpaque(true);
        jPanel1.add(seatnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 180, 80, 20));

        Ticketcode.setOpaque(true);
        jPanel1.add(Ticketcode, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 130, 30));

        tickettype.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        tickettype.setForeground(new java.awt.Color(255, 255, 255));
        tickettype.setOpaque(true);
        jPanel1.add(tickettype, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 130, 80, 20));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Title:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 110, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Ticket Type:");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 110, -1, -1));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Seat Number:");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 160, -1, -1));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Date:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 110, -1, -1));

        ticketcode2.setOpaque(true);
        jPanel1.add(ticketcode2, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 100, 130, 20));

        title.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        title.setForeground(new java.awt.Color(255, 255, 255));
        title.setOpaque(true);
        jPanel1.add(title, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 130, 160, 20));

        date.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        date.setForeground(new java.awt.Color(255, 255, 255));
        date.setOpaque(true);
        jPanel1.add(date, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 130, 70, 20));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Location:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 210, -1, -1));

        location.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        location.setForeground(new java.awt.Color(255, 255, 255));
        location.setOpaque(true);
        jPanel1.add(location, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 230, 160, 20));

        jPanel8.setBackground(new java.awt.Color(0, 0, 0));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 290, 700, 10));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Expiry Date:");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 160, -1, -1));

        cine_name.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        cine_name.setOpaque(true);
        jPanel1.add(cine_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 180, 160, 20));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Ticket Code:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 80, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Cinema Name:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 160, -1, -1));

        jLabel3.setFont(new java.awt.Font("Brush Script MT", 3, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("CINEMA WAVE");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 70, -1, -1));

        expirydate.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        expirydate.setForeground(new java.awt.Color(255, 255, 255));
        expirydate.setOpaque(true);
        jPanel1.add(expirydate, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 180, 70, 20));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Hall Number:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 260, -1, 20));

        jPanel9.setBackground(new java.awt.Color(0, 0, 0));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 10, 240));

        jPanel7.setBackground(new java.awt.Color(0, 0, 0));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 700, 10));

        hall_num.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        hall_num.setOpaque(true);
        jPanel1.add(hall_num, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 260, 60, 20));

        print_ticket.setText("Print Ticket");
        jPanel1.add(print_ticket, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, -1, 30));

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel12.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel12MouseClicked(evt);
            }
        });
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 30));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Start/ End Time:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 210, -1, -1));

        start_time.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        start_time.setForeground(new java.awt.Color(255, 255, 255));
        start_time.setOpaque(true);
        jPanel1.add(start_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 230, 80, 20));

        end_time.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        end_time.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.add(end_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 240, 70, 20));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 700, 240));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 3, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(204, 0, 51));
        jLabel14.setText("CUT THIS PART");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 10, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 700, 300));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel12MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel12MouseClicked
        kmytic kmy = new kmytic();
        kmy.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel12MouseClicked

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
            java.util.logging.Logger.getLogger(kticketdesign.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kticketdesign.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kticketdesign.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kticketdesign.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kticketdesign().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Ticketcode;
    private javax.swing.JLabel cine_name;
    private javax.swing.JLabel date;
    private javax.swing.JLabel end_time;
    private javax.swing.JLabel expirydate;
    private javax.swing.JLabel hall_num;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel location;
    private javax.swing.JButton print_ticket;
    private javax.swing.JLabel qrcode;
    private javax.swing.JLabel qrcode2;
    private javax.swing.JLabel seatnum;
    private javax.swing.JLabel start_time;
    private javax.swing.JLabel ticketcode2;
    private javax.swing.JLabel tickettype;
    private javax.swing.JLabel title;
    // End of variables declaration//GEN-END:variables
}

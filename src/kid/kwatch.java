package kid;

import config.activitylogger;
import session.UserSession;
import config.config;
import java.awt.BorderLayout;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import session.UserSession;
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;

public class kwatch extends javax.swing.JFrame {

    private config db = new config();
    private EmbeddedMediaPlayerComponent mediaPlayer;
    private String moviePath = "";
    
    public kwatch() {
         if (!UserSession.requireLogin(this)) return;
        initComponents();
               System.setProperty("jna.library.path", "C:\\Program Files\\VideoLAN\\VLC");
        new NativeDiscovery().discover();

        if (!UserSession.requireLogin(this)) return;

        askTicketAndValidate();
    }
    
    private void askTicketAndValidate() {
        String code = JOptionPane.showInputDialog(this, "Enter Ticket Code:");

        if (code == null || code.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ticket code required!");
            this.dispose();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String currentTime = new SimpleDateFormat("HH:mm").format(new Date());

        // FIXED: Using tbl_tickets instead of tbl_online
        String sql = "SELECT t.*, m.movie, s.start_time, s.end_time, s.screening_date, t.status " +
                     "FROM tbl_tickets t " +
                     "JOIN tbl_screening s ON t.sid = s.sid " +
                     "JOIN tbl_movies m ON s.mid = m.mid " +
                     "WHERE t.ticketcode = ? AND t.u_id = ?";

        List<Map<String, Object>> result = db.fetchRecords(sql, code, UserSession.getCurrentUserId());

        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid ticket!");
            this.dispose();
            return;
        }

        Map<String, Object> row = result.get(0);
        
        String status = row.get("status") != null ? row.get("status").toString() : "Active";
        
        String screeningDate = row.get("screening_date") != null ? row.get("screening_date").toString() : "";
        String startTime = row.get("start_time") != null ? row.get("start_time").toString() : "";
        String endTime = row.get("end_time") != null ? row.get("end_time").toString() : "";

        // Validate status
        if (!status.equals("Active")) {
            String message = "";
            switch(status) {
                case "Used":
                    message = "This ticket has already been used!";
                    break;
                case "Expire":
                    message = "This ticket is already expired!";
                    break;
                case "Invalid":
                    message = "This ticket is invalid!";
                    break;
                default:
                    message = "Ticket status: " + status;
            }
            JOptionPane.showMessageDialog(this, message);
            this.dispose();
            return;
        }

        // Validate date using string comparison (YYYY-MM-DD format)
        if (currentDate.compareTo(screeningDate) < 0) {
            JOptionPane.showMessageDialog(this, 
                "Movie not yet showing!\n" +
                "Show date: " + screeningDate + "\n" +
                "Please come back on the screening date.");
            this.dispose();
            return;
        }

        // Validate time using string comparison (HH:MM format)
        if (currentTime.compareTo(startTime) < 0) {
            JOptionPane.showMessageDialog(this, 
                "Movie hasn't started yet!\n" +
                "Start time: " + startTime + "\n" +
                "Current time: " + currentTime);
            this.dispose();
            return;
        }

        if (currentTime.compareTo(endTime) > 0) {
            JOptionPane.showMessageDialog(this, 
                "Movie has already ended!\n" +
                "End time: " + endTime + "\n" +
                "Current time: " + currentTime);
            this.dispose();
            return;
        }

        // VALID ticket → mark as used
        db.updateRecord("UPDATE tbl_tickets SET status='Used' WHERE ticketcode=?", code);

        JOptionPane.showMessageDialog(this, "Access Granted! Enjoy the movie 🎬");

        moviePath = row.get("movie") != null ? row.get("movie").toString() : "";

        if (moviePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Movie file not found in database!");
            this.dispose();
            return;
        }

        initPlayer();
        
    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "WATCH A MOVIE",
    "Ticket was used");
    }
     
    private void initPlayer() {
        try {
            mediaPlayer = new EmbeddedMediaPlayerComponent();
            jPanel1.setLayout(new BorderLayout());
            jPanel1.add(mediaPlayer, BorderLayout.CENTER);

            String projectPath = System.getProperty("user.dir");
            File videoFile = new File(projectPath, moviePath);

            if (videoFile.exists()) {
                mediaPlayer.mediaPlayer().media().play(videoFile.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Movie file not found!\n" + 
                    "Expected path: " + videoFile.getAbsolutePath());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading player: " + e.getMessage());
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
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel1MouseClicked(evt);
            }
        });
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel3.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 810, 480));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        kiddash sh = new kiddash();
        sh.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

      @Override
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        super.dispose();
    }
    
    private void jPanel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseClicked
                  // Optional: Add click to pause/play functionality
        if (mediaPlayer != null && mediaPlayer.mediaPlayer().status().isPlaying()) {
            mediaPlayer.mediaPlayer().controls().pause();
        } else if (mediaPlayer != null) {
            mediaPlayer.mediaPlayer().controls().play();
        }
    }//GEN-LAST:event_jPanel1MouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
               System.setProperty("jna.library.path", "C:\\Program Files\\VideoLAN\\VLC");
        new NativeDiscovery().discover();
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
            java.util.logging.Logger.getLogger(kwatch.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kwatch.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kwatch.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kwatch.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kwatch().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration//GEN-END:variables
}

package kid;

import config.activitylogger;
import config.config;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import session.UserSession;
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;

public class kbuytic extends javax.swing.JFrame {

    private config db;
    private int movieId;
    private String currentTrailerPath = "";
    private EmbeddedMediaPlayerComponent mediaPlayerComponent;
    private Timer hoverTimer;
    private boolean isHovering = false;

    public kbuytic(int movieId) {
         //if (!UserSession.requireLogin(this)) return;
        initComponents();
    description.setLineWrap(true);
    description.setWrapStyleWord(true);
    description.setEditable(false);
    description.setFocusable(false);
    description.setOpaque(false);
    
      this.db = new config();
    this.movieId = movieId;
try {
            initVLCPlayer(); 
        } catch (Exception e) {
            System.err.println("Player Init failed: " + e.getMessage());
        }

        // 3. Load Data
        if (this.movieId == 0) {
            disableContent();
        } else {
            loadMovieDetails();
            buyticss.setEnabled(true);
        }
        
        // Only init hover if player was created successfully
        if (mediaPlayerComponent != null) {
            initTrailerHover();
        }
    }
    
    public kbuytic() {
         //if (!UserSession.requireLogin(this)) return;
        initComponents();

    }

    private void initVLCPlayer() {
        try {
            mediaPlayerComponent = new EmbeddedMediaPlayerComponent();
            trailer.setLayout(new BorderLayout());
            trailer.add(mediaPlayerComponent, BorderLayout.CENTER);

            // Add Click listener safely
            mediaPlayerComponent.videoSurfaceComponent().addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (mediaPlayerComponent.mediaPlayer().status().isPlaying()) {
                        mediaPlayerComponent.mediaPlayer().controls().pause();
                    } else {
                        mediaPlayerComponent.mediaPlayer().controls().play();
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("VLC Component Error: " + e.getMessage());
            mediaPlayerComponent = null; // Ensure it stays null if it fails
        }
    }
    
    private void initTrailerHover() {
        if (mediaPlayerComponent == null) return; // SAFETY CHECK

        hoverTimer = new Timer(500, e -> {
            if (isHovering) {
                toggleFullscreen();
            }
        });
        hoverTimer.setRepeats(false);

        mediaPlayerComponent.videoSurfaceComponent().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovering = true;
                hoverTimer.restart();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovering = false;
                hoverTimer.stop();
            }
        });
    }

    private void loadTrailer(String relativePath) {
        // SAFETY: Prevents the NullPointerException if VLC failed to load
        if (mediaPlayerComponent == null) {
            System.err.println("Cannot play trailer: VLC component is null.");
            return;
        }

        String projectPath = System.getProperty("user.dir");
        File videoFile = new File(projectPath, relativePath);

        if (videoFile.exists()) {
            this.currentTrailerPath = videoFile.getAbsolutePath();
            mediaPlayerComponent.mediaPlayer().media().play(currentTrailerPath);
        } else {
            System.err.println("Trailer not found at: " + videoFile.getAbsolutePath());
        }
    }
    
    private void toggleFullscreen() {
        if (mediaPlayerComponent.mediaPlayer().status().isPlaying()) {
            mediaPlayerComponent.mediaPlayer().fullScreen().toggle();
        }
    }

    private void disableContent() {
        title.setText("No movie selected");
        genre.setText("N/A");
        duration.setText("N/A");
        rating.setText("N/A");
        releasedate.setText("N/A");
        description.setText("Please select a movie.");
        status.setText("N/A");
        price.setText("0.00");
        buyticss.setEnabled(false);
    }

    private void loadMovieDetails() {
        String sql = "SELECT * FROM tbl_movies WHERE mid = ?";
        List<Map<String, Object>> result = db.fetchRecords(sql, movieId);

        if (!result.isEmpty()) {
            Map<String, Object> movie = result.get(0);

            title.setText(movie.get("title") + "");
            description.setText(movie.get("description") + "");
            duration.setText(movie.get("duration") + "");
            releasedate.setText(movie.get("release_date") + "");
            price.setText(movie.get("price") + "");
            genre.setText(movie.get("genre") + "");
            rating.setText(movie.get("rating") + "");
            status.setText(movie.get("status") + "");

            // Pass the file path from the 'trailer' column
            if (movie.get("trailer") != null) {
                loadTrailer(movie.get("trailer").toString());
            }

            if (movie.get("mpic") != null) {
                try {
                    byte[] imageBytes = (byte[]) movie.get("mpic");
                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(
                            new java.io.ByteArrayInputStream(imageBytes));

                    mpic.setIcon(new ImageIcon(
                            img.getScaledInstance(150, 200, Image.SCALE_SMOOTH)));
                } catch (Exception e) {}
            }
        }
    }


    @Override
    public void dispose() {
        // Crucial: Release VLC resources when closing
        if (mediaPlayerComponent != null) {
            mediaPlayerComponent.release();
        }
        super.dispose();
    }
   
        
private String checkParentConsent(int kidId, int movieId) {
    String sql = 
        "SELECT con_stats FROM tbl_parentcon " +
        "WHERE kid = ? AND mid = ? " +
        "ORDER BY cons_date DESC LIMIT 1";

    List<Map<String, Object>> result = db.fetchRecords(sql, kidId, movieId);

    if (result.isEmpty()) return "NO_REQUEST";

    return result.get(0).get("con_stats").toString();
}

// ✅ AUTO CREATE REQUEST
private void sendConsentRequest(int kidId, int movieId) {

    // get parent id
    String getParent = "SELECT prid FROM tbl_users WHERE u_id = ?";
    List<Map<String, Object>> res = db.fetchRecords(getParent, kidId);

    if (res.isEmpty() || res.get(0).get("prid") == null) {
        JOptionPane.showMessageDialog(this, "No parent linked to this account.");
        return;
    }

    int parentId = Integer.parseInt(res.get(0).get("prid").toString());

    // ✅ GET MOVIE TITLE & RATE FROM UI (already loaded)
    String movTitle = title.getText();
    String movRate = rating.getText();

    // OPTIONAL: get screening id
    int sidVal = 0;
    String sidSql = "SELECT sid FROM tbl_screening WHERE mid = ? LIMIT 1";
    List<Map<String, Object>> sidRes = db.fetchRecords(sidSql, movieId);

    if (!sidRes.isEmpty()) {
        sidVal = Integer.parseInt(sidRes.get(0).get("sid").toString());
    }

    String insert = 
        "INSERT INTO tbl_parentcon (kid, prid, mid, sid, movtitle, movrate, cons_date, con_stats) " +
        "VALUES (?, ?, ?, ?, ?, ?, datetime('now'), 'pending')";

    db.addRecord(insert,
        kidId,
        parentId,
        movieId,
        sidVal,
        movTitle,
        movRate
    );

    JOptionPane.showMessageDialog(this, "Consent request sent to your parent.");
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
        mpic = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        buyticss = new javax.swing.JButton();
        title = new javax.swing.JLabel();
        genre = new javax.swing.JLabel();
        duration = new javax.swing.JLabel();
        rating = new javax.swing.JLabel();
        releasedate = new javax.swing.JLabel();
        status = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        price = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        description = new javax.swing.JTextArea();
        trailer = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        watch = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mpic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/world war z.jpg"))); // NOI18N
        jPanel3.add(mpic, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, 200));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Title");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, -1, -1));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Genre");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 330, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Duration");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 370, -1, -1));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Rating");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 410, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Description");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 100, -1, -1));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Release Date");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 70, -1, -1));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Status");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 70, -1, -1));

        buyticss.setText("Buy Ticket");
        buyticss.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                buyticssMouseClicked(evt);
            }
        });
        jPanel3.add(buyticss, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 520, 150, -1));

        title.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        title.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(title, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 60, 230, 30));

        genre.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        genre.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(genre, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 310, 60, 50));

        duration.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        duration.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(duration, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 350, 60, 50));

        rating.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        rating.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(rating, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 390, 60, 50));

        releasedate.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        releasedate.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(releasedate, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 60, 90, 30));

        status.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        status.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(status, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 60, 70, 30));

        jButton1.setText("Choose a movie first");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jPanel3.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 490, 150, -1));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Price");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 450, -1, -1));

        price.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        price.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(price, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 430, 60, 50));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        description.setColumns(20);
        description.setRows(5);
        jScrollPane1.setViewportView(description);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 120, 630, 70));

        trailer.setBackground(new java.awt.Color(204, 204, 204));
        jPanel3.add(trailer, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 220, 630, 320));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Trailer");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 200, -1, -1));

        watch.setText("Watch Now");
        watch.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                watchMouseClicked(evt);
            }
        });
        jPanel3.add(watch, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 20, 100, 30));

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents



    private void buyticssMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_buyticssMouseClicked
                                 
    if (movieId == 0) {
        JOptionPane.showMessageDialog(this, "Select a movie first!");
        return;
    }

    int kidId = UserSession.getCurrentUserId();
    String movieRating = rating.getText();

    // ONLY enforce for SPG / R
    if (movieRating.equalsIgnoreCase("SPG") || movieRating.equalsIgnoreCase("R")) {

        String status = checkParentConsent(kidId, movieId);

        if (status.equals("NO_REQUEST")) {
            sendConsentRequest(kidId, movieId);
            return;
        }

        if (status.equalsIgnoreCase("pending")) {
            JOptionPane.showMessageDialog(this, "Waiting for parent approval.");
            return;
        }

        if (status.equalsIgnoreCase("denied")) {
            JOptionPane.showMessageDialog(this, "Your parent denied this request.");
            return;
        }
    }

    // ✅ PROCEED IF APPROVED OR NOT RESTRICTED
    String sql = "SELECT sid FROM tbl_screening WHERE mid = ? LIMIT 1";
    List<Map<String, Object>> result = db.fetchRecords(sql, movieId);

    if (!result.isEmpty()) {
        int screeningId = Integer.parseInt(result.get(0).get("sid").toString());
        new kticket(movieId, screeningId).setVisible(true);
        this.dispose();
    } else {
        JOptionPane.showMessageDialog(this, "No screenings available.");
    }

    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "SELECTED A MOVIE",
    "Viewed movie details"
);
    }//GEN-LAST:event_buyticssMouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        kbrowsemov browse = new kbrowsemov();
        browse.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        kbrowsemov browse = new kbrowsemov();
        browse.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton1MouseClicked

    private void watchMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_watchMouseClicked
                                   
    String code = JOptionPane.showInputDialog(this, "Enter Ticket Code:");

    if (code == null || code.isEmpty()) return;

    List<Map<String, Object>> result = db.fetchRecords(
        "SELECT status FROM tbl_tickets WHERE ticketcode=? AND u_id=?",
        code, UserSession.getCurrentUserId()
    );

    if (result.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Invalid ticket!");
        return;
    }

    if (!result.get(0).get("status").toString().equals("Used")) {
        JOptionPane.showMessageDialog(this, "Ticket already used!");
        return;
    }

    if(!result.isEmpty()){
    new kwatch().setVisible(true);
    this.dispose();
    }

    }//GEN-LAST:event_watchMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
                System.setProperty("jna.library.path", "C:\\Program Files\\VideoLAN\\VLC");
        
        System.setProperty("vlcj.discovery.full", "true");
        // Force JNA to load the system library correctly
String vlcPath = "C:\\Program Files\\VideoLAN\\VLC";
    System.setProperty("jna.library.path", vlcPath);

    // 2. Try to discover it
    boolean found = new NativeDiscovery().discover();
    System.out.println("VLC Engine Found: " + found);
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
            java.util.logging.Logger.getLogger(kbuytic.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kbuytic.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kbuytic.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kbuytic.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kbuytic().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buyticss;
    private javax.swing.JTextArea description;
    private javax.swing.JLabel duration;
    private javax.swing.JLabel genre;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel mpic;
    private javax.swing.JLabel price;
    private javax.swing.JLabel rating;
    private javax.swing.JLabel releasedate;
    private javax.swing.JLabel status;
    private javax.swing.JLabel title;
    private javax.swing.JPanel trailer;
    private javax.swing.JButton watch;
    // End of variables declaration//GEN-END:variables
}

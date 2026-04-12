package kid;

import config.activitylogger;
import config.config;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.LineBorder;
import main.signin;
import session.UserSession;


public class kbrowsemov extends javax.swing.JFrame {

    private config db;
    private JPanel moviesContainer;
    private JScrollPane scrollPane;
    
    public kbrowsemov() {
         if (!UserSession.requireLogin(this)) return;
        initComponents();
        db = new config();
        
        if (UserSession.getCurrentUserId() == -1) {
            JOptionPane.showMessageDialog(this, "Please login first");
            signin loginFrame = new signin();
            loginFrame.setVisible(true);
            this.dispose();
            return;
        }
   
        setupSearch();
        setupMovieGrid();
        loadMovies();
    }
    

    
    private boolean isRestrictedRating(String rating) {
        return rating.equals("R") || rating.equals("SPG");
    }
    
    private int getParentId(int kidId) {
        String sql = "SELECT pid FROM tbl_users WHERE u_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(sql, kidId);
        if (!result.isEmpty() && result.get(0).get("pid") != null) {
            return Integer.parseInt(result.get(0).get("pid").toString());
        }
        return -1;
    }
    
    private void sendConsentRequest(int movieId, int screeningId, String movieTitle, String movieRating) {
        int kidId = UserSession.getCurrentUserId();
        int parentId = getParentId(kidId);
        
        if (parentId == -1) {
            JOptionPane.showMessageDialog(this, "No linked parent account found!");
            return;
        }
        
        String sql = "INSERT INTO tbl_parentcon (kid, prid, mid, sid, cons_date, con_stats, movtitle, movrate) " +
                     "VALUES (?, ?, ?, ?, date('now'), 'PENDING', ?, ?)";
        
        db.addRecord(sql, kidId, parentId, movieId, screeningId, movieRating, movieTitle);
        
        JOptionPane.showMessageDialog(this, 
            "Consent request sent to parent!\nPlease wait for approval before purchasing.",
            "Request Sent",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private boolean hasApprovedConsent(int movieId) {
        int kidId = UserSession.getCurrentUserId();
        String sql = "SELECT COUNT(*) as count FROM tbl_parentcon " +
                     "WHERE kid = ? AND mid = ? AND con_stats = 'APPROVED'";
        List<Map<String, Object>> result = db.fetchRecords(sql, kidId, movieId);
        int count = Integer.parseInt(result.get(0).get("count").toString());
        return count > 0;
    }
    
private void setupMovieGrid() {

    moviesContainer = new JPanel();
    moviesContainer.setBackground(new Color(18,24,38)); // solid color
    moviesContainer.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
    moviesContainer.setLayout(new GridLayout(0,4,25,25));

    scrollPane = new JScrollPane(moviesContainer);
    scrollPane.setBorder(null);

    scrollPane.getViewport().setBackground(new Color(18,24,38));

    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    // optional hidden scrollbar
    scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6,0));

    jPanel26.add(scrollPane,
        new org.netbeans.lib.awtextra.AbsoluteConstraints(40,120,770,400));

    jPanel26.revalidate();
    jPanel26.repaint();
}

private JPanel createMovieCard(Map<String,Object> movie){

    JPanel card = new JPanel();
    card.setLayout(new BorderLayout());
    card.setPreferredSize(new Dimension(170,320));
    card.setBackground(new Color(30,40,60));
    card.setBorder(new LineBorder(new Color(70,120,220),1,true));

    // Poster label
    JLabel posterLabel = new JLabel();
    posterLabel.setHorizontalAlignment(JLabel.CENTER);
    posterLabel.setPreferredSize(new Dimension(150,210));
    posterLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // MOVIE TITLE
    String title = movie.get("title") != null ? movie.get("title").toString() : "Unknown";

    JLabel titleLabel = new JLabel(title);
    titleLabel.setForeground(Color.WHITE);
    titleLabel.setFont(new Font("Arial",Font.BOLD,13));
    titleLabel.setHorizontalAlignment(JLabel.CENTER);

    // Load image directly into icon
    byte[] imageBytes = (byte[]) movie.get("mpic");

    if(imageBytes != null){

        try{

            BufferedImage img = ImageIO.read(new ByteArrayInputStream(imageBytes));

            Image scaled = img.getScaledInstance(150,210,Image.SCALE_SMOOTH);
            posterLabel.setIcon(new ImageIcon(scaled));
            posterLabel.setText("");

        }catch(Exception e){
            posterLabel.setText("No Image");
        }

    }else{
        posterLabel.setText("No Image");
    }

    // INFO PANEL
    JPanel infoPanel = new JPanel(new GridLayout(2,1));
    infoPanel.setBackground(new Color(30,40,60));

    String genreText = movie.get("genre") != null ? movie.get("genre").toString() : "N/A";
    String ratingText = movie.get("rating") != null ? movie.get("rating").toString() : "N/A";

    JLabel genreLabel = new JLabel("Genre: "+genreText,JLabel.CENTER);
    genreLabel.setForeground(Color.LIGHT_GRAY);
    genreLabel.setFont(new Font("Arial",Font.PLAIN,11));

    JLabel ratingLabel = new JLabel("Rating: "+ratingText,JLabel.CENTER);
    ratingLabel.setForeground(Color.ORANGE);
    ratingLabel.setFont(new Font("Arial",Font.BOLD,12));

    infoPanel.add(genreLabel);
    infoPanel.add(ratingLabel);

    // BUY BUTTON
    JButton buyButton = new JButton("Buy");
    buyButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

    buyButton.addActionListener(e -> {

        int movieId = Integer.parseInt(movie.get("mid").toString());

        String sql = "SELECT COUNT(*) as count FROM tbl_screening WHERE mid = ? AND screening_date >= date('now')";
        List<Map<String,Object>> result = db.fetchRecords(sql,movieId);

        int count = Integer.parseInt(result.get(0).get("count").toString());

        if(count>0){

            kbuytic buyTicketFrame = new kbuytic(movieId);
            buyTicketFrame.setVisible(true);
            this.dispose();

        }else{

            JOptionPane.showMessageDialog(this,
                "No upcoming screenings for this movie.",
                "No Screenings",
                JOptionPane.INFORMATION_MESSAGE);
        }

    });

    // CLICK POSTER
    posterLabel.addMouseListener(new MouseAdapter(){

        public void mouseClicked(MouseEvent e){

            int movieId = Integer.parseInt(movie.get("mid").toString());
            openMovieDetails(movieId);
        }

    });

    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setBackground(new Color(30,40,60));

    bottom.add(titleLabel,BorderLayout.NORTH);
    bottom.add(infoPanel,BorderLayout.CENTER);
    bottom.add(buyButton,BorderLayout.SOUTH);

    card.add(posterLabel,BorderLayout.CENTER);
    card.add(bottom,BorderLayout.SOUTH);

    return card;
}

private void loadMovies(){

        moviesContainer.removeAll();

        String sql = "SELECT mid,title,mpic,rating,genre,status FROM tbl_movies WHERE status='ACTIVE' ORDER BY title";

        List<Map<String,Object>> movies = db.fetchRecords(sql);

        if(movies.isEmpty()){

            JLabel noMovies = new JLabel("No movies available",JLabel.CENTER);
            noMovies.setForeground(Color.WHITE);
            noMovies.setFont(new Font("Arial",Font.BOLD,18));

            moviesContainer.add(noMovies);

        }else{

            for(Map<String,Object> movie : movies){

                moviesContainer.add(createMovieCard(movie));
            }
        }

        moviesContainer.revalidate();
        moviesContainer.repaint();
    }

private void filterMovies() {
    String searchText = searchbox.getText().trim().toLowerCase();
    String selectedGenre = genre.getSelectedItem().toString();
    String selectedRating = rating.getSelectedItem().toString();

    StringBuilder sql = new StringBuilder("SELECT mid, title, mpic, rating, genre, status FROM tbl_movies WHERE status = 'ACTIVE'");

    if (!searchText.isEmpty()) {
        sql.append(" AND LOWER(title) LIKE '%").append(searchText).append("%'");
    }
    if (!selectedGenre.equals("All")) {
        sql.append(" AND genre = '").append(selectedGenre).append("'");
    }
    if (!selectedRating.equals("All")) {
        sql.append(" AND rating = '").append(selectedRating).append("'");
    }
    sql.append(" ORDER BY title");

    System.out.println("Filter SQL: " + sql.toString()); // Debug line
    
    List<Map<String,Object>> movies = db.fetchRecords(sql.toString());
    moviesContainer.removeAll();
    
    if (movies.isEmpty()) {
        JLabel noMovies = new JLabel("No movies match your criteria", JLabel.CENTER);
        noMovies.setFont(new Font("Arial", Font.BOLD, 18));
        noMovies.setForeground(Color.WHITE);
        moviesContainer.add(noMovies);
    } else {
        for (Map<String,Object> movie : movies) {
            moviesContainer.add(createMovieCard(movie));
        }
    }
    moviesContainer.revalidate();
    moviesContainer.repaint();
}

    private void openMovieDetails(int movieId) {
        String sql = "SELECT COUNT(*) as count FROM tbl_screening WHERE mid = ? AND screening_date >= date('now')";
        List<Map<String,Object>> result = db.fetchRecords(sql, movieId);
        int count = Integer.parseInt(result.get(0).get("count").toString());
        if (count > 0) {
            kbuytic buyTicketFrame = new kbuytic(movieId);
            buyTicketFrame.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "No upcoming screenings for this movie.\nPlease check back later.",
                "No Screenings",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void setupSearch() {
        genre.removeAllItems();
        genre.addItem("All");
        String[] genres = {"Action","Adventure","Comedy","Drama","Fantasy","Horror","Mystery",
                "Romance","Science Fiction","Thriller","Animation","Documentary"};
        for (String g : genres) genre.addItem(g);

        rating.removeAllItems();
        rating.addItem("All");
        String[] ratings = {"G","PG","SPG","R"};
        for (String r : ratings) rating.addItem(r);

        genre.addActionListener(e -> filterMovies());
        rating.addActionListener(e -> filterMovies());

        searchbox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filterMovies();
            }
        });

        refresh.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                loadMovies();
                searchbox.setText("");
                genre.setSelectedIndex(0);
                rating.setSelectedIndex(0);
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

        jPanel26 = new javax.swing.JPanel();
        refresh = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        search = new javax.swing.JLabel();
        searchbox = new javax.swing.JTextField();
        genre = new javax.swing.JComboBox<>();
        rating = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel26.setBackground(new java.awt.Color(215, 173, 79));
        jPanel26.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        refresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        refresh.setOpaque(true);
        jPanel26.add(refresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 20, -1, -1));

        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel20.setOpaque(true);
        jLabel20.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel20MouseClicked(evt);
            }
        });
        jPanel26.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        search.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/glass_10092841-removebg-preview.png"))); // NOI18N
        search.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                searchMouseClicked(evt);
            }
        });
        jPanel26.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 60, -1, -1));

        searchbox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                searchboxKeyTyped(evt);
            }
        });
        jPanel26.add(searchbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 50, 340, 40));

        genre.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        genre.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                genreMouseClicked(evt);
            }
        });
        jPanel26.add(genre, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 60, 90, -1));

        rating.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        rating.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ratingMouseClicked(evt);
            }
        });
        jPanel26.add(rating, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 60, 90, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel26.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void searchMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_searchMouseClicked
        filterMovies();
    }//GEN-LAST:event_searchMouseClicked

    private void jLabel20MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel20MouseClicked
        kiddash kdd = new kiddash();
        kdd.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel20MouseClicked

    private void genreMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_genreMouseClicked
        filterMovies();
    }//GEN-LAST:event_genreMouseClicked

    private void ratingMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ratingMouseClicked
        filterMovies();
    }//GEN-LAST:event_ratingMouseClicked

    private void searchboxKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchboxKeyTyped
        filterMovies();
    }//GEN-LAST:event_searchboxKeyTyped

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
            java.util.logging.Logger.getLogger(kbrowsemov.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kbrowsemov.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kbrowsemov.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kbrowsemov.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kbrowsemov().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> genre;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JComboBox<String> rating;
    private javax.swing.JLabel refresh;
    private javax.swing.JLabel search;
    private javax.swing.JTextField searchbox;
    // End of variables declaration//GEN-END:variables
}

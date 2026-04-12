package admin;

import config.activitylogger;
import javax.swing.*;
import java.io.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import config.config;
import session.UserSession;

public class movieman extends javax.swing.JFrame {
    
    config db = new config();

    int selectedMovieId = -1;
    byte[] selectedImageBytes = null;

    boolean isEditMode = false;
    boolean isAddMode = false;

    String trailerLink = "";
    String moviePath = "";
    
    public movieman() {
        //if (!UserSession.requireLogin(this)) return;
        initComponents();
       // Trailer field setup
         trailer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        trailer.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                inputTrailerLink();
            }
        });

        movie.setCursor(new Cursor(Cursor.HAND_CURSOR));
        movie.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                inputMoviePath();
            }
        });

        loadMovies();
        disableFields();
        setupComboBoxes();

        mov_tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableClicked();
            }
        });
    }
    
    private void setupComboBoxes() {
    genre.setModel(new DefaultComboBoxModel<>(new String[]{
        "Action", "Adventure", "Comedy", "Drama", "Fantasy", "Horror",
        "Mystery", "Romance", "Science Fiction", "Thriller", "Animation", "Documentary"
    }));

    rating.setModel(new DefaultComboBoxModel<>(new String[]{
        "G", "PG", "SPG", "R"
    }));

    status.setModel(new DefaultComboBoxModel<>(new String[]{
        "ACTIVE", "INACTIVE"
    }));

    status.setSelectedItem("ACTIVE");
}
    
private void inputTrailerLink() {
        if (!isAddMode && !isEditMode) {
            JOptionPane.showMessageDialog(this, "Click ADD or EDIT first.");
            return;
        }

        String link = JOptionPane.showInputDialog(this, "Input trailer link");
        if (link != null && !link.trim().isEmpty()) {
            trailerLink = link.trim();
            trailer.setText(trailerLink);
        }
    }

    private void inputMoviePath() {
        if (!isAddMode && !isEditMode) {
            JOptionPane.showMessageDialog(this, "Click ADD or EDIT first.");
            return;
        }

        String path = JOptionPane.showInputDialog(this, "Input movie path");
        if (path != null && !path.trim().isEmpty()) {
            moviePath = path.trim();
            movie.setText(moviePath);
        }
    }

    // ================= TABLE CLICK =================
    private void tableClicked() {
        int row = mov_tbl.getSelectedRow();
        if (row < 0) return;

        selectedMovieId = Integer.parseInt(mov_tbl.getValueAt(row, 0).toString());

        title.setText(mov_tbl.getValueAt(row, 1).toString());
        genre.setSelectedItem(mov_tbl.getValueAt(row, 2).toString());
        duration.setText(mov_tbl.getValueAt(row, 3).toString());
        rating.setSelectedItem(mov_tbl.getValueAt(row, 4).toString());

        release_date.setText(mov_tbl.getValueAt(row, 7).toString());
        status.setSelectedItem(mov_tbl.getValueAt(row, 8).toString());
        price.setText(mov_tbl.getValueAt(row, 9).toString());

        String sql = "SELECT mpic, trailer, movie FROM tbl_movies WHERE mid=?";
        List<Map<String, Object>> result = db.fetchRecords(sql, selectedMovieId);

        if (!result.isEmpty()) {
            Object imgObj = result.get(0).get("mpic");
            if (imgObj != null) {
                byte[] img = (byte[]) imgObj;
                selectedImageBytes = img;

                ImageIcon icon = new ImageIcon(img);
                Image image = icon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                mpic.setIcon(new ImageIcon(image));
            }

            Object t = result.get(0).get("trailer");
            trailerLink = (t != null) ? t.toString() : "";
            trailer.setText(trailerLink);

            Object m = result.get(0).get("movie");
            moviePath = (m != null) ? m.toString() : "";
            movie.setText(moviePath);
        }
    }
   
        public void loadMovies() {
        db.displayData("SELECT mid, title, genre, duration, rating, trailer, movie, release_date, status, price FROM tbl_movies", mov_tbl);
    }

    public void enableFields() {
        title.setEnabled(true);
        genre.setEnabled(true);
        duration.setEnabled(true);
        rating.setEnabled(true);
        description.setEnabled(true);
        release_date.setEnabled(true);
        status.setEnabled(true);
        price.setEnabled(true);
    }

    public void disableFields() {
        title.setEnabled(false);
        genre.setEnabled(false);
        duration.setEnabled(false);
        rating.setEnabled(false);
        description.setEnabled(false);
        release_date.setEnabled(false);
        status.setEnabled(false);
        price.setEnabled(false);
    }

    public void clearFields() {
        title.setText("");
        duration.setText("");
        description.setText("");
        release_date.setText("");
        price.setText("");
        trailer.setText("");
        movie.setText("");

        trailerLink = "";
        moviePath = "";

        selectedMovieId = -1;
        disableFields();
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
        title = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        genre = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        duration = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        release_date = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        mov_tbl = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        rating = new javax.swing.JComboBox<>();
        status = new javax.swing.JComboBox<>();
        jPanel9 = new javax.swing.JPanel();
        add = new javax.swing.JButton();
        search = new javax.swing.JLabel();
        update = new javax.swing.JButton();
        edit = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        searchbox = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        description = new javax.swing.JTextArea();
        jLabel1 = new javax.swing.JLabel();
        price = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        refresh = new javax.swing.JLabel();
        trailer = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        movie = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mpic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/world war z.jpg"))); // NOI18N
        mpic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mpicMouseClicked(evt);
            }
        });
        jPanel3.add(mpic, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, -1, 200));

        title.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jPanel3.add(title, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 160, 220, 30));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Title");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 140, -1, -1));

        genre.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(genre, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 220, 220, 30));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Genre");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 200, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Duration");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 260, -1, -1));
        jPanel3.add(duration, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 280, 100, 30));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Rating");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 260, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Description");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 140, -1, -1));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Release Date");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 320, -1, -1));
        jPanel3.add(release_date, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 340, 220, 30));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Status");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 260, -1, -1));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Movie Poster");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 350, -1, -1));

        mov_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(mov_tbl);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 430, 830, 120));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Movie Management Table");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, -1, -1));

        rating.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(rating, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 280, 110, 30));

        status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(status, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 280, 130, 30));

        jPanel9.setBackground(new java.awt.Color(11, 32, 100));
        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        add.setText("ADD");
        add.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                addMouseClicked(evt);
            }
        });
        jPanel9.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, 70, -1));

        search.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/glass_10092841-removebg-preview.png"))); // NOI18N
        jPanel9.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 20, -1, -1));

        update.setText("UPDATE");
        update.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                updateMouseClicked(evt);
            }
        });
        jPanel9.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 20, -1, -1));

        edit.setText("EDIT");
        edit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                editMouseClicked(evt);
            }
        });
        jPanel9.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 20, 70, -1));

        delete.setText("DELETE");
        delete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                deleteMouseClicked(evt);
            }
        });
        jPanel9.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 20, -1, -1));

        searchbox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchboxActionPerformed(evt);
            }
        });
        searchbox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchboxKeyReleased(evt);
            }
        });
        jPanel9.add(searchbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 10, 260, 40));

        jPanel3.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 830, 60));

        description.setColumns(20);
        description.setRows(5);
        jScrollPane2.setViewportView(description);

        jPanel3.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 160, 360, 90));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Price");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 320, -1, -1));
        jPanel3.add(price, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 340, 130, 30));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        refresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        refresh.setOpaque(true);
        refresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                refreshMouseClicked(evt);
            }
        });
        jPanel3.add(refresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 20, -1, -1));
        jPanel3.add(trailer, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 280, 130, 30));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Trailer Link");
        jPanel3.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 260, -1, -1));

        movie.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jPanel3.add(movie, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 340, 130, 30));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Movie Link");
        jPanel3.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 320, -1, -1));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jLabel11.setOpaque(true);
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, -1));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void searchboxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchboxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchboxActionPerformed

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        admindash ash = new admindash();
        ash.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

    private void mpicMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mpicMouseClicked

      if(!isAddMode && !isEditMode) {
            JOptionPane.showMessageDialog(null, "Please click ADD or EDIT first to select a poster.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        int res = fc.showOpenDialog(null);

        if(res == JFileChooser.APPROVE_OPTION){
            try{
                File file = fc.getSelectedFile();

                if(file.length() > 2_000_000){
                    JOptionPane.showMessageDialog(null,"Image too large! Max 2MB.");
                    return;
                }

                FileInputStream fis = new FileInputStream(file);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();

                byte[] buffer = new byte[1024];
                for(int read; (read = fis.read(buffer)) != -1;){
                    bos.write(buffer,0,read);
                }

                selectedImageBytes = bos.toByteArray();

                ImageIcon icon = new ImageIcon(selectedImageBytes);
                Image img = icon.getImage().getScaledInstance(150,200,Image.SCALE_SMOOTH);
                mpic.setIcon(new ImageIcon(img));

                                activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "UPLOAD MOVIE POSTER",
    "Movie poster was changed"
);
                                
            } catch(Exception e){
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_mpicMouseClicked

    private void addMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_addMouseClicked
if (!isAddMode) {
            clearFields();
            enableFields();
            isAddMode = true;
            JOptionPane.showMessageDialog(null, "Fill fields then click ADD again.");
            return;
        }

        // 🔥 CHECK DUPLICATE TITLE FIRST
        boolean exists = db.recordExists(
                "SELECT * FROM tbl_movies WHERE title=?",
                title.getText()
        );

        if (exists) {
            JOptionPane.showMessageDialog(null, "Movie title already exists!");
            return;
        }

        try {
            String sql = "INSERT INTO tbl_movies (mpic,title,genre,duration,rating,description,trailer,movie,release_date,status,price) VALUES (?,?,?,?,?,?,?,?,?,?,?)";

            db.addRecord(sql,
                    selectedImageBytes,
                    title.getText(),
                    genre.getSelectedItem().toString(),
                    duration.getText(),
                    rating.getSelectedItem().toString(),
                    description.getText(),
                    trailerLink,
                    moviePath,
                    release_date.getText(),
                    status.getSelectedItem().toString(),
                    Double.parseDouble(price.getText())
            );

            JOptionPane.showMessageDialog(null, "Movie added!");
                activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "ADD MOVIE",
    "New movie was added"
);
            loadMovies();
            clearFields();
            isAddMode = false;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid input!");
        }

    }//GEN-LAST:event_addMouseClicked

    private void updateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_updateMouseClicked
      if (!isEditMode) {
            JOptionPane.showMessageDialog(null, "Click EDIT first.");
            return;
        }

        try {
            String sql = "UPDATE tbl_movies SET mpic=?, title=?, genre=?, duration=?, rating=?, description=?, trailer=?, movie=?, release_date=?, status=?, price=? WHERE mid=?";

            db.updateRecord(sql,
                    selectedImageBytes,
                    title.getText(),
                    genre.getSelectedItem().toString(),
                    duration.getText(),
                    rating.getSelectedItem().toString(),
                    description.getText(),
                    trailerLink,
                    moviePath,
                    release_date.getText(),
                    status.getSelectedItem().toString(),
                    Double.parseDouble(price.getText()),
                    selectedMovieId
            );

            JOptionPane.showMessageDialog(null, "Updated!");
            loadMovies();
            clearFields();
            isEditMode = false;

            activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "UPDATE MOVIE",
    "Movie details are updated"
);
                        
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Update failed!");
        }
    }//GEN-LAST:event_updateMouseClicked

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
 if (selectedMovieId == -1) {
            JOptionPane.showMessageDialog(null, "Select a movie first.");
            return;
        }

        enableFields();
        isEditMode = true;
    }//GEN-LAST:event_editMouseClicked

    private void deleteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_deleteMouseClicked
     if (selectedMovieId == -1) {
            JOptionPane.showMessageDialog(null, "Select movie first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "Delete this movie?");
        if (confirm == JOptionPane.YES_OPTION) {
            db.deleteRecord("DELETE FROM tbl_movies WHERE mid=?", selectedMovieId);
            
    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "DELETE MOVIE",
    "Movie deleted"
);
            loadMovies();
            clearFields();
        }
    }//GEN-LAST:event_deleteMouseClicked

    private void searchboxKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchboxKeyReleased
String query = searchbox.getText().trim();
        if (!query.isEmpty()) {
String sql = "SELECT mid, title, genre, duration, rating, trailer, movie, release_date, status, price " +
             "FROM tbl_movies WHERE title LIKE '%" + query + "%' OR genre LIKE '%" + query + "%'";
            db.displayData(sql, mov_tbl);
        } else {
            loadMovies();
        }
    }//GEN-LAST:event_searchboxKeyReleased

    private void refreshMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_refreshMouseClicked
        loadMovies();
        clearFields();
    }//GEN-LAST:event_refreshMouseClicked
  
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
            java.util.logging.Logger.getLogger(movieman.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(movieman.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(movieman.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(movieman.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new movieman().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JButton delete;
    private javax.swing.JTextArea description;
    private javax.swing.JTextField duration;
    private javax.swing.JButton edit;
    private javax.swing.JComboBox<String> genre;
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
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable mov_tbl;
    private javax.swing.JTextField movie;
    private javax.swing.JLabel mpic;
    private javax.swing.JTextField price;
    private javax.swing.JComboBox<String> rating;
    private javax.swing.JLabel refresh;
    private javax.swing.JTextField release_date;
    private javax.swing.JLabel search;
    private javax.swing.JTextField searchbox;
    private javax.swing.JComboBox<String> status;
    private javax.swing.JTextField title;
    private javax.swing.JTextField trailer;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}

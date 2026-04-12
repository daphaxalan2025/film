package staff;

import config.activitylogger;
import config.config;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import session.UserSession;

public class addscreening extends javax.swing.JFrame {

    private config db;
    private int selectedScreeningId = -1;
    
    public addscreening() {
        initComponents();
        db = new config();

        hall_num.setModel(new SpinnerNumberModel(1, 1, 20, 1));

        ttlseats.setText("14");
        avlseats.setText("14");

        loadDropdowns();
        loadScreeningData();

        cinemacombo.addActionListener(e -> loadHallNumbers());

        screening_tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                screening_tblMouseClicked(evt);
            }
        });
    
    }

       private void clearFields() {
        moviecombo.setSelectedIndex(-1);
        cinemacombo.setSelectedIndex(-1);
        hall_num.setValue(1);
        sdate.setText("");
        start_time.setText("");
        ttlseats.setText("14");
        avlseats.setText("14");
        selectedScreeningId = -1;
    }

    private void loadDropdowns() {
        moviecombo.removeAllItems();
        cinemacombo.removeAllItems();

        List<Map<String, Object>> movies =
                db.fetchRecords("SELECT mid,title FROM tbl_movies WHERE status='ACTIVE'");

        for (Map<String, Object> m : movies) {
            moviecombo.addItem(m.get("mid") + " - " + m.get("title"));
        }

        List<Map<String, Object>> cinemas =
                db.fetchRecords("SELECT cid,cine_name FROM tbl_cinema WHERE status='Active'");

        for (Map<String, Object> c : cinemas) {
            cinemacombo.addItem(c.get("cid") + " - " + c.get("cine_name"));
        }
    }

    private void loadHallNumbers() {
        if (cinemacombo.getSelectedItem() == null) return;

        int cid = Integer.parseInt(
                cinemacombo.getSelectedItem().toString().split(" - ")[0]);

        List<Map<String, Object>> result =
                db.fetchRecords("SELECT screen_hall FROM tbl_cinema WHERE cid=?", cid);

        if (!result.isEmpty()) {
            int maxHall = Integer.parseInt(result.get(0).get("screen_hall").toString());
            hall_num.setModel(new SpinnerNumberModel(1, 1, maxHall, 1));
        }
    }

private void loadScreeningData() {
    String sql = "SELECT s.sid, s.mid, " +
            "(SELECT title FROM tbl_movies WHERE mid=s.mid), " +
            "s.cid, " +
            "(SELECT cine_name FROM tbl_cinema WHERE cid=s.cid), " +
            "s.hall_num, s.screening_date, s.start_time, s.end_time, s.ttlseats, s.avlseats " +
            "FROM tbl_screening s ORDER BY DATE(s.screening_date) DESC, s.start_time DESC";

    db.displayData(sql, screening_tbl);
}

    private void screening_tblMouseClicked(java.awt.event.MouseEvent evt) {
        int row = screening_tbl.getSelectedRow();

        if (row >= 0) {
            selectedScreeningId = Integer.parseInt(screening_tbl.getValueAt(row, 0).toString());

            String mid = screening_tbl.getValueAt(row, 1).toString();
            String cid = screening_tbl.getValueAt(row, 3).toString();

            for (int i = 0; i < moviecombo.getItemCount(); i++) {
                if (moviecombo.getItemAt(i).startsWith(mid + " -")) {
                    moviecombo.setSelectedIndex(i);
                    break;
                }
            }

            for (int i = 0; i < cinemacombo.getItemCount(); i++) {
                if (cinemacombo.getItemAt(i).startsWith(cid + " -")) {
                    cinemacombo.setSelectedIndex(i);
                    break;
                }
            }

            hall_num.setValue(Integer.parseInt(screening_tbl.getValueAt(row, 5).toString()));
            sdate.setText(screening_tbl.getValueAt(row, 6).toString());
            start_time.setText(screening_tbl.getValueAt(row, 7).toString());
            end_time.setText(screening_tbl.getValueAt(row, 8).toString());
            ttlseats.setText(screening_tbl.getValueAt(row, 9).toString());
            avlseats.setText(screening_tbl.getValueAt(row, 10).toString());
        }
    }

    private boolean isValidDate(String date) {
        return date.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    private boolean isValidTime(String time) {
        return time.matches("\\d{2}:\\d{2}");
    }
    
    public void deductSeats(int sid, int qty) {
        db.updateRecord(
                "UPDATE tbl_screening SET avlseats = avlseats - ? WHERE sid=?",
                qty, sid);
    }
    
    private void performSearch() {
        String searchText = serchbox.getText().trim();
        
        if (searchText.isEmpty()) {
            loadScreeningData();
        } else {
            String sql = "SELECT s.sid, s.mid, " +
        "(SELECT title FROM tbl_movies WHERE mid = s.mid), " +
        "s.cid, " +
        "(SELECT cine_name FROM tbl_cinema WHERE cid = s.cid), " +
        "s.hall_num, s.screening_date, s.start_time, s.end_time, s.ttlseats, s.avlseats " +
        "FROM tbl_screening s " +
        "WHERE (SELECT title FROM tbl_movies WHERE mid = s.mid) LIKE ? " +
        "OR (SELECT cine_name FROM tbl_cinema WHERE cid = s.cid) LIKE ? " +
        "ORDER BY s.screening_date DESC, s.start_time DESC";
            db.displayDataPrepared(sql, screening_tbl, "%" + searchText + "%", "%" + searchText + "%");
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
        jLabel2 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        delete = new javax.swing.JButton();
        add = new javax.swing.JButton();
        edit = new javax.swing.JButton();
        update = new javax.swing.JButton();
        search = new javax.swing.JLabel();
        serchbox = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        hall_num = new javax.swing.JSpinner();
        jLabel6 = new javax.swing.JLabel();
        sdate = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        start_time = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        ttlseats = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        avlseats = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        screening_tbl = new javax.swing.JTable();
        moviecombo = new javax.swing.JComboBox<>();
        cinemacombo = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        end_time = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel1.setOpaque(true);
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 20, -1, -1));

        jPanel8.setBackground(new java.awt.Color(11, 32, 100));
        jPanel8.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), null, null));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        delete.setText("DELETE");
        delete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                deleteMouseClicked(evt);
            }
        });
        jPanel8.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, -1, -1));

        add.setText("ADD");
        add.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                addMouseClicked(evt);
            }
        });
        jPanel8.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, 70, -1));

        edit.setText("EDIT");
        edit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                editMouseClicked(evt);
            }
        });
        jPanel8.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 20, 70, -1));

        update.setText("UPDATE");
        update.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                updateMouseClicked(evt);
            }
        });
        jPanel8.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 20, -1, -1));

        search.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/glass_10092841-removebg-preview.png"))); // NOI18N
        search.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                searchMouseClicked(evt);
            }
        });
        jPanel8.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 20, -1, -1));

        serchbox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                serchboxKeyTyped(evt);
            }
        });
        jPanel8.add(serchbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 10, 230, 40));

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 830, 60));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Movie ID:");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 180, -1, -1));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Cinema ID:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 230, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Hall Number:");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 280, -1, -1));
        jPanel3.add(hall_num, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 270, 110, 30));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Screening Date:");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 330, -1, -1));
        jPanel3.add(sdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 320, 110, 30));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Time:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 380, -1, -1));
        jPanel3.add(start_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 370, 50, 30));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Total Seats:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 430, -1, -1));
        jPanel3.add(ttlseats, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 420, 110, 30));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Available Seats:");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 480, -1, -1));
        jPanel3.add(avlseats, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 470, 110, 30));

        screening_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(screening_tbl);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 150, 570, 380));

        moviecombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(moviecombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 170, 110, 30));

        cinemacombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(cinemacombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 220, 110, 30));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 10)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("START");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 350, 50, 20));
        jPanel3.add(end_time, new org.netbeans.lib.awtextra.AbsoluteConstraints(179, 370, 50, 30));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 10)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("END");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(181, 350, 50, 20));

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        staffdash ash = new staffdash();
        ash.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        loadScreeningData();
        clearFields();
        serchbox.setText("");
    }//GEN-LAST:event_jLabel2MouseClicked

    private void deleteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_deleteMouseClicked

        int row = screening_tbl.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(screening_tbl.getValueAt(row, 0).toString());

        db.deleteRecord("DELETE FROM tbl_screening WHERE sid=?", id);
        db.deleteRecord("DELETE FROM tbl_seats WHERE sid=?", id);

    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "DELETE SCREENING",
    "Screening details areal deleted");
        loadScreeningData();
    }//GEN-LAST:event_deleteMouseClicked

    private void addMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_addMouseClicked

        try {
            if (moviecombo.getSelectedItem() == null || cinemacombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Select movie and cinema!");
                return;
            }

            int movieId = Integer.parseInt(moviecombo.getSelectedItem().toString().split(" - ")[0]);
            int cinemaId = Integer.parseInt(cinemacombo.getSelectedItem().toString().split(" - ")[0]);
            int hall = Integer.parseInt(hall_num.getValue().toString());

            String date = sdate.getText().trim();
            String start = start_time.getText().trim();
            String end = end_time.getText().trim();

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD");
                return;
            }

            if (!isValidTime(start) || !isValidTime(end)) {
                JOptionPane.showMessageDialog(this, "Time must be HH:MM:");
                return;
            }

            int totalSeats = Integer.parseInt(ttlseats.getText());
            int availableSeats = totalSeats;

            // prevent duplicate schedule
            List<Map<String, Object>> dup = db.fetchRecords(
                "SELECT COUNT(*) as c FROM tbl_screening WHERE cid=? AND hall_num=? AND sdate=? AND start_time=?",
                cinemaId, hall, date, start
            );

            if (!dup.isEmpty() && Integer.parseInt(dup.get(0).get("c").toString()) > 0) {
                JOptionPane.showMessageDialog(this, "Duplicate schedule!");
                return;
            }

            int userId = UserSession.getCurrentUserId();

            String sql = "INSERT INTO tbl_screening (u_id,mid,cid,hall_num,screening_date,start_time,end_time,ttlseats,avlseats) VALUES (?,?,?,?,?,?,?,?,?)";
            db.addRecord(sql, userId, movieId, cinemaId, hall, date, start, end, totalSeats, availableSeats
            );

            JOptionPane.showMessageDialog(this, "Added successfully!");
            
                activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "ADD SCREENING",
    "A new screening are added");
                
            loadScreeningData();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }//GEN-LAST:event_addMouseClicked

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
        int selectedRow = screening_tbl.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a screening to edit");
            return;
        }

        // Data is already loaded by the table click listener
        JOptionPane.showMessageDialog(this, "You can now edit the fields and click UPDATE");
    }//GEN-LAST:event_editMouseClicked

    private void updateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_updateMouseClicked
        if (selectedScreeningId == -1) return;

        try {
            int movieId = Integer.parseInt(moviecombo.getSelectedItem().toString().split(" - ")[0]);
            int cinemaId = Integer.parseInt(cinemacombo.getSelectedItem().toString().split(" - ")[0]);
            int hall = Integer.parseInt(hall_num.getValue().toString());

            String date = sdate.getText().trim();
            String time = start_time.getText().trim();

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD");
                return;
            }

            if (!isValidTime(time)) {
                JOptionPane.showMessageDialog(this, "Time must be HH:MM");
                return;
            }

            db.updateRecord(
                "UPDATE tbl_screening SET mid=?,cid=?,hall_num=?,sdate=?,start_time=?,end_time=?,ttlseats=?,avlseats=? WHERE sid=?",
                movieId, cinemaId, hall,
                date,
                start_time.getText(),
                end_time.getText(),
                Integer.parseInt(ttlseats.getText()),
                Integer.parseInt(avlseats.getText()),
                selectedScreeningId
            );

            JOptionPane.showMessageDialog(this, "Updated!");
            
    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "Update SCREENING",
    "Screening details are updated");
        
            loadScreeningData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_updateMouseClicked

    private void searchMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_searchMouseClicked
        performSearch();
    }//GEN-LAST:event_searchMouseClicked

    private void serchboxKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_serchboxKeyTyped
        performSearch();
    }//GEN-LAST:event_serchboxKeyTyped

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
            java.util.logging.Logger.getLogger(addscreening.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(addscreening.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(addscreening.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(addscreening.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new addscreening().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JTextField avlseats;
    private javax.swing.JComboBox<String> cinemacombo;
    private javax.swing.JButton delete;
    private javax.swing.JButton edit;
    private javax.swing.JTextField end_time;
    private javax.swing.JSpinner hall_num;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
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
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> moviecombo;
    private javax.swing.JTable screening_tbl;
    private javax.swing.JTextField sdate;
    private javax.swing.JLabel search;
    private javax.swing.JTextField serchbox;
    private javax.swing.JTextField start_time;
    private javax.swing.JTextField ttlseats;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}

package parent;

import config.activitylogger;
import config.config;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import session.UserSession;

public class childacc extends javax.swing.JFrame {

    private config db;
    private int selectedChildId = -1;
    private boolean viewingPending = false;
    
    public childacc() {
        if (!UserSession.requireLogin(this)) return;
        initComponents();
        db = new config();
        initUGender();
        loadChildAccounts();
        setupTableSelection();
        
    }

        private void initUGender(){
        try {
            ugender.removeAllItems();
            ugender.addItem("Male");
           ugender.addItem("Female");
            ugender.addItem("Other");
        } catch (Exception e) {
            System.out.println("Error initializing gender: " + e.getMessage());
        }
    }
    private void loadChildAccounts() {
        viewingPending = false;

        String sql = "SELECT u_id, uname, email, uage " +
                     "FROM tbl_users " +
                     "WHERE prid=? AND utype='kid' AND status='APPROVED'";

        loadTable(sql, UserSession.getCurrentUserId());
    }

    private void loadPendingChildren() {
        viewingPending = true;

        String sql = "SELECT u_id, uname, email, uage " +
                     "FROM tbl_users " +
                     "WHERE prid=? AND utype='kid' AND status='Pending'";

        loadTable(sql, UserSession.getCurrentUserId());
    }

    private void loadTable(String sql, Object... params) {
        List<Map<String, Object>> data = db.fetchRecords(sql, params);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Age"}, 0
        );

        for (Map<String, Object> row : data) {
            model.addRow(new Object[]{
                row.get("u_id"),
                row.get("uname"),
                row.get("email"),
                row.get("uage")
            });
        }

        childacc_tbl.setModel(model);
    }
    
    private void clearSelection() {
        selectedChildId = -1;
        childacc_tbl.clearSelection();
    }
    
private void setupTableSelection() {
    childacc_tbl.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            int row = childacc_tbl.getSelectedRow();

            if (row >= 0) {
                Object val = childacc_tbl.getValueAt(row, 0);

                if (val != null) {
                    selectedChildId = Integer.parseInt(val.toString());

                    System.out.println("Selected child ID: " + selectedChildId); // ✅ debug

                    if (!viewingPending) {
                        loadChildHistory(selectedChildId);
                    }
                }
            }
        }
    });
}

private void loadChildHistory(int childId) {

    String sql = "SELECT utype, action, description, date_time " +
                 "FROM tbl_history WHERE u_id=? ORDER BY date_time DESC";

    List<Map<String, Object>> data = db.fetchRecords(sql, childId);

    DefaultTableModel model = new DefaultTableModel(
        new String[]{"Type", "Action", "Description", "Date"}, 0
    );

    for (Map<String, Object> row : data) {
        model.addRow(new Object[]{
            row.get("utype"),
            row.get("action"),
            row.get("description"),
            row.get("date_time")
        });
    }

    child_history.setModel(model);

    if (data.isEmpty()) {
        System.out.println("No history found for this kid.");
    }
}
   
    private boolean validateChildFields() {
        String name = kname.getText().trim();
        String mail = email.getText().trim();
        String mobile = mobnum.getText().trim();
        String pass = new String(upass.getPassword());
        int age = (int) uage.getValue();

        if (name.isEmpty() || mail.isEmpty() || mobile.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields required!");
            return false;
        }

        if (mobile.length() < 11) {
            JOptionPane.showMessageDialog(this, "Invalid mobile!");
            return false;
        }

        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password too short!");
            return false;
        }

        if (age <= 0 || age > 120) {
            JOptionPane.showMessageDialog(this, "Invalid age!");
            return false;
        }

        if (db.recordExists("SELECT 1 FROM tbl_users WHERE email=?", mail)) {
            JOptionPane.showMessageDialog(this, "Email already exists!");
            return false;
        }

        return true;
    }
    
    private void clearFields() {
        kname.setText("");
        email.setText("");
        mobnum.setText("");
        upass.setText("");
        uage.setValue(0);
        ugender.setSelectedIndex(0);
    }

    private void approveChild() {
        if (selectedChildId == -1) return;

        db.updateRecord(
            "UPDATE tbl_users SET status='APPROVED' WHERE u_id=?",
            selectedChildId
        );

        JOptionPane.showMessageDialog(this, "Child Approved!");

        loadChildAccounts();
    }

    private void rejectChild() {
        if (selectedChildId == -1) return;

        db.updateRecord(
            "UPDATE tbl_users SET status='REJECTED' WHERE u_id=?",
            selectedChildId
        );

        JOptionPane.showMessageDialog(this, "Child Rejected!");

        loadPendingChildren();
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
        update = new javax.swing.JButton();
        add = new javax.swing.JButton();
        edit = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        search = new javax.swing.JLabel();
        serchbox = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        delete = new javax.swing.JButton();
        kname = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        childacc_tbl = new javax.swing.JTable();
        ugender = new javax.swing.JComboBox<>();
        uage = new javax.swing.JSpinner();
        mobnum = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        upass = new javax.swing.JPasswordField();
        jScrollPane1 = new javax.swing.JScrollPane();
        child_history = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(215, 173, 79));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        update.setText("UPDATE");
        update.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                updateMouseClicked(evt);
            }
        });
        jPanel3.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 60, -1, -1));

        add.setText("ADD");
        add.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                addMouseClicked(evt);
            }
        });
        jPanel3.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 60, -1, -1));

        edit.setText("EDIT");
        edit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                editMouseClicked(evt);
            }
        });
        jPanel3.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 60, -1, -1));

        jPanel9.setBackground(new java.awt.Color(11, 32, 100));
        jPanel9.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, java.awt.Color.black, java.awt.Color.black, null, null)));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel1.setOpaque(true);
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });
        jPanel9.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        search.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/glass_10092841-removebg-preview.png"))); // NOI18N
        jPanel9.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 20, -1, -1));

        serchbox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                serchboxKeyTyped(evt);
            }
        });
        jPanel9.add(serchbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 10, 200, 40));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/refresh-arrow.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel9.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 20, -1, -1));

        delete.setText("DELETE");
        delete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                deleteMouseClicked(evt);
            }
        });
        jPanel9.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 20, -1, -1));

        jPanel3.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 830, 60));
        jPanel3.add(kname, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, 220, 30));

        childacc_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(childacc_tbl);

        jPanel3.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 270, 400, 270));

        ugender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(ugender, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 200, 220, 30));
        jPanel3.add(uage, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 140, 220, 30));
        jPanel3.add(mobnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 200, 220, 30));
        jPanel3.add(email, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 140, 220, 30));

        upass.setText("jPasswordField1");
        jPanel3.add(upass, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 200, 220, 30));

        child_history.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(child_history);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 270, 390, 270));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Name");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 120, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Gender");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, -1, -1));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Age");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 120, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Mobile Number");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 180, -1, -1));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Email");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 120, -1, -1));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Password");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 180, -1, -1));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Link Accounts");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, -1, -1));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Link Accounts History");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 250, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, -1));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void updateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_updateMouseClicked

        if (viewingPending) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Approve this child?",
                "Approval",
                JOptionPane.YES_NO_CANCEL_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                approveChild();
            } else if (choice == JOptionPane.NO_OPTION) {
                rejectChild();
            }
            return;
        }

        if (selectedChildId == -1) return;

        db.updateRecord(
            "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=? WHERE u_id=?",
            kname.getText(),
            ugender.getSelectedItem().toString(),
            (int) uage.getValue(),
            mobnum.getText(),
            email.getText(),
            selectedChildId
        );

        JOptionPane.showMessageDialog(this, "Updated!");

    activitylogger.log(
    UserSession.getCurrentUserId(),
    "parent",
    "UPDATE CHILD",
    "Updated child ID: " + selectedChildId
);


        loadChildAccounts();
        clearFields();
    }//GEN-LAST:event_updateMouseClicked

    private void addMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_addMouseClicked
        try {
            if (!validateChildFields()) return;

            int parentId = UserSession.getCurrentUserId();
            String hashedPass = config.hashPassword(new String(upass.getPassword()));

            String sql = "INSERT INTO tbl_users " +
                         "(uname, ugender, uage, mobnum, email, u_pass, utype, status, prid) " +
                         "VALUES (?,?,?,?,?,?,?,?,?)";

            db.addRecord(sql,
                kname.getText(),
                ugender.getSelectedItem().toString(),
                (int) uage.getValue(),
                mobnum.getText(),
                email.getText(),
                hashedPass,
                "kid",
                "Pending",   // 🔐 needs approval
                parentId
            );

            JOptionPane.showMessageDialog(this, "Child created! Waiting approval.");
    activitylogger.log(
    parentId,
    "parent",
    "ADD CHILD",
    "Created child account: " + kname.getText());
            loadPendingChildren();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_addMouseClicked

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
        if (selectedChildId == -1) return;

        List<Map<String, Object>> res =
            db.fetchRecords("SELECT * FROM tbl_users WHERE u_id=?", selectedChildId);

        if (!res.isEmpty()) {
            Map<String, Object> d = res.get(0);

            kname.setText(d.get("uname").toString());
            email.setText(d.get("email").toString());
            mobnum.setText(d.get("mobnum").toString());
            uage.setValue(Integer.parseInt(d.get("uage").toString()));
            ugender.setSelectedItem(d.get("ugender").toString());
        }
    }//GEN-LAST:event_editMouseClicked

    private void deleteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_deleteMouseClicked

        if (selectedChildId == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this child account?",
            "Confirm",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            db.deleteRecord(
                "DELETE FROM tbl_users WHERE u_id=? AND prid=?",
                selectedChildId,
                UserSession.getCurrentUserId()
            );

            JOptionPane.showMessageDialog(this, "Deleted!");

            loadChildAccounts();
            clearSelection();
        }
        
    }//GEN-LAST:event_deleteMouseClicked

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        parentdash pd = new parentdash();
        pd.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void serchboxKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_serchboxKeyTyped
 String txt = serchbox.getText().toLowerCase();

        String sql;

        if (viewingPending) {
            sql = "SELECT u_id, uname, email, uage FROM tbl_users " +
                  "WHERE prid=? AND status='Pending' AND LOWER(uname) LIKE ?";
        } else {
            sql = "SELECT u_id, uname, email, uage FROM tbl_users " +
                  "WHERE prid=? AND status='APPROVED' AND LOWER(uname) LIKE ?";
        }

        loadTable(sql,UserSession.getCurrentUserId(), "%" + txt + "%");
    
    }//GEN-LAST:event_serchboxKeyTyped

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        loadChildAccounts();
        clearSelection();
        serchbox.setText("");
    }//GEN-LAST:event_jLabel2MouseClicked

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
            java.util.logging.Logger.getLogger(childacc.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(childacc.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(childacc.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(childacc.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new childacc().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JTable child_history;
    private javax.swing.JTable childacc_tbl;
    private javax.swing.JButton delete;
    private javax.swing.JButton edit;
    private javax.swing.JTextField email;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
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
    private javax.swing.JTextField kname;
    private javax.swing.JTextField mobnum;
    private javax.swing.JLabel search;
    private javax.swing.JTextField serchbox;
    private javax.swing.JSpinner uage;
    private javax.swing.JComboBox<String> ugender;
    private javax.swing.JPasswordField upass;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}

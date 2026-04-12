package parent;

import config.activitylogger;
import config.config;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import session.UserSession;
import style.CircularImagePanel;

public class pprof extends javax.swing.JFrame {
   
    private CircularImagePanel profileImagePanel;
    private String selectedImagePath = null;
    private BufferedImage selectedImage = null;
    private config db = new config();
    
    public pprof() {
        //if (!UserSession.requireLogin(this)) return;
        initComponents();
          initGenderComboBox();

        // 🔥 send background to back
        jPanel2.setComponentZOrder(jLabel2, jPanel2.getComponentCount() - 1);

        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                setupProfileImagePanel();
                loadUserData();
                disableFields();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

    }
    
private void setupProfileImagePanel() {
    try {
        java.awt.Rectangle bounds = jLabel3.getBounds();

        // 🔥 FIX: fallback size if NetBeans gives 0
        if (bounds.width <= 0 || bounds.height <= 0) {
            bounds = new java.awt.Rectangle(530, 100, 210, 210);
        }

        // REMOVE placeholder
        jPanel2.remove(jLabel3);

        profileImagePanel = new CircularImagePanel("/images/pfp.png");
        profileImagePanel.setBorder(Color.WHITE, 2);
        profileImagePanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        profileImagePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectImage();
            }
        });

        // ADD with FIXED SIZE
        jPanel2.add(profileImagePanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        bounds.x, bounds.y, bounds.width, bounds.height));

        // 🔥 IMPORTANT: bring to front
        jPanel2.setComponentZOrder(profileImagePanel, 0);

        jPanel2.revalidate();
        jPanel2.repaint();

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void selectImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "png", "jpeg"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            selectedImagePath = file.getAbsolutePath();

            try {
                BufferedImage img = ImageIO.read(file);
                selectedImage = img;
                profileImagePanel.setImage(img);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading image");
            }
        }
    }

    // ================= LOAD USER =================
    private void loadUserData() {
        try {
            Map<String, Object> user = UserSession.getUserData();

            if (user != null) {
                uname.setText(user.get("uname") + "");
                typeofgender1.setSelectedItem(user.get("ugender") + "");
                uage.setValue(Integer.parseInt(user.get("uage") + ""));
                mobnum.setText(user.get("mobnum") + "");
                email.setText(user.get("email") + "");
                idnum.setText(user.get("u_id") + "");

                if (user.get("profile") != null) {
                    String path = user.get("profile").toString();
                    File f = new File(path);
                    if (f.exists()) {
                        BufferedImage img = ImageIO.read(f);
                        profileImagePanel.setImage(img);
                        selectedImagePath = path;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= GENDER =================
    private void initGenderComboBox() {
        typeofgender1.removeAllItems();
        typeofgender1.addItem("Male");
        typeofgender1.addItem("Female");
        typeofgender1.addItem("Other");
    }

    // ================= ENABLE/DISABLE =================
    private void disableFields() {
        uname.setEnabled(false);
        typeofgender1.setEnabled(false);
        uage.setEnabled(false);
        mobnum.setEnabled(false);
        email.setEnabled(false);
        u_pass.setEnabled(false);
        usave.setVisible(false);
    }

    private void enableFields() {
        uname.setEnabled(true);
        typeofgender1.setEnabled(true);
        uage.setEnabled(true);
        mobnum.setEnabled(true);
        email.setEnabled(true);
        u_pass.setEnabled(true);
        usave.setVisible(true);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        uage = new javax.swing.JSpinner();
        uname = new javax.swing.JTextField();
        mobnum = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        typeofgender1 = new javax.swing.JComboBox<>();
        edit = new javax.swing.JLabel();
        u_pass = new javax.swing.JPasswordField();
        jLabel13 = new javax.swing.JLabel();
        usave = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        idnum = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(208, 157, 55));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel2.add(uage, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 200, 230, 30));

        uname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                unameActionPerformed(evt);
            }
        });
        jPanel2.add(uname, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 80, 230, 30));

        mobnum.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mobnumActionPerformed(evt);
            }
        });
        jPanel2.add(mobnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 260, 230, 30));

        email.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailActionPerformed(evt);
            }
        });
        jPanel2.add(email, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 320, 230, 30));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("NAME:");
        jPanel2.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 90, -1, -1));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("GENDER:");
        jPanel2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, -1, -1));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("AGE:");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 210, -1, -1));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("MOBILE NO.:");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 270, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("EMAIL:");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 330, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("PASSWORD:");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 390, -1, 10));

        typeofgender1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        typeofgender1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typeofgender1ActionPerformed(evt);
            }
        });
        jPanel2.add(typeofgender1, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 140, 230, 30));

        edit.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        edit.setForeground(new java.awt.Color(255, 255, 255));
        edit.setText("Click here to update information!");
        edit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                editMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                editMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                editMouseExited(evt);
            }
        });
        jPanel2.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 490, -1, -1));
        jPanel2.add(u_pass, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 380, 230, 30));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("ID Number:");
        jPanel2.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 340, -1, -1));

        usave.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        usave.setForeground(new java.awt.Color(0, 204, 0));
        usave.setText("Save Changes");
        usave.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                usaveMouseClicked(evt);
            }
        });
        jPanel2.add(usave, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 490, -1, -1));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 0, 0));
        jLabel6.setText("Delete account");
        jLabel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel6MouseClicked(evt);
            }
        });
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 480, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel1.setOpaque(true);
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 40, -1, -1));

        idnum.setOpaque(true);
        jPanel2.add(idnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 330, 80, 30));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pfp.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 100, 210, 210));

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jLabel2.setToolTipText("");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        parentdash pd = new parentdash();
        pd.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel1MouseClicked
       
    private void usaveMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_usaveMouseClicked
 try {
            String name = uname.getText();
            String gender = typeofgender1.getSelectedItem().toString();
            int age = (int) uage.getValue();
            String mobile = mobnum.getText();
            String userEmail = email.getText();
            String password = new String(u_pass.getPassword());

            if (name.isEmpty() || mobile.isEmpty() || userEmail.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields!");
                return;
            }

            StringBuilder sql = new StringBuilder("UPDATE tbl_users SET ");
            java.util.ArrayList<Object> params = new java.util.ArrayList<>();

            sql.append("uname=?, ugender=?, uage=?, mobnum=?, email=?");
            params.add(name);
            params.add(gender);
            params.add(age);
            params.add(mobile);
            params.add(userEmail);

            if (!password.isEmpty()) {
                sql.append(", u_pass=?");
                params.add(config.hashPassword(password));
            }

            if (selectedImagePath != null) {
                sql.append(", profile=?");
                params.add(selectedImagePath);
            }

            sql.append(" WHERE u_id=?");
            params.add(UserSession.getCurrentUserId());

            db.updateRecord(sql.toString(), params.toArray());

            JOptionPane.showMessageDialog(this, "Updated successfully!");

                activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "UPDATE PROFILE",
    "Personal details are updated"
);
                
            disableFields();
            edit.setVisible(true);
            u_pass.setText("");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_usaveMouseClicked

    private void editMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseExited
        edit.setForeground(Color.BLACK);
    }//GEN-LAST:event_editMouseExited

    private void editMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseEntered
        edit.setForeground(new Color(0, 100, 200));
    }//GEN-LAST:event_editMouseEntered

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
        enableFields();
        edit.setVisible(false);
    }//GEN-LAST:event_editMouseClicked

    private void typeofgender1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typeofgender1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_typeofgender1ActionPerformed

    private void emailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailActionPerformed

    private void mobnumActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mobnumActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mobnumActionPerformed

    private void unameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_unameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_unameActionPerformed

    private void jLabel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel6MouseClicked
       int confirm = JOptionPane.showConfirmDialog(this,
                "Delete account?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                db.deleteRecord("DELETE FROM tbl_users WHERE u_id=?",
                        UserSession.getCurrentUserId());

                JOptionPane.showMessageDialog(this, "Deleted!");
    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "DELETE PROFILE",
    "Account deleted"
);
                UserSession.logout();
                new main.signin().setVisible(true);
                this.dispose();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_jLabel6MouseClicked

     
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
            java.util.logging.Logger.getLogger(pprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(pprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(pprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(pprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new pprof().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel edit;
    private javax.swing.JTextField email;
    private javax.swing.JLabel idnum;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField mobnum;
    private javax.swing.JComboBox<String> typeofgender1;
    private javax.swing.JPasswordField u_pass;
    private javax.swing.JSpinner uage;
    private javax.swing.JTextField uname;
    private javax.swing.JLabel usave;
    // End of variables declaration//GEN-END:variables
}

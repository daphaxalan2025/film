package admin;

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


public class adprof extends javax.swing.JFrame {

    private CircularImagePanel profileImagePanel;
    private String selectedImagePath = null;
    private BufferedImage selectedImage = null;
    private config db = new config();

    public adprof() {
        //if (!UserSession.requireLogin(this)) return;
        initComponents();
         initGenderComboBox();
        
    // 🔥 FIX: send background to back
    jPanel2.setComponentZOrder(jLabel1, jPanel2.getComponentCount() - 1);

    javax.swing.SwingUtilities.invokeLater(() -> {
        try {
            setupProfileImagePanel();
            loadUserData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    });
    }

private void setupProfileImagePanel() {
    try {
        java.awt.Rectangle bounds = pnav1.getBounds();

        if (bounds.width == 0 || bounds.height == 0) {
            bounds = new java.awt.Rectangle(540, 80, 210, 210);
        }

        // REMOVE old JLabel
        jPanel2.remove(pnav1);

        // CREATE circular panel
        profileImagePanel = new CircularImagePanel("/images/pfp.png");
        profileImagePanel.setBorder(Color.WHITE, 2);
        profileImagePanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        profileImagePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                profileImagePanelMouseClicked(evt);
            }
        });

        // ADD to panel
        jPanel2.add(profileImagePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(
                bounds.x, bounds.y, bounds.width, bounds.height));

        // 🔥 VERY IMPORTANT: bring profile image to FRONT
        jPanel2.setComponentZOrder(profileImagePanel, 0);

        jPanel2.revalidate();
        jPanel2.repaint();

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void profileImagePanelMouseClicked(java.awt.event.MouseEvent evt) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Profile Picture");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", 
            "jpg", "jpeg", "png", "gif", "bmp"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedImagePath = selectedFile.getAbsolutePath();
            
            try {
                BufferedImage img = ImageIO.read(selectedFile);
                selectedImage = img;
                if (profileImagePanel != null) {
                    profileImagePanel.setImage(img);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error loading image: " + e.getMessage(), 
                    "Image Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadUserData() {
        try {
            Map<String, Object> userData = UserSession.getUserData();
            
            if (userData != null) {
                // Load basic info
                if (userData.get("uname") != null) 
                    uname.setText(userData.get("uname").toString());
                
                if (userData.get("ugender") != null) 
                    setupGender.setSelectedItem(userData.get("ugender").toString());
                
                if (userData.get("uage") != null) {
                    try {
                        uage.setValue(Integer.parseInt(userData.get("uage").toString()));
                    } catch (NumberFormatException e) {
                        uage.setValue(0);
                    }
                }
                
                if (userData.get("mobnum") != null) 
                    mobnum.setText(userData.get("mobnum").toString());
                
                if (userData.get("email") != null) 
                    email.setText(userData.get("email").toString());
                
                if (userData.get("u_id") != null) 
                    kid.setText(userData.get("u_id").toString());
                
                // Load profile picture
                if (userData.get("profile") != null && !userData.get("profile").toString().isEmpty()) {
                    String profilePath = userData.get("profile").toString();
                    try {
                        File imgFile = new File(profilePath);
                        if (imgFile.exists()) {
                            BufferedImage img = ImageIO.read(imgFile);
                            if (profileImagePanel != null) {
                                profileImagePanel.setImage(img);
                                selectedImagePath = profilePath;
                                selectedImage = img;
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Could not load profile image: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading user data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initGenderComboBox() {
        try {
            setupGender.removeAllItems();
            setupGender.addItem("Male");
            setupGender.addItem("Female");
            setupGender.addItem("Other");
        } catch (Exception e) {
            System.out.println("Error initializing gender: " + e.getMessage());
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

        jPanel2 = new javax.swing.JPanel();
        pnav1 = new javax.swing.JLabel();
        uage = new javax.swing.JSpinner();
        uname = new javax.swing.JTextField();
        mobnum = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        setupGender = new javax.swing.JComboBox<>();
        edit = new javax.swing.JLabel();
        u_pass = new javax.swing.JPasswordField();
        jLabel20 = new javax.swing.JLabel();
        usave = new javax.swing.JLabel();
        udel2 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        kid = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(208, 157, 55));
        jPanel2.setBorder(new javax.swing.border.MatteBorder(null));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnav1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnav1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pfp.png"))); // NOI18N
        pnav1.setOpaque(true);
        pnav1.setPreferredSize(new java.awt.Dimension(130, 110));
        pnav1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnav1MouseClicked(evt);
            }
        });
        jPanel2.add(pnav1, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 80, 210, 210));
        jPanel2.add(uage, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 200, 230, 30));

        uname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                unameActionPerformed(evt);
            }
        });
        jPanel2.add(uname, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 80, 230, 30));

        mobnum.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mobnumActionPerformed(evt);
            }
        });
        jPanel2.add(mobnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 260, 230, 30));

        email.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailActionPerformed(evt);
            }
        });
        jPanel2.add(email, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 320, 230, 30));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("NAME:");
        jPanel2.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 90, -1, -1));

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("GENDER:");
        jPanel2.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, -1, -1));

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("AGE:");
        jPanel2.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 210, -1, -1));

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("MOBILE NO.:");
        jPanel2.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 270, -1, -1));

        jLabel18.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("EMAIL:");
        jPanel2.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 330, -1, -1));

        jLabel19.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("PASSWORD:");
        jPanel2.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 390, -1, 10));

        setupGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        setupGender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                setupGenderActionPerformed(evt);
            }
        });
        jPanel2.add(setupGender, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 140, 230, 30));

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
        jPanel2.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 490, -1, -1));
        jPanel2.add(u_pass, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 380, 230, 30));

        jLabel20.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(255, 255, 255));
        jLabel20.setText("ID Number:");
        jPanel2.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 320, -1, -1));

        usave.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        usave.setForeground(new java.awt.Color(0, 204, 0));
        usave.setText("Save Changes");
        usave.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                usaveMouseClicked(evt);
            }
        });
        jPanel2.add(usave, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 480, -1, 20));

        udel2.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        udel2.setForeground(new java.awt.Color(255, 0, 0));
        udel2.setText("Delete account");
        udel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                udel2MouseClicked(evt);
            }
        });
        jPanel2.add(udel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 490, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        kid.setOpaque(true);
        jPanel2.add(kid, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 310, 80, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void pnav1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnav1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_pnav1MouseClicked

    private void unameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_unameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_unameActionPerformed

    private void mobnumActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mobnumActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mobnumActionPerformed

    private void emailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailActionPerformed

    private void setupGenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_setupGenderActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_setupGenderActionPerformed

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
        uname.setEnabled(true);
        setupGender.setEnabled(true);
        uage.setEnabled(true);
        mobnum.setEnabled(true);
        email.setEnabled(true);
        u_pass.setEnabled(true);
        usave.setVisible(true);
        edit.setVisible(false);
    }//GEN-LAST:event_editMouseClicked

    private void editMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseEntered
        edit.setForeground(new java.awt.Color(255, 255, 0));
    }//GEN-LAST:event_editMouseEntered

    private void editMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseExited
        edit.setForeground(new java.awt.Color(255, 255, 255));
    }//GEN-LAST:event_editMouseExited

    private void usaveMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_usaveMouseClicked
         try {
            // Get values
            String name = uname.getText().trim();
            String gender = setupGender.getSelectedItem().toString();
            int age = (int) uage.getValue();
            String mobile = mobnum.getText().trim();
            String userEmail = email.getText().trim();
            String password = new String(u_pass.getPassword());
            
            // Validate required fields
            if (name.isEmpty() || gender.isEmpty() || mobile.isEmpty() || userEmail.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in all required fields!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
              StringBuilder sql = new StringBuilder("UPDATE tbl_users SET ");
            int paramCount = 0;
            java.util.ArrayList<Object> params = new java.util.ArrayList<>();
            
            // Add fields to update
            params.add(name);
            sql.append("uname=?");
            paramCount++;
            
            params.add(gender);
            sql.append(", ugender=?");
            paramCount++;
            
            params.add(age);
            sql.append(", uage=?");
            paramCount++;
            
            params.add(mobile);
            sql.append(", mobnum=?");
            paramCount++;
            
            params.add(userEmail);
            sql.append(", email=?");
            paramCount++;
            
             if (!password.isEmpty()) {
                String hashedPass = config.hashPassword(password);
                params.add(hashedPass);
                sql.append(", u_pass=?");
                paramCount++;
            }
            
            // Add profile picture if changed
            if (selectedImagePath != null) {
                params.add(selectedImagePath);
                sql.append(", profile=?");
                paramCount++;
            }
            
            // Add WHERE clause
            sql.append(" WHERE u_id=?");
            params.add(UserSession.getCurrentUserId());
            
            // Execute update
            db.updateRecord(sql.toString(), params.toArray());
            
            JOptionPane.showMessageDialog(this, 
                "Profile updated successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
                activitylogger.log(
                UserSession.getCurrentUserId(),
                UserSession.getCurrentUserType(),
                "UPDATE PROFILE",
                "Personal details are updated"
            );
                            
             uname.setEnabled(false);
            setupGender.setEnabled(false);
            uage.setEnabled(false);
            mobnum.setEnabled(false);
            email.setEnabled(false);
            u_pass.setEnabled(false);
            usave.setVisible(false);
            edit.setVisible(true);
            
            // Clear password field
            u_pass.setText("");
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error updating profile: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_usaveMouseClicked

    private void udel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_udel2MouseClicked
         int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete your account?\nThis action cannot be undone!",
            "Delete Account",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM tbl_users WHERE u_id=?";
                db.deleteRecord(sql, UserSession.getCurrentUserId());
                
                JOptionPane.showMessageDialog(this, 
                    "Account deleted successfully!", 
                    "Deleted", 
                    JOptionPane.INFORMATION_MESSAGE);
                activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "DELETE PROFILE",
    "Account deleted"
);    
                // Logout and go to signin
                UserSession.logout();
                main.signin signin = new main.signin();
                signin.setVisible(true);
                this.dispose();
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error deleting account: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_udel2MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        admindash ash = new admindash();
        ash.setVisible(true);
        this.dispose();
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
            java.util.logging.Logger.getLogger(adprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(adprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(adprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(adprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new adprof().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel edit;
    private javax.swing.JTextField email;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel kid;
    private javax.swing.JTextField mobnum;
    private javax.swing.JLabel pnav1;
    private javax.swing.JComboBox<String> setupGender;
    private javax.swing.JPasswordField u_pass;
    private javax.swing.JSpinner uage;
    private javax.swing.JLabel udel2;
    private javax.swing.JTextField uname;
    private javax.swing.JLabel usave;
    // End of variables declaration//GEN-END:variables
}

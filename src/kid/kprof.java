package kid;

import config.activitylogger;
import java.awt.Color;
import config.config;
import java.util.Map;
import session.UserSession; 
import style.CircularImagePanel;
import kid.kiddash;

public class kprof extends javax.swing.JFrame {

    private boolean isEditing = false;
    private config dbConfig = new config();
    private String defaultProfilePath = "";
    private CircularImagePanel profilePic;
    
    public kprof() {
        if (!UserSession.requireLogin(this)) return;
        initComponents();
 String[] genderOptions = {"Male", "Female", "Other"};
    typeofgender1.setModel(new javax.swing.DefaultComboBoxModel<>(genderOptions));

    usave.setVisible(false);
    u_pass.setEchoChar('•');

    // 🔥 IMPORTANT: move background to back
    jPanel2.setComponentZOrder(jLabel2, jPanel2.getComponentCount() - 1);

    javax.swing.SwingUtilities.invokeLater(() -> {
        try {
            setupProfileImagePanel();
            loadUserDataFromDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    });

    setEditMode(false);
    }
    
    private void setupProfileImagePanel() {
    try {
        java.awt.Rectangle bounds = pnav1.getBounds();

        if (bounds.width == 0 || bounds.height == 0) {
            bounds = new java.awt.Rectangle(500, 90, 210, 210);
        }

        // REMOVE placeholder
        jPanel2.remove(pnav1);

        // CREATE circular panel with DEFAULT IMAGE
        profilePic = new CircularImagePanel("/images/pfp.png");
        profilePic.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 2));
        profilePic.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        profilePic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                profilePicMouseClicked(evt);
            }
        });

        // ADD to panel
        jPanel2.add(profilePic, new org.netbeans.lib.awtextra.AbsoluteConstraints(
                bounds.x, bounds.y, bounds.width, bounds.height));

        // 🔥 VERY IMPORTANT: bring to FRONT
        jPanel2.setComponentZOrder(profilePic, 0);

        jPanel2.revalidate();
        jPanel2.repaint();

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    
    private void profilePicMouseClicked(java.awt.event.MouseEvent evt) {                                    
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        
        javax.swing.filechooser.FileNameExtensionFilter filter = new javax.swing.filechooser.FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif", "bmp");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        
        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            String imagePath = selectedFile.getAbsolutePath();
            
            try {
                long fileSize = selectedFile.length();
                long maxSize = 5 * 1024 * 1024; 
                
                if (fileSize > maxSize) {
                    javax.swing.JOptionPane.showMessageDialog(this, 
                        "Image is too large. Maximum size is 5MB.", 
                        "File Too Large", 
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                profilePic.setImage(imagePath);
                
                saveProfileImageToDatabase(imagePath);
                
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Profile picture updated successfully!", 
                    "Success", 
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Error loading image: " + ex.getMessage(), 
                    "Error", 
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    
     private void saveProfileImageToDatabase(String imagePath) {
        try {

            java.util.Map<String, Object> updates = new java.util.HashMap<>();
            updates.put("profile", imagePath);

            UserSession.updateUserData(updates);
            
            System.out.println("Profile image saved to database!");
            
        } catch (Exception e) {
            System.out.println("Error saving profile image: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error saving profile image to database.",
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    public void setProfileImage(String newImagePath) {
        profilePic.setImage(newImagePath);
    } 
     
    private void loadUserDataFromDatabase() {
        try {
            Map<String, Object> userData = UserSession.getUserData();
            
            if (userData != null) {
                
                if (userData.get("uname") != null) {
                    uname.setText(userData.get("uname").toString());
                }
                
                if (userData.get("mobnum") != null) {
                    mobnum.setText(userData.get("mobnum").toString());
                }
                
                if (userData.get("email") != null) {
                    email.setText(userData.get("email").toString());
                }

                u_pass.setText("********");
                u_pass.setEchoChar('•');

                if (userData.get("uage") != null) {
                    try {
                        uage.setValue(Integer.parseInt(userData.get("uage").toString()));
                    } catch (NumberFormatException e) {
                        uage.setValue(10);
                    }
                }

                if (userData.get("ugender") != null) {
                    String gender = userData.get("ugender").toString();
                    typeofgender1.setSelectedItem(gender);
                }

                if (userData.get("u_id") != null) {
                    kid.setText(userData.get("u_id").toString());
                }

                if (userData.get("pid") != null) {
                    pid.setText(userData.get("pid").toString());
                }

                if (userData.get("profile") != null && 
    !userData.get("profile").toString().trim().isEmpty()) {

    String imagePath = userData.get("profile").toString();

    try {
        java.io.File imgFile = new java.io.File(imagePath);
        if (imgFile.exists()) {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(imgFile);
            profilePic.setImage(img);
        }
    } catch (Exception e) {
        System.out.println("Error loading profile image: " + e.getMessage());
    }
}
                
                System.out.println("Kid data loaded successfully!");
            } else {
                System.out.println("No kid data found!");
                javax.swing.JOptionPane.showMessageDialog(this,
                    "No kid data found. Please log in again.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            System.out.println("Error loading kid data: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading kid data: " + e.getMessage(),
                "Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
       
    private void setEditMode(boolean editMode) {
        isEditing = editMode;

        uname.setEditable(editMode);
        mobnum.setEditable(editMode);
        u_pass.setEditable(editMode);
        email.setEditable(editMode);
        uage.setEnabled(editMode);
        typeofgender1.setEnabled(editMode);

        usave.setVisible(editMode);
        
        if (editMode) {
            edit.setText("Editing Mode - Make your changes above");
            u_pass.setEchoChar((char) 0);
            
            char[] passwordChars = u_pass.getPassword();
            String passwordText = new String(passwordChars);
            
            if (passwordText.equals("********")) {

                u_pass.setText("");
            }
        } else {
            edit.setText("Click here to EDIT information");

            u_pass.setEchoChar('•');

            char[] passwordChars = u_pass.getPassword();
            String passwordText = new String(passwordChars);
            
            if (passwordText.trim().isEmpty()) {
                u_pass.setText("********");
            }
        }
    }
   
     private boolean validateKidFields() {
    boolean valid = true;

    try {
        // Reset borders
        uname.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));
        email.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));
        mobnum.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));
        u_pass.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));
        typeofgender1.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));
        uage.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY));

        // NAME
        if (uname.getText().trim().isEmpty()) {
            uname.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
            valid = false;
        }

        // EMAIL
        if (email.getText().trim().isEmpty()) {
            email.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
            valid = false;
        }

        // MOBILE
        String mobile = mobnum.getText().trim();
        if (mobile.length() < 11) {
            mobnum.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
            valid = false;
        }

        // PASSWORD (only validate if changed)
        String pass = new String(u_pass.getPassword());
        if (!pass.equals("") && !pass.equals("********")) {
            if (pass.length() < 6) {
                u_pass.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Password must be at least 6 characters!");
                valid = false;
            }
        }

        // AGE
        int age = (int) uage.getValue();
        if (age <= 0 || age > 120) {
            uage.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
            valid = false;
        }

        // GENDER
        if (typeofgender1.getSelectedItem() == null) {
            typeofgender1.setBorder(javax.swing.BorderFactory.createLineBorder(Color.RED, 2));
            valid = false;
        }

        if (!valid) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please fix highlighted fields!");
        }

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }

    return valid;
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
        typeofgender1 = new javax.swing.JComboBox<>();
        edit = new javax.swing.JLabel();
        u_pass = new javax.swing.JPasswordField();
        jLabel20 = new javax.swing.JLabel();
        usave = new javax.swing.JLabel();
        delete = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        kid = new javax.swing.JLabel();
        pid = new javax.swing.JLabel();
        back = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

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
        jPanel2.add(pnav1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 90, 210, 210));
        jPanel2.add(uage, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 210, 230, 30));

        uname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                unameActionPerformed(evt);
            }
        });
        jPanel2.add(uname, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 90, 230, 30));

        mobnum.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mobnumActionPerformed(evt);
            }
        });
        jPanel2.add(mobnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 270, 230, 30));

        email.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailActionPerformed(evt);
            }
        });
        jPanel2.add(email, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 330, 230, 30));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("NAME:");
        jPanel2.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, -1, -1));

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("GENDER:");
        jPanel2.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 160, -1, -1));

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("AGE:");
        jPanel2.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, -1, -1));

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("MOBILE NO.:");
        jPanel2.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 280, -1, -1));

        jLabel18.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("EMAIL:");
        jPanel2.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 340, -1, -1));

        jLabel19.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("PASSWORD:");
        jPanel2.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 400, -1, 10));

        typeofgender1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        typeofgender1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typeofgender1ActionPerformed(evt);
            }
        });
        jPanel2.add(typeofgender1, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 150, 230, 30));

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
        jPanel2.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 490, -1, -1));
        jPanel2.add(u_pass, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 390, 230, 30));

        jLabel20.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(255, 255, 255));
        jLabel20.setText("ID Number:");
        jPanel2.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 330, -1, -1));

        usave.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        usave.setForeground(new java.awt.Color(0, 204, 0));
        usave.setText("Save Changes");
        usave.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                usaveMouseClicked(evt);
            }
        });
        jPanel2.add(usave, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 490, -1, 20));

        delete.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        delete.setForeground(new java.awt.Color(255, 0, 0));
        delete.setText("Delete account");
        delete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                deleteMouseClicked(evt);
            }
        });
        jPanel2.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 490, -1, -1));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Parent ID Number:");
        jPanel2.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 380, -1, -1));

        kid.setOpaque(true);
        jPanel2.add(kid, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 320, 70, 30));

        pid.setOpaque(true);
        jPanel2.add(pid, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 370, 70, 30));

        back.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        back.setOpaque(true);
        back.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                backMouseClicked(evt);
            }
        });
        jPanel2.add(back, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 840, -1));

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

    private void typeofgender1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typeofgender1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_typeofgender1ActionPerformed

    private void editMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseClicked
           setEditMode(true);
    }//GEN-LAST:event_editMouseClicked

    private void editMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseEntered
            edit.setForeground(new Color(0, 150, 255));
    }//GEN-LAST:event_editMouseEntered

    private void editMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_editMouseExited
          edit.setForeground(Color.WHITE);
    }//GEN-LAST:event_editMouseExited

    private void usaveMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_usaveMouseClicked
                                   
    try {
        if (!validateKidFields()) return;

        String name = uname.getText();
        String gender = typeofgender1.getSelectedItem().toString();
        int age = (int) uage.getValue();
        String mobile = mobnum.getText();
        String userEmail = email.getText();
        String password = new String(u_pass.getPassword());

        if (age < 16 && (pid.getText() == null || pid.getText().isEmpty())) {
    javax.swing.JOptionPane.showMessageDialog(this,
        "Kid account must be linked to a parent!");
    return;
}
        
        StringBuilder sql = new StringBuilder(
            "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?"
        );

        java.util.ArrayList<Object> params = new java.util.ArrayList<>();
        params.add(name);
        params.add(gender);
        params.add(age);
        params.add(mobile);
        params.add(userEmail);

        // PASSWORD UPDATE (only if changed)
        if (!password.isEmpty() && !password.equals("********")) {
            sql.append(", u_pass=?");
            params.add(config.hashPassword(password));
        }

        sql.append(" WHERE u_id=?");
        params.add(UserSession.getCurrentUserId());

        dbConfig.updateRecord(sql.toString(), params.toArray());

        javax.swing.JOptionPane.showMessageDialog(this, "Profile updated!");

                    activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "UPDATE PROFILE",
    "Personal details are updated"
);    
        setEditMode(false);

    } catch (Exception e) {
        e.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, "Update failed!");
    }

    }//GEN-LAST:event_usaveMouseClicked

    private void deleteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_deleteMouseClicked
                                   
    int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete your account?",
            "Confirm Delete",
            javax.swing.JOptionPane.YES_NO_OPTION
    );

    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        try {
            dbConfig.deleteRecord(
                "DELETE FROM tbl_users WHERE u_id=?",
                UserSession.getCurrentUserId()
            );

            javax.swing.JOptionPane.showMessageDialog(this, "Account deleted!");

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
            javax.swing.JOptionPane.showMessageDialog(this, "Delete failed!");
        }
    }

    }//GEN-LAST:event_deleteMouseClicked

    private void backMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_backMouseClicked
     kiddash kss = new kiddash();
     kss.setVisible(true);
     this.dispose();
    }//GEN-LAST:event_backMouseClicked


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
            java.util.logging.Logger.getLogger(kprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kprof.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kprof().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel back;
    private javax.swing.JLabel delete;
    private javax.swing.JLabel edit;
    private javax.swing.JTextField email;
    private javax.swing.JLabel jLabel13;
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
    private javax.swing.JLabel pid;
    private javax.swing.JLabel pnav1;
    private javax.swing.JComboBox<String> typeofgender1;
    private javax.swing.JPasswordField u_pass;
    private javax.swing.JSpinner uage;
    private javax.swing.JTextField uname;
    private javax.swing.JLabel usave;
    // End of variables declaration//GEN-END:variables
}

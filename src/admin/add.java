package admin;

import config.config;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import style.CircularImagePanel;
import admin.userman;
import config.activitylogger;
import session.UserSession;

public class add extends javax.swing.JFrame {
    
    private enum Mode { ADD, UPDATE }
    private Mode currentMode;
    private int userIdToUpdate = -1;
    
    // Field declaration
    private String selectedImagePath = null;
    private BufferedImage selectedImage = null;
    private CircularImagePanel profileImagePanel;
    
    public add() {
        //if (!UserSession.requireLogin(this)) return;
        initComponents(); 
   // 🔥 FIX: send background to back
    addu.setComponentZOrder(jLabel2, addu.getComponentCount() - 1);

    currentMode = Mode.ADD;
    initTypeofGender();

    javax.swing.SwingUtilities.invokeLater(() -> {
        setupProfileImagePanel();
    });

    add.setVisible(true);
    update.setVisible(false);        
    idnum.setEnabled(false); 
    idnum.setText("Auto-generated"); 
    pid.setEnabled(true);
    status.setText("Pending");
    }
    
    public add(int userId) {
        initComponents();
    addu.setComponentZOrder(jLabel2, addu.getComponentCount() - 1);

    currentMode = Mode.UPDATE;
    this.userIdToUpdate = userId;

    initTypeofGender();

    javax.swing.SwingUtilities.invokeLater(() -> {
        setupProfileImagePanel();
        loadUserData(userId);
    });

    add.setVisible(false);
    update.setVisible(true);
    idnum.setEnabled(false);  
    pid.setEnabled(false);
    status.setEnabled(true);
    }
    
private void setupProfileImagePanel() {
    try {
        java.awt.Rectangle bounds = pnav1.getBounds();

        if (bounds.width == 0 || bounds.height == 0) {
            bounds = new java.awt.Rectangle(530, 70, 210, 210);
        }

        // Remove old label
        addu.remove(pnav1);

        // Create circular panel
        profileImagePanel = new CircularImagePanel("/images/pfp.png");
        profileImagePanel.setBorder(Color.WHITE, 2);
        profileImagePanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        profileImagePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                profileImagePanelMouseClicked(evt);
            }
        });

        addu.add(profileImagePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(
                bounds.x, bounds.y, bounds.width, bounds.height));

        // 🔥 CRITICAL: bring profile to FRONT
        addu.setComponentZOrder(profileImagePanel, 0);

        addu.revalidate();
        addu.repaint();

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
                profileImagePanel.setImage(img);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error loading image: " + e.getMessage(), 
                    "Image Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void initTypeofGender() {
        typeofgender.removeAllItems();
        typeofgender.addItem("Male");
        typeofgender.addItem("Female");
        typeofgender.addItem("Other");
    }
    
private boolean validateFieldsWithBorder() {
    boolean valid = true;

    // Reset all borders first
    uname.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    uage.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    mobnum.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    uemail1.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    upass.setBorder(BorderFactory.createLineBorder(Color.GRAY));

    // Name validation
    if (uname.getText() == null || uname.getText().trim().isEmpty()) {
        uname.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        valid = false;
    }

    // Age validation
    if (uage.getValue() == null || (int) uage.getValue() <= 0) {
        uage.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        valid = false;
    }

    // Mobile number validation
    String mobile = mobnum.getText() != null ? mobnum.getText().trim() : "";
    if (mobile.isEmpty() || !mobile.matches("\\d{10,12}")) { // Adjust pattern as needed
        mobnum.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        valid = false;
    }

    // Email validation
    String emailInput = uemail1.getText() != null ? uemail1.getText().trim() : "";
    if (emailInput.isEmpty() || !emailInput.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
        uemail1.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        valid = false;
    }

    // ✅ Password validation - allow empty for default
    String password = new String(upass.getPassword() != null ? upass.getPassword() : new char[0]);
    if (!password.trim().isEmpty() && password.length() < 6) {
        upass.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long or leave blank for default.", 
                                      "Invalid Password", JOptionPane.WARNING_MESSAGE);
        valid = false;
    }

    if (!valid) {
        JOptionPane.showMessageDialog(this, "Please fill in all required fields correctly.", 
                                      "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    return valid;
}

    private boolean isEmailUnique(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        
        try {
            config con = new config();
            String sql = "SELECT COUNT(*) as count FROM tbl_users WHERE email = ?";
            
            java.util.List<Map<String, Object>> res;
            
            if (currentMode == Mode.UPDATE) {
                sql += " AND u_id != ?";
                res = con.fetchRecords(sql, email.trim(), userIdToUpdate);
            } else {
                res = con.fetchRecords(sql, email.trim());
            }
            
            if (res != null && !res.isEmpty() && res.get(0) != null) {
                Object countObj = res.get(0).get("count");
                if (countObj != null) {
                    return Integer.parseInt(countObj.toString()) == 0;
                }
            }
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private int getParentUserId(String parentIdentifier) {
        if (parentIdentifier == null || parentIdentifier.trim().isEmpty()) return -1;
        
        try {
            config con = new config();
            String sql = "SELECT u_id FROM tbl_users WHERE " +
                        "(email = ? OR u_id = ?) AND utype = 'parent' AND status = 'APPROVED'";
            
            java.util.List<Map<String, Object>> results = con.fetchRecords(
                sql, 
                parentIdentifier.trim(), 
                parentIdentifier.trim()
            );
            
            if (results != null && !results.isEmpty() && results.get(0) != null) {
                Object idObj = results.get(0).get("u_id");
                if (idObj != null) {
                    return Integer.parseInt(idObj.toString());
                }
            }
            
            return -1; 
        } catch (Exception e) {
            System.out.println("Error getting parent ID: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
    
    private void loadUserData(int userId) {
        try {
            config con = new config();
            String sql = "SELECT u_id, uname, ugender, uage, mobnum, email, status, prid, profile FROM tbl_users WHERE u_id = ?";
            java.util.List<Map<String, Object>> results = con.fetchRecords(sql, userId);

            if (results != null && !results.isEmpty()) {
                Map<String, Object> user = results.get(0);
                
                // Show user ID
                if (user.get("u_id") != null) {
                    idnum.setText(user.get("u_id").toString());
                }
                
                if (user.get("uname") != null) uname.setText(user.get("uname").toString());
                if (user.get("ugender") != null) typeofgender.setSelectedItem(user.get("ugender").toString());
                
                // Safe age parsing
                if (user.get("uage") != null) {
                    try {
                        uage.setValue(Integer.parseInt(user.get("uage").toString()));
                    } catch (NumberFormatException e) {
                        uage.setValue(0);
                    }
                }
                
                if (user.get("mobnum") != null) mobnum.setText(user.get("mobnum").toString());
                if (user.get("email") != null) uemail1.setText(user.get("email").toString()); // Email field
                if (user.get("status") != null) status.setText(user.get("status").toString()); // Status field
                
                // Show parent ID if exists
                if (user.get("prid") != null && !user.get("prid").toString().isEmpty()) {
                    pid.setText(user.get("prid").toString());
                } else {
                    pid.setText(""); // No parent for adult accounts
                }
                
                upass.setText(""); // Clear password field for security
                
                // Load profile image if exists
                if (user.get("profile") != null && !user.get("profile").toString().isEmpty()) {
                    String profilePath = user.get("profile").toString();
                    try {
                        File imgFile = new File(profilePath);
                        if (imgFile.exists()) {
                            BufferedImage img = ImageIO.read(imgFile);
                            profileImagePanel.setImage(img);
                            selectedImagePath = profilePath;
                            selectedImage = img;
                        }
                    } catch (IOException e) {
                        System.out.println("Could not load profile image: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading user data", "Error", JOptionPane.ERROR_MESSAGE);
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

        addu = new javax.swing.JPanel();
        pnav1 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        update = new javax.swing.JButton();
        uname = new javax.swing.JTextField();
        typeofgender = new javax.swing.JComboBox<>();
        uage = new javax.swing.JSpinner();
        mobnum = new javax.swing.JTextField();
        status = new javax.swing.JTextField();
        upass = new javax.swing.JPasswordField();
        jLabel1 = new javax.swing.JLabel();
        add = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        uemail1 = new javax.swing.JTextField();
        idnum = new javax.swing.JLabel();
        pid = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        addu.setBackground(new java.awt.Color(208, 157, 55));
        addu.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnav1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnav1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pfp.png"))); // NOI18N
        pnav1.setOpaque(true);
        pnav1.setPreferredSize(new java.awt.Dimension(130, 110));
        pnav1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnav1MouseClicked(evt);
            }
        });
        addu.add(pnav1, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 70, 210, 210));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("NAME:");
        addu.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 90, -1, -1));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("GENDER:");
        addu.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, -1, -1));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("AGE:");
        addu.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 210, -1, -1));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("MOBILE NO.:");
        addu.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 270, -1, -1));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("EMAIL:");
        addu.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 330, -1, -1));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("STATUS:");
        addu.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 450, -1, 10));

        update.setText("UPDATE");
        update.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                updateMouseClicked(evt);
            }
        });
        addu.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(691, 490, 80, -1));

        uname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                unameActionPerformed(evt);
            }
        });
        addu.add(uname, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 80, 230, 30));

        typeofgender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        typeofgender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typeofgenderActionPerformed(evt);
            }
        });
        addu.add(typeofgender, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 140, 230, 30));
        addu.add(uage, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 200, 230, 30));

        mobnum.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mobnumActionPerformed(evt);
            }
        });
        addu.add(mobnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 260, 230, 30));

        status.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                statusActionPerformed(evt);
            }
        });
        addu.add(status, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 440, 230, 30));
        addu.add(upass, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 380, 230, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/arrow_18437682.png"))); // NOI18N
        jLabel1.setOpaque(true);
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });
        addu.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, -1, -1));

        add.setText("REGISTER");
        add.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                addMouseClicked(evt);
            }
        });
        addu.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 490, -1, -1));

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("ID Number:");
        addu.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 310, -1, -1));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Parent ID Number:");
        addu.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 370, -1, -1));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("PASSWORD:");
        addu.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 390, -1, 10));

        uemail1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                uemail1ActionPerformed(evt);
            }
        });
        addu.add(uemail1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 320, 230, 30));

        idnum.setOpaque(true);
        addu.add(idnum, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 300, 90, 30));

        pid.setOpaque(true);
        addu.add(pid, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 354, 90, 30));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newbluebackground.png"))); // NOI18N
        addu.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 560));

        getContentPane().add(addu, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 560));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void pnav1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnav1MouseClicked
//TO Handle profile picture click if needed
    }//GEN-LAST:event_pnav1MouseClicked

    private void updateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_updateMouseClicked
          try {
            // Validate fields first
            if (!validateFieldsWithBorder()) {
                return;
            }
            
            // Get values
            String name = uname.getText() != null ? uname.getText().trim() : "";
            String gender = typeofgender.getSelectedItem() != null ? typeofgender.getSelectedItem().toString() : "";
            int age = (int) uage.getValue();
            String mobile = mobnum.getText() != null ? mobnum.getText().trim() : "";
            String emailInput = uemail1.getText() != null ? uemail1.getText().trim() : ""; // Email field
            String userStatus = status.getText() != null ? status.getText().trim() : ""; // Status field
            String password = new String(upass.getPassword() != null ? upass.getPassword() : new char[0]);
            
            // Get current parent ID from the field
            String currentParentId = pid.getText() != null ? pid.getText().trim() : "";
            
            // Check if age is under 16 - requires parent validation
            if (age < 16) {
                // If no parent ID exists, require parent validation
                if (currentParentId == null || currentParentId.isEmpty()) {
                    uage.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                    
                    String parentInput = JOptionPane.showInputDialog(this,
                        "<html><b>⚠️ PARENT VERIFICATION REQUIRED ⚠️</b><br><br>" +
                        "User is " + age + " years old (under 16).<br>" +
                        "Enter parent's registered EMAIL:</html>",
                        "Parent Required for Under 16",
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (parentInput == null) {
                        JOptionPane.showMessageDialog(this,
                            "Update cancelled. Parent required for users under 16.",
                            "Cancelled",
                            JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    
                    parentInput = parentInput.trim();
                    
                    if (parentInput.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                            "Parent email cannot be empty!",
                            "Empty Field",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    int parentUserId = getParentUserId(parentInput);
                    if (parentUserId == -1) {
                        JOptionPane.showMessageDialog(this,
                            "<html><font color='red'><b>✗ PARENT NOT FOUND!</b></font><br><br>" +
                            "Please check if parent is registered and approved.</html>",
                            "Parent Verification Failed",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Store parent ID for update
                    currentParentId = String.valueOf(parentUserId);
                    pid.setText(currentParentId); // Show parent ID in field
                }
            } else {
                // If age is 16 or above, set parent ID to null
                currentParentId = null;
                pid.setText(""); // Clear parent ID field
            }
            
            // Email uniqueness check
            if (!isEmailUnique(emailInput)) {
                uemail1.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                JOptionPane.showMessageDialog(this, 
                    "Email already exists!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            config con = new config();

            // Perform update
            String sql;
            String profilePath = selectedImagePath;
            
            // Build SQL based on what's being updated
            if ((password == null || password.isEmpty()) && profilePath == null) {
                // Update without changing password and profile
                if (age < 16 && currentParentId != null) {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, prid=? WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, currentParentId, userIdToUpdate);
                } else {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, prid=NULL WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, userIdToUpdate);
                }
            } else if (!password.isEmpty() && profilePath == null) {
                // Update with new password only
                String hashedPass = config.hashPassword(password);
                if (age < 16 && currentParentId != null) {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, u_pass=?, prid=? WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, hashedPass, currentParentId, userIdToUpdate);
                } else {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, u_pass=?, prid=NULL WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, hashedPass, userIdToUpdate);
                }
            } else if ((password == null || password.isEmpty()) && profilePath != null) {
                // Update with new profile only
                if (age < 16 && currentParentId != null) {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, profile=?, prid=? WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, profilePath, currentParentId, userIdToUpdate);
                } else {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, profile=?, prid=NULL WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, profilePath, userIdToUpdate);
                }
            } else {
                // Update with both new password and profile
                String hashedPass = config.hashPassword(password);
                if (age < 16 && currentParentId != null) {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, u_pass=?, profile=?, prid=? WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, hashedPass, profilePath, currentParentId, userIdToUpdate);
                } else {
                    sql = "UPDATE tbl_users SET uname=?, ugender=?, uage=?, mobnum=?, email=?, status=?, u_pass=?, profile=?, prid=NULL WHERE u_id=?";
                    con.addRecord(sql, name, gender, age, mobile, emailInput, userStatus, hashedPass, profilePath, userIdToUpdate);
                }
            }
            
            JOptionPane.showMessageDialog(this, "User updated successfully!");
            
                             activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "UPDATE USER",
    "User's details are updated"
);
            this.dispose();
            
            // Return to user management
            userman um = new userman();
            um.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error updating user: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

    }//GEN-LAST:event_updateMouseClicked

    private void unameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_unameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_unameActionPerformed

    private void typeofgenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typeofgenderActionPerformed
        //
    }//GEN-LAST:event_typeofgenderActionPerformed

    private void mobnumActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mobnumActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mobnumActionPerformed

    private void statusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_statusActionPerformed

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        userman um = new userman();
        um.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void addMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_addMouseClicked
        try {
        // Validate fields first
        if (!validateFieldsWithBorder()) {
            return;
        }

        // Get values from fields
        String name = uname.getText() != null ? uname.getText().trim() : "";
        String gender = typeofgender.getSelectedItem() != null ? typeofgender.getSelectedItem().toString() : "";
        int age = (int) uage.getValue();
        String mobile = mobnum.getText() != null ? mobnum.getText().trim() : "";
        String emailInput = uemail1.getText() != null ? uemail1.getText().trim() : ""; // Email field
        String userStatus = status.getText() != null ? status.getText().trim() : "Pending"; // Status field
        String password = new String(upass.getPassword() != null ? upass.getPassword() : new char[0]);

        // ✅ Set default password if empty
        if (password.trim().isEmpty()) {
            password = "123456";
        }

        // Handle parent ID for users under 16
        String parentId = null;

        if (age < 16) {
            String parentInput = JOptionPane.showInputDialog(this,
                "<html><b>⚠️ PARENT VERIFICATION REQUIRED ⚠️</b><br><br>" +
                "User is " + age + " years old (under 16).<br>" +
                "Please enter the parent's registered EMAIL:</html>",
                "Parent Required for Under 16",
                JOptionPane.WARNING_MESSAGE);

            if (parentInput == null) {
                JOptionPane.showMessageDialog(this,
                    "Registration cancelled. Parent required for users under 16.",
                    "Cancelled",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            parentInput = parentInput.trim();
            if (parentInput.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Parent email cannot be empty!",
                    "Empty Field",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate parent exists
            int parentUserId = getParentUserId(parentInput);
            if (parentUserId == -1) {
                JOptionPane.showMessageDialog(this,
                    "<html><font color='red'><b>✗ PARENT NOT FOUND!</b></font><br><br>" +
                    "Email: " + parentInput + "<br>" +
                    "Please check if:<br>" +
                    "1. Parent is registered<br>" +
                    "2. Parent account is APPROVED<br>" +
                    "3. Email is correct</html>",
                    "Parent Verification Failed",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            parentId = String.valueOf(parentUserId);
            pid.setText(parentId); // Show parent ID in field

            JOptionPane.showMessageDialog(this,
                "<html><font color='green'><b>✓ PARENT VERIFIED!</b></font><br><br>" +
                "Parent ID: " + parentId + "<br>" +
                "Account will be linked to this parent.</html>",
                "Parent Verified",
                JOptionPane.INFORMATION_MESSAGE);
        }

        // Check if email is unique
        if (!isEmailUnique(emailInput)) {
            uemail1.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            JOptionPane.showMessageDialog(this, 
                "Email already exists! Please use a different email address.", 
                "Email Already Registered", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Hash password before saving
        String hashedPass = config.hashPassword(password);
        String profilePath = selectedImagePath;

        config con = new config();
        String sql;

        if (age < 16) {
            // Insert kid account
            sql = "INSERT INTO tbl_users (uname, ugender, uage, mobnum, email, u_pass, utype, status, prid, profile) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            con.addRecord(sql, name, gender, age, mobile, emailInput, hashedPass, 
                          "kid", userStatus, parentId, profilePath);

            JOptionPane.showMessageDialog(this, 
                "<html><font color='green'><b>✓ KID ACCOUNT CREATED!</b></font><br><br>" +
                "Name: " + name + "<br>" +
                "Age: " + age + "<br>" +
                "Parent ID: " + parentId + "<br>" +
                "Status: " + userStatus + "<br>" +
                "Default Password: 123456</html>",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            // Insert parent account
            sql = "INSERT INTO tbl_users (uname, ugender, uage, mobnum, email, u_pass, utype, status, profile) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            con.addRecord(sql, name, gender, age, mobile, emailInput, hashedPass, 
                          "parent", userStatus, profilePath);

            JOptionPane.showMessageDialog(this, 
                "<html><font color='green'><b>✓ PARENT ACCOUNT CREATED!</b></font><br><br>" +
                "Name: " + name + "<br>" +
                "Age: " + age + "<br>" +
                "Status: " + userStatus + "<br>" +
                "Default Password: 123456</html>",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        }
        
                         activitylogger.log(
    UserSession.getCurrentUserId(),
    UserSession.getCurrentUserType(),
    "ADD USER",
    "A new user is added "
);

        // Close add user form and go back to user management
        this.dispose();
        userman um = new userman();
        um.setVisible(true);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }

    }//GEN-LAST:event_addMouseClicked

    private void uemail1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_uemail1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_uemail1ActionPerformed
   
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
            java.util.logging.Logger.getLogger(add.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(add.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(add.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(add.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new add().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JPanel addu;
    private javax.swing.JLabel idnum;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JTextField mobnum;
    private javax.swing.JLabel pid;
    private javax.swing.JLabel pnav1;
    private javax.swing.JTextField status;
    private javax.swing.JComboBox<String> typeofgender;
    private javax.swing.JSpinner uage;
    private javax.swing.JTextField uemail1;
    private javax.swing.JTextField uname;
    private javax.swing.JPasswordField upass;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}

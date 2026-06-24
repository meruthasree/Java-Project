import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class FileEncryptionGUI1 extends JFrame {

    private JTextField fileField;
    private JPasswordField passwordField;
    private JProgressBar progressBar;
    private File selectedFile;

    public FileEncryptionGUI1() {

        setTitle("🔐 File Encryption System");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🌙 Dark Theme Panel
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(30, 30, 30));

        // Title
        JLabel title = new JLabel("FILE ENCRYPTION SYSTEM");
        title.setBounds(110, 10, 300, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(title);

        // File Field
        fileField = new JTextField();
        fileField.setBounds(50, 60, 380, 30);
        fileField.setEditable(false);
        fileField.setBackground(Color.DARK_GRAY);
        fileField.setForeground(Color.WHITE);

        // ✅ Drag & Drop (FIXED)
        fileField.setTransferHandler(new TransferHandler() {

            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {

                if (!canImport(support)) return false;

                try {
                    Object data = support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    if (data instanceof java.util.List) {
                        java.util.List<?> files = (java.util.List<?>) data;

                        if (!files.isEmpty() && files.get(0) instanceof File) {
                            selectedFile = (File) files.get(0);
                            fileField.setText(selectedFile.getAbsolutePath());
                            return true;
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                return false;
            }
        });

        panel.add(fileField);

        // Browse Button
        JButton chooseBtn = new JButton("Browse");
        chooseBtn.setBounds(180, 100, 120, 30);
        styleButton(chooseBtn);
        chooseBtn.addActionListener(e -> chooseFile());
        panel.add(chooseBtn);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 140, 100, 25);
        passLabel.setForeground(Color.WHITE);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 140, 280, 30);
        passwordField.setBackground(Color.DARK_GRAY);
        passwordField.setForeground(Color.WHITE);

        panel.add(passLabel);
        panel.add(passwordField);

        // Buttons
        JButton encryptBtn = new JButton("Encrypt");
        JButton decryptBtn = new JButton("Decrypt");

        encryptBtn.setBounds(80, 190, 120, 40);
        decryptBtn.setBounds(260, 190, 120, 40);

        styleButton(encryptBtn);
        styleButton(decryptBtn);

        encryptBtn.addActionListener(e -> process(true));
        decryptBtn.addActionListener(e -> process(false));

        panel.add(encryptBtn);
        panel.add(decryptBtn);

        // Progress Bar
        progressBar = new JProgressBar();
        progressBar.setBounds(50, 250, 380, 20);
        progressBar.setStringPainted(true);
        panel.add(progressBar);

        add(panel);
    }

    // 🎨 Button Styling
    private void styleButton(JButton btn) {
        btn.setBackground(new Color(0, 120, 215));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
    }

    // 📂 File chooser
    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            fileField.setText(selectedFile.getAbsolutePath());
        }
    }

    // 🔑 Key generation
    private SecretKeySpec getKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] key = sha.digest(password.getBytes("UTF-8"));
        return new SecretKeySpec(Arrays.copyOf(key, 16), "AES");
    }

    // 🔄 Encrypt / Decrypt process
    private void process(boolean isEncrypt) {

        new Thread(() -> {
            try {

                if (selectedFile == null) {
                    JOptionPane.showMessageDialog(this, "Select a file!");
                    return;
                }

                String password = new String(passwordField.getPassword());

                File outputFile = new File(
                        (isEncrypt ? "encrypted_" : "decrypted_") + selectedFile.getName()
                );

                SecretKeySpec key = getKey(password);
                Cipher cipher = Cipher.getInstance("AES");

                cipher.init(isEncrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE, key);

                FileInputStream fis = new FileInputStream(selectedFile);
                FileOutputStream fos = new FileOutputStream(outputFile);

                byte[] buffer = new byte[1024];
                int read;
                int progress = 0;

                while ((read = fis.read(buffer)) != -1) {
                    byte[] out = cipher.update(buffer, 0, read);
                    if (out != null) fos.write(out);

                    progress = (progress + 5) % 100;
                    progressBar.setValue(progress);
                    Thread.sleep(20);
                }

                byte[] finalBytes = cipher.doFinal();
                if (finalBytes != null) fos.write(finalBytes);

                fis.close();
                fos.close();

                progressBar.setValue(100);

                JOptionPane.showMessageDialog(this,
                        (isEncrypt ? "File Encrypted Successfully!" : "File Decrypted Successfully!"));

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "❌ Error: Wrong password or file!");
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FileEncryptionGUI().setVisible(true);
        });
    }
}
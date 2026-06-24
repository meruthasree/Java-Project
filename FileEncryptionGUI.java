import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class FileEncryptionGUI extends JFrame {

    private JTextField fileField;
    private JPasswordField passwordField;
    private File selectedFile;

    public FileEncryptionGUI() {
        setTitle("File Encryption System");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // File selection
        JButton chooseBtn = new JButton("Choose File");
        fileField = new JTextField(25);
        fileField.setEditable(false);

        chooseBtn.addActionListener(e -> chooseFile());

        // Password
        JLabel passLabel = new JLabel("Enter Password:");
        passwordField = new JPasswordField(20);

        // Buttons
        JButton encryptBtn = new JButton("Encrypt");
        JButton decryptBtn = new JButton("Decrypt");

        encryptBtn.addActionListener(e -> encryptFile());
        decryptBtn.addActionListener(e -> decryptFile());

        // Add components
        add(chooseBtn);
        add(fileField);
        add(passLabel);
        add(passwordField);
        add(encryptBtn);
        add(decryptBtn);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            fileField.setText(selectedFile.getAbsolutePath());
        }
    }

    private SecretKeySpec getKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] key = sha.digest(password.getBytes("UTF-8"));
        return new SecretKeySpec(Arrays.copyOf(key, 16), "AES");
    }

    private void encryptFile() {
        try {
            if (selectedFile == null) {
                JOptionPane.showMessageDialog(this, "Select a file!");
                return;
            }

            String password = new String(passwordField.getPassword());

            File outputFile = new File("encrypted_" + selectedFile.getName());

            SecretKeySpec key = getKey(password);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);

            FileInputStream fis = new FileInputStream(selectedFile);
            FileOutputStream fos = new FileOutputStream(outputFile);

            byte[] buffer = new byte[1024];
            int read;

            while ((read = fis.read(buffer)) != -1) {
                byte[] out = cipher.update(buffer, 0, read);
                if (out != null) fos.write(out);
            }

            byte[] finalBytes = cipher.doFinal();
            if (finalBytes != null) fos.write(finalBytes);

            fis.close();
            fos.close();

            JOptionPane.showMessageDialog(this, "File Encrypted Successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void decryptFile() {
        try {
            if (selectedFile == null) {
                JOptionPane.showMessageDialog(this, "Select a file!");
                return;
            }

            String password = new String(passwordField.getPassword());

            File outputFile = new File("decrypted_" + selectedFile.getName());

            SecretKeySpec key = getKey(password);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);

            FileInputStream fis = new FileInputStream(selectedFile);
            FileOutputStream fos = new FileOutputStream(outputFile);

            byte[] buffer = new byte[1024];
            int read;

            while ((read = fis.read(buffer)) != -1) {
                byte[] out = cipher.update(buffer, 0, read);
                if (out != null) fos.write(out);
            }

            byte[] finalBytes = cipher.doFinal();
            if (finalBytes != null) fos.write(finalBytes);

            fis.close();
            fos.close();

            JOptionPane.showMessageDialog(this, "File Decrypted Successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Wrong password or error!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FileEncryptionGUI().setVisible(true);
        });
    }
}
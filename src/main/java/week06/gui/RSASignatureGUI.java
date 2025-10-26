package week06.gui;

import week06.DS_GenerateRSAKeys;
import week06.DS_RSASignature;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.io.*;

public class RSASignatureGUI extends JFrame {

    private JTextArea txtPlain;
    private JTextArea txtSignature;
    private JTextArea txtPublicKey;
    private JButton btnGenerate;
    private JButton btnSign;
    private JButton btnVerify;
    private JButton btnSaveKeys;
    private JButton btnLoadPrivate;

    private java.security.PrivateKey loadedPrivateKey;
    private java.security.PublicKey loadedPublicKey;

    public RSASignatureGUI() {
        super("Digital Signature - RSA (SHA256) - Week06");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,600);
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridLayout(1,2,8,8));
        txtPlain = new JTextArea("Enter text to sign...");
        txtPlain.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        txtSignature = new JTextArea();
        txtSignature.setLineWrap(true);
        txtSignature.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        top.add(new JScrollPane(txtPlain));
        top.add(new JScrollPane(txtSignature));
        add(top, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(4,4));
        txtPublicKey = new JTextArea();
        txtPublicKey.setEditable(false);
        txtPublicKey.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        right.add(new JLabel("Public Key (PEM Base64):"), BorderLayout.NORTH);
        right.add(new JScrollPane(txtPublicKey), BorderLayout.CENTER);
        right.setPreferredSize(new Dimension(350,0));
        add(right, BorderLayout.EAST);

        JPanel bottom = new JPanel();
        btnGenerate = new JButton("Generate RSA Keypair (2048)");
        btnSign = new JButton("Sign (use loaded private)");
        btnVerify = new JButton("Verify (use public in textbox)");
        btnSaveKeys = new JButton("Save public & encrypted-private");
        btnLoadPrivate = new JButton("Load private (encrypted file)");

        bottom.add(btnGenerate);
        bottom.add(btnSaveKeys);
        bottom.add(btnLoadPrivate);
        bottom.add(btnSign);
        bottom.add(btnVerify);
        add(bottom, BorderLayout.SOUTH);

        btnGenerate.addActionListener(this::onGenerate);
        btnSaveKeys.addActionListener(this::onSaveKeys);
        btnLoadPrivate.addActionListener(this::onLoadPrivate);
        btnSign.addActionListener(this::onSign);
        btnVerify.addActionListener(this::onVerify);

        setLocationRelativeTo(null);
    }

    private void onGenerate(ActionEvent e) {
        try {
            KeyPair kp = DS_GenerateRSAKeys.generateRSAKeyPair(2048);
            String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
            txtPublicKey.setText("-----BEGIN PUBLIC KEY-----\n" + pubB64 + "\n-----END PUBLIC KEY-----");
            loadedPrivateKey = kp.getPrivate();
            loadedPublicKey = kp.getPublic();
            JOptionPane.showMessageDialog(this, "Generated RSA 2048 keypair and loaded in memory.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onSaveKeys(ActionEvent e) {
        try {
            if (loadedPublicKey == null || loadedPrivateKey == null) {
                JOptionPane.showMessageDialog(this, "No keys in memory. Generate first.");
                return;
            }
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Choose directory to save keys");
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            int res = fc.showSaveDialog(this);
            if (res != JFileChooser.APPROVE_OPTION) return;
            File dir = fc.getSelectedFile();
            Path pubPath = Paths.get(dir.getAbsolutePath(), "public.key");
            Path privPath = Paths.get(dir.getAbsolutePath(), "private.key.enc");
            DS_GenerateRSAKeys.savePublicKey(loadedPublicKey, pubPath);
            JPasswordField pf = new JPasswordField();
            int ok = JOptionPane.showConfirmDialog(this, pf, "Enter password to protect private key", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            char[] pw = pf.getPassword();
            DS_GenerateRSAKeys.savePrivateKeyEncrypted(loadedPrivateKey, privPath, pw);
            JOptionPane.showMessageDialog(this, "Saved public.key and private.key.enc in " + dir.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onLoadPrivate(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Open encrypted private.key file");
        int res = fc.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        JPasswordField pf = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this, pf, "Enter password to decrypt private key", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        char[] pw = pf.getPassword();
        try {
            loadedPrivateKey = DS_GenerateRSAKeys.loadPrivateKeyEncrypted(f.toPath(), pw);
            JOptionPane.showMessageDialog(this, "Private key loaded into memory.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading private key: " + ex.getMessage());
        }
    }

    private void onSign(ActionEvent e) {
        try {
            if (loadedPrivateKey == null) {
                JOptionPane.showMessageDialog(this, "No private key loaded. Generate or load first.");
                return;
            }
            String message = txtPlain.getText();
            String signature = DS_RSASignature.sign(loadedPrivateKey, message);
            txtSignature.setText(signature);
            JOptionPane.showMessageDialog(this, "Message signed. Signature shown on right.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error signing: " + ex.getMessage());
        }
    }

    private void onVerify(ActionEvent e) {
        try {
            String pubPem = txtPublicKey.getText().trim();
            if (pubPem.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Paste public key into the Public Key box (PEM Base64) or generate keys.");
                return;
            }
            String b64 = pubPem.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\s+","");
            byte[] pubBytes = Base64.getDecoder().decode(b64);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey pub = kf.generatePublic(new X509EncodedKeySpec(pubBytes));

            String message = txtPlain.getText();
            String signature = txtSignature.getText().trim();
            boolean ok = DS_RSASignature.verify(pub, message, signature);
            JOptionPane.showMessageDialog(this, ok ? "Signature VALID" : "Signature INVALID");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error verifying: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RSASignatureGUI gui = new RSASignatureGUI();
            gui.setVisible(true);
        });
    }
}

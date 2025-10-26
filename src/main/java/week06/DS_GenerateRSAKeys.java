package week06;

import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.spec.*;
import java.util.Base64;

public class DS_GenerateRSAKeys {

    // Generate RSA key pair
    public static KeyPair generateRSAKeyPair(int keySize) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(keySize);
        return kpg.generateKeyPair();
    }

    public static void savePublicKey(PublicKey pub, Path outFile) throws Exception {
        byte[] encoded = pub.getEncoded();
        String pem = "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getMimeEncoder().encodeToString(encoded)
                + "\n-----END PUBLIC KEY-----\n";
        Files.write(outFile, pem.getBytes());
    }

    // Encrypt private key and save
    public static void savePrivateKeyEncrypted(PrivateKey priv, Path outFile, char[] password) throws Exception {
        byte[] privBytes = priv.getEncoded();
        byte[] salt = SecureRandom.getInstanceStrong().generateSeed(16);
        int iterations = 65536;
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        SecretKey tmp = skf.generateSecret(spec);
        SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] iv = new byte[16];
        SecureRandom.getInstanceStrong().nextBytes(iv);
        cipher.init(Cipher.ENCRYPT_MODE, secret, new javax.crypto.spec.IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(privBytes);

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(outFile.toFile()))) {
            dos.writeInt(salt.length); dos.write(salt);
            dos.writeInt(iv.length); dos.write(iv);
            dos.writeInt(iterations);
            dos.writeInt(encrypted.length); dos.write(encrypted);
        }
    }

    public static PrivateKey loadPrivateKeyEncrypted(Path inFile, char[] password) throws Exception {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(inFile.toFile()))) {
            int slen = dis.readInt();
            byte[] salt = new byte[slen];
            dis.readFully(salt);
            int ivlen = dis.readInt();
            byte[] iv = new byte[ivlen];
            dis.readFully(iv);
            int iterations = dis.readInt();
            int enclen = dis.readInt();
            byte[] encrypted = new byte[enclen];
            dis.readFully(encrypted);

            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
            SecretKey tmp = skf.generateSecret(spec);
            SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secret, new javax.crypto.spec.IvParameterSpec(iv));
            byte[] privBytes = cipher.doFinal(encrypted);

            KeyFactory kf = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privBytes);
            return kf.generatePrivate(keySpec);
        }
    }
}

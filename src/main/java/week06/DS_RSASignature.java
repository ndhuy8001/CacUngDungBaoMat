package week06;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public class DS_RSASignature {

    public static String sign(PrivateKey privateKey, String message) throws Exception {
        Signature privateSignature = Signature.getInstance("SHA256withRSA");
        privateSignature.initSign(privateKey);
        privateSignature.update(message.getBytes(StandardCharsets.UTF_8));
        byte[] signature = privateSignature.sign();
        return Base64.getEncoder().encodeToString(signature);
    }

    public static boolean verify(PublicKey publicKey, String message, String signatureBase64) throws Exception {
        Signature publicSignature = Signature.getInstance("SHA256withRSA");
        publicSignature.initVerify(publicKey);
        publicSignature.update(message.getBytes(StandardCharsets.UTF_8));
        byte[] signature = Base64.getDecoder().decode(signatureBase64);
        return publicSignature.verify(signature);
    }
}

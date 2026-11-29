package week_03;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

/** RSA-OAEP dùng SHA-256 cho cả hàm băm OAEP và MGF1. */
public final class RSACipher {
    private static final OAEPParameterSpec OAEP_SHA256 = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    private RSAPublicKey publicKey;
    private RSAPrivateKey privateKey;

    public void generateKeys(int bits) throws GeneralSecurityException {
        validateBits(bits);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(bits);
        KeyPair pair = generator.generateKeyPair();
        publicKey = (RSAPublicKey) pair.getPublic();
        privateKey = (RSAPrivateKey) pair.getPrivate();
    }

    public boolean hasKeys() {
        return publicKey != null && privateKey != null;
    }

    public int getBits() {
        requireKeys();
        return publicKey.getModulus().bitLength();
    }

    public int maxPlaintextBytes() {
        // OAEP: k - 2*hLen - 2, với SHA-256 có hLen = 32 byte.
        return (getBits() + 7) / 8 - 2 * 32 - 2;
    }

    public String getPublicKeyBase64() {
        requireKeys();
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    public String getPrivateKeyBase64() {
        requireKeys();
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }

    public void loadKeys(String publicBase64, String privateBase64) throws GeneralSecurityException {
        KeyFactory factory = KeyFactory.getInstance("RSA");
        RSAPublicKey loadedPublic = (RSAPublicKey) factory.generatePublic(
                new X509EncodedKeySpec(decodeBase64(publicBase64)));
        RSAPrivateKey loadedPrivate = (RSAPrivateKey) factory.generatePrivate(
                new PKCS8EncodedKeySpec(decodeBase64(privateBase64)));
        validateBits(loadedPublic.getModulus().bitLength());
        if (!loadedPublic.getModulus().equals(loadedPrivate.getModulus())) {
            throw new IllegalArgumentException("Khóa công khai và khóa riêng không cùng cặp RSA.");
        }
        publicKey = loadedPublic;
        privateKey = loadedPrivate;
    }

    public String encrypt(String plaintext) throws GeneralSecurityException {
        requireKeys();
        if (plaintext == null) {
            throw new IllegalArgumentException("Vui lòng nhập bản rõ.");
        }
        byte[] input = plaintext.getBytes(StandardCharsets.UTF_8);
        if (input.length > maxPlaintextBytes()) {
            throw new IllegalArgumentException("Bản rõ UTF-8 dài " + input.length
                    + " byte, vượt giới hạn " + maxPlaintextBytes() + " byte của RSA-" + getBits() + ".");
        }
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey, OAEP_SHA256);
        return Base64.getEncoder().encodeToString(cipher.doFinal(input));
    }

    public String decrypt(String ciphertext) throws GeneralSecurityException {
        requireKeys();
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.DECRYPT_MODE, privateKey, OAEP_SHA256);
        return new String(cipher.doFinal(decodeBase64(ciphertext)), StandardCharsets.UTF_8);
    }

    private static byte[] decodeBase64(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Dữ liệu Base64 không được null.");
        }
        return Base64.getDecoder().decode(value.replaceAll("\\s+", ""));
    }

    private static void validateBits(int bits) {
        if (bits != 2048 && bits != 3072) {
            throw new IllegalArgumentException("Kích thước khóa RSA phải là 2048 hoặc 3072 bit.");
        }
    }

    private void requireKeys() {
        if (!hasKeys()) {
            throw new IllegalStateException("Chưa có khóa RSA. Hãy tạo hoặc nạp cặp khóa trước.");
        }
    }
}

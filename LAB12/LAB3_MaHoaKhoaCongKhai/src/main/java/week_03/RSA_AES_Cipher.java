package week_03;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

/**
 * Hệ mã lai RSA + AES: AES-256-GCM mã hóa văn bản dài (nhanh), RSA-OAEP chỉ mã hóa KHÓA AES 32 byte.
 * Bản mã = Base64( khóa AES đã bọc RSA 256 byte || nonce 12 || dữ liệu AES-GCM ).
 */
public final class RSA_AES_Cipher {

    private static final String RSA = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final OAEPParameterSpec OAEP =
            new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);
    private static final int WRAPPED = 256; // RSA-2048 -> 256 byte

    private PublicKey publicKey;
    private PrivateKey privateKey;

    public void generateKeys() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair p = gen.generateKeyPair();
        publicKey = p.getPublic();
        privateKey = p.getPrivate();
    }

    public String encrypt(String plaintext) throws Exception {
        if (publicKey == null) {
            throw new IllegalStateException("Chưa có khóa: bấm Generate Keys hoặc Load Keys.");
        }
        byte[] aesKey = CryptoSupport.randomBytes(32); // 1) khóa phiên AES ngẫu nhiên
        byte[] nonce = CryptoSupport.randomBytes(12);
        byte[] data = CryptoSupport.gcmEncrypt(aesKey, nonce, CryptoSupport.utf8(plaintext)); // 2) AES mã hóa dữ liệu
        Cipher rsa = Cipher.getInstance(RSA);
        rsa.init(Cipher.ENCRYPT_MODE, publicKey, OAEP);
        byte[] wrapped = rsa.doFinal(aesKey); // 3) RSA mã hóa khóa AES
        return CryptoSupport.b64(CryptoSupport.concat(wrapped, nonce, data));
    }

    public String decrypt(String ciphertext) throws Exception {
        if (privateKey == null) {
            throw new IllegalStateException("Chưa có khóa riêng.");
        }
        byte[] all = CryptoSupport.unb64(ciphertext);
        if (all.length < WRAPPED + 12 + 16) {
            throw new IllegalArgumentException("Bản mã RSA + AES quá ngắn hoặc bị hỏng.");
        }
        byte[] wrapped = CryptoSupport.slice(all, 0, WRAPPED);
        byte[] nonce = CryptoSupport.slice(all, WRAPPED, WRAPPED + 12);
        byte[] data = CryptoSupport.slice(all, WRAPPED + 12, all.length);
        Cipher rsa = Cipher.getInstance(RSA);
        rsa.init(Cipher.DECRYPT_MODE, privateKey, OAEP);
        byte[] aesKey = rsa.doFinal(wrapped); // mở khóa AES bằng khóa riêng RSA
        return CryptoSupport.text(CryptoSupport.gcmDecrypt(aesKey, nonce, data));
    }

    public String getPublicKeyBase64() {
        if (publicKey == null) {
            throw new IllegalStateException("Chưa có khóa công khai RSA.");
        }
        return CryptoSupport.b64(publicKey.getEncoded());
    }

    public String getPrivateKeyBase64() {
        return privateKey == null ? "" : CryptoSupport.b64(privateKey.getEncoded());
    }

    public void loadKeys(String publicB64, String privateB64) throws Exception {
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PublicKey loadedPublic = kf.generatePublic(new X509EncodedKeySpec(CryptoSupport.unb64(publicB64)));
        PrivateKey loadedPrivate = privateB64.isBlank() ? null
                : kf.generatePrivate(new PKCS8EncodedKeySpec(CryptoSupport.unb64(privateB64)));
        if (((RSAKey) loadedPublic).getModulus().bitLength() != WRAPPED * 8) {
            throw new IllegalArgumentException("Hệ mã lai này yêu cầu khóa RSA-2048.");
        }
        if (loadedPrivate != null && !((RSAKey) loadedPublic).getModulus()
                .equals(((RSAKey) loadedPrivate).getModulus())) {
            throw new IllegalArgumentException("Khóa công khai và khóa riêng RSA không cùng cặp.");
        }
        publicKey = loadedPublic;
        privateKey = loadedPrivate;
    }
}

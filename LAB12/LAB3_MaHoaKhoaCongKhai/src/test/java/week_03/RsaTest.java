package week_03;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import javax.crypto.BadPaddingException;

/** Kiểm tra RSA độc lập, không cần SQL Server hay các bài ECC chưa triển khai. */
public final class RsaTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface Action {
        void run() throws Exception;
    }

    private static void expect(Class<? extends Exception> type, Action action) throws Exception {
        try {
            action.run();
        } catch (Exception ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw ex;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }

    public static void main(String[] args) throws Exception {
        RSACipher rsa = new RSACipher();
        require(!rsa.hasKeys(), "Keys should start empty");
        expect(IllegalStateException.class, () -> rsa.encrypt("test"));
        expect(IllegalArgumentException.class, () -> rsa.generateKeys(1024));

        for (int bits : new int[]{2048, 3072}) {
            rsa.generateKeys(bits);
            int limit = bits == 2048 ? 190 : 318;
            require(rsa.getBits() == bits && rsa.maxPlaintextBytes() == limit, "RSA size and OAEP limit");
            String plaintext = "Xin chào RSA!";
            String ciphertext = rsa.encrypt(plaintext);
            require(ciphertext.length() == (bits == 2048 ? 344 : 512), "Base64 ciphertext length");
            require(!ciphertext.equals(rsa.encrypt(plaintext)), "OAEP should be randomized");
            require(plaintext.equals(rsa.decrypt(ciphertext)), "Vietnamese round trip");
            require("".equals(rsa.decrypt(rsa.encrypt(""))), "Empty plaintext round trip");
            String boundary = "€".repeat(limit / 3) + "A".repeat(limit % 3);
            require(boundary.equals(rsa.decrypt(rsa.encrypt(boundary))), "UTF-8 byte boundary");
            expect(IllegalArgumentException.class, () -> rsa.encrypt(boundary + "A"));
            expect(IllegalArgumentException.class, () -> rsa.decrypt("@@invalid@@"));

            RSACipher loaded = new RSACipher();
            loaded.loadKeys(rsa.getPublicKeyBase64(), rsa.getPrivateKeyBase64());
            require(plaintext.equals(loaded.decrypt(" \n" + ciphertext + "\t")), "Reload and Base64 whitespace");
            RSACipher other = new RSACipher();
            other.generateKeys(bits);
            expect(BadPaddingException.class, () -> other.decrypt(ciphertext));
            expect(IllegalArgumentException.class,
                    () -> loaded.loadKeys(rsa.getPublicKeyBase64(), other.getPrivateKeyBase64()));
            require(plaintext.equals(loaded.decrypt(ciphertext)), "Invalid load must preserve previous keys");
            System.out.println("PASS RSA-" + bits + ": round trip, size, UTF-8 limit, reload, wrong key.");
        }

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("2048\nHELLO RSA\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            RSADemo.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String text = output.toString(StandardCharsets.UTF_8);
        require(text.contains("Gioi han ban ro: 190 byte"), "Console OAEP limit");
        require(text.contains("Giai ma: HELLO RSA"), "Console decryption");
        require(text.contains("Khoi phuc dung: true"), "Console round trip");
        System.out.println("PASS RSADemo console: 2048 / HELLO RSA.");
    }
}

package week_03;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Bài 3.1: Chạy thử RSA-OAEP SHA-256 trên console. */
public final class RSADemo {
    private RSADemo() {
    }

    public static void main(String[] args) throws Exception {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.println("=== RSA-OAEP SHA-256 ===");
        System.out.print("Nhap kich thuoc khoa (2048 hoac 3072, Enter = 2048): ");
        String size = input.readLine();
        if (size == null) {
            return;
        }

        int bits;
        try {
            bits = size.isBlank() ? 2048 : Integer.parseInt(size.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Kich thuoc khoa phai la 2048 hoac 3072.", ex);
        }
        RSACipher rsa = new RSACipher();
        rsa.generateKeys(bits);
        System.out.println("Da tao cap khoa RSA-" + rsa.getBits());
        System.out.println("Gioi han ban ro: " + rsa.maxPlaintextBytes() + " byte (UTF-8)");
        System.out.print("Nhap ban ro: ");
        String plaintext = input.readLine();
        if (plaintext == null) {
            return;
        }

        String ciphertext = rsa.encrypt(plaintext);
        String recovered = rsa.decrypt(ciphertext);
        System.out.println("Ban ma (Base64): " + ciphertext);
        System.out.println("Giai ma: " + recovered);
        System.out.println("Khoi phuc dung: " + plaintext.equals(recovered));
    }
}

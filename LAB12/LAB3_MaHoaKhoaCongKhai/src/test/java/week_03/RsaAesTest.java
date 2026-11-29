package week_03;

import java.awt.Window;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.AEADBadTagException;
import javax.crypto.BadPaddingException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Kiểm thử riêng bài RSA + AES, chạy thêm các nút Swing với --swing. */
public final class RsaAesTest {
    @FunctionalInterface
    private interface Action {
        void run() throws Exception;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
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
        RSA_AES_Cipher cipher = new RSA_AES_Cipher();
        expect(IllegalStateException.class, () -> cipher.encrypt("test"));
        expect(IllegalStateException.class, () -> cipher.decrypt("test"));
        cipher.generateKeys();
        String plaintext = "Hệ mã lai RSA và AES-256-GCM bảo vệ văn bản dài.\n".repeat(100);
        String ciphertext = cipher.encrypt(plaintext);
        require(plaintext.equals(cipher.decrypt(ciphertext)), "Long Vietnamese text round trip");
        require(!ciphertext.equals(cipher.encrypt(plaintext)), "Fresh session key and nonce");
        require("".equals(cipher.decrypt(cipher.encrypt(""))), "Empty text round trip");
        require(plaintext.equals(cipher.decrypt(" \n" + ciphertext + "\t")), "Base64 whitespace");
        expect(IllegalArgumentException.class, () -> cipher.decrypt("AAAA"));
        expect(IllegalArgumentException.class, () -> cipher.decrypt("@@@"));

        String[] savedKeys = CryptoSupport.fromKeyFile(CryptoSupport.toKeyFile(
                cipher.getPublicKeyBase64(), cipher.getPrivateKeyBase64()));
        RSA_AES_Cipher loaded = new RSA_AES_Cipher();
        loaded.loadKeys(savedKeys[0], savedKeys[1]);
        require(plaintext.equals(loaded.decrypt(ciphertext)), "Export/import keys");
        RSA_AES_Cipher publicOnly = new RSA_AES_Cipher();
        publicOnly.loadKeys(savedKeys[0], "");
        require(publicOnly.getPrivateKeyBase64().isEmpty(), "Public-only key display");
        require(plaintext.equals(cipher.decrypt(publicOnly.encrypt(plaintext))), "Public-only encryption");
        expect(IllegalStateException.class, () -> publicOnly.decrypt(ciphertext));
        RSA_AES_Cipher other = new RSA_AES_Cipher();
        other.generateKeys();
        expect(BadPaddingException.class, () -> other.decrypt(ciphertext));
        expect(IllegalArgumentException.class,
                () -> loaded.loadKeys(savedKeys[0], other.getPrivateKeyBase64()));
        expect(IllegalArgumentException.class, () -> loaded.loadKeys(savedKeys[0], "@@@"));
        require(plaintext.equals(loaded.decrypt(ciphertext)), "Failed import preserves current keys");
        RSACipher rsa3072 = new RSACipher();
        rsa3072.generateKeys(3072);
        expect(IllegalArgumentException.class,
                () -> loaded.loadKeys(rsa3072.getPublicKeyBase64(), rsa3072.getPrivateKeyBase64()));

        for (String text : new String[]{"", "Hi", plaintext}) {
            String encrypted = cipher.encrypt(text);
            int index = encrypted.length() - 4;
            char replacement = encrypted.charAt(index) == 'A' ? 'B' : 'A';
            String tampered = encrypted.substring(0, index) + replacement + encrypted.substring(index + 1);
            expect(AEADBadTagException.class, () -> cipher.decrypt(tampered));
        }
        System.out.println("PASS RSA-AES: long UTF-8, randomization, key export/import, public-only keys,");
        System.out.println("wrong keys, invalid input, atomic import, RSA size and GCM tamper detection.");
        if (args.length > 0 && args[0].equals("--swing")) {
            testForm(plaintext);
        }
    }

    private static <T> T field(frm_RSA_AES form, String name, Class<T> type) throws Exception {
        Field field = frm_RSA_AES.class.getDeclaredField(name);
        field.setAccessible(true);
        return type.cast(field.get(form));
    }

    private static void clickAndWait(frm_RSA_AES form, String name) throws Exception {
        JButton button = field(form, name, JButton.class);
        SwingUtilities.invokeAndWait(button::doClick);
        long deadline = System.nanoTime() + 15_000_000_000L;
        boolean[] ready = {false};
        while (!ready[0] && System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> ready[0] = button.isEnabled());
            if (!ready[0]) {
                Thread.sleep(20);
            }
        }
        require(ready[0], "Button did not finish: " + name);
    }

    private static void testForm(String plaintext) throws Exception {
        DbConfig.clear();
        frm_RSA_AES[] forms = new frm_RSA_AES[1];
        SwingUtilities.invokeAndWait(() -> forms[0] = new frm_RSA_AES());
        frm_RSA_AES form = forms[0];
        AtomicInteger dialogs = new AtomicInteger();
        Timer closer = new Timer(30, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isShowing() && window.getOwner() == form) {
                    dialogs.incrementAndGet();
                    window.dispose();
                }
            }
        });
        try {
            SwingUtilities.invokeAndWait(closer::start);
            clickAndWait(form, "btn_generate");
            JTextArea publicKey = field(form, "txt_public", JTextArea.class);
            JTextArea privateKey = field(form, "txt_private", JTextArea.class);
            JTextArea plain = field(form, "txt_plaintext", JTextArea.class);
            JTextArea encrypted = field(form, "txt_ciphertext", JTextArea.class);
            JLabel status = field(form, "lbl_status", JLabel.class);
            SwingUtilities.invokeAndWait(() -> {
                require(!publicKey.getText().isEmpty() && !privateKey.getText().isEmpty(), "Generate button keys");
                plain.setText(plaintext);
            });
            clickAndWait(form, "btn_encrypt");
            SwingUtilities.invokeAndWait(() -> {
                require(!encrypted.getText().isEmpty(), "Encrypt button output");
                plain.setText("Replace this with the decrypted text");
            });
            clickAndWait(form, "btn_decrypt");
            SwingUtilities.invokeAndWait(() -> require(plaintext.equals(plain.getText()), "Decrypt button output"));
            clickAndWait(form, "btn_tamper");
            clickAndWait(form, "btn_decrypt");
            SwingUtilities.invokeAndWait(() -> {
                require(status.getText().contains("Giải mã thất bại"), "Tamper error status");
                require(plaintext.equals(plain.getText()), "Failed decrypt must preserve plaintext");
                require(dialogs.get() == 1, "Exactly one expected tamper error dialog");
            });
            System.out.println("PASS Swing: Generate Keys -> Encrypt -> Decrypt -> Tamper -> rejected Decrypt.");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                closer.stop();
                for (Window window : Window.getWindows()) {
                    if (window.getOwner() == form) {
                        window.dispose();
                    }
                }
                form.dispose();
            });
        }
    }
}

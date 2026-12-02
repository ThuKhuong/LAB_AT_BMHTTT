import java.awt.Window;
import java.lang.reflect.Field;
import java.nio.file.Files;
import javax.swing.*;
import week_04.*;

public class BobButtonCheck {
    private static Object field(Object form, String name) throws Exception {
        Field f = form.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(form);
    }
    private static void click(Object form, String name) throws Exception {
        ((JButton) field(form, name)).doClick();
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        try { SwingUtilities.invokeAndWait(() -> {
            Timer dismiss = null;
            try {
                DbConfig.clear();
                frm_Bob bob = new frm_Bob();
                final boolean[] missingAliceReported = {false};
                dismiss = new Timer(100, e -> {
                    for (Window window : Window.getWindows()) {
                        if (window instanceof JDialog dialog && dialog.isShowing()) {
                            for (java.awt.Component component : dialog.getContentPane().getComponents()) {
                                if (component instanceof JOptionPane pane) {
                                    String message = String.valueOf(pane.getMessage()); System.out.println("DIALOG: " + message);
                                    missingAliceReported[0] = message.contains("A.pub") && message.contains("Generate");
                                }
                            }
                            dialog.dispose();
                        }
                    }
                });
                dismiss.start();
                click(bob, "btn_generate");
                check(missingAliceReported[0], "Missing A.pub must show a helpful error dialog");
                System.out.println("PASS: Bob click reports missing Alice key without an uncaught Error");

                frm_Alice alice = new frm_Alice();
                click(alice, "btn_generate");
                click(bob, "btn_generate");
                check(!((JTextArea) field(bob, "txt_mykey")).getText().isBlank(), "Bob public key must be displayed");
                check(Files.exists(LocalExchange.DIR.resolve("B.pub")), "B.pub must be saved");
                System.out.println("PASS: Bob Generate displays and saves the public key");
                click(alice, "btn_display");
                click(bob, "btn_display");
                click(alice, "btn_secret");
                click(bob, "btn_secret");
                String aliceFingerprint = ((JTextField) field(alice, "txt_fingerprint")).getText();
                String bobFingerprint = ((JTextField) field(bob, "txt_fingerprint")).getText();
                check(!aliceFingerprint.isEmpty() && aliceFingerprint.equals(bobFingerprint), "Shared fingerprints must match");
                click(alice, "btn_encryptkey");
                click(bob, "btn_encryptkey");
                check(LocalExchange.loadText("A.txt").equals(LocalExchange.loadText("B.txt")), "DES keys must match");
                System.out.println("PASS: Alice/Bob button flow produces matching fingerprints and DES keys");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                if (dismiss != null) dismiss.stop();
                for (Window window : Window.getWindows()) window.dispose();
            }
        }); System.exit(0); } catch (Throwable failure) { failure.printStackTrace(); System.exit(1); }
    }
}
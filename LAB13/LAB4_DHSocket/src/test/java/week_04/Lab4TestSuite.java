package week_04;

import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Bộ kiểm thử tự động 10/10 cho LAB 4 (LAB 13) - Diffie-Hellman & TCP Socket.
 */
public class Lab4TestSuite {

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static int total = 0;
    private static int passed = 0;
    private static int failed = 0;

    private static void test(String name, ThrowingRunnable r) {
        total++;
        try {
            r.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  [FAIL] " + name + " -> " + t);
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void main(String[] args) {
        String dbPass = null;
        for (String a : args) {
            if (a.startsWith("--db-pass=")) {
                dbPass = a.substring("--db-pass=".length());
            }
        }

        System.out.println("==================================================================");
        System.out.println("   BO KIEM THU TOAN BAI - LAB 4 / LAB 13 (DIFFIE-HELLMAN & SOCKET)");
        System.out.println("   Sinh vien: Dang Duong Nguyen | MSSV: 1150080150 | Lop: CNPM2");
        System.out.println("==================================================================");

        System.out.println("\n--- 1. Lop tien ich CryptoUtil (HEX, Base64, DH, DES, AES-GCM) ---");
        test("HEX & Base64 round-trip va chan input loi", () -> {
            byte[] raw = new byte[]{0x01, (byte) 0xAB, (byte) 0xFF, 0x00};
            String hex = CryptoUtil.toHex(raw);
            assertEquals("01ABFF00", hex, "toHex");
            assertTrue(Arrays.equals(raw, CryptoUtil.fromHex(hex)), "fromHex");
            String b64 = CryptoUtil.toBase64(raw);
            assertTrue(Arrays.equals(raw, CryptoUtil.fromBase64(b64)), "fromBase64");
        });

        test("AES-128-GCM encrypt/decrypt UTF-8 va phat hien sua ban ma", () -> {
            byte[] key = CryptoUtil.deriveAesKey("shared-secret-demo".getBytes());
            assertEquals(16, key.length, "AES key 16 byte");
            String msg = "Xin chào Lab 4 - Diffie-Hellman + AES-GCM!";
            String ct = CryptoUtil.encryptAesGcm(msg, key);
            assertEquals(msg, CryptoUtil.decryptAesGcm(ct, key), "AES-GCM decrypt");
            char flip = ct.charAt(ct.length() / 2) == 'A' ? 'B' : 'A';
            String tampered = ct.substring(0, ct.length() / 2) + flip + ct.substring(ct.length() / 2 + 1);
            boolean threw = false;
            try {
                CryptoUtil.decryptAesGcm(tampered, key);
            } catch (Exception expected) {
                threw = true;
            }
            assertTrue(threw, "AES-GCM phai phat hien ban ma bi sua");
        });

        System.out.println("\n--- 2. Bai 4.1 - Trao doi khoa Diffie-Hellman (Alice & Bob) ---");
        final String[] desKeys = new String[2];
        test("Alice & Bob trao doi khoa DH 2048-bit qua LocalExchange (A.pub, B.pub, A.txt, B.txt)", () -> {
            KeyPair aliceKp = CryptoUtil.generateDhKeyPair();
            LocalExchange.savePublicKey("A.pub", aliceKp.getPublic());
            PublicKey alicePubLoaded = LocalExchange.loadPublicKey("A.pub");

            KeyPair bobKp = CryptoUtil.generateDhKeyPair(alicePubLoaded);
            LocalExchange.savePublicKey("B.pub", bobKp.getPublic());
            PublicKey bobPubLoaded = LocalExchange.loadPublicKey("B.pub");

            byte[] secretAlice = CryptoUtil.sharedSecret(aliceKp.getPrivate(), bobPubLoaded);
            byte[] secretBob = CryptoUtil.sharedSecret(bobKp.getPrivate(), alicePubLoaded);
            assertTrue(Arrays.equals(secretAlice, secretBob), "Shared secret Alice == Bob");

            String fpA = CryptoUtil.fingerprint(secretAlice);
            String fpB = CryptoUtil.fingerprint(secretBob);
            assertEquals(fpA, fpB, "Fingerprint SHA-256 Alice == Bob");
            assertEquals(16, fpA.length(), "Fingerprint 16 ky tu HEX");

            String desA = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secretAlice));
            String desB = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secretBob));
            assertEquals(desA, desB, "DES key Alice == Bob");
            LocalExchange.saveText("A.txt", desA);
            LocalExchange.saveText("B.txt", desB);
            assertEquals(desA, LocalExchange.loadText("A.txt"), "Doc lai A.txt");
            assertEquals(desB, LocalExchange.loadText("B.txt"), "Doc lai B.txt");
            desKeys[0] = desA;
            desKeys[1] = desB;
        });

        System.out.println("\n--- 3. Bai 4.1 - DESCS (Ma hoa khoa Alice, giai ma khoa Bob) ---");
        test("DESCS ma hoa bang khoa Alice (A.txt), giai ma dung bang khoa Bob (B.txt) & chan khoa sai", () -> {
            String plain = "Thong diep bi mat tu Alice gui Bob (Lab 4 DESCS)!";
            String ct = CryptoUtil.encryptDes(plain, desKeys[0]);
            String dec = CryptoUtil.decryptDes(ct, desKeys[1]);
            assertEquals(plain, dec, "Bob giai ma dung ban ro");

            String wrongKey = (desKeys[1].charAt(0) == '0' ? "1" : "0") + desKeys[1].substring(1);
            boolean failedWithWrongKey = false;
            try {
                String bad = CryptoUtil.decryptDes(ct, wrongKey);
                if (!plain.equals(bad)) failedWithWrongKey = true;
            } catch (Exception expected) {
                failedWithWrongKey = true;
            }
            assertTrue(failedWithWrongKey, "Khoa DES sai khong duoc giai ma dung");
        });

        System.out.println("\n--- 4. Bai 4.2 - SocketProtocol (DH + AES-GCM tren TCP loopback) ---");
        test("SocketProtocol server/client bat tay DH, trung van tay AES va gui/nhan tieng Viet", () -> {
            try (ServerSocket ss = new ServerSocket(0)) {
                int port = ss.getLocalPort();
                AtomicReference<String> serverFp = new AtomicReference<>();
                AtomicReference<String> serverReceived = new AtomicReference<>();
                AtomicReference<Exception> serverErr = new AtomicReference<>();
                CountDownLatch done = new CountDownLatch(1);

                Thread t = new Thread(() -> {
                    try (Socket s = ss.accept(); SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                        serverFp.set(ch.keyFingerprint());
                        serverReceived.set(ch.receive());
                    } catch (Exception ex) {
                        serverErr.set(ex);
                    } finally {
                        done.countDown();
                    }
                });
                t.start();

                String clientFp;
                String msg = "Xin chào Server! Kiểm thử TCP Socket Lab 4.";
                try (Socket cs = new Socket("127.0.0.1", port);
                     SocketProtocol.Channel cch = SocketProtocol.client(cs)) {
                    clientFp = cch.keyFingerprint();
                    String sentCt = cch.send(msg);
                    assertTrue(sentCt != null && !sentCt.isEmpty(), "Ciphertext da gui");
                }
                assertTrue(done.await(10, TimeUnit.SECONDS), "Server thread hoan tat");
                if (serverErr.get() != null) throw serverErr.get();
                assertEquals(clientFp, serverFp.get(), "Van tay AES Server == Client");
                assertEquals(msg, serverReceived.get(), "Server giai ma dung thong diep");
            }
        });

        System.out.println("\n--- 5. Bai 4.2 - ServerWorker (Luong nen & ket noi lai sinh khoa moi) ---");
        test("ServerWorker phuc vu nhieu phien lien tiep voi van tay khoa AES khac nhau", () -> {
            int port;
            try (ServerSocket probe = new ServerSocket(0)) {
                port = probe.getLocalPort();
            }
            List<String> logs = Collections.synchronizedList(new ArrayList<>());
            ServerWorker worker = new ServerWorker(port, logs::add);
            worker.start();
            try {
                String fp1, fp2;
                try (Socket s1 = new Socket("127.0.0.1", port);
                     SocketProtocol.Channel c1 = SocketProtocol.client(s1)) {
                    fp1 = c1.keyFingerprint();
                    c1.send("Phien 1");
                }
                Thread.sleep(150);
                try (Socket s2 = new Socket("127.0.0.1", port);
                     SocketProtocol.Channel c2 = SocketProtocol.client(s2)) {
                    fp2 = c2.keyFingerprint();
                    c2.send("Phien 2");
                }
                Thread.sleep(200);
                assertTrue(!fp1.equals(fp2), "Moi lan ket noi lai phai tao khoa AES moi");
                String joined = String.join("\n", logs);
                assertTrue(joined.contains("Phien 1") && joined.contains("Phien 2"), "ServerWorker nhan du 2 phien");
            } finally {
                worker.stop();
            }
        });

        System.out.println("\n--- 6. Giao dien Swing (Khoi tao an toan ca 8 JFrame forms) ---");
        test("Khoi tao & dispose sach 8 JFrame (Menu, KetNoiSQL, LichSu, Alice, Bob, DESCS, Server, Client)", () -> {
            AtomicReference<Throwable> err = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                try {
                    JFrame[] frames = new JFrame[]{
                            new frm_Menu(),
                            new frm_KetNoiSQL(),
                            new frm_LichSu(),
                            new frm_Alice(),
                            new frm_Bob(),
                            new frm_DESCS(),
                            new frm_socket_Server(),
                            new frm_socket_Client()
                    };
                    for (JFrame f : frames) {
                        f.pack();
                        f.dispose();
                    }
                } catch (Throwable t) {
                    err.set(t);
                }
            });
            if (err.get() != null) throw new RuntimeException(err.get());
        });

        System.out.println("\n--- 7. Tich hop SQL Server (DbConfig & HistoryDao - LAB4_DHSocket) ---");
        final String finalPass = dbPass;
        test("DbConfig.set + DbConfig.test ket noi thanh cong den LAB4_DHSocket", () -> {
            assertTrue(finalPass != null && !finalPass.isEmpty(), "Can truyen --db-pass=LabUser@2026");
            DbConfig.set("127.0.0.1", 14333, "LAB4_DHSocket", "lab4_user", finalPass.toCharArray());
            String info = DbConfig.test();
            assertTrue(info.contains("LAB4_DHSocket"), "Catalog phai la LAB4_DHSocket: " + info);
        });

        test("HistoryDao ghi nhan su kien Alice, Bob, DESCS, Server, Client vao dbo.EventHistory", () -> {
            assertTrue(HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS").contains("Đã lưu"), "Insert Alice");
            assertTrue(HistoryDao.tryInsert("Bob", "MAKE_SECRET", "SUCCESS").contains("Đã lưu"), "Insert Bob");
            assertTrue(HistoryDao.tryInsert("DESCS", "ENCRYPT", "SUCCESS").contains("Đã lưu"), "Insert DESCS");
            assertTrue(HistoryDao.tryInsert("Server", "START 12345", "SUCCESS").contains("Đã lưu"), "Insert Server");
            assertTrue(HistoryDao.tryInsert("Client", "SEND", "SUCCESS").contains("Đã lưu"), "Insert Client");
            DefaultTableModel model = HistoryDao.loadLatest(20);
            assertTrue(model.getRowCount() >= 5, "Phai doc du it nhat 5 dong trong dbo.EventHistory");
        });

        test("Xac minh tinh nhat quan cua lop CLI (socket_Server & socket_Client ton tai ham main)", () -> {
            assertTrue(socket_Server.class.getMethod("main", String[].class) != null, "socket_Server.main");
            assertTrue(socket_Client.class.getMethod("main", String[].class) != null, "socket_Client.main");
        });

        System.out.println("\n==================================================================");
        System.out.println("TONG KET JAVA TEST: Tong = " + total + " | Dat (PASS) = " + passed
                + " | Loi (FAIL) = " + failed + " | Bo qua (SKIP) = 0");
        System.out.println("==================================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }
}

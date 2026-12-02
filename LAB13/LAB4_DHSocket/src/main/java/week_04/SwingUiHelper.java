package week_04;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Tiện ích dựng nhanh giao diện Swing đồng nhất cho LAB 4 (week_04).
 */
public final class SwingUiHelper {

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private SwingUiHelper() {
    }

    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(new Color(24, 43, 73));
        return lbl;
    }

    public static JLabel bodyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY);
        return lbl;
    }

    public static JTextField textField(String text, int cols) {
        JTextField tf = new JTextField(text, cols);
        tf.setFont(FONT_MONO);
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 28));
        return tf;
    }

    public static JTextArea textArea(int rows, boolean editable) {
        JTextArea ta = new JTextArea(rows, 50);
        ta.setFont(FONT_MONO);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(false);
        ta.setEditable(editable);
        if (!editable) {
            ta.setBackground(new Color(248, 250, 252));
        }
        return ta;
    }

    public static JButton button(String text, Dimension size) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(size);
        return btn;
    }

    public static void launch(Supplier<JFrame> supplier) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> supplier.get().setVisible(true));
    }
}

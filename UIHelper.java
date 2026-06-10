import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Locale;

public class UIHelper {

    static final NumberFormat rupiahFmt = NumberFormat.getInstance(new Locale("id", "ID"));

    static String formatRupiah(int amount) {
        return rupiahFmt.format(amount);
    }

    static JButton makeButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(MenuData.F_HEADER);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));

        // Hover effect
        Color hover = bg.darker();
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    static void styleTable(JTable t) {
        t.setFont(MenuData.F_BODY);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(0xFFE0C0));
        t.setSelectionForeground(MenuData.C_DARK);
        t.setBackground(MenuData.C_CARD);

        // ── Header: custom renderer agar warna teks PASTI putih
        //    di semua platform / Look & Feel ───────────────────────────────
        JTableHeader h = t.getTableHeader();
        h.setFont(MenuData.F_HEADER);
        h.setBackground(MenuData.C_SIDEBAR);
        h.setForeground(MenuData.C_WHITE);
        h.setBorder(null);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int col) {
                // Panggil super agar teks ter-set
                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                setFont(MenuData.F_HEADER);
                setBackground(MenuData.C_SIDEBAR);
                setForeground(MenuData.C_WHITE);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setOpaque(true);
                return this;
            }
        });

        // ── Alternating row renderer ──────────────────────────────────────
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int col) {
                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? MenuData.C_CARD : MenuData.C_ROW_ALT);
                    setForeground(MenuData.C_DARK);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }
}
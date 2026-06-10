import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class CartPanel extends JPanel {

    JTable cartTable;
    DefaultTableModel cartModel;
    JLabel lblTotal, lblItemCount;
    JTextField txtBayar, txtKembalian;
    JButton btnBayar, btnHapus, btnBersihkan;

    // Callbacks ke SistemKasir
    private final Runnable onHapus;
    private final Runnable onBersihkan;
    private final Runnable onBayar;

    CartPanel(Runnable onHapus, Runnable onBersihkan, Runnable onBayar) {
        this.onHapus = onHapus;
        this.onBersihkan = onBersihkan;
        this.onBayar = onBayar;

        setLayout(new BorderLayout(0, 8));
        setBackground(MenuData.C_BG);
        setBorder(new EmptyBorder(12, 6, 12, 12));

        add(buildCartTitleRow(), BorderLayout.NORTH);
        add(buildCartTable(), BorderLayout.CENTER);
        add(buildBottomSection(), BorderLayout.SOUTH);
    }

    private JPanel buildCartTitleRow() {
        JLabel cartTitle = new JLabel("🛒  Keranjang Pesanan");
        cartTitle.setFont(MenuData.F_HEADER);
        cartTitle.setForeground(MenuData.C_DARK);

        lblItemCount = new JLabel("0 item");
        lblItemCount.setFont(MenuData.F_SMALL);
        lblItemCount.setForeground(MenuData.C_GRAY);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(cartTitle, BorderLayout.WEST);
        row.add(lblItemCount, BorderLayout.EAST);
        row.setBorder(new EmptyBorder(0, 0, 4, 0));
        return row;
    }

    private JScrollPane buildCartTable() {
        String[] cols = {"Nama Item", "Harga", "Qty", "Subtotal"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        UIHelper.styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(90);

        // Right align numeric cols
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        cartTable.getColumnModel().getColumn(1).setCellRenderer(rightAlign);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {{
            setHorizontalAlignment(SwingConstants.CENTER);
        }});
        cartTable.getColumnModel().getColumn(3).setCellRenderer(rightAlign);

        JScrollPane scrollCart = new JScrollPane(cartTable);
        scrollCart.setBorder(new LineBorder(new Color(0xFFD0A0), 1));
        scrollCart.getViewport().setBackground(MenuData.C_CARD);
        return scrollCart;
    }

    private JPanel buildBottomSection() {
        btnHapus = UIHelper.makeButton("🗑  Hapus Item", MenuData.C_RED, MenuData.C_WHITE);
        btnHapus.addActionListener(e -> onHapus.run());
        btnBersihkan = UIHelper.makeButton("✕  Bersihkan", new Color(0x7F8C8D), MenuData.C_WHITE);
        btnBersihkan.addActionListener(e -> onBersihkan.run());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnHapus);
        btnRow.add(btnBersihkan);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(btnRow, BorderLayout.NORTH);
        bottom.add(buildTotalPanel(), BorderLayout.CENTER);
        return bottom;
    }

    private JPanel buildTotalPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(MenuData.C_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MenuData.C_ACCENT, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        // Total
        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        JLabel lbl1 = new JLabel("Total Belanja:");
        lbl1.setFont(MenuData.F_HEADER);
        lbl1.setForeground(MenuData.C_DARK);
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(MenuData.F_TOTAL);
        lblTotal.setForeground(MenuData.C_SIDEBAR);
        rowTotal.add(lbl1, BorderLayout.WEST);
        rowTotal.add(lblTotal, BorderLayout.EAST);

        // Bayar
        JPanel rowBayar = new JPanel(new BorderLayout(8, 0));
        rowBayar.setOpaque(false);
        rowBayar.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblByr = new JLabel("Uang Bayar: Rp");
        lblByr.setFont(MenuData.F_BODY);
        lblByr.setForeground(MenuData.C_DARK);
        txtBayar = new JTextField("0");
        txtBayar.setFont(MenuData.F_PRICE);
        txtBayar.setHorizontalAlignment(SwingConstants.RIGHT);
        txtBayar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MenuData.C_ACCENT, 1),
                new EmptyBorder(4, 8, 4, 8)));
        txtBayar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { triggerHitungKembalian(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { triggerHitungKembalian(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { triggerHitungKembalian(); }
        });
        rowBayar.add(lblByr, BorderLayout.WEST);
        rowBayar.add(txtBayar, BorderLayout.CENTER);

        // Kembalian
        JPanel rowKembali = new JPanel(new BorderLayout());
        rowKembali.setOpaque(false);
        rowKembali.setBorder(new EmptyBorder(4, 0, 8, 0));
        JLabel lblKemb = new JLabel("Kembalian:");
        lblKemb.setFont(MenuData.F_BODY);
        lblKemb.setForeground(MenuData.C_DARK);
        txtKembalian = new JTextField("Rp 0");
        txtKembalian.setFont(MenuData.F_PRICE);
        txtKembalian.setEditable(false);
        txtKembalian.setHorizontalAlignment(SwingConstants.RIGHT);
        txtKembalian.setBackground(new Color(0xF0FFF4));
        txtKembalian.setForeground(MenuData.C_GREEN);
        txtKembalian.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MenuData.C_GREEN, 1),
                new EmptyBorder(4, 8, 4, 8)));
        rowKembali.add(lblKemb, BorderLayout.WEST);
        rowKembali.add(txtKembalian, BorderLayout.CENTER);

        // Bayar button
        btnBayar = UIHelper.makeButton("💳  PROSES PEMBAYARAN", MenuData.C_GREEN, MenuData.C_WHITE);
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 42));
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnBayar.addActionListener(e -> onBayar.run());

        p.add(rowTotal);
        p.add(rowBayar);
        p.add(rowKembali);
        p.add(Box.createVerticalStrut(4));
        p.add(btnBayar);
        return p;
    }

    // Dipanggil saat txtBayar berubah — delegasi balik ke SistemKasir via hitungKembalianCallback
    private Runnable hitungKembalianCallback;

    void setHitungKembalianCallback(Runnable r) {
        this.hitungKembalianCallback = r;
    }

    private void triggerHitungKembalian() {
        if (hitungKembalianCallback != null) hitungKembalianCallback.run();
    }

    void refreshCartTable(List<CartItem> cart) {
        cartModel.setRowCount(0);
        for (CartItem ci : cart) {
            cartModel.addRow(new Object[]{
                    ci.menu.nama,
                    UIHelper.formatRupiah(ci.menu.harga),
                    ci.qty,
                    UIHelper.formatRupiah(ci.subtotal())
            });
        }
        int total = cart.stream().mapToInt(CartItem::subtotal).sum();
        lblTotal.setText("Rp " + UIHelper.formatRupiah(total));
        lblItemCount.setText(cart.size() + " jenis item");
    }
}

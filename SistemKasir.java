import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SistemKasir extends JFrame {

    // ===== STATE =====
    List<CartItem> cart = new ArrayList<>();
    List<TransaksiRecord> riwayat = new ArrayList<>();
    int nomorTransaksi = 1;

    // ===== UI PANELS =====
    MenuPanel menuPanel;
    CartPanel cartPanel;
    RiwayatPanel riwayatPanel;
    JLabel lblNomor;
    JTabbedPane tabbedPane;

    public SistemKasir() {
        setTitle("Sistem Kasir - Warung Makan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setPreferredSize(new Dimension(1200, 750));
        getContentPane().setBackground(MenuData.C_BG);

        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void buildUI() {
        setLayout(new BorderLayout(0, 0));

        // TOP HEADER
        add(buildHeader(), BorderLayout.NORTH);

        // Panel kasir (menu + cart)
        menuPanel = new MenuPanel(this::tambahKeKeranjang);
        cartPanel = new CartPanel(this::hapusItem, this::bersihkanKeranjang, this::prosesBayar);
        cartPanel.setHitungKembalianCallback(this::hitungKembalian);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuPanel, cartPanel);
        split.setDividerLocation(620);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setBackground(MenuData.C_BG);

        // Panel riwayat
        riwayatPanel = new RiwayatPanel(riwayat);

        // Tab pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(MenuData.F_HEADER);
        tabbedPane.setBackground(MenuData.C_BG);

        tabbedPane.addTab("🛒  Kasir", split);
        tabbedPane.addTab("📜  Riwayat Transaksi", riwayatPanel);

        // Refresh riwayat setiap kali tab Riwayat dibuka
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                riwayatPanel.refresh();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ===== HEADER =====
    JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(MenuData.C_SIDEBAR);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("🍽  Sistem Kasir Kantin Jawara");
        title.setFont(MenuData.F_TITLE);
        title.setForeground(MenuData.C_WHITE);

        lblNomor = new JLabel();
        lblNomor.setFont(MenuData.F_HEADER);
        lblNomor.setForeground(new Color(0xFFE0B2));
        updateNomorLabel();

        JLabel jam = new JLabel();
        jam.setFont(MenuData.F_SMALL);
        jam.setForeground(new Color(0xFFCCBC));
        javax.swing.Timer t = new javax.swing.Timer(1000, e -> {
            jam.setText(LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  HH:mm:ss", new Locale("id", "ID"))));
        });
        t.start();

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        right.add(lblNomor);
        right.add(jam);

        p.add(title, BorderLayout.WEST);
        p.add(right,  BorderLayout.EAST);
        return p;
    }

    void updateNomorLabel() {
        lblNomor.setText(String.format("No. Transaksi: #%04d", nomorTransaksi));
    }

    // ===== LOGIC =====
    void tambahKeKeranjang() {
        int row = menuPanel.menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu!", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String nama = (String) menuPanel.menuModel.getValueAt(row, 0);
        int qty = (int) menuPanel.spQty.getValue();

        MenuItem found = null;
        for (MenuItem m : MenuData.ALL_MENU) {
            if (m.nama.equals(nama)) { found = m; break; }
        }
        if (found == null) return;

        for (CartItem ci : cart) {
            if (ci.menu.nama.equals(nama)) {
                ci.qty += qty;
                refreshCart();
                return;
            }
        }
        cart.add(new CartItem(found, qty));
        refreshCart();
    }

    void hapusItem() {
        int row = cartPanel.cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    void bersihkanKeranjang() {
        if (cart.isEmpty()) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Yakin ingin mengosongkan keranjang?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            cart.clear();
            refreshCart();
        }
    }

    void refreshCart() {
        cartPanel.refreshCartTable(cart);
        hitungKembalian();
    }

    void hitungKembalian() {
        try {
            String raw   = cartPanel.txtBayar.getText().replaceAll("[^0-9]", "");
            long   bayar = raw.isEmpty() ? 0 : Long.parseLong(raw);
            int    total = cart.stream().mapToInt(CartItem::subtotal).sum();
            long   kembalian = bayar - total;
            if (kembalian < 0) {
                cartPanel.txtKembalian.setText("Kurang: Rp " + UIHelper.formatRupiah((int) Math.abs(kembalian)));
                cartPanel.txtKembalian.setForeground(MenuData.C_RED);
                cartPanel.txtKembalian.setBackground(new Color(0xFFF0F0));
            } else {
                cartPanel.txtKembalian.setText("Rp " + UIHelper.formatRupiah((int) kembalian));
                cartPanel.txtKembalian.setForeground(MenuData.C_GREEN);
                cartPanel.txtKembalian.setBackground(new Color(0xF0FFF4));
            }
        } catch (NumberFormatException ignored) {}
    }

    void prosesBayar() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            String raw   = cartPanel.txtBayar.getText().replaceAll("[^0-9]", "");
            long   bayar = raw.isEmpty() ? 0 : Long.parseLong(raw);
            int    total = cart.stream().mapToInt(CartItem::subtotal).sum();
            if (bayar < total) {
                JOptionPane.showMessageDialog(this, "Uang bayar kurang!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            long kembalian = bayar - total;
            LocalDateTime now = LocalDateTime.now();

            // ── Simpan ke riwayat ─────────────────────────────────────────
            riwayat.add(new TransaksiRecord(nomorTransaksi, now, cart, total, bayar, kembalian));

            // ── Struk ─────────────────────────────────────────────────────
            StringBuilder struk = new StringBuilder();
            struk.append("========================================\n");
            struk.append("         WARUNG MAKAN NUSANTARA         \n");
            struk.append("========================================\n");
            struk.append("No. Transaksi : #").append(String.format("%04d", nomorTransaksi)).append("\n");
            struk.append("Tanggal       : ")
                 .append(now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                 .append("\n");
            struk.append("----------------------------------------\n");
            for (CartItem ci : cart) {
                struk.append(String.format("%-28s\n",
                        ci.menu.nama.length() > 28 ? ci.menu.nama.substring(0, 28) : ci.menu.nama));
                struk.append(String.format("  %3d x Rp %-10s  Rp %s\n",
                        ci.qty, UIHelper.formatRupiah(ci.menu.harga), UIHelper.formatRupiah(ci.subtotal())));
            }
            struk.append("========================================\n");
            struk.append(String.format("%-20s Rp %s\n", "TOTAL:",     UIHelper.formatRupiah(total)));
            struk.append(String.format("%-20s Rp %s\n", "BAYAR:",     UIHelper.formatRupiah((int) bayar)));
            struk.append(String.format("%-20s Rp %s\n", "KEMBALIAN:", UIHelper.formatRupiah((int) kembalian)));
            struk.append("========================================\n");
            struk.append("     Terima kasih atas kunjungan Anda!  \n");
            struk.append("========================================\n");

            JTextArea ta = new JTextArea(struk.toString());
            ta.setEditable(false);
            ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
            ta.setBackground(new Color(0xFFFDF9));
            JScrollPane sp = new JScrollPane(ta);
            sp.setPreferredSize(new Dimension(440, 380));

            JOptionPane.showMessageDialog(this, sp,
                    "✅  Struk Pembayaran #" + String.format("%04d", nomorTransaksi),
                    JOptionPane.PLAIN_MESSAGE);

            // ── Reset ─────────────────────────────────────────────────────
            nomorTransaksi++;
            updateNomorLabel();
            cart.clear();
            refreshCart();
            cartPanel.txtBayar.setText("0");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format uang bayar tidak valid!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(SistemKasir::new);
    }
}
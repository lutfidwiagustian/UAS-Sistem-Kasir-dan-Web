import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RiwayatPanel extends JPanel {

    private static final DateTimeFormatter FMT_DISPLAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FMT_CSV =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ── Master table (daftar transaksi) ──────────────────────────────────
    private JTable masterTable;
    private DefaultTableModel masterModel;

    // ── Detail table (item per transaksi yang diklik) ─────────────────────
    private JTable detailTable;
    private DefaultTableModel detailModel;

    // ── Summary labels ────────────────────────────────────────────────────
    private JLabel lblTotalTrx;
    private JLabel lblTotalOmset;
    private JLabel lblRataRata;

    // ── Source data ───────────────────────────────────────────────────────
    private final List<TransaksiRecord> riwayat;

    RiwayatPanel(List<TransaksiRecord> riwayat) {
        this.riwayat = riwayat;
        setLayout(new BorderLayout(0, 8));
        setBackground(MenuData.C_BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildTitleRow(),   BorderLayout.NORTH);
        add(buildSplitPane(),  BorderLayout.CENTER);
        add(buildSummaryBar(), BorderLayout.SOUTH);
    }

    // ── Title row ─────────────────────────────────────────────────────────
    private JPanel buildTitleRow() {
        JLabel title = new JLabel("📜  Riwayat Transaksi");
        title.setFont(MenuData.F_HEADER);
        title.setForeground(MenuData.C_DARK);

        JButton btnExport = UIHelper.makeButton("⬇  Export CSV", new Color(0x2980B9), MenuData.C_WHITE);
        btnExport.addActionListener(e -> exportCsv());

        JButton btnHapusSemua = UIHelper.makeButton("🗑  Hapus Semua", MenuData.C_RED, MenuData.C_WHITE);
        btnHapusSemua.addActionListener(e -> hapusSemua());

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        btnGroup.add(btnHapusSemua);
        btnGroup.add(btnExport);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(0, 0, 6, 0));
        row.add(title,    BorderLayout.WEST);
        row.add(btnGroup, BorderLayout.EAST);
        return row;
    }

    // ── Main split: master (kiri) | detail (kanan) ────────────────────────
    private JSplitPane buildSplitPane() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildMasterPane(), buildDetailPane());
        split.setDividerLocation(520);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setBackground(MenuData.C_BG);
        return split;
    }

    // ── Master pane ───────────────────────────────────────────────────────
    private JPanel buildMasterPane() {
        JLabel lbl = new JLabel("Daftar Transaksi  (klik baris untuk melihat detail item)");
        lbl.setFont(MenuData.F_SMALL);
        lbl.setForeground(MenuData.C_GRAY);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));

        String[] cols = {"No. Trx", "Tanggal & Waktu", "Item", "Total", "Bayar", "Kembalian"};
        masterModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        masterTable = new JTable(masterModel);
        UIHelper.styleTable(masterTable);
        masterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        masterTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        masterTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        masterTable.getColumnModel().getColumn(2).setPreferredWidth(55);
        masterTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        masterTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        masterTable.getColumnModel().getColumn(5).setPreferredWidth(90);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        masterTable.getColumnModel().getColumn(0).setCellRenderer(center);
        masterTable.getColumnModel().getColumn(2).setCellRenderer(center);
        masterTable.getColumnModel().getColumn(3).setCellRenderer(right);
        masterTable.getColumnModel().getColumn(4).setCellRenderer(right);
        masterTable.getColumnModel().getColumn(5).setCellRenderer(right);

        // Klik baris → tampilkan detail di kanan
        masterTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        JScrollPane scroll = new JScrollPane(masterTable);
        scroll.setBorder(new LineBorder(new Color(0xFFD0A0), 1));
        scroll.getViewport().setBackground(MenuData.C_CARD);

        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Detail pane ───────────────────────────────────────────────────────
    private JPanel buildDetailPane() {
        JLabel lbl = new JLabel("Detail Item Pesanan");
        lbl.setFont(MenuData.F_SMALL);
        lbl.setForeground(MenuData.C_GRAY);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));

        String[] cols = {"Nama Item", "Harga Satuan", "Qty", "Subtotal"};
        detailModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        detailTable = new JTable(detailModel);
        UIHelper.styleTable(detailTable);
        detailTable.getColumnModel().getColumn(0).setPreferredWidth(230);
        detailTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        detailTable.getColumnModel().getColumn(2).setPreferredWidth(40);
        detailTable.getColumnModel().getColumn(3).setPreferredWidth(90);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        detailTable.getColumnModel().getColumn(1).setCellRenderer(right);
        detailTable.getColumnModel().getColumn(2).setCellRenderer(center);
        detailTable.getColumnModel().getColumn(3).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(detailTable);
        scroll.setBorder(new LineBorder(new Color(0xFFD0A0), 1));
        scroll.getViewport().setBackground(MenuData.C_CARD);

        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Summary bar (3 kartu ringkasan) ───────────────────────────────────
    private JPanel buildSummaryBar() {
        // Buat tiga kartu sekaligus dan simpan reference label nilainya
        JPanel cardTrx   = new JPanel(new GridLayout(2, 1, 0, 2));
        JPanel cardOmset = new JPanel(new GridLayout(2, 1, 0, 2));
        JPanel cardRata  = new JPanel(new GridLayout(2, 1, 0, 2));

        lblTotalTrx   = initCard(cardTrx,   "Total Transaksi",  "0 transaksi");
        lblTotalOmset = initCard(cardOmset,  "Total Omset",      "Rp 0");
        lblRataRata   = initCard(cardRata,   "Rata-rata / Trx",  "Rp 0");

        JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(6, 0, 0, 0));
        p.add(cardTrx);
        p.add(cardOmset);
        p.add(cardRata);
        return p;
    }

    /** Isi satu panel kartu dan kembalikan JLabel nilai-nya. */
    private JLabel initCard(JPanel card, String title, String initValue) {
        card.setBackground(MenuData.C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MenuData.C_ACCENT, 1, true),
                new EmptyBorder(6, 12, 6, 12)));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(MenuData.F_SMALL);
        lblTitle.setForeground(MenuData.C_GRAY);

        JLabel lblValue = new JLabel(initValue, SwingConstants.CENTER);
        lblValue.setFont(MenuData.F_PRICE);
        lblValue.setForeground(MenuData.C_SIDEBAR);

        card.add(lblTitle);
        card.add(lblValue);
        return lblValue;
    }

    // ── Public API ────────────────────────────────────────────────────────

    /** Dipanggil setiap kali tab Riwayat dibuka atau transaksi baru masuk. */
    void refresh() {
        masterModel.setRowCount(0);
        for (TransaksiRecord r : riwayat) {
            masterModel.addRow(new Object[]{
                    String.format("#%04d", r.nomorTransaksi),
                    r.waktu.format(FMT_DISPLAY),
                    r.items.size() + " jenis",
                    "Rp " + UIHelper.formatRupiah(r.total),
                    "Rp " + UIHelper.formatRupiah((int) r.bayar),
                    "Rp " + UIHelper.formatRupiah((int) r.kembalian)
            });
        }
        updateSummary();
        detailModel.setRowCount(0);
    }

    // ── Internal ──────────────────────────────────────────────────────────

    private void showDetail() {
        int row = masterTable.getSelectedRow();
        detailModel.setRowCount(0);
        if (row < 0 || row >= riwayat.size()) return;

        TransaksiRecord rec = riwayat.get(row);
        for (CartItem ci : rec.items) {
            detailModel.addRow(new Object[]{
                    ci.menu.nama,
                    "Rp " + UIHelper.formatRupiah(ci.menu.harga),
                    ci.qty,
                    "Rp " + UIHelper.formatRupiah(ci.subtotal())
            });
        }
    }

    private void updateSummary() {
        int  count = riwayat.size();
        long omset = riwayat.stream().mapToLong(r -> r.total).sum();
        long rata  = count == 0 ? 0 : omset / count;

        lblTotalTrx.setText(count + " transaksi");
        lblTotalOmset.setText("Rp " + UIHelper.formatRupiah((int) omset));
        lblRataRata.setText("Rp " + UIHelper.formatRupiah((int) rata));
    }

    private void hapusSemua() {
        if (riwayat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada riwayat transaksi.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus semua riwayat transaksi?\nTindakan ini tidak dapat dibatalkan.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            riwayat.clear();
            refresh();
        }
    }

    private void exportCsv() {
        if (riwayat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada riwayat transaksi.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("riwayat_transaksi.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        java.io.File file = fc.getSelectedFile();
        if (!file.getName().endsWith(".csv"))
            file = new java.io.File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {

            pw.print('\uFEFF'); // BOM agar Excel membaca UTF-8 dengan benar
            pw.println("No Transaksi,Waktu,Nama Item,Harga Satuan,Qty,Subtotal,Total,Bayar,Kembalian");

            for (TransaksiRecord r : riwayat) {
                for (CartItem ci : r.items) {
                    pw.printf("%s,%s,\"%s\",%d,%d,%d,%d,%d,%d%n",
                            String.format("#%04d", r.nomorTransaksi),
                            r.waktu.format(FMT_CSV),
                            ci.menu.nama.replace("\"", "\"\""),
                            ci.menu.harga,
                            ci.qty,
                            ci.subtotal(),
                            r.total,
                            r.bayar,
                            r.kembalian);
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Berhasil disimpan:\n" + file.getAbsolutePath(),
                    "Export Sukses", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

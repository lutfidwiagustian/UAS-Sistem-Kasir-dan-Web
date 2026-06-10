import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class MenuPanel extends JPanel {

    JTable menuTable;
    DefaultTableModel menuModel;
    JTextField txtSearch;
    JComboBox<String> cbKategori;
    JSpinner spQty;

    String filterKategori = "Semua";
    String searchText = "";

    // Callback ke SistemKasir saat user minta tambah item
    private final Runnable onTambah;

    MenuPanel(Runnable onTambah) {
        this.onTambah = onTambah;
        setLayout(new BorderLayout(0, 8));
        setBackground(MenuData.C_BG);
        setBorder(new EmptyBorder(12, 12, 12, 6));

        add(buildTopSection(), BorderLayout.NORTH);
        add(buildMenuTable(), BorderLayout.CENTER);
    }

    private JPanel buildTopSection() {
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);

        JLabel menuTitle = new JLabel("📋  Daftar Menu");
        menuTitle.setFont(MenuData.F_HEADER);
        menuTitle.setForeground(MenuData.C_DARK);
        menuTitle.setBorder(new EmptyBorder(0, 0, 4, 0));

        top.add(menuTitle, BorderLayout.NORTH);
        top.add(buildFilterRow(), BorderLayout.CENTER);
        top.add(buildQtyRow(), BorderLayout.SOUTH);
        return top;
    }

    private JPanel buildFilterRow() {
        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setFont(MenuData.F_BODY);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MenuData.C_ACCENT, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari menu...");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterMenu(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterMenu(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterMenu(); }
        });

        cbKategori = new JComboBox<>(new String[]{"Semua", "Makanan", "Minuman"});
        cbKategori.setFont(MenuData.F_BODY);
        cbKategori.setPreferredSize(new Dimension(120, 36));
        cbKategori.addActionListener(e -> {
            filterKategori = (String) cbKategori.getSelectedItem();
            filterMenu();
        });

        filterRow.add(txtSearch, BorderLayout.CENTER);
        filterRow.add(cbKategori, BorderLayout.EAST);
        return filterRow;
    }

    private JPanel buildQtyRow() {
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyRow.setOpaque(false);

        JLabel lblQty = new JLabel("Jumlah:");
        lblQty.setFont(MenuData.F_BODY);
        lblQty.setForeground(MenuData.C_DARK);

        spQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spQty.setPreferredSize(new Dimension(70, 30));
        spQty.setFont(MenuData.F_BODY);

        JButton btnTambah = UIHelper.makeButton("+ Tambah ke Keranjang", MenuData.C_SIDEBAR, MenuData.C_WHITE);
        btnTambah.addActionListener(e -> onTambah.run());

        qtyRow.add(lblQty);
        qtyRow.add(spQty);
        qtyRow.add(btnTambah);
        return qtyRow;
    }

    private JScrollPane buildMenuTable() {
        String[] cols = {"Nama Menu", "Kategori", "Harga"};
        menuModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        UIHelper.styleTable(menuTable);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(330);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        // Right-align price column
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        menuTable.getColumnModel().getColumn(2).setCellRenderer(rightAlign);

        // Double-click to add
        menuTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onTambah.run();
            }
        });

        fillMenuTable(MenuData.ALL_MENU);

        JScrollPane scrollMenu = new JScrollPane(menuTable);
        scrollMenu.setBorder(new LineBorder(new Color(0xFFD0A0), 1));
        scrollMenu.getViewport().setBackground(MenuData.C_CARD);
        return scrollMenu;
    }

    void fillMenuTable(List<MenuItem> list) {
        menuModel.setRowCount(0);
        for (MenuItem m : list) {
            menuModel.addRow(new Object[]{m.nama, m.kategori, UIHelper.formatRupiah(m.harga)});
        }
    }

    void filterMenu() {
        searchText = txtSearch.getText().toLowerCase().trim();
        List<MenuItem> filtered = new ArrayList<>();
        for (MenuItem m : MenuData.ALL_MENU) {
            boolean katOk = filterKategori.equals("Semua") || m.kategori.equals(filterKategori);
            boolean srchOk = searchText.isEmpty() || m.nama.toLowerCase().contains(searchText);
            if (katOk && srchOk) filtered.add(m);
        }
        fillMenuTable(filtered);
    }
}

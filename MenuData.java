import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MenuData {

    // ===== DATA MENU =====
    static final List<MenuItem> ALL_MENU = new ArrayList<>();

    static {
        // MAKANAN
        ALL_MENU.add(new MenuItem("Paket Ayam Geprek Hot Lava + Teh (Es/Panas)", 19000, "Makanan"));
        ALL_MENU.add(new MenuItem("Paket Ayam Geprek Keju + Teh (Es/Panas)", 16500, "Makanan"));
        ALL_MENU.add(new MenuItem("Paket Ayam Geprek Mi Goreng Keju + Teh (Es/Panas)", 16500, "Makanan"));
        ALL_MENU.add(new MenuItem("Paket Ayam Geprek + Teh (Es/Panas)", 14500, "Makanan"));
        ALL_MENU.add(new MenuItem("Kanan (Katsu - Naget - Nasi)", 16000, "Makanan"));
        ALL_MENU.add(new MenuItem("Ayam Geprek + Nasi", 12000, "Makanan"));
        ALL_MENU.add(new MenuItem("Ayam Geprek Tanpa Nasi", 9000, "Makanan"));
        ALL_MENU.add(new MenuItem("Soto Ayam + Nasi Campur", 10000, "Makanan"));
        ALL_MENU.add(new MenuItem("Soto Ayam + Nasi Pisah", 11000, "Makanan"));
        ALL_MENU.add(new MenuItem("Soto Ayam Tanpa Nasi", 7000, "Makanan"));
        ALL_MENU.add(new MenuItem("Seblak (Seblak+Sosis+Telur) Lv1/Lv2/Lv3", 13000, "Makanan"));
        ALL_MENU.add(new MenuItem("Nasi Pecel + Telur + Tempe", 13000, "Makanan"));
        ALL_MENU.add(new MenuItem("Nasi Goreng Ayam (Tdk Pedas/Sedang/Pedas)", 14000, "Makanan"));
        ALL_MENU.add(new MenuItem("Nasi Telur Tempe", 9000, "Makanan"));
        ALL_MENU.add(new MenuItem("Indomie Rebus Telur", 10000, "Makanan"));
        ALL_MENU.add(new MenuItem("Indomie Goreng Telur", 10000, "Makanan"));
        ALL_MENU.add(new MenuItem("Indomie Rebus", 7000, "Makanan"));
        ALL_MENU.add(new MenuItem("Indomie Goreng", 7000, "Makanan"));
        ALL_MENU.add(new MenuItem("Spaghetti (Bolognese / Carbonara)", 9000, "Makanan"));
        ALL_MENU.add(new MenuItem("Kentang Goreng", 9000, "Makanan"));
        ALL_MENU.add(new MenuItem("Mendoan", 5000, "Makanan"));
        ALL_MENU.add(new MenuItem("Nasi Putih", 4000, "Makanan"));
        ALL_MENU.add(new MenuItem("Telur Dadar", 3500, "Makanan"));
        ALL_MENU.add(new MenuItem("Cha Kangkung (Tidak Pedas / Pedas)", 6000, "Makanan"));

        // MINUMAN
        ALL_MENU.add(new MenuItem("Teh Manis (Es / Panas)", 3500, "Minuman"));
        ALL_MENU.add(new MenuItem("Teh Tawar (Es / Panas)", 3000, "Minuman"));
        ALL_MENU.add(new MenuItem("Teh Tarik MaxTea (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Jeruk (Es / Panas)", 4500, "Minuman"));
        ALL_MENU.add(new MenuItem("Milo (Es / Panas)", 6500, "Minuman"));
        ALL_MENU.add(new MenuItem("Nutrisari (Es / Panas)", 4500, "Minuman"));
        ALL_MENU.add(new MenuItem("Lemon Tea (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Capucino Indocafe (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Good Day Capucino (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Coffeemix (Es / Panas)", 4500, "Minuman"));
        ALL_MENU.add(new MenuItem("Coklat Chocolatos / Macha (Es / Panas)", 8500, "Minuman"));
        ALL_MENU.add(new MenuItem("Beng-beng (Es / Panas)", 8500, "Minuman"));
        ALL_MENU.add(new MenuItem("GoodDay Original/Coolin/Mocacino/Vanila/Chococinno/Carrebian/Latte", 4500, "Minuman"));
        ALL_MENU.add(new MenuItem("GoodDay Freeze Mocafrio/Hazelnut/Chocorange/Cookies n Cream", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Good Day Duet Moca Caramel/Moca Choco/Choco Nut", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("White Coffee (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Picopi Gula Aren (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Top Kopi Gula Aren (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Kopi Hitam Kapal Api (Es / Panas)", 7000, "Minuman"));
        ALL_MENU.add(new MenuItem("Nescafe Clasic / Ice Roast (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Tora Susu (Es / Panas)", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Milkshake Coklat", 10000, "Minuman"));
        ALL_MENU.add(new MenuItem("Milkshake Strobery", 10000, "Minuman"));
        ALL_MENU.add(new MenuItem("Milkshake Vanila", 10000, "Minuman"));
        ALL_MENU.add(new MenuItem("Jus Strobery", 8000, "Minuman"));
        ALL_MENU.add(new MenuItem("Jus Wortel", 8000, "Minuman"));
        ALL_MENU.add(new MenuItem("Susu Jahe", 5500, "Minuman"));
        ALL_MENU.add(new MenuItem("Air Hangat / Air Es", 1500, "Minuman"));
    }

    // ===== COLORS =====
    static final Color C_BG      = new Color(0xFFF8F1);
    static final Color C_SIDEBAR = new Color(0xFF6B35);
    static final Color C_ACCENT  = new Color(0xFFB347);
    static final Color C_DARK    = new Color(0x2D1B00);
    static final Color C_WHITE   = Color.WHITE;
    static final Color C_CARD    = new Color(0xFFFDF9);
    static final Color C_ROW_ALT = new Color(0xFFF3E8);
    static final Color C_GREEN   = new Color(0x27AE60);
    static final Color C_RED     = new Color(0xE74C3C);
    static final Color C_GRAY    = new Color(0x95A5A6);

    // ===== FONTS =====
    static final Font F_TITLE  = new Font("SansSerif", Font.BOLD, 22);
    static final Font F_HEADER = new Font("SansSerif", Font.BOLD, 14);
    static final Font F_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    static final Font F_SMALL  = new Font("SansSerif", Font.PLAIN, 11);
    static final Font F_PRICE  = new Font("SansSerif", Font.BOLD, 13);
    static final Font F_TOTAL  = new Font("SansSerif", Font.BOLD, 18);
}

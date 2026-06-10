import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class TransaksiRecord {
    int nomorTransaksi;
    LocalDateTime waktu;
    List<CartItem> items;
    int total;
    long bayar;
    long kembalian;

    TransaksiRecord(int nomorTransaksi, LocalDateTime waktu,
                    List<CartItem> items, int total, long bayar, long kembalian) {
        this.nomorTransaksi = nomorTransaksi;
        this.waktu          = waktu;
        // Snapshot cart agar tidak terpengaruh perubahan berikutnya
        this.items          = new ArrayList<>();
        for (CartItem ci : items) {
            this.items.add(new CartItem(ci.menu, ci.qty));
        }
        this.total     = total;
        this.bayar     = bayar;
        this.kembalian = kembalian;
    }
}

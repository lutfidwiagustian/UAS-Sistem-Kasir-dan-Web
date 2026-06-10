public class CartItem {
    MenuItem menu;
    int qty;

    CartItem(MenuItem menu, int qty) {
        this.menu = menu;
        this.qty = qty;
    }

    int subtotal() {
        return menu.harga * qty;
    }
}

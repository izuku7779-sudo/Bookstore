import java.util.*;

public class Cart {
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();
    private Discount discount = new NoDiscount();

    public int add(Book book, int qty) {
        CartItem existing = items.get(book.getId());
        int current = existing == null ? 0 : existing.getQuantity();
        int target = Math.min(current + qty, book.getStock());
        int added = target - current;
        if (added <= 0) return 0;
        if (existing == null) items.put(book.getId(), new CartItem(book, target));
        else existing.setQuantity(target);
        return added;
    }

    public void change(int bookId, int delta) {
        CartItem ci = items.get(bookId);
        if (ci == null) return;
        int q = ci.getQuantity() + delta;
        if (q <= 0) items.remove(bookId);
        else if (q <= ci.getBook().getStock()) ci.setQuantity(q);
    }

    public void remove(int bookId) { items.remove(bookId); }
    public void clear() { items.clear(); discount = new NoDiscount(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public Collection<CartItem> getItems() { return Collections.unmodifiableCollection(items.values()); }

    public Discount getDiscount() { return discount; }
    public void setDiscount(Discount discount) { this.discount = discount; }

    public double getSubtotal() {
        double t = 0;
        for (CartItem ci : items.values()) t += ci.getSubtotal();
        return Math.round(t * 100.0) / 100.0;
    }

    public double getDiscountAmount() { return discount.computeAmount(getSubtotal()); }

    public double getTotal() { return Math.round((getSubtotal() - getDiscountAmount()) * 100.0) / 100.0; }

    public int getCount() {
        int n = 0;
        for (CartItem ci : items.values()) n += ci.getQuantity();
        return n;
    }
}

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManageBooksPanel extends JPanel implements Page {
    private final BookDAO dao;
    private List<Book> books = new ArrayList<>();
    private Book editing;                 // null = adding a new book
    private File chosenFile;
    private String currentPath = "";

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Title", "Category", "Format", "Price", "Stock"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JLabel formTitle = new JLabel("Add a new book");
    private final JLabel preview = new JLabel("No photo", SwingConstants.CENTER);
    private final JComboBox<String> categoryBox = new JComboBox<>(Book.CATEGORIES);
    private final JComboBox<String> formatBox = new JComboBox<>(Book.FORMATS);
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField descField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final StyledButton delete = new StyledButton("Delete", StyledButton.Kind.NEUTRAL);

    public ManageBooksPanel(BookDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(18, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.header("Manage Books", "Select a book to edit it, or fill the form to add a new one."), BorderLayout.WEST);
        JLabel legend = new JLabel("Red rows = " + Book.LOW_STOCK_LEVEL + " or fewer copies left");
        legend.setForeground(Theme.DANGER);
        head.add(legend, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setDefaultRenderer(Object.class, new StockRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(new StockRenderer(SwingConstants.RIGHT));
        table.getColumnModel().getColumn(5).setCellRenderer(new StockRenderer(SwingConstants.RIGHT));
        int[] widths = {55, 230, 95, 70, 80, 55};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) loadForm(books.get(table.getSelectedRow()));
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
    }

    private JPanel buildForm() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(18, 20, 18, 20)));
        card.setPreferredSize(new Dimension(390, 0));

        formTitle.setFont(Theme.serif(Font.BOLD, 18));
        card.add(formTitle, BorderLayout.NORTH);

        // photo + fields
        for (JTextField f : new JTextField[]{titleField, authorField, descField, priceField, stockField}) Theme.styleField(f);
        preview.setPreferredSize(new Dimension(110, 150));
        preview.setOpaque(true);
        preview.setBackground(Theme.SOFT);
        preview.setForeground(Theme.ACCENT);
        preview.setBorder(new LineBorder(Theme.BORDER));
        StyledButton choose = new StyledButton("Choose photo...", StyledButton.Kind.NEUTRAL);
        choose.setFont(Theme.font(Font.PLAIN, 12));
        choose.addActionListener(e -> choosePhoto());
        JPanel photo = new JPanel(new BorderLayout(0, 6));
        photo.setOpaque(false);
        photo.add(preview, BorderLayout.NORTH);
        photo.add(choose, BorderLayout.CENTER);

        JPanel selects = new JPanel(new GridBagLayout());
        selects.setOpaque(false);
        int r = addRow(selects, 0, "Category", categoryBox);
        addRow(selects, r, "Format (E-Books are 20% off)", formatBox);
        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.add(photo, BorderLayout.WEST);
        top.add(selects, BorderLayout.CENTER);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        int row = 0;
        row = addRow(fields, row, "Title", titleField);
        row = addRow(fields, row, "Author", authorField);
        row = addRow(fields, row, "Description", descField);
        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);
        pair.add(labeled("Price", priceField));
        pair.add(labeled("Stock", stockField));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = row * 2; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 0, 0, 0);
        fields.add(pair, c);

        JPanel middle = new JPanel(new BorderLayout(0, 10));
        middle.setOpaque(false);
        middle.add(top, BorderLayout.NORTH);
        middle.add(fields, BorderLayout.CENTER);
        card.add(middle, BorderLayout.CENTER);

        StyledButton save = new StyledButton("Save", StyledButton.Kind.PRIMARY);
        StyledButton fresh = new StyledButton("New book", StyledButton.Kind.NEUTRAL);
        save.addActionListener(e -> save());
        fresh.addActionListener(e -> clearForm());
        delete.addActionListener(e -> deleteBook());
        delete.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(fresh);
        buttons.add(delete);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.PLAIN, 12));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private int addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.gridy = row * 2;
        c.insets = new Insets(row == 0 ? 0 : 8, 0, 3, 0);
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.PLAIN, 12));
        form.add(l, c);
        c.gridy = row * 2 + 1;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(field, c);
        return row + 1;
    }

    @Override
    public void onShow() {
        reload();
        clearForm();
    }

    private void reload() {
        model.setRowCount(0);
        try {
            books = dao.search("", "All");
            for (Book b : books) {
                model.addRow(new Object[]{b.getCode(), b.getTitle(), b.getCategory(), b.getFormat(),
                        String.format("%,.2f", b.getPrice()), b.getStock()});
            }
        } catch (SQLException e) {
            error(e);
        }
    }

    private void loadForm(Book b) {
        editing = b;
        chosenFile = null;
        formTitle.setText("Edit book  (" + b.getCode() + ")");
        categoryBox.setSelectedItem(b.getCategory());
        formatBox.setSelectedItem(b.getFormat());
        titleField.setText(b.getTitle());
        authorField.setText(b.getAuthor());
        descField.setText(b.getDescription());
        priceField.setText(String.valueOf(b.getPrice()));
        stockField.setText(String.valueOf(b.getStock()));
        currentPath = b.getImagePath() == null ? "" : b.getImagePath();
        showPreview(currentPath);
        delete.setEnabled(true);
    }

    private void clearForm() {
        editing = null;
        chosenFile = null;
        currentPath = "";
        table.clearSelection();
        formTitle.setText("Add a new book");
        categoryBox.setSelectedIndex(0);
        formatBox.setSelectedIndex(0);
        for (JTextField f : new JTextField[]{titleField, authorField, descField, priceField}) f.setText("");
        stockField.setText("100");
        preview.setIcon(null);
        preview.setText("No photo");
        delete.setEnabled(false);
    }

    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            chosenFile = fc.getSelectedFile();
            showPreview(chosenFile.getPath());
        }
    }

    private void showPreview(String path) {
        ImageIcon icon = ImageUtil.fromPath(path, 110, 150);
        if (icon != null) { preview.setText(""); preview.setIcon(icon); }
        else { preview.setIcon(null); preview.setText("No photo"); }
    }

    private void save() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { warn("Title is required."); return; }
        double price;
        int stock;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
            if (price < 0 || stock < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            warn("Price must be a number and stock a whole number (not negative).");
            return;
        }
        String path = currentPath;
        if (chosenFile != null) {
            try { path = ImageUtil.importImage(chosenFile); }
            catch (IOException e) { warn("Could not copy the photo: " + e.getMessage()); return; }
        }
        Book b = Book.create((String) formatBox.getSelectedItem(),
                editing == null ? 0 : editing.getId(), editing == null ? "" : editing.getCode(),
                (String) categoryBox.getSelectedItem(), title, authorField.getText().trim(),
                descField.getText().trim(), price, stock, path);
        try {
            if (editing == null) dao.add(b); else dao.update(b);
        } catch (SQLException e) {
            error(e);
            return;
        }
        reload();
        clearForm();
        JOptionPane.showMessageDialog(this, "Book saved.");
    }

    private void deleteBook() {
        if (editing == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete \"" + editing.getTitle() + "\"?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(editing.getId()); } catch (SQLException e) { error(e); return; }
        reload();
        clearForm();
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg); }
    private void error(Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }

    /** Paints a row red when the book is low on stock (column 5 holds the stock). */
    private static class StockRenderer extends DefaultTableCellRenderer {
        private final int align;
        StockRenderer(int align) { this.align = align; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setHorizontalAlignment(align);
            int stock = Integer.parseInt(String.valueOf(t.getValueAt(row, 5)));
            boolean low = stock <= Book.LOW_STOCK_LEVEL;
            c.setForeground(low ? Theme.DANGER : Theme.TEXT);
            if (!sel) c.setBackground(low ? new Color(0xFDECEA) : Color.WHITE);
            return c;
        }
    }
}

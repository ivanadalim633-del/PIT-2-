import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class LibrarySystem extends JFrame {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Title", "Author", "Status", "Borrower"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField titleField = new JTextField(14);
    private final JTextField authorField = new JTextField(12);
    private final JTextField searchField = new JTextField(20);

    public LibrarySystem() {
        super("Library Book Borrowing System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 420);
        setLocationRelativeTo(null);
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel addPanel = new JPanel();
        addPanel.add(new JLabel("Title:"));
        addPanel.add(titleField);
        addPanel.add(new JLabel("Author:"));
        addPanel.add(authorField);
        addPanel.add(button("Add Book", this::addBook));

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(button("Go", this::search));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(addPanel);
        top.add(searchPanel);

        JPanel bottom = new JPanel();
        bottom.add(button("Borrow", this::borrowBook));
        bottom.add(button("Return", this::returnBook));
        bottom.add(button("Delete", this::deleteBook));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Sample data
        model.addRow(new Object[]{"Noli Me Tangere", "Jose Rizal", "Available", ""});
        model.addRow(new Object[]{"El Filibusterismo", "Jose Rizal", "Available", ""});
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        if (title.isEmpty() || author.isEmpty()) {
            message("Please enter both title and author.");
            return;
        }
        model.addRow(new Object[]{title, author, "Available", ""});
        titleField.setText("");
        authorField.setText("");
    }

    private void search() {
        String text = searchField.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
    }

    private int selectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            message("Select a book first.");
            return -1;
        }
        return table.convertRowIndexToModel(row);
    }

    private void borrowBook() {
        int row = selectedRow();
        if (row < 0) return;
        if (model.getValueAt(row, 2).equals("Borrowed")) {
            message("That book is already borrowed.");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Borrower's name:");
        if (name == null || name.trim().isEmpty()) return;
        model.setValueAt("Borrowed", row, 2);
        model.setValueAt(name.trim(), row, 3);
    }

    private void returnBook() {
        int row = selectedRow();
        if (row < 0) return;
        if (model.getValueAt(row, 2).equals("Available")) {
            message("That book is not borrowed.");
            return;
        }
        model.setValueAt("Available", row, 2);
        model.setValueAt("", row, 3);
    }

    private void deleteBook() {
        int row = selectedRow();
        if (row < 0) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete this book?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) model.removeRow(row);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibrarySystem().setVisible(true));
    }
}

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.mysql.jdbc.*;

public class Main extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField titleTxt, authorTxt, yearTxt;
    private JButton addBtn, updateBtn, deleteBtn;

    public Main() {
        setTitle("Księgarnia");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        tableModel = new DefaultTableModel(new String[] { "ID", "Tytuł", "Autor", "Rok Wydania" }, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Tytuł:"));
        titleTxt = new JTextField();
        formPanel.add(titleTxt);

        formPanel.add(new JLabel("Autor:"));
        authorTxt = new JTextField();
        formPanel.add(authorTxt);

        formPanel.add(new JLabel("Rok Wydania:"));
        yearTxt = new JTextField();
        formPanel.add(yearTxt);

        addBtn = new JButton("Dodaj");
        updateBtn = new JButton("Aktualizuj");
        deleteBtn = new JButton("Usuń");

        formPanel.add(addBtn);
        formPanel.add(updateBtn);
        formPanel.add(deleteBtn);

        panel.add(formPanel, BorderLayout.SOUTH);

        add(panel);

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBook();
            }
        });

        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateBook();
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteBook();
            }
        });

        loadBooksFromDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/ksiazki", "root", "");
    }

    private void addBook() {
        String title = titleTxt.getText();
        String author = authorTxt.getText();
        String year = yearTxt.getText();

        try (Connection conn = getConnection()) {
            String query = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, title);
                ps.setString(2, author);
                ps.setString(3, year);
                ps.executeUpdate();
            }
            loadBooksFromDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int bookId = (int) table.getValueAt(selectedRow, 0);
            String title = titleTxt.getText();
            String author = authorTxt.getText();
            String year = yearTxt.getText();

            try (Connection conn = getConnection()) {
                String query = "UPDATE ksiazki SET tytul = ?, autor = ?, rok_wydania = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setString(1, title);
                    ps.setString(2, author);
                    ps.setString(3, year);
                    ps.setInt(4, bookId);
                    ps.executeUpdate();
                }
                loadBooksFromDatabase();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int bookId = (int) table.getValueAt(selectedRow, 0);

            try (Connection conn = getConnection()) {
                String query = "DELETE FROM ksiazki WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                loadBooksFromDatabase();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadBooksFromDatabase() {
        try (Connection conn = getConnection()) {
            String query = "SELECT * FROM ksiazki";
            try (PreparedStatement ps = conn.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                tableModel.setRowCount(0);

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String title = rs.getString("tytul");
                    String author = rs.getString("autor");
                    String year = rs.getString("rok_wydania");
                    tableModel.addRow(new Object[] { id, title, author, year });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Main().setVisible(true);
            }
        });
    }
}

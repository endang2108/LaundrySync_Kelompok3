package view;

import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LayananView extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnNonaktif;
    private JButton btnRefresh;

    private JTextField txtCari;

    private final Color blue = new Color(37, 99, 235);
    private final Color navy = new Color(20, 45, 78);
    private final Color background = new Color(241, 245, 249);

    public LayananView() {

        setLayout(new BorderLayout(15, 15));
        setBackground(background);
        setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        // Panel bagian atas
        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setOpaque(false);

        JLabel description = new JLabel(
            "Kelola jenis layanan dan tarif laundry."
        );

        description.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        description.setForeground(navy);

        topPanel.add(description, BorderLayout.NORTH);

        // Panel tombol
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttonPanel.setOpaque(false);

        btnTambah = createButton("Tambah Layanan", blue);

        btnEdit = createButton(
            "Edit Layanan",
            new Color(245, 158, 11)
        );

        btnNonaktif = createButton(
            "Nonaktifkan",
            new Color(220, 38, 38)
        );

        btnRefresh = createButton(
            "Refresh",
            new Color(22, 163, 74)
        );

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnNonaktif);
        buttonPanel.add(btnRefresh);

        topPanel.add(buttonPanel, BorderLayout.CENTER);

        // Panel pencarian
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        searchPanel.setOpaque(false);

        txtCari = new JTextField(25);

        searchPanel.add(new JLabel("Cari Layanan:"));
        searchPanel.add(txtCari);

        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Kolom tabel
        String[] columns = {
            "ID",
            "Nama Layanan",
            "Tarif",
            "Satuan",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(35);
        table.getColumnModel().getColumn(2)
    .setCellRenderer(
        new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            protected void setValue(Object value) {

                if (value instanceof Number) {

                    NumberFormat rupiah =
                        NumberFormat.getCurrencyInstance(
                            Locale.forLanguageTag("id-ID")
                        );

                    rupiah.setMinimumFractionDigits(0);
                    rupiah.setMaximumFractionDigits(2);

                    setText(rupiah.format(value));

                } else {
                    super.setValue(value);
                }
            }
        }
    );
        table.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(navy);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "Manajemen Layanan Laundry"
        );

        footer.setForeground(Color.GRAY);

        add(footer, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setPreferredSize(
            new Dimension(135, 38)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    public JTable getTable() {
        return table;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JButton getBtnTambah() {
        return btnTambah;
    }

    public JButton getBtnEdit() {
        return btnEdit;
    }

    public JButton getBtnNonaktif() {
        return btnNonaktif;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JTextField getTxtCari() {
        return txtCari;
    }
}
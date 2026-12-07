package view;

import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TransaksiView extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JButton btnTambah;
    private JButton btnDetail;
    private JButton btnRefresh;

    private JTextField txtCari;

    private final Color blue = new Color(37, 99, 235);
    private final Color navy = new Color(20, 45, 78);
    private final Color background = new Color(241, 245, 249);

    public TransaksiView() {

        setLayout(new BorderLayout(15, 15));
        setBackground(background);

        setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        // Panel atas
        JPanel topPanel = new JPanel(
            new BorderLayout(10, 15)
        );

        topPanel.setOpaque(false);

        JLabel description = new JLabel(
            "Kelola transaksi dan biaya laundry pelanggan."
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

        btnTambah = createButton(
            "Transaksi Baru", blue
        );

        btnDetail = createButton(
            "Detail Transaksi",
            new Color(245, 158, 11)
        );

        btnRefresh = createButton(
            "Refresh",
            new Color(22, 163, 74)
        );

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnDetail);
        buttonPanel.add(btnRefresh);

        topPanel.add(buttonPanel, BorderLayout.CENTER);

        // Panel pencarian
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        searchPanel.setOpaque(false);

        txtCari = new JTextField(25);

        searchPanel.add(
            new JLabel("Cari Transaksi:")
        );

        searchPanel.add(txtCari);

        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Kolom tabel transaksi
        String[] columns = {
            "ID",
            "Kode Transaksi",
            "Pelanggan",
            "Layanan",
            "Berat (Kg)",
            "Tarif",
            "Total Biaya",
            "Tanggal"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(35);

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        table.getTableHeader().setBackground(navy);

        table.getTableHeader().setForeground(
            Color.WHITE
        );

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setFillsViewportHeight(true);

        table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        int[] widths = {
            50, 210, 150, 150,
            90, 110, 130, 170
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        // Format tarif dan total biaya Rupiah
        DefaultTableCellRenderer rupiahRenderer =
            new DefaultTableCellRenderer() {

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
            };

        table.getColumnModel().getColumn(5)
            .setCellRenderer(rupiahRenderer);

        table.getColumnModel().getColumn(6)
            .setCellRenderer(rupiahRenderer);

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "Manajemen Transaksi Laundry"
        );

        footer.setForeground(Color.GRAY);

        add(footer, BorderLayout.SOUTH);
    }

    private JButton createButton(
        String text, Color color
    ) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setPreferredSize(
            new Dimension(145, 38)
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

    public JButton getBtnDetail() {
        return btnDetail;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JTextField getTxtCari() {
        return txtCari;
    }
}
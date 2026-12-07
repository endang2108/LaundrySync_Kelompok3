package controller;

import api.ApiClient;
import model.Transaksi;
import view.TransaksiView;

import com.google.gson.Gson;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.util.regex.Pattern;
import java.text.NumberFormat;
import java.util.Locale;

import model.Pelanggan;
import model.Layanan;
import com.google.gson.JsonObject;
import java.awt.GridLayout;

public class TransaksiController {

    private final TransaksiView view;
    private final Gson gson = new Gson();

    private TableRowSorter<DefaultTableModel> sorter;

    private boolean busy = false;
    private boolean pendingRefresh = false;

    public TransaksiController(TransaksiView view) {

        this.view = view;

        view.getBtnRefresh().addActionListener(
            e -> loadData()
        );

        view.getBtnDetail().addActionListener(
            e -> detailTransaksi()
        );

        // Diaktifkan pada tahap form transaksi
        view.getBtnTambah().addActionListener(
    e -> tambahTransaksi()
);

        setupSearch();
        loadData();
    }

    // Mengambil daftar transaksi dari REST API
    public void loadData() {

    if (busy) {
        pendingRefresh = true;
        return;
    }

    setBusy(true);

        new SwingWorker<Transaksi[], Void>() {

            @Override
            protected Transaksi[] doInBackground()
                    throws Exception {

                String json = ApiClient.get(
                    "transaksi.php"
                );

                return gson.fromJson(
                    json, Transaksi[].class
                );
            }

            @Override
            protected void done() {

                try {

                    Transaksi[] daftar = get();

                    view.getTableModel().setRowCount(0);

                    for (Transaksi t : daftar) {

                        view.getTableModel().addRow(
                            new Object[] {
                                t.getIdTransaksi(),
                                t.getKodeTransaksi(),
                                t.getNamaPelanggan(),
                                t.getNamaLayanan(),
                                t.getBerat(),
                                t.getTarif(),
                                t.getTotalBiaya(),
                                t.getTanggal()
                            }
                        );
                    }

                } catch (Exception e) {

                    tampilkanError(e);

                } finally {

                    setBusy(false);
                }
            }

        }.execute();
    }

    // Menampilkan detail transaksi
    private void tambahTransaksi() {

    if (busy) {
        return;
    }

    setBusy(true);

    new SwingWorker<Object[], Void>() {

        @Override
        protected Object[] doInBackground()
                throws Exception {

            Pelanggan[] pelanggan = gson.fromJson(
                ApiClient.get("pelanggan.php"),
                Pelanggan[].class
            );

            Layanan[] layanan = gson.fromJson(
                ApiClient.get("layanan.php"),
                Layanan[].class
            );

            return new Object[]{pelanggan, layanan};
        }

        @Override
        protected void done() {
            JsonObject dataTransaksi = null;
            try {
                Object[] data = get();
                dataTransaksi = tampilkanForm(
                    (Pelanggan[]) data[0],
                    (Layanan[]) data[1]
                );
            } catch (Exception e) {
                tampilkanError(e);
            } finally {
                if (dataTransaksi != null) {
                    simpanTransaksi(dataTransaksi);
                } else {
                    setBusy(false);
                }
            }
        }

    }.execute();
}

private JsonObject tampilkanForm(
    Pelanggan[] pelanggan,
    Layanan[] layanan
) {

    JComboBox<Pelanggan> cmbPelanggan =
        new JComboBox<>(pelanggan);

    JComboBox<Layanan> cmbLayanan =
        new JComboBox<>();

    // Hanya menampilkan layanan aktif
    for (Layanan l : layanan) {

        if ("Aktif".equalsIgnoreCase(l.getStatus())
                && l.getTarif() > 0
                && "Kg".equalsIgnoreCase(l.getSatuan())) {

            cmbLayanan.addItem(l);
        }
    }

    JTextField txtBerat = new JTextField();

    JTextField txtTarif = new JTextField();
    txtTarif.setEditable(false);

    JTextField txtTotal = new JTextField();
    txtTotal.setEditable(false);

    Runnable hitungTotal = () -> {

        Layanan pilihan =
            (Layanan) cmbLayanan.getSelectedItem();

        if (pilihan == null) {

            txtTarif.setText("Rp0");
            txtTotal.setText("Rp0");
            return;
        }

        txtTarif.setText(
            formatRupiah(pilihan.getTarif())
        );

        try {

            double berat = Double.parseDouble(
                txtBerat.getText().trim()
            );

            berat = Math.round(berat * 100.0) / 100.0;

            if (Double.isFinite(berat) && berat > 0) {

                double total =
                    berat * pilihan.getTarif();

                txtTotal.setText(formatRupiah(total));

            } else {

                txtTotal.setText("Rp0");
            }

        } catch (NumberFormatException e) {

            txtTotal.setText("Rp0");
        }
    };

    cmbLayanan.addActionListener(
        e -> hitungTotal.run()
    );

    txtBerat.getDocument().addDocumentListener(
        new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                hitungTotal.run();
            }

            public void removeUpdate(DocumentEvent e) {
                hitungTotal.run();
            }

            public void changedUpdate(DocumentEvent e) {
                hitungTotal.run();
            }
        }
    );

    JPanel panel = new JPanel(
        new GridLayout(6, 2, 10, 10)
    );

    panel.add(new JLabel("Pelanggan:"));
    panel.add(cmbPelanggan);

    panel.add(new JLabel("Jenis Layanan:"));
    panel.add(cmbLayanan);

    panel.add(new JLabel("Berat (Kg):"));
    panel.add(txtBerat);

    panel.add(new JLabel("Tarif per Kg:"));
    panel.add(txtTarif);

    panel.add(new JLabel("Total Biaya:"));
    panel.add(txtTotal);

    panel.add(new JLabel("Kode Transaksi:"));
    panel.add(new JLabel("Otomatis"));

    hitungTotal.run();

    while (true) {

        int pilihan = JOptionPane.showConfirmDialog(
            view,
            panel,
            "Transaksi Baru",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
        return null;
        }

        if (cmbPelanggan.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                view,
                "Belum ada pelanggan terdaftar!"
            );

            continue;
        }

        if (cmbLayanan.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                view,
                "Layanan aktif tidak tersedia!"
            );

            continue;
        }

        try {

            double berat = Double.parseDouble(
                txtBerat.getText().trim()
            );

            if (!Double.isFinite(berat)
                    || berat <= 0
                    || berat > 99999999.99) {

                throw new NumberFormatException();
            }

            berat = Math.round(berat * 100.0) / 100.0;

            if (berat <= 0) {
                throw new NumberFormatException();
            }

            Pelanggan p = (Pelanggan)
                cmbPelanggan.getSelectedItem();

            Layanan l = (Layanan)
                cmbLayanan.getSelectedItem();

            JsonObject data = new JsonObject();

            data.addProperty(
                "id_pelanggan", p.getIdPelanggan()
            );

            data.addProperty(
                "id_layanan", l.getIdLayanan()
            );

            data.addProperty("berat", berat);

            // Kembalikan data untuk proses penyimpanan
            return data;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                view,
                "Masukkan berat laundry yang valid!"
            );
        }
    }
}

private void simpanTransaksi(JsonObject data) {

    setBusy(true);

    new SwingWorker<String, Void>() {

        @Override
        protected String doInBackground()
                throws Exception {

            return ApiClient.post(
                "transaksi.php",
                gson.toJson(data)
            );
        }

        @Override
        protected void done() {
            try {
                JsonObject hasil = gson.fromJson(get(), JsonObject.class);
                if (hasil.has("success") && hasil.get("success").getAsBoolean()) {
                    pendingRefresh = true;
                    JOptionPane.showMessageDialog(view, "Transaksi berhasil ditambahkan!");
                } else {
                    String pesan = hasil.has("message")
                        ? hasil.get("message").getAsString()
                        : "Transaksi gagal disimpan!";
                    throw new Exception(pesan);
                }
            } catch (Exception e) {
                tampilkanError(e);
            } finally {
                setBusy(false);
            }
        }

    }.execute();
}
    private void detailTransaksi() {

        if (busy) {
            return;
        }

        int row = view.getTable().getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                view,
                "Pilih transaksi terlebih dahulu!"
            );

            return;
        }

        row = view.getTable()
            .convertRowIndexToModel(row);

        int id = Integer.parseInt(
            view.getTableModel()
                .getValueAt(row, 0).toString()
        );

        setBusy(true);

        new SwingWorker<Transaksi, Void>() {

            @Override
            protected Transaksi doInBackground()
                    throws Exception {

                String json = ApiClient.get(
                    "transaksi.php?id=" + id
                );

                return gson.fromJson(
                    json, Transaksi.class
                );
            }

            @Override
            protected void done() {

                try {

                    Transaksi t = get();

                    String detail =
                        "Kode Transaksi: "
                        + t.getKodeTransaksi()

                        + "\nPelanggan: "
                        + t.getNamaPelanggan()

                        + "\nLayanan: "
                        + t.getNamaLayanan()

                        + "\nBerat: "
                        + t.getBerat() + " Kg"

                        + "\nTarif: "
                        + formatRupiah(t.getTarif())

                        + "\nTotal Biaya: "
                        + formatRupiah(t.getTotalBiaya())

                        + "\nTanggal: "
                        + t.getTanggal();

                    JOptionPane.showMessageDialog(
                        view,
                        detail,
                        "Detail Transaksi",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception e) {

                    tampilkanError(e);

                } finally {

                    setBusy(false);
                }
            }

        }.execute();
    }

    // Pencarian transaksi
    private void setupSearch() {

        sorter = new TableRowSorter<>(
            view.getTableModel()
        );

        view.getTable().setRowSorter(sorter);

        view.getTxtCari().getDocument()
            .addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(
                        DocumentEvent e
                    ) {
                        cariData();
                    }

                    public void removeUpdate(
                        DocumentEvent e
                    ) {
                        cariData();
                    }

                    public void changedUpdate(
                        DocumentEvent e
                    ) {
                        cariData();
                    }
                }
            );
    }

    private void cariData() {

        String keyword =
            view.getTxtCari().getText().trim();

        sorter.setRowFilter(
            RowFilter.regexFilter(
                "(?i)" + Pattern.quote(keyword),
                1, 2
            )
        );
    }

    // Format Rupiah
    private String formatRupiah(double nilai) {

        NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("id-ID")
            );

        rupiah.setMinimumFractionDigits(0);
        rupiah.setMaximumFractionDigits(2);

        return rupiah.format(nilai);
    }

    private void setBusy(boolean status) {
        busy = status;
        view.getBtnTambah().setEnabled(!status);
        view.getBtnRefresh().setEnabled(!status);
        view.getBtnDetail().setEnabled(!status);

        if (!busy && pendingRefresh) {
            pendingRefresh = false;
            loadData();
        }
    }

    private void tampilkanError(Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        JOptionPane.showMessageDialog(
            view,
            penyebab.getMessage(),
            "Peringatan",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
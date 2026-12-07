package controller;

import api.ApiClient;
import model.Layanan;
import view.LayananView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.GridLayout;
import java.util.regex.Pattern;

public class LayananController {

    private final LayananView view;
    private final Gson gson = new Gson();

    private TableRowSorter<DefaultTableModel> sorter;

    private boolean busy = false;
    private boolean pendingRefresh = false;

    public LayananController(LayananView view) {

        this.view = view;

        view.getBtnTambah().addActionListener(
            e -> tambahLayanan()
        );

        view.getBtnEdit().addActionListener(
            e -> editLayanan()
        );

        view.getBtnNonaktif().addActionListener(
            e -> nonaktifLayanan()
        );

        view.getBtnRefresh().addActionListener(
            e -> loadData()
        );

        setupSearch();
        loadData();
    }

    public void loadData() {

    if (busy) {
        pendingRefresh = true;
        return;
    }

    setBusy(true);

    new SwingWorker<Layanan[], Void>() {

            @Override
            protected Layanan[] doInBackground()
                    throws Exception {

                String json = ApiClient.get("layanan.php");

                return gson.fromJson(
                    json, Layanan[].class
                );
            }

            @Override
            protected void done() {

                try {

                    Layanan[] daftar = get();

                    view.getTableModel().setRowCount(0);

                    for (Layanan layanan : daftar) {

                        view.getTableModel().addRow(
                            new Object[] {
                                layanan.getIdLayanan(),
                                layanan.getNamaLayanan(),
                                layanan.getTarif(),
                                layanan.getSatuan(),
                                layanan.getStatus()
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

    // Tambah layanan
    private void tambahLayanan() {

        tampilkanForm(
            0,
            "",
            "",
            false
        );
    }

    // Edit layanan
    private void editLayanan() {

        int row = view.getTable().getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                view,
                "Pilih layanan yang ingin diedit!"
            );

            return;
        }

        row = view.getTable().convertRowIndexToModel(row);

        DefaultTableModel model = view.getTableModel();

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String nama =
            model.getValueAt(row, 1).toString();

        String tarif =
            model.getValueAt(row, 2).toString();

        tampilkanForm(id, nama, tarif, true);
    }

    // Form tambah dan edit
    private void tampilkanForm(
        int id, String nama, String tarif, boolean edit
    ) {

        JTextField txtNama = new JTextField(nama);
        JTextField txtTarif = new JTextField(tarif);

        JComboBox<String> satuan =
            new JComboBox<>(new String[]{"Kg"});

        JPanel panel = new JPanel(
            new GridLayout(3, 2, 10, 10)
        );

        panel.add(new JLabel("Nama Layanan:"));
        panel.add(txtNama);

        panel.add(new JLabel("Tarif:"));
        panel.add(txtTarif);

        panel.add(new JLabel("Satuan:"));
        panel.add(satuan);

        int pilihan = JOptionPane.showConfirmDialog(
            view,
            panel,
            edit ? "Edit Layanan" : "Tambah Layanan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String namaBaru = txtNama.getText().trim();

            double tarifBaru = Double.parseDouble(
                txtTarif.getText().trim()
            );

            if (namaBaru.isEmpty()) {
                throw new Exception(
                    "Nama layanan tidak boleh kosong!"
                );
            }

            if (!Double.isFinite(tarifBaru)
                || tarifBaru <= 0) {

                throw new Exception(
                    "Tarif harus lebih besar dari 0!"
                );
            }

            JsonObject data = new JsonObject();

            data.addProperty("nama_layanan", namaBaru);
            data.addProperty("tarif", tarifBaru);
            data.addProperty("satuan", "Kg");

            if (edit) {
                data.addProperty("id_layanan", id);
            }

            kirimData(
                edit ? "PUT" : "POST",
                data,
                edit
                    ? "Layanan berhasil diperbarui!"
                    : "Layanan berhasil ditambahkan!"
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                view,
                "Tarif harus berupa angka!"
            );

        } catch (Exception e) {

            tampilkanError(e);
        }
    }

    // Nonaktifkan layanan
    private void nonaktifLayanan() {

        int row = view.getTable().getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                view,
                "Pilih layanan terlebih dahulu!"
            );

            return;
        }

        row = view.getTable().convertRowIndexToModel(row);

        String status = view.getTableModel()
            .getValueAt(row, 4).toString();

        if (status.equalsIgnoreCase("Nonaktif")) {

            JOptionPane.showMessageDialog(
                view,
                "Layanan sudah nonaktif!"
            );

            return;
        }

        int id = Integer.parseInt(
            view.getTableModel()
                .getValueAt(row, 0).toString()
        );

        int pilihan = JOptionPane.showConfirmDialog(
            view,
            "Yakin ingin menonaktifkan layanan?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        JsonObject data = new JsonObject();

        data.addProperty("id_layanan", id);

        kirimData(
            "DELETE",
            data,
            "Layanan berhasil dinonaktifkan!"
        );
    }

    // Mengirim data menggunakan SwingWorker
    private void kirimData(
        String method, JsonObject data, String pesan
    ) {

        setBusy(true);

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                String json = gson.toJson(data);

                switch (method) {

                    case "POST":
                        return ApiClient.post(
                            "layanan.php", json
                        );

                    case "PUT":
                        return ApiClient.put(
                            "layanan.php", json
                        );

                    case "DELETE":
                        return ApiClient.delete(
                            "layanan.php", json
                        );

                    default:
                        throw new Exception(
                            "Method tidak valid"
                        );
                }
            }

            @Override
            protected void done() {

                try {

                    String response = get();

                    JsonObject hasil = gson.fromJson(
                        response, JsonObject.class
                    );

                    if (hasil.has("success")
                        && hasil.get("success").getAsBoolean()) {

                           pendingRefresh = true;

    JOptionPane.showMessageDialog(
        view, pesan
    );

} else {

    throw new Exception(
        "Operasi gagal"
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

    // Pencarian layanan
    private void setupSearch() {

        sorter = new TableRowSorter<>(
            view.getTableModel()
        );

        view.getTable().setRowSorter(sorter);

        view.getTxtCari().getDocument()
            .addDocumentListener(new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    cariData();
                }

                public void removeUpdate(DocumentEvent e) {
                    cariData();
                }

                public void changedUpdate(DocumentEvent e) {
                    cariData();
                }
            });
    }

    private void cariData() {

        String keyword =
            view.getTxtCari().getText().trim();

        sorter.setRowFilter(
            RowFilter.regexFilter(
                "(?i)" + Pattern.quote(keyword), 1
            )
        );
    }

    private void setBusy(boolean busy) {

    this.busy = busy;

    view.getBtnTambah().setEnabled(!busy);
    view.getBtnEdit().setEnabled(!busy);
    view.getBtnNonaktif().setEnabled(!busy);
    view.getBtnRefresh().setEnabled(!busy);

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

    String pesan = penyebab.getMessage();

    try {

        JsonObject hasil = gson.fromJson(
            pesan, JsonObject.class
        );

        if (hasil != null && hasil.has("message")) {
            pesan = hasil.get("message").getAsString();
        }

    } catch (Exception ignored) {
        // Gunakan pesan asli jika bukan JSON
    }

    JOptionPane.showMessageDialog(
        view,
        pesan,
        "Peringatan",
        JOptionPane.ERROR_MESSAGE
    );
}
}
package ui;

import model.SukuCadang;
import service.ServisManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Mengelola stok suku cadang: melihat stok, menambah stok, dan mendaftarkan suku cadang baru. */
public class PanelSukuCadang extends PanelDasar {
    private static final int BATAS_MENIPIS = 2;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Harga", "Stok", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int b, int k) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final List<SukuCadang> tampil = new ArrayList<>();
    private final JSpinner tambahan = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JTextField kode = new JTextField(6);
    private final JTextField nama = new JTextField(16);
    private final JTextField harga = new JTextField(8);
    private final JSpinner stokAwal = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));

    public PanelSukuCadang(ServisManager manager, PanelUtama induk) {
        super(manager, induk);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel tambahStok = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tambahStok.setBorder(BorderFactory.createTitledBorder("Tambah stok (pilih baris pada tabel)"));
        tambahStok.add(new JLabel("Jumlah:"));
        tambahStok.add(tambahan);
        JButton btnStok = new JButton("Tambah Stok");
        btnStok.addActionListener(e -> jalankan(() -> {
            int baris = tabel.getSelectedRow();
            if (baris < 0) {
                throw new IllegalStateException("Pilih satu suku cadang pada tabel terlebih dahulu");
            }
            manager.tambahStok(tampil.get(baris).getKodeSukuCadang(), (Integer) tambahan.getValue());
        }));
        tambahStok.add(btnStok);

        JPanel baru = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baru.setBorder(BorderFactory.createTitledBorder("Suku cadang baru"));
        baru.add(new JLabel("Kode:"));
        baru.add(kode);
        baru.add(new JLabel("Nama:"));
        baru.add(nama);
        baru.add(new JLabel("Harga:"));
        baru.add(harga);
        baru.add(new JLabel("Stok:"));
        baru.add(stokAwal);
        JButton btnBaru = new JButton("Simpan");
        btnBaru.addActionListener(e -> jalankan(this::simpanBaru));
        baru.add(btnBaru);

        JPanel bawah = new JPanel(new GridLayout(2, 1, 4, 4));
        bawah.add(tambahStok);
        bawah.add(baru);
        add(bawah, BorderLayout.SOUTH);
    }

    private void simpanBaru() {
        double h;
        try {
            h = Double.parseDouble(harga.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka");
        }
        manager.tambahSukuCadang(new SukuCadang(kode.getText().trim(), nama.getText().trim(), h,
                (Integer) stokAwal.getValue()));
        kode.setText("");
        nama.setText("");
        harga.setText("");
        stokAwal.setValue(0);
    }

    @Override
    public void segarkan() {
        String terpilih = tabel.getSelectedRow() >= 0 ? tampil.get(tabel.getSelectedRow()).getKodeSukuCadang() : null;
        tampil.clear();
        model.setRowCount(0);
        for (SukuCadang s : manager.getDaftarSukuCadang()) {
            tampil.add(s);
            String ket = s.getStok() == 0 ? "HABIS" : s.getStok() <= BATAS_MENIPIS ? "Menipis" : "Tersedia";
            model.addRow(new Object[]{s.getKodeSukuCadang(), s.getNamaSukuCadang(),
                Format.rupiah(s.getHarga()), s.getStok(), ket});
            if (s.getKodeSukuCadang().equals(terpilih)) {
                tabel.setRowSelectionInterval(tampil.size() - 1, tampil.size() - 1);
            }
        }
    }
}

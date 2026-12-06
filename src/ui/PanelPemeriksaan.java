package ui;

import model.ItemPenggunaan;
import model.StatusServis;
import model.SukuCadang;
import model.TiketServis;
import service.ServisManager;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** UC-02: teknisi mengisi diagnosis, memilih suku cadang, dan melihat estimasi biaya. */
public class PanelPemeriksaan extends PanelDasar {
    private final JComboBox<TiketServis> pilihTiket = new JComboBox<>();
    private final JLabel ringkasan = new JLabel(" ");
    private final JTextField diagnosis = new JTextField(30);
    private final JComboBox<SukuCadang> pilihSuku = new JComboBox<>();
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel modelItem = new DefaultTableModel(
            new String[]{"Kode", "Suku cadang", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int b, int k) {
            return false;
        }
    };
    private final JLabel biayaJasa = new JLabel();
    private final JLabel totalSuku = new JLabel();
    private final JLabel estimasi = new JLabel();
    private boolean menyegarkan = false;

    public PanelPemeriksaan(ServisManager manager, PanelUtama induk) {
        super(manager, induk);

        pilihTiket.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                if (v instanceof TiketServis) {
                    TiketServis t = (TiketServis) v;
                    v = t.getNoTiket() + " - " + t.getPerangkat() + " [" + t.getStatus() + "]";
                }
                return super.getListCellRendererComponent(l, v, i, s, f);
            }
        });
        pilihTiket.addActionListener(e -> { if (!menyegarkan) { tampilkan(); } });

        JPanel atas = new JPanel(new BorderLayout(4, 4));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris1.add(new JLabel("Tiket:"));
        baris1.add(pilihTiket);
        atas.add(baris1, BorderLayout.NORTH);
        atas.add(ringkasan, BorderLayout.CENTER);

        JPanel diag = new JPanel(new FlowLayout(FlowLayout.LEFT));
        diag.setBorder(BorderFactory.createTitledBorder("1. Hasil pemeriksaan"));
        diag.add(new JLabel("Diagnosis:"));
        diag.add(diagnosis);
        JButton simpanDiagnosis = new JButton("Simpan Diagnosis");
        simpanDiagnosis.addActionListener(e -> jalankan(() -> manager.periksaPerangkat(tiket(), diagnosis.getText())));
        diag.add(simpanDiagnosis);

        JPanel suku = new JPanel(new FlowLayout(FlowLayout.LEFT));
        suku.setBorder(BorderFactory.createTitledBorder("2. Suku cadang yang dibutuhkan"));
        suku.add(pilihSuku);
        suku.add(new JLabel("Jumlah:"));
        suku.add(jumlah);
        JButton tambah = new JButton("Tambah Suku Cadang");
        tambah.addActionListener(e -> jalankan(() -> manager.pakaiSukuCadang(tiket(),
                ((SukuCadang) pilihSuku.getSelectedItem()).getKodeSukuCadang(), (Integer) jumlah.getValue())));
        suku.add(tambah);
        JButton tanpaSuku = new JButton("Ajukan Estimasi (tanpa suku cadang)");
        tanpaSuku.addActionListener(e -> jalankan(() -> manager.ajukanEstimasi(tiket())));
        suku.add(tanpaSuku);

        JPanel langkah = new JPanel(new GridLayout(2, 1, 4, 4));
        langkah.add(diag);
        langkah.add(suku);
        JPanel utara = new JPanel(new BorderLayout(4, 4));
        utara.add(atas, BorderLayout.NORTH);
        utara.add(langkah, BorderLayout.CENTER);
        add(utara, BorderLayout.NORTH);

        JTable tabel = new JTable(modelItem);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel ringkas = new JPanel(new GridLayout(3, 1));
        ringkas.setBorder(BorderFactory.createTitledBorder("3. Ringkasan estimasi biaya"));
        estimasi.setFont(estimasi.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        ringkas.add(biayaJasa);
        ringkas.add(totalSuku);
        ringkas.add(estimasi);
        add(ringkas, BorderLayout.SOUTH);
    }

    private TiketServis tiket() {
        TiketServis t = (TiketServis) pilihTiket.getSelectedItem();
        if (t == null) {
            throw new IllegalStateException("Belum ada tiket yang dipilih");
        }
        return t;
    }

    private void tampilkan() {
        TiketServis t = (TiketServis) pilihTiket.getSelectedItem();
        modelItem.setRowCount(0);
        if (t == null) {
            ringkasan.setText("Tidak ada tiket yang perlu diperiksa.");
            biayaJasa.setText("Biaya jasa: -");
            totalSuku.setText("Total suku cadang: -");
            estimasi.setText("Estimasi biaya: -");
            return;
        }
        ringkasan.setText("<html>Perangkat: <b>" + t.getPerangkat() + "</b> &nbsp; Teknisi: <b>"
                + (t.getTeknisi() == null ? "(antre)" : t.getTeknisi().getNama())
                + "</b> &nbsp; Status: <b>" + t.getStatus() + "</b><br>Keluhan: " + t.getKeluhan()
                + (t.getHasil() == null ? "" : "<br>Diagnosis: " + t.getHasil().getDiagnosis()) + "</html>");
        for (ItemPenggunaan item : t.getDaftarItem()) {
            SukuCadang s = item.getSukuCadang();
            modelItem.addRow(new Object[]{s.getKodeSukuCadang(), s.getNamaSukuCadang(),
                Format.rupiah(s.getHarga()), item.getJumlah(), Format.rupiah(item.hitungSubtotal())});
        }
        biayaJasa.setText("Biaya jasa (" + t.getPerangkat().getJenis() + "): " + Format.rupiah(t.hitungBiayaJasa()));
        totalSuku.setText("Total suku cadang: " + Format.rupiah(t.hitungTotalSukuCadang()));
        estimasi.setText("Estimasi biaya: " + Format.rupiah(t.hitungBiayaJasa() + t.hitungTotalSukuCadang()));
    }

    @Override
    public void segarkan() {
        menyegarkan = true;
        TiketServis lama = (TiketServis) pilihTiket.getSelectedItem();
        DefaultComboBoxModel<TiketServis> m = new DefaultComboBoxModel<>();
        for (TiketServis t : manager.getDaftarTiket()) {
            StatusServis s = t.getStatus();
            if (s == StatusServis.DITERIMA || s == StatusServis.DIPERIKSA
                    || s == StatusServis.MENUNGGU_SUKU_CADANG || s == StatusServis.MENUNGGU_PERSETUJUAN) {
                m.addElement(t);
            }
        }
        pilihTiket.setModel(m);
        if (lama != null && m.getIndexOf(lama) >= 0) {
            pilihTiket.setSelectedItem(lama);
        }
        DefaultComboBoxModel<SukuCadang> ms = new DefaultComboBoxModel<>();
        for (SukuCadang s : manager.getDaftarSukuCadang()) {
            ms.addElement(s);
        }
        pilihSuku.setModel(ms);
        pilihSuku.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                if (v instanceof SukuCadang) {
                    SukuCadang sc = (SukuCadang) v;
                    v = sc.getKodeSukuCadang() + " - " + sc.getNamaSukuCadang() + " ("
                            + Format.rupiah(sc.getHarga()) + ", stok " + sc.getStok() + ")";
                }
                return super.getListCellRendererComponent(l, v, i, s, f);
            }
        });
        menyegarkan = false;
        tampilkan();
    }
}

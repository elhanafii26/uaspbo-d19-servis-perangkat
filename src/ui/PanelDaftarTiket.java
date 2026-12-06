package ui;

import model.Garansi;
import model.Pelanggan;
import model.StatusServis;
import model.Teknisi;
import model.TiketServis;
import service.ServisManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Layar utama: daftar semua tiket, pencarian, dan aksi alur status. */
public class PanelDaftarTiket extends PanelDasar {
    private static final String SEMUA = "Semua status";
    private static final String[] KOLOM = {"No Tiket", "Tanggal", "Pelanggan", "Perangkat", "Keluhan",
        "Teknisi", "Status", "Estimasi"};

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextField cari = new JTextField(12);
    private final JComboBox<Object> filter = new JComboBox<>();
    private final JLabel beban = new JLabel(" ");
    private final List<TiketServis> tampil = new ArrayList<>();
    private boolean menyegarkan = false;

    public PanelDaftarTiket(ServisManager manager, PanelUtama induk) {
        super(manager, induk);

        filter.addItem(SEMUA);
        for (StatusServis s : StatusServis.values()) {
            filter.addItem(s);
        }
        JButton btnCari = new JButton("Cari / Muat ulang");
        btnCari.addActionListener(e -> segarkan());
        filter.addActionListener(e -> { if (!menyegarkan) { segarkan(); } });
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        atas.add(new JLabel("No Tiket:"));
        atas.add(cari);
        atas.add(new JLabel("Status:"));
        atas.add(filter);
        atas.add(btnCari);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        int[] lebar = {70, 90, 110, 170, 230, 120, 170, 100};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabel.getColumnModel().getColumn(6).setCellRenderer(new RendererStatus());
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(4, 4));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        aksi.add(tombol("Setujui Estimasi", () -> setuju(true)));
        aksi.add(tombol("Tolak Estimasi", () -> setuju(false)));
        aksi.add(tombol("Selesaikan Perbaikan", () -> manager.selesaikanPerbaikan(dipilih())));
        aksi.add(tombol("Bayar", this::bayar));
        aksi.add(tombol("Terbitkan Garansi", () -> manager.terbitkanGaransi(dipilih())));
        aksi.add(tombol("Perangkat Diambil", () -> manager.ambilPerangkat(dipilih())));
        aksi.add(tombol("Batalkan", this::batalkan));
        bawah.add(aksi, BorderLayout.CENTER);
        beban.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        bawah.add(beban, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);
    }

    private JButton tombol(String teks, Aksi aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> jalankan(aksi));
        return b;
    }

    private TiketServis dipilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalStateException("Pilih satu tiket pada tabel terlebih dahulu");
        }
        return tampil.get(baris);
    }

    private void setuju(boolean ya) {
        TiketServis t = dipilih();
        if (!ya) {
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Menolak estimasi akan membatalkan tiket " + t.getNoTiket() + ". Lanjutkan?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }
        manager.setujuiEstimasi(t, ya);
    }

    private void bayar() {
        TiketServis t = dipilih();
        Object metode = JOptionPane.showInputDialog(this,
                "Total " + Format.rupiah(t.getEstimasiBiaya()) + "\nMetode pembayaran:", "Pembayaran",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Tunai", "Transfer", "QRIS"}, "Tunai");
        if (metode != null) {
            manager.bayar(t, metode.toString());
        }
    }

    private void batalkan() {
        TiketServis t = dipilih();
        int jawab = JOptionPane.showConfirmDialog(this, "Batalkan tiket " + t.getNoTiket() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            manager.batalkanTiket(t);
        }
    }

    @Override
    public void segarkan() {
        menyegarkan = true;
        String kataCari = cari.getText().trim().toLowerCase();
        Object status = filter.getSelectedItem();
        String terpilih = tabel.getSelectedRow() >= 0 ? tampil.get(tabel.getSelectedRow()).getNoTiket() : null;
        tampil.clear();
        model.setRowCount(0);
        for (TiketServis t : manager.getDaftarTiket()) {
            if (!kataCari.isEmpty() && !t.getNoTiket().toLowerCase().contains(kataCari)) {
                continue;
            }
            if (status instanceof StatusServis && t.getStatus() != status) {
                continue;
            }
            Pelanggan pemilik = manager.cariPemilik(t.getPerangkat());
            tampil.add(t);
            model.addRow(new Object[]{t.getNoTiket(), t.getTanggalMasuk(),
                pemilik == null ? "-" : pemilik.getNama(), t.getPerangkat(), t.getKeluhan(),
                t.getTeknisi() == null ? "(antre)" : t.getTeknisi().getNama(),
                t.getStatus(), Format.rupiah(t.getEstimasiBiaya())});
            if (t.getNoTiket().equals(terpilih)) {
                tabel.setRowSelectionInterval(tampil.size() - 1, tampil.size() - 1);
            }
        }
        StringBuilder sb = new StringBuilder("Beban teknisi: ");
        for (Teknisi k : manager.getDaftarTeknisi()) {
            sb.append(k.getNama()).append(" ").append(k.getJumlahServisAktif()).append("/3   ");
        }
        beban.setText(sb.toString());
        menyegarkan = false;
    }

    /** Memberi warna pada kolom status. */
    private static class RendererStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus,
                                                        int baris, int kolom) {
            Component c = super.getTableCellRendererComponent(t, v, sel, fokus, baris, kolom);
            if (!sel && v instanceof StatusServis) {
                switch ((StatusServis) v) {
                    case SELESAI: case DIAMBIL: c.setForeground(new Color(0x1B7F3B)); break;
                    case DIBATALKAN: c.setForeground(new Color(0xB3261E)); break;
                    case MENUNGGU_PERSETUJUAN: case MENUNGGU_SUKU_CADANG: c.setForeground(new Color(0xB26A00)); break;
                    default: c.setForeground(new Color(0x1A5FB4));
                }
            }
            return c;
        }
    }
}

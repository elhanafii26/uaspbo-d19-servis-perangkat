package ui;

import model.Laptop;
import model.Pelanggan;
import model.Perangkat;
import model.Smartphone;
import model.Televisi;
import model.TiketServis;
import service.ServisManager;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** UC-01: form penerimaan servis (pelanggan, perangkat, keluhan). */
public class PanelServisBaru extends PanelDasar {
    private static final String PELANGGAN_BARU = "(Pelanggan baru)";

    private final JComboBox<Object> pilihPelanggan = new JComboBox<>();
    private final JTextField nama = new JTextField(20);
    private final JTextField telepon = new JTextField(20);
    private final JTextField alamat = new JTextField(20);
    private final JComboBox<String> jenis = new JComboBox<>(new String[]{"Laptop", "Smartphone", "Televisi"});
    private final JTextField merk = new JTextField(20);
    private final JTextField modelPerangkat = new JTextField(20);
    private final JTextField nomorSeri = new JTextField(20);
    private final JLabel label1 = new JLabel();
    private final JLabel label2 = new JLabel();
    private final JTextField ekstra1 = new JTextField(20);
    private final JTextField ekstra2 = new JTextField(20);
    private final JTextArea keluhan = new JTextArea(4, 20);
    private boolean menyegarkan = false;

    public PanelServisBaru(ServisManager manager, PanelUtama induk) {
        super(manager, induk);
        JPanel form = new JPanel(new GridBagLayout());
        int baris = 0;
        baris = judul(form, "Data pelanggan", baris);
        baris = baris(form, "Pelanggan", pilihPelanggan, baris);
        baris = baris(form, "Nama", nama, baris);
        baris = baris(form, "No. telepon", telepon, baris);
        baris = baris(form, "Alamat", alamat, baris);
        baris = judul(form, "Data perangkat", baris);
        baris = baris(form, "Jenis", jenis, baris);
        baris = baris(form, "Merk", merk, baris);
        baris = baris(form, "Model", modelPerangkat, baris);
        baris = baris(form, "Nomor seri", nomorSeri, baris);
        baris = baris(form, label1, ekstra1, baris);
        baris = baris(form, label2, ekstra2, baris);
        baris = judul(form, "Keluhan", baris);
        baris(form, "Keluhan kerusakan", new JScrollPane(keluhan), baris);

        pilihPelanggan.addActionListener(e -> { if (!menyegarkan) { isiPelanggan(); } });
        jenis.addActionListener(e -> aturLabel());

        JButton simpan = new JButton("Simpan & Buat Tiket");
        simpan.addActionListener(e -> jalankan(this::simpan));
        JButton bersih = new JButton("Kosongkan Form");
        bersih.addActionListener(e -> kosongkan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(simpan);
        tombol.add(bersih);

        add(form, BorderLayout.NORTH);
        add(tombol, BorderLayout.CENTER);
        aturLabel();
    }

    private int judul(JPanel p, String teks, int baris) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = baris; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 4, 4, 4);
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        p.add(l, c);
        return baris + 1;
    }

    private int baris(JPanel p, String teks, java.awt.Component isi, int baris) {
        return baris(p, new JLabel(teks), isi, baris);
    }

    private int baris(JPanel p, JLabel label, java.awt.Component isi, int baris) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = baris; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(3, 4, 3, 12);
        p.add(label, c);
        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = baris; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 4, 3, 4);
        p.add(isi, c);
        return baris + 1;
    }

    private void aturLabel() {
        switch ((String) jenis.getSelectedItem()) {
            case "Laptop": label1.setText("Ukuran layar (inci)"); label2.setText("Tipe prosesor"); break;
            case "Smartphone": label1.setText("Sistem operasi"); label2.setText("Kapasitas baterai (mAh)"); break;
            default: label1.setText("Ukuran layar (inci)"); label2.setText("Jenis panel");
        }
    }

    private void isiPelanggan() {
        Object p = pilihPelanggan.getSelectedItem();
        boolean baru = !(p instanceof Pelanggan);
        nama.setEditable(baru);
        telepon.setEditable(baru);
        alamat.setEditable(baru);
        if (p instanceof Pelanggan) {
            Pelanggan pl = (Pelanggan) p;
            nama.setText(pl.getNama());
            telepon.setText(pl.getNoTelepon());
            alamat.setText(pl.getAlamat());
        } else {
            nama.setText("");
            telepon.setText("");
            alamat.setText("");
        }
    }

    private void kosongkan() {
        pilihPelanggan.setSelectedIndex(0);
        isiPelanggan();
        merk.setText("");
        modelPerangkat.setText("");
        nomorSeri.setText("");
        ekstra1.setText("");
        ekstra2.setText("");
        keluhan.setText("");
    }

    private double angka(String teks, String namaField) {
        try {
            return Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    private Perangkat buatPerangkat() {
        String id = manager.idPerangkatBaru();
        switch ((String) jenis.getSelectedItem()) {
            case "Laptop":
                return new Laptop(id, merk.getText().trim(), modelPerangkat.getText().trim(), nomorSeri.getText().trim(),
                        angka(ekstra1.getText(), "Ukuran layar"), ekstra2.getText().trim());
            case "Smartphone":
                return new Smartphone(id, merk.getText().trim(), modelPerangkat.getText().trim(), nomorSeri.getText().trim(),
                        ekstra1.getText().trim(), (int) angka(ekstra2.getText(), "Kapasitas baterai"));
            default:
                return new Televisi(id, merk.getText().trim(), modelPerangkat.getText().trim(), nomorSeri.getText().trim(),
                        angka(ekstra1.getText(), "Ukuran layar"), ekstra2.getText().trim());
        }
    }

    private void simpan() {
        Object terpilih = pilihPelanggan.getSelectedItem();
        Pelanggan p;
        if (terpilih instanceof Pelanggan) {
            p = (Pelanggan) terpilih;
        } else {
            p = new Pelanggan(manager.idPelangganBaru(), nama.getText().trim(),
                    telepon.getText().trim(), alamat.getText().trim());
        }
        Perangkat d = buatPerangkat();
        TiketServis t = manager.buatTiket(p, d, keluhan.getText());
        String teknisi = t.getTeknisi() == null ? "belum ada (masuk antrean)" : t.getTeknisi().getNama();
        info("Tiket " + t.getNoTiket() + " berhasil dibuat.\nStatus: " + t.getStatus() + "\nTeknisi: " + teknisi);
        kosongkan();
    }

    @Override
    public void segarkan() {
        menyegarkan = true;
        Object lama = pilihPelanggan.getSelectedItem();
        DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
        m.addElement(PELANGGAN_BARU);
        for (Pelanggan p : manager.getDaftarPelanggan()) {
            m.addElement(p);
        }
        pilihPelanggan.setModel(m);
        pilihPelanggan.setSelectedItem(lama);
        if (pilihPelanggan.getSelectedIndex() < 0) {
            pilihPelanggan.setSelectedIndex(0);
        }
        menyegarkan = false;
    }
}

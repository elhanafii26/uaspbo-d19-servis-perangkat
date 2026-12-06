package ui;

import model.Garansi;
import model.TiketServis;
import service.ServisManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** UC-03: cek masa garansi dan ajukan klaim untuk kerusakan yang sama. */
public class PanelKlaimGaransi extends PanelDasar {
    private final JTextField noTiket = new JTextField(10);
    private final JTextArea hasilCek = new JTextArea(6, 40);
    private final JTextArea keluhanBaru = new JTextArea(3, 40);

    public PanelKlaimGaransi(ServisManager manager, PanelUtama induk) {
        super(manager, induk);
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("No. tiket servis asal:"));
        atas.add(noTiket);
        JButton cek = new JButton("Cek Garansi");
        cek.addActionListener(e -> jalankan(this::cekGaransi));
        atas.add(cek);

        hasilCek.setEditable(false);
        hasilCek.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        hasilCek.setBorder(BorderFactory.createTitledBorder("Hasil pengecekan"));

        JPanel klaim = new JPanel(new BorderLayout(4, 4));
        klaim.setBorder(BorderFactory.createTitledBorder("Keluhan baru (harus kerusakan yang sama)"));
        klaim.add(new JScrollPane(keluhanBaru), BorderLayout.CENTER);
        JButton ajukan = new JButton("Ajukan Klaim Garansi");
        ajukan.addActionListener(e -> jalankan(this::ajukan));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(ajukan);
        klaim.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(hasilCek, BorderLayout.CENTER);
        add(klaim, BorderLayout.SOUTH);
        hasilCek.setText("Masukkan nomor tiket lalu tekan \"Cek Garansi\".");
    }

    private void cekGaransi() {
        TiketServis t = manager.cariTiket(noTiket.getText().trim());
        if (t == null) {
            throw new IllegalArgumentException("Tiket " + noTiket.getText().trim() + " tidak ditemukan");
        }
        Garansi g = t.getGaransi();
        StringBuilder sb = new StringBuilder();
        sb.append("Tiket      : ").append(t.getNoTiket()).append(" (").append(t.getStatus()).append(")\n");
        sb.append("Perangkat  : ").append(t.getPerangkat()).append("\n");
        if (g == null) {
            sb.append("Garansi    : belum ada (diterbitkan setelah servis selesai dan dibayar)");
        } else {
            long sisa = ChronoUnit.DAYS.between(LocalDate.now(), g.getTanggalBerakhir());
            sb.append("Garansi    : ").append(g.getIdGaransi()).append("\n");
            sb.append("Berlaku    : ").append(g.getTanggalMulai()).append(" s.d. ").append(g.getTanggalBerakhir()).append("\n");
            sb.append("Status     : ").append(g.isMasihBerlaku() ? "MASIH BERLAKU (sisa " + sisa + " hari)" : "KEDALUWARSA");
        }
        hasilCek.setText(sb.toString());
    }

    private void ajukan() throws Exception {
        TiketServis baru = manager.klaimGaransi(noTiket.getText().trim(), keluhanBaru.getText());
        info("Klaim diterima. Tiket garansi " + baru.getNoTiket() + " dibuat (biaya jasa Rp0).\nTeknisi: "
                + (baru.getTeknisi() == null ? "(antre)" : baru.getTeknisi().getNama()));
        keluhanBaru.setText("");
    }

    @Override
    public void segarkan() {
        // layar ini tidak menampilkan daftar; hasil cek diperbarui lewat tombol "Cek Garansi"
    }
}

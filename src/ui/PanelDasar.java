package ui;

import exception.GaransiKedaluwarsaException;
import exception.PenyimpananException;
import exception.StokTidakCukupException;
import service.ServisManager;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/** Abstraction + Inheritance: induk semua layar. Tiap layar wajib mengimplementasikan segarkan(). */
public abstract class PanelDasar extends JPanel {
    protected final ServisManager manager;
    protected final PanelUtama induk;

    protected PanelDasar(ServisManager manager, PanelUtama induk) {
        super(new BorderLayout(8, 8));
        this.manager = manager;
        this.induk = induk;
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /** Polymorphism: tiap layar memuat ulang tampilannya dengan cara sendiri. */
    public abstract void segarkan();

    /** Menjalankan aksi, menampilkan pesan yang ramah bila terjadi exception, lalu menyegarkan semua layar. */
    protected boolean jalankan(Aksi aksi) {
        try {
            aksi.jalankan();
            induk.segarkanSemua();
            return true;
        } catch (StokTidakCukupException | GaransiKedaluwarsaException e) {
            pesan(e.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            pesan(e.getMessage(), "Tidak dapat diproses", JOptionPane.WARNING_MESSAGE);
        } catch (PenyimpananException e) {
            pesan(e.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            pesan("Terjadi kesalahan: " + e, "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
        induk.segarkanSemua();
        return false;
    }

    protected void info(String teks) {
        pesan(teks, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void pesan(String teks, String judul, int jenis) {
        JOptionPane.showMessageDialog(this, teks, judul, jenis);
    }
}

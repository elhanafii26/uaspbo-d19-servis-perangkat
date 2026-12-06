package ui;

import service.ServisManager;

import javax.swing.JTabbedPane;
import java.util.ArrayList;
import java.util.List;

/** Menu utama berbentuk tab; menyimpan kelima layar dan menyegarkannya bersamaan. */
public class PanelUtama extends JTabbedPane {
    private final List<PanelDasar> layar = new ArrayList<>();

    public PanelUtama(ServisManager manager) {
        tambah("Daftar Tiket", new PanelDaftarTiket(manager, this));
        tambah("Servis Baru", new PanelServisBaru(manager, this));
        tambah("Pemeriksaan & Estimasi", new PanelPemeriksaan(manager, this));
        tambah("Suku Cadang", new PanelSukuCadang(manager, this));
        tambah("Klaim Garansi", new PanelKlaimGaransi(manager, this));
        segarkanSemua();
    }

    private void tambah(String judul, PanelDasar panel) {
        layar.add(panel);
        addTab(judul, panel);
    }

    public void segarkanSemua() {
        for (PanelDasar p : layar) {
            p.segarkan();
        }
    }
}

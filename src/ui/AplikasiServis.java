package ui;

import database.Koneksi;
import database.Penyimpanan;
import database.PenyimpananJDBC;
import database.PenyimpananKosong;
import exception.PenyimpananException;
import model.SukuCadang;
import model.Teknisi;
import service.ServisManager;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;

/** Titik masuk aplikasi. Mencoba MySQL; bila gagal, pengguna boleh lanjut dengan data sementara (memori). */
public class AplikasiServis {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(AplikasiServis::mulai);
    }

    private static void mulai() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // memakai tampilan bawaan Swing
        }
        ServisManager manager = siapkanManager();
        if (manager == null) {
            return;
        }
        JFrame frame = new JFrame("Smart Device Repair and Maintenance System - D19");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new PanelUtama(manager));
        frame.setPreferredSize(new Dimension(1000, 640));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static ServisManager siapkanManager() {
        try {
            Penyimpanan db = new PenyimpananJDBC(new Koneksi());
            ServisManager m = new ServisManager(db);
            m.muatData();
            return m;
        } catch (PenyimpananException e) {
            Object[] pilihan = {"Lanjut tanpa database", "Keluar"};
            int jawab = JOptionPane.showOptionDialog(null,
                    e.getMessage() + "\n\nPastikan MySQL (XAMPP) menyala dan schema_D19.sql sudah diimport.\n"
                    + "Anda dapat lanjut dengan data sementara (hilang saat aplikasi ditutup).",
                    "Database tidak tersedia", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, pilihan, pilihan[0]);
            if (jawab != 0) {
                return null;
            }
            ServisManager m = new ServisManager(new PenyimpananKosong());
            m.tambahTeknisi(new Teknisi("T01", "Budi Santoso", "Laptop"));
            m.tambahTeknisi(new Teknisi("T02", "Siti Aminah", "Smartphone"));
            m.tambahTeknisi(new Teknisi("T03", "Rudi Hartono", "Televisi"));
            m.tambahSukuCadang(new SukuCadang("SC01", "LCD Laptop 14 inci", 650000, 5));
            m.tambahSukuCadang(new SukuCadang("SC02", "Baterai Laptop", 450000, 8));
            m.tambahSukuCadang(new SukuCadang("SC03", "LCD Smartphone", 500000, 6));
            m.tambahSukuCadang(new SukuCadang("SC04", "Konektor Charger", 60000, 20));
            m.tambahSukuCadang(new SukuCadang("SC05", "Panel Power TV", 350000, 3));
            return m;
        }
    }
}

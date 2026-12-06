package pengujian;

import exception.GaransiKedaluwarsaException;
import exception.StokTidakCukupException;
import model.Garansi;
import model.Laptop;
import model.Pelanggan;
import model.Perangkat;
import model.Smartphone;
import model.StatusServis;
import model.SukuCadang;
import model.Teknisi;
import model.Televisi;
import model.TiketServis;
import service.ServisManager;

import java.time.LocalDate;

/** 13 skenario pengujian logika bisnis (tanpa database). Jalankan main() untuk melihat hasilnya. */
public class PengujianServis {
    interface Skenario {
        void jalankan() throws Exception;
    }

    private static int lolos = 0;
    private static int gagal = 0;
    private static int nomor = 0;

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void uji(String nama, Skenario s) {
        nomor++;
        String id = String.format("UJI-%02d", nomor);
        try {
            s.jalankan();
            lolos++;
            System.out.printf("%s  %-70s LOLOS%n", id, nama);
        } catch (Throwable e) {
            gagal++;
            System.out.printf("%s  %-70s GAGAL -> %s%n", id, nama, e);
        }
    }

    private static ServisManager siapkan() {
        ServisManager m = new ServisManager();
        m.tambahTeknisi(new Teknisi("T01", "Budi Santoso", "Laptop"));
        m.tambahTeknisi(new Teknisi("T02", "Siti Aminah", "Smartphone"));
        m.tambahTeknisi(new Teknisi("T03", "Rudi Hartono", "Televisi"));
        m.tambahSukuCadang(new SukuCadang("SC01", "LCD Laptop 14 inci", 650000, 5));
        m.tambahSukuCadang(new SukuCadang("SC02", "Baterai Laptop", 450000, 8));
        m.tambahSukuCadang(new SukuCadang("SC05", "Panel Power TV", 350000, 3));
        return m;
    }

    private static Pelanggan andi() {
        return new Pelanggan("P01", "Andi", "08123456789", "Tasikmalaya");
    }

    private static Laptop laptop(String id) {
        return new Laptop(id, "Asus", "A412", "SN" + id, 14, "Core i3");
    }

    /** Tiket sampai status SELESAI dan sudah dibayar (siap garansi). */
    private static TiketServis tiketSelesai(ServisManager m) throws Exception {
        TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
        m.periksaPerangkat(t, "LCD rusak");
        m.pakaiSukuCadang(t, "SC01", 1);
        m.setujuiEstimasi(t, true);
        m.selesaikanPerbaikan(t);
        m.bayar(t, "Tunai");
        return t;
    }

    public static void main(String[] args) {
        System.out.println("=== PENGUJIAN SMART DEVICE REPAIR AND MAINTENANCE SYSTEM ===");

        uji("Buat tiket: status DITERIMA dan teknisi ditugaskan", () -> {
            ServisManager m = siapkan();
            TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            cek(t.getStatus() == StatusServis.DITERIMA, "status harus DITERIMA");
            cek(t.getTeknisi() != null, "teknisi harus ditugaskan");
            cek(t.getNoTiket().equals("TK-001"), "nomor tiket pertama TK-001");
        });

        uji("Penugasan memilih teknisi beban terkecil (keahlian cocok jadi pemutus seri)", () -> {
            ServisManager m = siapkan();
            TiketServis t1 = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            cek(t1.getTeknisi().getNama().equals("Budi Santoso"), "laptop pertama ke Budi");
            TiketServis t2 = m.buatTiket(andi(), laptop("L2"), "Baterai drop");
            cek(!t2.getTeknisi().getNama().equals("Budi Santoso"), "laptop kedua pindah ke teknisi yang bebannya lebih kecil");
        });

        uji("Semua teknisi penuh (9 servis): tiket ke-10 masuk antrean", () -> {
            ServisManager m = siapkan();
            for (int i = 1; i <= 9; i++) {
                cek(m.buatTiket(andi(), laptop("L" + i), "Rusak " + i).getTeknisi() != null, "tiket " + i + " harus dapat teknisi");
            }
            TiketServis t10 = m.buatTiket(andi(), laptop("L10"), "Rusak 10");
            cek(t10.getTeknisi() == null, "tiket ke-10 harus antre");
            boolean ditolak = false;
            try {
                m.periksaPerangkat(t10, "tes");
            } catch (IllegalStateException e) {
                ditolak = true;
            }
            cek(ditolak, "tiket antre tidak boleh diperiksa");
        });

        uji("Keluhan kosong ditolak (IllegalArgumentException)", () -> {
            ServisManager m = siapkan();
            boolean ditolak = false;
            try {
                m.buatTiket(andi(), laptop("L1"), "   ");
            } catch (IllegalArgumentException e) {
                ditolak = true;
            }
            cek(ditolak, "keluhan kosong harus ditolak");
        });

        uji("Polymorphism: biaya jasa Laptop, Smartphone, Televisi 43 inci", () -> {
            Perangkat lp = laptop("L1");
            Perangkat hp = new Smartphone("H1", "Samsung", "A52", "SN1", "Android", 4500);
            Perangkat tv = new Televisi("V1", "LG", "43UP", "SN2", 43, "LED");
            Perangkat tvKecil = new Televisi("V2", "LG", "32LM", "SN3", 32, "LED");
            cek(lp.hitungBiayaJasa() == 150000, "laptop 150000");
            cek(hp.hitungBiayaJasa() == 100000, "smartphone 100000");
            cek(tv.hitungBiayaJasa() == 250000, "TV 43 inci 250000");
            cek(tvKecil.hitungBiayaJasa() == 200000, "TV 32 inci 200000");
        });

        uji("Periksa + pakai suku cadang: stok berkurang, estimasi Rp800.000, status MENUNGGU_PERSETUJUAN", () -> {
            ServisManager m = siapkan();
            TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            m.periksaPerangkat(t, "LCD rusak");
            cek(t.getStatus() == StatusServis.DIPERIKSA, "status DIPERIKSA");
            m.pakaiSukuCadang(t, "SC01", 1);
            cek(m.cariSukuCadang("SC01").getStok() == 4, "stok SC01 jadi 4");
            cek(t.getEstimasiBiaya() == 800000, "estimasi 800000 tapi " + t.getEstimasiBiaya());
            cek(t.getStatus() == StatusServis.MENUNGGU_PERSETUJUAN, "status MENUNGGU_PERSETUJUAN");
        });

        uji("Stok kurang: StokTidakCukupException dan status MENUNGGU_SUKU_CADANG", () -> {
            ServisManager m = siapkan();
            TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            m.periksaPerangkat(t, "LCD rusak");
            boolean terlempar = false;
            try {
                m.pakaiSukuCadang(t, "SC01", 99);
            } catch (StokTidakCukupException e) {
                terlempar = true;
            }
            cek(terlempar, "harus melempar StokTidakCukupException");
            cek(t.getStatus() == StatusServis.MENUNGGU_SUKU_CADANG, "status MENUNGGU_SUKU_CADANG");
            cek(m.cariSukuCadang("SC01").getStok() == 5, "stok tidak berubah");
            m.tambahStok("SC01", 100);
            m.pakaiSukuCadang(t, "SC01", 99);
            cek(t.getStatus() == StatusServis.MENUNGGU_PERSETUJUAN, "setelah restock lanjut ke MENUNGGU_PERSETUJUAN");
        });

        uji("Estimasi ditolak: tiket DIBATALKAN, stok kembali, teknisi bebas", () -> {
            ServisManager m = siapkan();
            TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            Teknisi tk = t.getTeknisi();
            m.periksaPerangkat(t, "LCD rusak");
            m.pakaiSukuCadang(t, "SC01", 2);
            cek(m.cariSukuCadang("SC01").getStok() == 3, "stok sempat jadi 3");
            m.setujuiEstimasi(t, false);
            cek(t.getStatus() == StatusServis.DIBATALKAN, "status DIBATALKAN");
            cek(m.cariSukuCadang("SC01").getStok() == 5, "stok kembali 5");
            cek(tk.getJumlahServisAktif() == 0, "teknisi bebas");
        });

        uji("Alur lengkap: setuju, selesai, bayar, garansi 30 hari, diambil", () -> {
            ServisManager m = siapkan();
            TiketServis t = tiketSelesai(m);
            Garansi g = m.terbitkanGaransi(t);
            cek(g.isMasihBerlaku(), "garansi berlaku");
            cek(g.getTanggalBerakhir().equals(LocalDate.now().plusDays(30)), "garansi 30 hari");
            m.ambilPerangkat(t);
            cek(t.getStatus() == StatusServis.DIAMBIL, "status DIAMBIL");
            cek(t.getPembayaran().getTotalBayar() == 800000, "total bayar 800000");
        });

        uji("Transisi status tidak valid (DITERIMA ke SELESAI) ditolak", () -> {
            ServisManager m = siapkan();
            TiketServis t = m.buatTiket(andi(), laptop("L1"), "Layar bergaris");
            boolean ditolak = false;
            try {
                t.ubahStatus(StatusServis.SELESAI);
            } catch (IllegalStateException e) {
                ditolak = true;
            }
            cek(ditolak, "transisi harus ditolak");
        });

        uji("Klaim garansi valid: tiket baru, biaya jasa Rp0, status DITERIMA", () -> {
            ServisManager m = siapkan();
            TiketServis asal = tiketSelesai(m);
            m.terbitkanGaransi(asal);
            m.ambilPerangkat(asal);
            TiketServis klaim = m.klaimGaransi(asal.getNoTiket(), "Layar bergaris lagi");
            cek(klaim.isKlaimGaransi(), "tiket klaim");
            cek(klaim.hitungBiayaJasa() == 0, "biaya jasa 0");
            cek(klaim.getStatus() == StatusServis.DITERIMA, "status DITERIMA");
            cek(klaim.getTiketAsal() == asal, "mengacu tiket asal");
        });

        uji("Klaim garansi kedaluwarsa: GaransiKedaluwarsaException", () -> {
            ServisManager m = siapkan();
            TiketServis asal = tiketSelesai(m);
            Garansi lama = new Garansi("GR-X", LocalDate.now().minusDays(40), 30);
            lama.setKeterangan("Layar bergaris LCD rusak");
            asal.setGaransi(lama);
            boolean terlempar = false;
            try {
                m.klaimGaransi(asal.getNoTiket(), "Layar bergaris lagi");
            } catch (GaransiKedaluwarsaException e) {
                terlempar = true;
            }
            cek(terlempar, "harus melempar GaransiKedaluwarsaException");
        });

        uji("Klaim garansi dengan kerusakan berbeda ditolak", () -> {
            ServisManager m = siapkan();
            TiketServis asal = tiketSelesai(m);
            m.terbitkanGaransi(asal);
            boolean ditolak = false;
            try {
                m.klaimGaransi(asal.getNoTiket(), "Baterai cepat habis");
            } catch (IllegalArgumentException e) {
                ditolak = true;
            }
            cek(ditolak, "kerusakan berbeda harus ditolak");
        });

        System.out.println("-------------------------------------------------------------");
        System.out.printf("TOTAL: %d skenario | LOLOS: %d | GAGAL: %d%n", lolos + gagal, lolos, gagal);
    }
}

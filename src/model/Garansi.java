package model;

import java.time.LocalDate;
import java.util.Set;

/** Garansi servis: berlaku selama durasi tertentu dan hanya untuk kerusakan yang sama. */
public class Garansi {
    private static final Set<String> KATA_UMUM = Set.of(
            "tidak", "yang", "lagi", "dengan", "dari", "pada", "untuk", "saat", "sudah", "masih", "jadi");

    private final String idGaransi;
    private final LocalDate tanggalMulai;
    private final LocalDate tanggalBerakhir;
    private String keterangan = "";

    public Garansi(String id, LocalDate mulai, int durasiHari) {
        if (mulai == null || durasiHari <= 0) {
            throw new IllegalArgumentException("Tanggal mulai dan durasi (> 0 hari) wajib diisi");
        }
        this.idGaransi = id;
        this.tanggalMulai = mulai;
        this.tanggalBerakhir = mulai.plusDays(durasiHari);
    }

    public boolean isMasihBerlaku() {
        return !LocalDate.now().isAfter(tanggalBerakhir);
    }

    /** Kerusakan dianggap sama bila keluhan baru berbagi minimal satu kata kunci dengan servis sebelumnya. */
    public boolean cocokDenganKerusakan(String keluhanBaru) {
        if (keluhanBaru == null || keluhanBaru.isBlank()) {
            return false;
        }
        Set<String> asal = kataKunci(keterangan);
        for (String kata : kataKunci(keluhanBaru)) {
            if (asal.contains(kata)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> kataKunci(String teks) {
        java.util.HashSet<String> hasil = new java.util.HashSet<>();
        for (String kata : teks.toLowerCase().split("[^a-z0-9]+")) {
            if (kata.length() >= 4 && !KATA_UMUM.contains(kata)) {
                hasil.add(kata);
            }
        }
        return hasil;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    public String getIdGaransi() { return idGaransi; }

    public LocalDate getTanggalMulai() { return tanggalMulai; }

    public LocalDate getTanggalBerakhir() { return tanggalBerakhir; }

    public String getKeterangan() { return keterangan; }
}

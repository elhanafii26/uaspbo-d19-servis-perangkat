package model;

/** Status tiket servis beserta aturan transisi yang diperbolehkan (aturan bisnis AB-06). */
public enum StatusServis {
    DITERIMA, DIPERIKSA, MENUNGGU_PERSETUJUAN, MENUNGGU_SUKU_CADANG,
    DIPERBAIKI, SELESAI, DIAMBIL, DIBATALKAN;

    public boolean bolehKe(StatusServis tujuan) {
        if (this == tujuan) {
            return true;
        }
        switch (this) {
            case DITERIMA:
                return tujuan == DIPERIKSA || tujuan == DIBATALKAN;
            case DIPERIKSA:
                return tujuan == MENUNGGU_PERSETUJUAN || tujuan == MENUNGGU_SUKU_CADANG
                        || tujuan == DIBATALKAN;
            case MENUNGGU_SUKU_CADANG:
                return tujuan == MENUNGGU_PERSETUJUAN || tujuan == DIBATALKAN;
            case MENUNGGU_PERSETUJUAN:
                return tujuan == DIPERBAIKI || tujuan == DIBATALKAN;
            case DIPERBAIKI:
                return tujuan == SELESAI;
            case SELESAI:
                return tujuan == DIAMBIL;
            default:
                return false;
        }
    }

    public boolean isAktif() {
        return this != SELESAI && this != DIAMBIL && this != DIBATALKAN;
    }
}

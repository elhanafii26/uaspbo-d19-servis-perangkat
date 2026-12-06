package model;

import java.time.LocalDate;

public class HasilPemeriksaan {
    private final String idPemeriksaan;
    private final String diagnosis;
    private final LocalDate tanggalPemeriksaan;

    public HasilPemeriksaan(String id, String diagnosis) {
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis wajib diisi");
        }
        this.idPemeriksaan = id;
        this.diagnosis = diagnosis;
        this.tanggalPemeriksaan = LocalDate.now();
    }

    public HasilPemeriksaan(String id, String diagnosis, LocalDate tanggal) {
        if (diagnosis == null || diagnosis.isBlank() || tanggal == null) {
            throw new IllegalArgumentException("Diagnosis dan tanggal wajib diisi");
        }
        this.idPemeriksaan = id;
        this.diagnosis = diagnosis;
        this.tanggalPemeriksaan = tanggal;
    }

    public String getIdPemeriksaan() { return idPemeriksaan; }

    public String getDiagnosis() { return diagnosis; }

    public LocalDate getTanggalPemeriksaan() { return tanggalPemeriksaan; }
}

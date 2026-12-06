package ui;

/** Satu aksi pengguna yang boleh melempar exception; dijalankan lewat PanelDasar.jalankan(). */
@FunctionalInterface
public interface Aksi {
    void jalankan() throws Exception;
}

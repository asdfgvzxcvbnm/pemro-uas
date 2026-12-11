import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Penyewaan {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("HH:mm");

    private int idPenyewaan;
    private String namaPenyewa;
    private String nomorTelepon;
    private int idLapangan;
    private LocalDate tanggal;
    private LocalTime waktuMulai;
    private int lamaMenit;
    private long totalBiaya;

    public Penyewaan(int idPenyewaan, String namaPenyewa, String nomorTelepon,
                     int idLapangan, LocalDate tanggal, LocalTime waktuMulai,
                     int lamaMenit, long hargaPerJam) {
        this.idPenyewaan = idPenyewaan;
        this.namaPenyewa = namaPenyewa;
        this.nomorTelepon = nomorTelepon;
        this.idLapangan = idLapangan;
        this.tanggal = tanggal;
        this.waktuMulai = waktuMulai;
        this.lamaMenit = lamaMenit;
        this.totalBiaya = hitungTotalBiaya(hargaPerJam, lamaMenit);
    }

    private long hitungTotalBiaya(long hargaPerJam, int lamaMenit) {
        return hargaPerJam * lamaMenit / 60;
    }

    public int getIdPenyewaan() {
        return idPenyewaan;
    }

    public String getNamaPenyewa() {
        return namaPenyewa;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalTime getWaktuMulai() {
        return waktuMulai;
    }

    public int getLamaMenit() {
        return lamaMenit;
    }

    public String getDurasiTeks() {
        return formatDurasi(lamaMenit);
    }

    public static String formatDurasi(int jumlahMenit) {
        int jam = jumlahMenit / 60;
        int menit = jumlahMenit % 60;

        if (jam == 0) {
            return menit + " menit";
        }
        if (menit == 0) {
            return jam + " jam";
        }
        return jam + " jam " + menit + " menit";
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public LocalTime getWaktuSelesai() {
        return waktuMulai.plusMinutes(lamaMenit);
    }

    @Override
    public String toString() {
        String waktu = waktuMulai.format(FORMAT_WAKTU) + "-"
                + getWaktuSelesai().format(FORMAT_WAKTU);
        return "ID " + idPenyewaan + " | " + namaPenyewa + " | Lapangan "
                + idLapangan + " | " + tanggal.format(FORMAT_TANGGAL) + " | "
                + waktu + " | " + getDurasiTeks() + " | Rp "
                + FormatRupiah.format(totalBiaya);
    }
}

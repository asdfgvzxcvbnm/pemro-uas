import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class SistemPenyewaan {

    private static final int MAKS_LAPANGAN = 30;
    private static final int MAKS_PENYEWAAN = 100;
    private static final int JAM_BUKA = 8;
    private static final int JAM_TUTUP = 22;
    private static final int INPUT_KEMBALI = Integer.MIN_VALUE;
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_WAKTU_INPUT =
            DateTimeFormatter.ofPattern("H:mm")
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_WAKTU_TAMPIL =
            DateTimeFormatter.ofPattern("HH:mm");

    private Lapangan[] daftarLapangan;
    private Penyewaan[] daftarPenyewaan;
    private int jumlahLapangan;
    private int jumlahPenyewaan;

    public SistemPenyewaan() {
        daftarLapangan = new Lapangan[MAKS_LAPANGAN];
        daftarPenyewaan = new Penyewaan[MAKS_PENYEWAAN];
        jumlahLapangan = 0;
        jumlahPenyewaan = 0;
        isiLapanganAwal();
        isiPenyewaanAwal();
    }

    private void isiLapanganAwal() {
        tambahLapanganAwal("Futsal Indoor", "Futsal", 200000);
        tambahLapanganAwal("Badminton A", "Badminton", 60000);
        tambahLapanganAwal("Basket Outdoor", "Basket", 150000);
        tambahLapanganAwal("Tenis A", "Tenis", 100000);
        tambahLapanganAwal("Voli A", "Voli", 120000);
    }

    private void tambahLapanganAwal(String nama, String jenis, long harga) {
        daftarLapangan[jumlahLapangan] = new Lapangan(
                cariIdLapanganKosong(), nama, jenis, harga);
        jumlahLapangan++;
    }

    private void isiPenyewaanAwal() {
        // Tambahkan satu baris seperti ini untuk penyewaan awal lainnya.
        // Durasi memakai menit: 90 berarti 1 jam 30 menit.
        tambahPenyewaanAwal("Liam", "081234567890", 1,
                LocalDate.now().plusDays(1), LocalTime.of(8, 30), 90);
        tambahPenyewaanAwal("Nina", "081234567891", 2,
        LocalDate.of(2027, 1, 12), LocalTime.of(10, 0), 90);
    }

    private void tambahPenyewaanAwal(String nama, String telepon,
                                     int idLapangan, LocalDate tanggal,
                                     LocalTime waktuMulai, int lamaMenit) {
        Lapangan lapangan = cariLapangan(idLapangan);

        if (lapangan == null || jumlahPenyewaan >= MAKS_PENYEWAAN) {
            return;
        }

        if (jadwalBentrok(idLapangan, tanggal, waktuMulai, lamaMenit, -1)) {
            return;
        }

        Penyewaan dataBaru = new Penyewaan(
                cariIdPenyewaanKosong(), nama, telepon, idLapangan,
                tanggal, waktuMulai, lamaMenit, lapangan.getHargaPerJam());

        daftarPenyewaan[jumlahPenyewaan] = dataBaru;
        jumlahPenyewaan++;
    }

    public void tampilkanDaftarLapangan() {
        System.out.println("\nDAFTAR LAPANGAN");
        if (jumlahLapangan == 0) {
            System.out.println("Belum ada lapangan.");
            return;
        }

        for (int i = 0; i < jumlahLapangan; i++) {
            System.out.println(daftarLapangan[i]);
        }
    }

    public void tambahLapangan(Scanner scanner) {
        if (jumlahLapangan >= MAKS_LAPANGAN) {
            System.out.println("Kapasitas lapangan sudah penuh.");
            return;
        }

        System.out.println("\nTAMBAH LAPANGAN");
        tampilkanPetunjukKembali();
        String nama = bacaTeks(scanner, "Nama lapangan: ");
        if (nama == null) {
            return;
        }
        String jenis = bacaTeks(scanner, "Jenis olahraga: ");
        if (jenis == null) {
            return;
        }
        long harga = bacaHarga(scanner, "Harga per jam: Rp ");
        if (harga < 0) {
            return;
        }

        Lapangan lapanganBaru = new Lapangan(
                cariIdLapanganKosong(), nama, jenis, harga);
        int posisiBaru = jumlahLapangan;
        while (posisiBaru > 0
                && daftarLapangan[posisiBaru - 1].getIdLapangan()
                > lapanganBaru.getIdLapangan()) {
            daftarLapangan[posisiBaru] = daftarLapangan[posisiBaru - 1];
            posisiBaru--;
        }
        daftarLapangan[posisiBaru] = lapanganBaru;
        jumlahLapangan++;

        System.out.println("Lapangan berhasil ditambahkan dengan ID "
                + lapanganBaru.getIdLapangan() + ".");
    }

    public void ubahLapangan(Scanner scanner) {
        tampilkanPetunjukKembali();
        tampilkanDaftarLapangan();
        if (jumlahLapangan == 0) {
            return;
        }

        Lapangan lapangan = bacaLapanganYangAda(
                scanner, "Masukkan ID lapangan yang ingin diubah: ");
        if (lapangan == null) {
            return;
        }

        System.out.println("Pilih bagian yang ingin diubah:");
        System.out.println("1. Nama lapangan");
        System.out.println("2. Jenis olahraga / tipe lapangan");
        System.out.println("3. Harga per jam");
        System.out.println("0. Kembali tanpa mengubah");
        int pilihan = bacaAngkaDalamRentang(scanner, "Pilihan (0-3): ", 0, 3);
        if (pilihan == INPUT_KEMBALI) {
            return;
        }

        switch (pilihan) {
            case 1:
                String namaBaru = bacaTeks(scanner, "Nama lapangan baru: ");
                if (namaBaru == null) {
                    return;
                }
                lapangan.setNamaLapangan(namaBaru);
                System.out.println("Nama lapangan berhasil diubah.");
                break;
            case 2:
                String jenisBaru = bacaTeks(
                        scanner, "Jenis olahraga / tipe lapangan baru: ");
                if (jenisBaru == null) {
                    return;
                }
                lapangan.setJenisOlahraga(jenisBaru);
                System.out.println("Jenis olahraga berhasil diubah.");
                break;
            case 3:
                long hargaBaru = bacaHarga(scanner, "Harga per jam yang baru: Rp ");
                if (hargaBaru < 0) {
                    return;
                }
                lapangan.setHargaPerJam(hargaBaru);
                System.out.println("Harga lapangan berhasil diubah.");
                break;
            case 0:
                System.out.println("Perubahan dibatalkan.");
                break;
        }
    }

    public void hapusLapangan(Scanner scanner) {
        tampilkanPetunjukKembali();
        tampilkanDaftarLapangan();
        if (jumlahLapangan == 0) {
            return;
        }

        int id = bacaIdLapangan(scanner, "Masukkan ID lapangan yang ingin dihapus: ");
        if (id == INPUT_KEMBALI) {
            return;
        }
        int posisi = cariPosisiLapangan(id);
        if (posisi == -1) {
            System.out.println("Lapangan dengan ID " + id + " tidak ditemukan.");
            return;
        }

        if (adaPenyewaanUntukLapangan(id)) {
            System.out.println("Lapangan belum bisa dihapus karena memiliki data penyewaan.");
            System.out.println("Hapus data penyewaan lapangan tersebut terlebih dahulu.");
            return;
        }

        for (int i = posisi; i < jumlahLapangan - 1; i++) {
            daftarLapangan[i] = daftarLapangan[i + 1];
        }
        daftarLapangan[jumlahLapangan - 1] = null;
        jumlahLapangan--;
        System.out.println("Lapangan berhasil dihapus.");
    }

    public void tambahPenyewaan(Scanner scanner) {
        if (jumlahPenyewaan >= MAKS_PENYEWAAN) {
            System.out.println("Kapasitas penyewaan sudah penuh.");
            return;
        }
        if (jumlahLapangan == 0) {
            System.out.println("Belum ada lapangan yang dapat disewa.");
            return;
        }

        System.out.println("\nBUAT PENYEWAAN");
        tampilkanPetunjukKembali();
        tampilkanDaftarLapangan();
        Lapangan lapangan = bacaLapanganYangAda(scanner, "Pilih ID lapangan: ");
        if (lapangan == null) {
            return;
        }
        int idLapangan = lapangan.getIdLapangan();

        String nama = bacaTeks(scanner, "Nama penyewa: ");
        if (nama == null) {
            return;
        }
        String telepon = bacaTelepon(scanner);
        if (telepon == null) {
            return;
        }
        LocalDate tanggal = bacaTanggal(scanner);
        if (tanggal == null) {
            return;
        }
        tampilkanJadwalTerpakai(idLapangan, tanggal, -1);
        int lamaMenit = bacaDurasi(scanner);
        if (lamaMenit == INPUT_KEMBALI) {
            return;
        }

        LocalTime waktuMulai;
        while (true) {
            waktuMulai = bacaWaktuMulai(scanner, lamaMenit);
            if (waktuMulai == null) {
                return;
            }
            if (!jadwalBentrok(idLapangan, tanggal, waktuMulai, lamaMenit, -1)) {
                break;
            }
            System.out.println("Waktu bentrok. Silakan ambil waktu yang lain.");
        }

        Penyewaan penyewaanBaru = new Penyewaan(
                cariIdPenyewaanKosong(), nama, telepon, idLapangan,
                tanggal, waktuMulai, lamaMenit, lapangan.getHargaPerJam());
        int posisiBaru = jumlahPenyewaan;
        while (posisiBaru > 0
                && daftarPenyewaan[posisiBaru - 1].getIdPenyewaan()
                > penyewaanBaru.getIdPenyewaan()) {
            daftarPenyewaan[posisiBaru] = daftarPenyewaan[posisiBaru - 1];
            posisiBaru--;
        }
        daftarPenyewaan[posisiBaru] = penyewaanBaru;
        jumlahPenyewaan++;

        System.out.println("Penyewaan berhasil dibuat.");
        tampilkanDetailPenyewaan(penyewaanBaru);
    }

    public void tampilkanDaftarPenyewaan() {
        System.out.println("\nDAFTAR PENYEWAAN");
        if (jumlahPenyewaan == 0) {
            System.out.println("Belum ada data penyewaan.");
            return;
        }

        for (int i = 0; i < jumlahPenyewaan; i++) {
            System.out.println(daftarPenyewaan[i]);
        }
        System.out.println("Jumlah penyewaan: " + jumlahPenyewaan);
    }

    public void ubahPenyewaan(Scanner scanner) {
        tampilkanPetunjukKembali();
        tampilkanDaftarPenyewaan();
        if (jumlahPenyewaan == 0) {
            return;
        }

        int id;
        int posisi;
        while (true) {
            id = bacaAngka(scanner, "Masukkan ID penyewaan yang ingin diubah: ");
            if (id == INPUT_KEMBALI) {
                return;
            }
            posisi = cariPosisiPenyewaan(id);
            if (posisi != -1) {
                break;
            }
            System.out.println("Penyewaan dengan ID " + id
                    + " tidak ditemukan. Masukkan ID yang benar.");
        }

        System.out.println("Masukkan data penyewaan yang baru.");
        tampilkanDaftarLapangan();
        Lapangan lapangan = bacaLapanganYangAda(scanner, "Pilih ID lapangan: ");
        if (lapangan == null) {
            return;
        }
        int idLapangan = lapangan.getIdLapangan();

        String nama = bacaTeks(scanner, "Nama penyewa: ");
        if (nama == null) {
            return;
        }
        String telepon = bacaTelepon(scanner);
        if (telepon == null) {
            return;
        }
        LocalDate tanggal = bacaTanggal(scanner);
        if (tanggal == null) {
            return;
        }
        tampilkanJadwalTerpakai(idLapangan, tanggal, id);
        int lamaMenit = bacaDurasi(scanner);
        if (lamaMenit == INPUT_KEMBALI) {
            return;
        }

        LocalTime waktuMulai;
        while (true) {
            waktuMulai = bacaWaktuMulai(scanner, lamaMenit);
            if (waktuMulai == null) {
                return;
            }
            if (!jadwalBentrok(idLapangan, tanggal, waktuMulai, lamaMenit, id)) {
                break;
            }
            System.out.println("Waktu bentrok. Silakan ambil waktu yang lain.");
        }

        daftarPenyewaan[posisi] = new Penyewaan(
                id, nama, telepon, idLapangan, tanggal,
                waktuMulai, lamaMenit, lapangan.getHargaPerJam());
        System.out.println("Data penyewaan berhasil diubah.");
        tampilkanDetailPenyewaan(daftarPenyewaan[posisi]);
    }

    public void hapusPenyewaan(Scanner scanner) {
        tampilkanPetunjukKembali();
        tampilkanDaftarPenyewaan();
        if (jumlahPenyewaan == 0) {
            return;
        }

        int id;
        int posisi;
        while (true) {
            id = bacaAngka(scanner, "Masukkan ID penyewaan yang ingin dihapus: ");
            if (id == INPUT_KEMBALI) {
                return;
            }
            posisi = cariPosisiPenyewaan(id);
            if (posisi != -1) {
                break;
            }
            System.out.println("Penyewaan dengan ID " + id
                    + " tidak ditemukan. Masukkan ID yang benar.");
        }

        for (int i = posisi; i < jumlahPenyewaan - 1; i++) {
            daftarPenyewaan[i] = daftarPenyewaan[i + 1];
        }
        daftarPenyewaan[jumlahPenyewaan - 1] = null;
        jumlahPenyewaan--;
        System.out.println("Data penyewaan berhasil dihapus.");
    }

    public void cariPenyewaan(Scanner scanner) {
        tampilkanPetunjukKembali();
        if (jumlahPenyewaan == 0) {
            System.out.println("Belum ada data penyewaan untuk dicari.");
            return;
        }

        System.out.println("\nCARI PENYEWAAN");
        System.out.println("1. Cari berdasarkan ID penyewaan");
        System.out.println("2. Cari berdasarkan nama penyewa");
        int pilihan = bacaAngkaDalamRentang(scanner, "Pilih cara mencari (1-2): ", 1, 2);
        if (pilihan == INPUT_KEMBALI) {
            return;
        }

        if (pilihan == 1) {
            int id = bacaAngka(scanner, "Masukkan ID penyewaan: ");
            if (id == INPUT_KEMBALI) {
                return;
            }
            int posisi = cariPosisiPenyewaan(id);
            if (posisi == -1) {
                System.out.println("Penyewaan tidak ditemukan.");
            } else {
                tampilkanDetailPenyewaan(daftarPenyewaan[posisi]);
            }
        } else {
            String kataKunci = bacaTeks(scanner, "Masukkan nama atau bagian nama: ");
            if (kataKunci == null) {
                return;
            }
            kataKunci = kataKunci.toLowerCase();
            int ditemukan = 0;

            for (int i = 0; i < jumlahPenyewaan; i++) {
                String nama = daftarPenyewaan[i].getNamaPenyewa().toLowerCase();
                if (nama.contains(kataKunci)) {
                    tampilkanDetailPenyewaan(daftarPenyewaan[i]);
                    ditemukan++;
                }
            }

            if (ditemukan == 0) {
                System.out.println("Tidak ada penyewaan dengan nama tersebut.");
            } else {
                System.out.println("Jumlah data ditemukan: " + ditemukan);
            }
        }
    }

    public void urutkanPenyewaan(Scanner scanner) {
        tampilkanPetunjukKembali();
        if (jumlahPenyewaan < 2) {
            System.out.println("Data penyewaan belum cukup untuk diurutkan.");
            tampilkanDaftarPenyewaan();
            return;
        }

        System.out.println("\nURUTKAN PENYEWAAN");
        System.out.println("1. Nama penyewa (A-Z)");
        System.out.println("2. Total biaya (termurah)");
        System.out.println("3. Tanggal dan jam mulai (terawal)");
        int pilihan = bacaAngkaDalamRentang(scanner, "Pilih urutan (1-3): ", 1, 3);
        if (pilihan == INPUT_KEMBALI) {
            return;
        }

        // Bubble sort: bandingkan dua data yang bersebelahan lalu tukar bila perlu.
        for (int i = 0; i < jumlahPenyewaan - 1; i++) {
            for (int j = 0; j < jumlahPenyewaan - 1 - i; j++) {
                boolean perluDitukar = false;

                switch (pilihan) {
                    case 1:
                        perluDitukar = daftarPenyewaan[j].getNamaPenyewa()
                                .compareToIgnoreCase(
                                        daftarPenyewaan[j + 1].getNamaPenyewa()) > 0;
                        break;
                    case 2:
                        perluDitukar = daftarPenyewaan[j].getTotalBiaya()
                                > daftarPenyewaan[j + 1].getTotalBiaya();
                        break;
                    case 3:
                        LocalDate tanggalPertama = daftarPenyewaan[j].getTanggal();
                        LocalDate tanggalKedua = daftarPenyewaan[j + 1].getTanggal();
                        LocalTime waktuPertama = daftarPenyewaan[j].getWaktuMulai();
                        LocalTime waktuKedua = daftarPenyewaan[j + 1].getWaktuMulai();
                        perluDitukar = tanggalPertama.isAfter(tanggalKedua)
                                || (tanggalPertama.equals(tanggalKedua)
                                && waktuPertama.isAfter(waktuKedua));
                        break;
                }

                if (perluDitukar) {
                    Penyewaan sementara = daftarPenyewaan[j];
                    daftarPenyewaan[j] = daftarPenyewaan[j + 1];
                    daftarPenyewaan[j + 1] = sementara;
                }
            }
        }

        System.out.println("Data penyewaan berhasil diurutkan.");
        tampilkanDaftarPenyewaan();
    }

    public void tampilkanLaporan() {
        long totalNilaiPenyewaan = 0;
        int totalMenitDisewa = 0;

        for (int i = 0; i < jumlahPenyewaan; i++) {
            totalNilaiPenyewaan += daftarPenyewaan[i].getTotalBiaya();
            totalMenitDisewa += daftarPenyewaan[i].getLamaMenit();
        }

        System.out.println("\nLAPORAN PENYEWAAN LAPANGAN");
        System.out.println("Jumlah lapangan: " + jumlahLapangan);
        System.out.println("Jumlah penyewaan: " + jumlahPenyewaan);
        System.out.println("Total durasi disewa: "
                + Penyewaan.formatDurasi(totalMenitDisewa));
        System.out.println("Total nilai penyewaan: Rp "
                + FormatRupiah.format(totalNilaiPenyewaan));
        System.out.println("\nRINGKASAN PER LAPANGAN");

        for (int i = 0; i < jumlahLapangan; i++) {
            int jumlahUntukLapangan = 0;
            int menitUntukLapangan = 0;
            long nilaiUntukLapangan = 0;

            for (int j = 0; j < jumlahPenyewaan; j++) {
                if (daftarPenyewaan[j].getIdLapangan()
                        == daftarLapangan[i].getIdLapangan()) {
                    jumlahUntukLapangan++;
                    menitUntukLapangan += daftarPenyewaan[j].getLamaMenit();
                    nilaiUntukLapangan += daftarPenyewaan[j].getTotalBiaya();
                }
            }

            System.out.println(daftarLapangan[i].getNamaLapangan()
                    + " | " + jumlahUntukLapangan + " penyewaan"
                    + " | durasi " + Penyewaan.formatDurasi(menitUntukLapangan)
                    + " | Rp " + FormatRupiah.format(nilaiUntukLapangan));
        }
    }

    private Lapangan cariLapangan(int id) {
        int posisi = cariPosisiLapangan(id);
        if (posisi == -1) {
            return null;
        }
        return daftarLapangan[posisi];
    }

    private Lapangan bacaLapanganYangAda(Scanner scanner, String pesan) {
        while (true) {
            int id = bacaIdLapangan(scanner, pesan);
            if (id == INPUT_KEMBALI) {
                return null;
            }

            Lapangan lapangan = cariLapangan(id);
            if (lapangan != null) {
                return lapangan;
            }
            System.out.println("Lapangan dengan ID " + id
                    + " tidak ditemukan. Masukkan ID lapangan yang tertera.");
        }
    }

    private int cariPosisiLapangan(int id) {
        for (int i = 0; i < jumlahLapangan; i++) {
            if (daftarLapangan[i].getIdLapangan() == id) {
                return i;
            }
        }
        return -1;
    }

    private int cariIdLapanganKosong() {
        int id = 1;
        while (cariPosisiLapangan(id) != -1) {
            id++;
        }
        return id;
    }

    private int cariPosisiPenyewaan(int id) {
        for (int i = 0; i < jumlahPenyewaan; i++) {
            if (daftarPenyewaan[i].getIdPenyewaan() == id) {
                return i;
            }
        }
        return -1;
    }

    private int cariIdPenyewaanKosong() {
        int id = 1;
        while (cariPosisiPenyewaan(id) != -1) {
            id++;
        }
        return id;
    }

    private boolean adaPenyewaanUntukLapangan(int idLapangan) {
        for (int i = 0; i < jumlahPenyewaan; i++) {
            if (daftarPenyewaan[i].getIdLapangan() == idLapangan) {
                return true;
            }
        }
        return false;
    }

    private boolean jadwalBentrok(int idLapangan, LocalDate tanggal,
                                  LocalTime waktuMulai, int lamaMenit,
                                  int idPenyewaanDiabaikan) {
        LocalTime waktuSelesai = waktuMulai.plusMinutes(lamaMenit);

        for (int i = 0; i < jumlahPenyewaan; i++) {
            Penyewaan dataLama = daftarPenyewaan[i];
            boolean penyewaanLain = dataLama.getIdPenyewaan()
                    != idPenyewaanDiabaikan;
            boolean lapanganSama = dataLama.getIdLapangan() == idLapangan;
            boolean tanggalSama = dataLama.getTanggal().equals(tanggal);
            boolean waktuBeririsan = waktuMulai.isBefore(dataLama.getWaktuSelesai())
                    && waktuSelesai.isAfter(dataLama.getWaktuMulai());

            if (penyewaanLain && lapanganSama && tanggalSama && waktuBeririsan) {
                return true;
            }
        }
        return false;
    }

    private void tampilkanJadwalTerpakai(int idLapangan, LocalDate tanggal,
                                         int idPenyewaanDiabaikan) {
        int jumlahJadwal = 0;

        System.out.println("Jadwal yang sudah dipesan pada tanggal "
                + tanggal.format(FORMAT_TANGGAL) + ":");
        for (int i = 0; i < jumlahPenyewaan; i++) {
            Penyewaan data = daftarPenyewaan[i];
            boolean penyewaanLain = data.getIdPenyewaan() != idPenyewaanDiabaikan;

            if (penyewaanLain && data.getIdLapangan() == idLapangan
                    && data.getTanggal().equals(tanggal)) {
                System.out.printf("ID %d | %s | %s-%s%n",
                        data.getIdPenyewaan(), data.getNamaPenyewa(),
                        data.getWaktuMulai().format(FORMAT_WAKTU_TAMPIL),
                        data.getWaktuSelesai().format(FORMAT_WAKTU_TAMPIL));
                jumlahJadwal++;
            }
        }

        if (jumlahJadwal == 0) {
            System.out.println("Belum ada penyewaan pada tanggal tersebut.");
        }
    }

    private void tampilkanDetailPenyewaan(Penyewaan penyewaan) {
        Lapangan lapangan = cariLapangan(penyewaan.getIdLapangan());
        String namaLapangan = lapangan == null
                ? "Lapangan tidak tersedia" : lapangan.getNamaLapangan();

        System.out.println("ID penyewaan: " + penyewaan.getIdPenyewaan());
        System.out.println("Nama penyewa: " + penyewaan.getNamaPenyewa());
        System.out.println("Nomor telepon: " + penyewaan.getNomorTelepon());
        System.out.println("Lapangan: " + namaLapangan
                + " (ID " + penyewaan.getIdLapangan() + ")");
        System.out.println("Tanggal: " + penyewaan.getTanggal().format(FORMAT_TANGGAL));
        System.out.println("Waktu: " + penyewaan.getWaktuMulai().format(FORMAT_WAKTU_TAMPIL)
                + "-" + penyewaan.getWaktuSelesai().format(FORMAT_WAKTU_TAMPIL));
        System.out.println("Lama sewa: " + penyewaan.getDurasiTeks());
        System.out.println("Total biaya: Rp "
                + FormatRupiah.format(penyewaan.getTotalBiaya()));
        System.out.println();
    }

    private void tampilkanPetunjukKembali() {
        System.out.println("Ketik K kapan saja untuk kembali ke menu utama.");
    }

    private int bacaAngka(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String masukan = scanner.nextLine().trim();

            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return INPUT_KEMBALI;
            }

            try {
                return Integer.parseInt(masukan);
            } catch (NumberFormatException e) {
                System.out.println("Masukan harus berupa angka bulat.");
            }
        }
    }

    private int bacaIdLapangan(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String masukan = scanner.nextLine().trim();

            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return INPUT_KEMBALI;
            }

            try {
                return Integer.parseInt(masukan);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan ID lapangan yang tertera.");
            }
        }
    }

    private int bacaAngkaDalamRentang(Scanner scanner, String pesan,
                                      int minimum, int maksimum) {
        while (true) {
            int angka = bacaAngka(scanner, pesan);
            if (angka == INPUT_KEMBALI) {
                return INPUT_KEMBALI;
            }
            if (angka >= minimum && angka <= maksimum) {
                return angka;
            }
            System.out.println("Masukkan angka dari " + minimum + " sampai " + maksimum + ".");
        }
    }

    private int bacaDurasi(Scanner scanner) {
        while (true) {
            System.out.print("Lama sewa (jam:menit, contoh 1:30, maksimal 14:00): ");
            String masukan = scanner.nextLine().trim();

            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return INPUT_KEMBALI;
            }

            try {
                LocalTime durasi = LocalTime.parse(masukan, FORMAT_WAKTU_INPUT);
                int durasiMenit = durasi.getHour() * 60 + durasi.getMinute();
                int durasiMaksimal = (JAM_TUTUP - JAM_BUKA) * 60;

                if (durasiMenit > 0 && durasiMenit <= durasiMaksimal) {
                    return durasiMenit;
                }
                System.out.println("Lama sewa harus lebih dari 0 dan maksimal 14:00.");
            } catch (DateTimeParseException e) {
                System.out.println("Format durasi tidak valid. Contoh yang benar: 1:30.");
            }
        }
    }

    private LocalTime bacaWaktuMulai(Scanner scanner, int lamaMenit) {
        LocalTime waktuPalingAwal = LocalTime.of(JAM_BUKA, 0);
        LocalTime waktuPalingAkhir = LocalTime.of(JAM_TUTUP, 0)
                .minusMinutes(lamaMenit);
        String pesan = "Jam mulai sewa yang tersedia ("
                + waktuPalingAwal.format(FORMAT_WAKTU_TAMPIL) + "-"
                + waktuPalingAkhir.format(FORMAT_WAKTU_TAMPIL) + "): ";

        while (true) {
            System.out.print(pesan);
            String masukan = scanner.nextLine().trim();
            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return null;
            }

            try {
                LocalTime waktuMulai = LocalTime.parse(masukan, FORMAT_WAKTU_INPUT);
                if (!waktuMulai.isBefore(waktuPalingAwal)
                        && !waktuMulai.isAfter(waktuPalingAkhir)) {
                    return waktuMulai;
                }
                System.out.println("Jam mulai harus antara "
                        + waktuPalingAwal.format(FORMAT_WAKTU_TAMPIL) + "-"
                        + waktuPalingAkhir.format(FORMAT_WAKTU_TAMPIL) + ".");
            } catch (DateTimeParseException e) {
                System.out.println("Format waktu tidak valid. Contoh: 8:30.");
            }
        }
    }

    private long bacaHarga(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String masukan = scanner.nextLine().trim();

            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return -1;
            }

            try {
                long harga = Long.parseLong(masukan);
                if (harga > 0) {
                    return harga;
                }
                System.out.println("Harga harus lebih dari nol.");
            } catch (NumberFormatException e) {
                System.out.println("Harga harus berupa angka bulat.");
            }
        }
    }

    private String bacaTeks(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = scanner.nextLine().trim();
            if (teks.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return null;
            }
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("Masukan tidak boleh kosong.");
        }
    }

    private String bacaTelepon(Scanner scanner) {
        while (true) {
            String telepon = bacaTeks(scanner, "Nomor telepon (8-15 angka): ");
            if (telepon == null) {
                return null;
            }
            boolean semuaAngka = true;

            for (int i = 0; i < telepon.length(); i++) {
                if (telepon.charAt(i) < '0' || telepon.charAt(i) > '9') {
                    semuaAngka = false;
                }
            }

            if (semuaAngka && telepon.length() >= 8 && telepon.length() <= 15) {
                return telepon;
            }
            System.out.println("Nomor telepon harus berisi 8 sampai 15 angka.");
        }
    }

    private LocalDate bacaTanggal(Scanner scanner) {
        while (true) {
            System.out.print("Tanggal sewa (dd-MM-yyyy): ");
            String masukan = scanner.nextLine().trim();

            if (masukan.equalsIgnoreCase("K")) {
                System.out.println("Kembali ke menu utama.");
                return null;
            }

            try {
                LocalDate tanggal = LocalDate.parse(masukan, FORMAT_TANGGAL);
                if (tanggal.isBefore(LocalDate.now())) {
                    System.out.println("Tanggal sewa tidak boleh sudah lewat.");
                } else {
                    return tanggal;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Tanggal tidak valid. Contoh format: 25-12-2026.");
            }
        }
    }
}

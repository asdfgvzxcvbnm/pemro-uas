import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SistemPenyewaan sistem = new SistemPenyewaan();
        boolean programBerjalan = true;

        tampilkanJudul();

        while (programBerjalan) {
            tampilkanMenu();
            int pilihan = bacaAngka(scanner, "Pilih menu: ");

            switch (pilihan) {
                case 1:
                    sistem.tampilkanDaftarLapangan();
                    break;
                case 2:
                    sistem.tambahLapangan(scanner);
                    break;
                case 3:
                    sistem.ubahLapangan(scanner);
                    break;
                case 4:
                    sistem.hapusLapangan(scanner);
                    break;
                case 5:
                    sistem.tambahPenyewaan(scanner);
                    break;
                case 6:
                    sistem.tampilkanDaftarPenyewaan();
                    break;
                case 7:
                    sistem.ubahPenyewaan(scanner);
                    break;
                case 8:
                    sistem.hapusPenyewaan(scanner);
                    break;
                case 9:
                    sistem.cariPenyewaan(scanner);
                    break;
                case 10:
                    sistem.urutkanPenyewaan(scanner);
                    break;
                case 11:
                    sistem.tampilkanLaporan();
                    break;
                case 0:
                    System.out.println("Terima kasih. Program selesai.");
                    programBerjalan = false;
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia. Masukkan angka 0 sampai 11.");
            }
        }

        scanner.close();
    }

    private static void tampilkanJudul() {
        System.out.println("============================================");
        System.out.println(" SISTEM PENYEWAAN LAPANGAN OLAHRAGA");
        System.out.println("============================================");
    }

    private static void tampilkanMenu() {
        System.out.println();
        System.out.println("--------------- MENU UTAMA ----------------");
        System.out.println("1. Tampilkan daftar lapangan");
        System.out.println("2. Tambah lapangan");
        System.out.println("3. Ubah data lapangan");
        System.out.println("4. Hapus lapangan");
        System.out.println("5. Buat penyewaan");
        System.out.println("6. Tampilkan daftar penyewaan");
        System.out.println("7. Ubah data penyewaan");
        System.out.println("8. Hapus penyewaan");
        System.out.println("9. Cari penyewaan");
        System.out.println("10. Urutkan penyewaan");
        System.out.println("11. Laporan dan rekapitulasi");
        System.out.println("0. Keluar");
    }

    private static int bacaAngka(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String masukan = scanner.nextLine().trim();

            try {
                return Integer.parseInt(masukan);
            } catch (NumberFormatException e) {
                System.out.println("Masukan harus berupa angka.");
            }
        }
    }
}

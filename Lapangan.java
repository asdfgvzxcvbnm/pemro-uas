public class Lapangan {

    private int idLapangan;
    private String namaLapangan;
    private String jenisOlahraga;
    private long hargaPerJam;

    public Lapangan(int idLapangan, String namaLapangan, String jenisOlahraga,
                    long hargaPerJam) {
        this.idLapangan = idLapangan;
        this.namaLapangan = namaLapangan;
        this.jenisOlahraga = jenisOlahraga;
        this.hargaPerJam = hargaPerJam;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public String getNamaLapangan() {
        return namaLapangan;
    }

    public void setNamaLapangan(String namaLapangan) {
        this.namaLapangan = namaLapangan;
    }

    public String getJenisOlahraga() {
        return jenisOlahraga;
    }

    public void setJenisOlahraga(String jenisOlahraga) {
        this.jenisOlahraga = jenisOlahraga;
    }

    public long getHargaPerJam() {
        return hargaPerJam;
    }

    public void setHargaPerJam(long hargaPerJam) {
        this.hargaPerJam = hargaPerJam;
    }

    @Override
    public String toString() {
        return "ID " + idLapangan + " | " + namaLapangan + " | "
                + jenisOlahraga + " | Rp " + FormatRupiah.format(hargaPerJam) + "/jam";
    }
}

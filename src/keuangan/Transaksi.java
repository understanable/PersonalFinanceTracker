// Transaksi.java
public class Transaksi {
    private String tanggal;     // format yyyy-MM-dd
    private String kategori;
    private String keterangan;
    private double nominal;
    private String tipe;        // "Pemasukan" / "Pengeluaran"

    public Transaksi(String tanggal, String kategori, String keterangan,
                     double nominal, String tipe) throws DataTidakValidException {
        if (tanggal.trim().isEmpty() || kategori.trim().isEmpty())
            throw new DataTidakValidException("Tanggal dan kategori wajib diisi");
        if (nominal <= 0)
            throw new DataTidakValidException("Nominal harus lebih dari 0");
        this.tanggal = tanggal.trim();
        this.kategori = kategori.trim();
        this.keterangan = keterangan.trim();
        this.nominal = nominal;
        this.tipe = tipe;
    }

    // getter semua field + setter bila perlu

    public String toCsv() {
        // koma pada keterangan diganti agar CSV tidak rusak (String operation)
        return tanggal + "," + kategori + "," + keterangan.replace(",", ";")
               + "," + nominal + "," + tipe;
    }
}
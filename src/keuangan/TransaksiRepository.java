// TransaksiRepository.java
package keuangan;

import java.io.*;
import java.util.*;

public class TransaksiRepository {
    private final List<Transaksi> daftar = new ArrayList<>();
    private final String namaFile;

    public TransaksiRepository(String namaFile) { this.namaFile = namaFile; }

    // CREATE, READ, UPDATE, DELETE
    public void tambah(Transaksi t) { daftar.add(t); }
    public List<Transaksi> semua() { return daftar; }
    public void ubah(int index, Transaksi t) { daftar.set(index, t); }
    public void hapus(int index) { daftar.remove(index); }

    // Pencarian: String operation
    public List<Transaksi> cari(String kata) {
        List<Transaksi> hasil = new ArrayList<>();
        String k = kata.toLowerCase().trim();
        for (Transaksi t : daftar)
            if (t.getKategori().toLowerCase().contains(k)
                || t.getKeterangan().toLowerCase().contains(k))
                hasil.add(t);
        return hasil;
    }

    // Rekap per kategori: HashMap
    public Map<String, Double> rekapPerKategori() {
        Map<String, Double> rekap = new HashMap<>();
        for (Transaksi t : daftar)
            rekap.merge(t.getKategori(), t.getNominal(), Double::sum);
        return rekap;
    }

    // File I/O
    public void simpan() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            bw.write("tanggal,kategori,keterangan,nominal,tipe");
            bw.newLine();
            for (Transaksi t : daftar) {
                bw.write(t.toCsv());
                bw.newLine();
            }
        }
    }

    public void muat() throws IOException {
        File f = new File(namaFile);
        if (!f.exists()) return;
        daftar.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine(); // lewati header
            String baris;
            while ((baris = br.readLine()) != null) {
                String[] p = baris.split(",");
                try {
                    daftar.add(new Transaksi(p[0], p[1], p[2],
                               Double.parseDouble(p[3]), p[4]));
                } catch (DataTidakValidException | NumberFormatException
                         | ArrayIndexOutOfBoundsException e) {
                    System.err.println("Baris dilewati: " + baris);
                }
            }
        }
    }
}
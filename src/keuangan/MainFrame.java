// MainFrame.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final TransaksiRepository repo = new TransaksiRepository("keuangan.csv");
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Tanggal", "Kategori", "Keterangan", "Nominal", "Tipe"}, 0);
    private final JTable tabel = new JTable(model);

    private final JTextField tfTanggal = new JTextField(10);
    private final JTextField tfKategori = new JTextField(10);
    private final JTextField tfKeterangan = new JTextField(15);
    private final JTextField tfNominal = new JTextField(10);
    private final JComboBox<String> cbTipe =
        new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
    private final JLabel lblSaldo = new JLabel("Saldo: 0");

    public MainFrame() {
        setTitle("Pencatat Keuangan Pribadi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // 1. panel form (NORTH): field input + tombol Tambah, Ubah, Hapus, Simpan
        // 2. JScrollPane(tabel) (CENTER)
        // 3. lblSaldo (SOUTH)
        // 4. ActionListener tiap tombol, klik baris tabel -> isi form
        try { repo.muat(); } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat: " + e.getMessage());
        }
        refreshTabel();
        pack();
        setLocationRelativeTo(null);
    }

    private void tambah() {
        try {
            double nominal = Double.parseDouble(tfNominal.getText().trim());
            repo.tambah(new Transaksi(tfTanggal.getText(), tfKategori.getText(),
                tfKeterangan.getText(), nominal, (String) cbTipe.getSelectedItem()));
            refreshTabel();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka");
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void refreshTabel() {
        model.setRowCount(0);
        double saldo = 0;
        for (Transaksi t : repo.semua()) {
            model.addRow(new Object[]{t.getTanggal(), t.getKategori(),
                t.getKeterangan(), t.getNominal(), t.getTipe()});
            saldo += t.getTipe().equals("Pemasukan") ? t.getNominal() : -t.getNominal();
        }
        lblSaldo.setText(String.format("Saldo: Rp %,.0f", saldo));
    }

    // ubah(), hapus(), simpan() menyusul pada iterasi berikutnya
}

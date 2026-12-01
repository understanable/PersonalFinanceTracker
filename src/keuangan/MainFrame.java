// MainFrame.java
package keuangan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private final TransaksiRepository repo = new TransaksiRepository("keuangan.csv");
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Tanggal", "Kategori", "Keterangan", "Nominal", "Tipe"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<Transaksi> tampilanSaatIni = new ArrayList<>();

    private final JTextField tfTanggal = new JTextField(10);
    private final JTextField tfKategori = new JTextField(10);
    private final JTextField tfKeterangan = new JTextField(15);
    private final JTextField tfNominal = new JTextField(10);
    private final JComboBox<String> cbTipe =
        new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
    private final JTextField tfCari = new JTextField(15);
    private final JLabel lblSaldo = new JLabel("Saldo: Rp 0");

    public MainFrame() {
        setTitle("Pencatat Keuangan Pribadi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // 1. Panel form (NORTH): field input + tombol CRUD + pencarian & rekap
        JPanel panelUtara = new JPanel(new BorderLayout(6, 6));
        panelUtara.setBorder(new EmptyBorder(10, 10, 4, 10));

        JPanel panelInput = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfTanggal.setToolTipText("Format: yyyy-MM-dd (contoh: 2026-12-01)");

        tambahField(panelInput, gbc, 0, 0, "Tanggal:", tfTanggal);
        tambahField(panelInput, gbc, 2, 0, "Kategori:", tfKategori);
        tambahField(panelInput, gbc, 4, 0, "Tipe:", cbTipe);
        tambahField(panelInput, gbc, 0, 1, "Nominal:", tfNominal);
        gbc.gridwidth = 3;
        tambahField(panelInput, gbc, 2, 1, "Keterangan:", tfKeterangan);
        gbc.gridwidth = 1;

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnSimpan = new JButton("Simpan CSV");
        JButton btnBersihkan = new JButton("Bersihkan");

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnBersihkan);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Semua");
        JButton btnRekap = new JButton("Rekap Kategori");
        panelCari.add(new JLabel("Cari:"));
        panelCari.add(tfCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);
        panelCari.add(btnRekap);

        JPanel panelAksi = new JPanel(new BorderLayout());
        panelAksi.add(panelTombol, BorderLayout.WEST);
        panelAksi.add(panelCari, BorderLayout.EAST);

        panelUtara.add(panelInput, BorderLayout.CENTER);
        panelUtara.add(panelAksi, BorderLayout.SOUTH);
        add(panelUtara, BorderLayout.NORTH);

        // 2. JScrollPane(tabel) (CENTER)
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setPreferredSize(new Dimension(780, 300));
        scrollPane.setBorder(new EmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        // 3. lblSaldo (SOUTH)
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 14f));
        lblSaldo.setBorder(new EmptyBorder(4, 10, 10, 10));
        add(lblSaldo, BorderLayout.SOUTH);

        // 4. ActionListener tiap tombol & listener klik baris tabel
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnSimpan.addActionListener(e -> simpan());
        btnBersihkan.addActionListener(e -> kosongkanForm());
        btnCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> {
            tfCari.setText("");
            refreshTabel();
        });
        btnRekap.addActionListener(e -> tampilkanRekap());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        try {
            repo.muat();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat: " + e.getMessage());
        }
        refreshTabel();
        pack();
        setLocationRelativeTo(null);
    }

    private void tambahField(JPanel panel, GridBagConstraints gbc, int x, int y,
                             String label, JComponent field) {
        int savedGridWidth = gbc.gridwidth;
        gbc.gridwidth = 1;
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = x + 1;
        gbc.gridwidth = savedGridWidth;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private Transaksi buatTransaksiDariForm() throws DataTidakValidException {
        double nominal = Double.parseDouble(tfNominal.getText().trim());
        return new Transaksi(
            tfTanggal.getText(),
            tfKategori.getText(),
            tfKeterangan.getText(),
            nominal,
            (String) cbTipe.getSelectedItem()
        );
    }

    private void tambah() {
        try {
            repo.tambah(buatTransaksiDariForm());
            refreshTabel();
            kosongkanForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka");
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void ubah() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin diubah terlebih dahulu");
            return;
        }
        try {
            Transaksi terpilih = tampilanSaatIni.get(row);
            int indexAsli = repo.semua().indexOf(terpilih);
            repo.ubah(indexAsli, buatTransaksiDariForm());
            refreshTabel();
            kosongkanForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka");
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void hapus() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus terlebih dahulu");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus transaksi terpilih?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            Transaksi terpilih = tampilanSaatIni.get(row);
            int indexAsli = repo.semua().indexOf(terpilih);
            repo.hapus(indexAsli);
            refreshTabel();
            kosongkanForm();
        }
    }

    private void simpan() {
        try {
            repo.simpan();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke keuangan.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void cari() {
        String kata = tfCari.getText();
        if (kata.trim().isEmpty()) {
            refreshTabel();
        } else {
            tampilkanDaftar(repo.cari(kata));
        }
    }

    private void tampilkanRekap() {
        Map<String, Double> rekap = repo.rekapPerKategori();
        if (rekap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data transaksi.");
            return;
        }
        StringBuilder sb = new StringBuilder("Rekap Total Nominal per Kategori:\n\n");
        for (Map.Entry<String, Double> entry : rekap.entrySet()) {
            sb.append(String.format("- %s: Rp %,.0f%n", entry.getKey(), entry.getValue()));
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Rekap Kategori",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        if (row == -1 || row >= tampilanSaatIni.size()) {
            return;
        }
        Transaksi t = tampilanSaatIni.get(row);
        tfTanggal.setText(t.getTanggal());
        tfKategori.setText(t.getKategori());
        tfKeterangan.setText(t.getKeterangan());
        tfNominal.setText(String.valueOf(t.getNominal()));
        cbTipe.setSelectedItem(t.getTipe());
    }

    private void kosongkanForm() {
        tfTanggal.setText("");
        tfKategori.setText("");
        tfKeterangan.setText("");
        tfNominal.setText("");
        cbTipe.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void refreshTabel() {
        tampilkanDaftar(repo.semua());
    }

    private void tampilkanDaftar(List<Transaksi> daftar) {
        tampilanSaatIni = new ArrayList<>(daftar);
        model.setRowCount(0);
        for (Transaksi t : tampilanSaatIni) {
            model.addRow(new Object[]{
                t.getTanggal(),
                t.getKategori(),
                t.getKeterangan(),
                String.format("Rp %,.0f", t.getNominal()),
                t.getTipe()
            });
        }
        double saldo = 0;
        for (Transaksi t : repo.semua()) {
            saldo += t.getTipe().equals("Pemasukan") ? t.getNominal() : -t.getNominal();
        }
        lblSaldo.setText(String.format("Saldo: Rp %,.0f", saldo));
    }
}

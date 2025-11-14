package controller;

import dao.MedicineDao;
import model.Medicine;
import java.io.*;
import java.sql.SQLException;

public class MedicineController {

    private final MedicineDao dao;
    private final Scanner sc = new Scanner(System.in);

    public MedicineController(MedicineDao dao) {
        this.dao = dao;
    }

    // =============================
    // MENU UTAMA
    // =============================
    public void showMenu() {
        while (true) {
            System.out.println("\n=== MENU MEDICINE ===");
            System.out.println("1. List Medicine");
            System.out.println("2. Search Medicine");
            System.out.println("3. Add Medicine");
            System.out.println("4. Edit Medicine");
            System.out.println("5. Delete Medicine");
            System.out.println("0. Kembali");

            System.out.print("Pilih: ");
            int c = Integer.parseInt(sc.nextLine());

            switch (c) {
                case 1 -> list();
                case 2 -> search();
                case 3 -> add();
                case 4 -> edit();
                case 5 -> delete();
                case 0 -> { return; }
                default -> System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    // =============================
    // LIST
    // =============================
    private void list() {
        System.out.println("\n=== LIST MEDICINE ===");
        List<Medicine> rows = dao.findAll();

        for (Medicine m : rows) {
            printRow(m);
        }
    }

    // =============================
    // SEARCH
    // =============================
    private void search() {
        System.out.print("Cari nama: ");
        String q = sc.nextLine();

        List<Medicine> rows = dao.searchByName(q);

        System.out.println("\n=== HASIL PENCARIAN ===");
        for (Medicine m : rows) {
            printRow(m);
        }
    }

    // =============================
    // ADD
    // =============================
    private void add() {
        Medicine m = new Medicine();

        System.out.println("\n=== TAMBAH MEDICINE ===");
        System.out.print("Nama: ");
        m.name = sc.nextLine();

        System.out.print("Unit (tablet/botol/etc): ");
        m.unit = sc.nextLine();

        System.out.print("Harga: ");
        m.price = new BigDecimal(sc.nextLine());

        System.out.print("Stock: ");
        m.stock = Integer.parseInt(sc.nextLine());

        System.out.print("Min Stock: ");
        m.minStock = Integer.parseInt(sc.nextLine());

        System.out.print("Expiry (YYYY-MM-DD): ");
        m.expiryDate = LocalDate.parse(sc.nextLine());

        dao.insert(m);

        System.out.println("✔ Obat berhasil ditambahkan!");
    }

    // =============================
    // EDIT
    // =============================
    private void edit() {
        System.out.print("Masukkan ID yang akan diedit: ");
        long id = Long.parseLong(sc.nextLine());

        Medicine m = dao.findById(id);

        if (m == null) {
            System.out.println("❌ Obat tidak ditemukan!");
            return;
        }

        System.out.println("\n=== EDIT OBAT === (kosongkan untuk skip)");

        System.out.print("Nama (" + m.name + "): ");
        String name = sc.nextLine();
        if (!name.isEmpty()) m.name = name;

        System.out.print("Unit (" + m.unit + "): ");
        String unit = sc.nextLine();
        if (!unit.isEmpty()) m.unit = unit;

        System.out.print("Harga (" + m.price + "): ");
        String price = sc.nextLine();
        if (!price.isEmpty()) m.price = new BigDecimal(price);

        System.out.print("Stock (" + m.stock + "): ");
        String stock = sc.nextLine();
        if (!stock.isEmpty()) m.stock = Integer.parseInt(stock);

        System.out.print("Min Stock (" + m.minStock + "): ");
        String min = sc.nextLine();
        if (!min.isEmpty()) m.minStock = Integer.parseInt(min);

        System.out.print("Expiry (" + m.expiryDate + "): ");
        String exp = sc.nextLine();
        if (!exp.isEmpty()) m.expiryDate = LocalDate.parse(exp);

        dao.update(m);

        System.out.println("✔ Obat berhasil diperbarui!");
    }

    // =============================
    // DELETE
    // =============================
    private void delete() {
        System.out.print("Masukkan ID yang akan dihapus: ");
        long id = Long.parseLong(sc.nextLine());

        Medicine m = dao.findById(id);
        if (m == null) {
            System.out.println("❌ Data tidak ditemukan!");
            return;
        }

        dao.delete(id);
        System.out.println("✔ Berhasil menghapus.");
    }

    // =============================
    // HELPER PRINT
    // =============================
    private void printRow(Medicine m) {
        System.out.printf(
            "[%d] %s | %s | %s | stock=%d | min=%d | exp=%s%n",
            m.id, m.name, m.unit, m.price, m.stock, m.minStock, m.expiryDate
        );
    }
}
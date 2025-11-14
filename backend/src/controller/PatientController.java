package controller;

import dao.PatientDao;
import model.Patient;
import java.io.*;
import java.sql.SQLException;

public class PatientController {

    private final PatientDao dao;
    private final Scanner sc = new Scanner(System.in);

    public PatientController(PatientDao dao) {
        this.dao = dao;
    }

    // ====================================
    // MENU UTAMA Patient
    // ====================================
    public void showMenu() {
        while (true) {
            System.out.println("\n=== MENU PATIENT ===");
            System.out.println("1. List Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Add Patient");
            System.out.println("4. Edit Patient");
            System.out.println("5. Delete Patient");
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
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }

    // ====================================
    // LIST
    // ====================================
    private void list() {
        System.out.println("\n=== LIST PATIENT ===");
        List<Patient> rows = dao.findAll();

        for (Patient p : rows) {
            printRow(p);
        }
    }

    // ====================================
    // SEARCH
    // ====================================
    private void search() {
        System.out.print("Cari nama: ");
        String q = sc.nextLine();

        List<Patient> rows = dao.searchByName(q);

        System.out.println("\n=== HASIL PENCARIAN ===");
        for (Patient p : rows) {
            printRow(p);
        }
    }

    // ====================================
    // ADD
    // ====================================
    private void add() {
        Patient p = new Patient();

        System.out.println("\n=== TAMBAH Patient ===");
        System.out.print("Nama: ");
        p.name = sc.nextLine();

        System.out.print("Tanggal Lahir (YYYY-MM-DD): ");
        p.birthDate = LocalDate.parse(sc.nextLine());

        System.out.print("Alamat: ");
        p.address = sc.nextLine();

        System.out.print("Nomor HP: ");
        p.phone = sc.nextLine();

        dao.insert(p);

        System.out.println("✔ Patient berhasil ditambahkan!");
    }

    // ====================================
    // EDIT
    // ====================================
    private void edit() {
        System.out.print("Masukkan ID yang akan diedit: ");
        long id = Long.parseLong(sc.nextLine());

        Patient p = dao.findById(id);

        if (p == null) {
            System.out.println("❌ Patient tidak ditemukan!");
            return;
        }

        System.out.println("\n=== EDIT Patient === (kosongkan untuk skip)");

        System.out.print("Nama (" + p.name + "): ");
        String name = sc.nextLine();
        if (!name.isEmpty()) p.name = name;

        System.out.print("Tanggal Lahir (" + p.birthDate + "): ");
        String birth = sc.nextLine();
        if (!birth.isEmpty()) p.birthDate = LocalDate.parse(birth);

        System.out.print("Alamat (" + p.address + "): ");
        String addr = sc.nextLine();
        if (!addr.isEmpty()) p.address = addr;

        System.out.print("Nomor HP (" + p.phone + "): ");
        String phone = sc.nextLine();
        if (!phone.isEmpty()) p.phone = phone;

        dao.update(p);

        System.out.println("✔ Patient berhasil diperbarui!");
    }

    // ====================================
    // DELETE
    // ====================================
    private void delete() {
        System.out.print("Masukkan ID yang akan dihapus: ");
        long id = Long.parseLong(sc.nextLine());

        Patient p = dao.findById(id);
        if (p == null) {
            System.out.println("❌ Data tidak ditemukan!");
            return;
        }

        dao.delete(id);
        System.out.println("✔ Patient berhasil dihapus.");
    }

    // ====================================
    // HELPER PRINT
    // ====================================
    private void printRow(Patient p) {
        System.out.printf(
            "[%d] %s | %s | %s | %s%n",
            p.id, p.name, p.birthDate, p.address, p.phone
        );
    }   
}
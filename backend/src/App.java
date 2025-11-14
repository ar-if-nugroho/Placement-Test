package app;

import backend.controller.MedicineController;
import backend.controller.PatientController;
import backend.dao.MedicineDao;
import backend.dao.PatientDao;
import backend.db.Db;

import java.sql.Connection;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Koneksi DB
        Connection conn = Db.getConnection();

        // DAO
        MedicineDao medicineDao = new MedicineDao(conn);
        PatientDao patientDao = new PatientDao(conn);

        // Controller
        MedicineController medicineController = new MedicineController(medicineDao);
        PatientController patientController = new PatientController(patientDao);

        // ===== MENU UTAMA =====
        while (true) {
            System.out.println("\n=== APLIKASI APOTEK SEHAT SENTOSA ===");
            System.out.println("1. Kelola Obat");
            System.out.println("2. Kelola Patient");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            String choose = sc.nextLine();

            switch (choose) {
                case "1" -> medicineController.showMenu();
                case "2" -> patientController.showMenu();
                case "0" -> {
                    System.out.println("Keluar...");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }
}
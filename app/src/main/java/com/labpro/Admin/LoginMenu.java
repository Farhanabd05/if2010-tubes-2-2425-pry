package com.labpro.Admin;
import java.util.Scanner;

import com.labpro.DataLoaderSaver.DataLoader;

/**
 * LoginMenu – men‐load data XML, lalu meminta user memilih:
 *   1 = Admin
 *   2 = Kurir
 *
 * Jika “1”, akan lanjut ke AdminLoginPage (stub);
 * Jika “2”, akan lanjut ke CourierLoginPage (stub);
 * Jika pilihan selain 1/2, program diakhiri.
 */


public class LoginMenu {
/**       /**
     * Berdasar input (1 atau 2), kembalikan UserRole yang sesuai.
     * Jika selain 1/2, kembalikan INVALID.
     */
    public static UserRole selectRole(int choice) {
        switch (choice) {
            case 1:
                return UserRole.ADMIN;
            case 2:
                return UserRole.COURIER;
            default:
                return UserRole.INVALID;
        }
    }

    /**
     * Main flow:
     * 1) Baca folderPath dari console
     * 2) Panggil DataLoader.loadData(folderPath)
     *    - Jika false, cetak error & keluar
     * 3) Jika true, tampilkan “Pilih peran”
     * 4) Baca angka dari console
     * 5) Panggil selectRole(...) → kembalikan UserRole
     * 6) Jika ADMIN → TODO: panggil AdminLoginPage
     *    Jika COURIER → TODO: panggil CourierLoginPage
     *    Jika INVALID → informasikan pilihan tidak valid & keluar
     */
        public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1) Input path folder XML
        System.out.print("Masukkan folder XML (contoh: data/xml): ");
        String folderPath = scanner.nextLine();

        // 2) Load data
        boolean loaded = DataLoader.loadData(folderPath, "XML");
        if (!loaded) {
            System.err.println("Gagal memuat data XML dari \"" + folderPath + "\". Program dihentikan.");
            scanner.close();
            return;
        }

        // 3) Jika berhasil, tampilkan pilihan
        System.out.println("=== Data berhasil dimuat ===");
        System.out.println("Pilih peran untuk login:");
        System.out.println("  1. Admin");
        System.out.println("  2. Kurir");
        System.out.print("Masukkan pilihan (1/2): ");

        int pilihan = -1;
        try {
            pilihan = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException nfe) {
            pilihan = -1;
        }

        // 4) Tentukan peran
        UserRole role = selectRole(pilihan);
        switch (role) {
            case ADMIN:
                System.out.println(">> Anda memilih **Admin**. Lanjut ke halaman login Admin...");
                // TODO: panggil AdminLoginPage.java (kelak)
                // Contoh stub:
                // AdminLoginPage.show();
                break;

            case COURIER:
                System.out.println(">> Anda memilih **Kurir**. Lanjut ke halaman login Kurir...");
                // TODO: panggil CourierLoginPage.java (kelak)
                // Contoh stub:
                // CourierLoginPage.show();
                break;

            default:
                System.err.println("Pilihan tidak valid (harus 1 atau 2). Program dihentikan.");
                break;
        }

        scanner.close();
    }
}

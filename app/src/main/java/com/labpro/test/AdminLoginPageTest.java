package com.labpro.test;

import com.labpro.Controller.AdminLoginPage;

/**
 * AdminLoginPageTest – menguji metode validateAdminLogin(String).
 * Jalankan dengan:
 *   javac -d bin src/com/labpro/Admin/AdminLoginPage.java src/com/labpro/Admin/AdminLoginPageTest.java
 *   java -ea -cp bin com.labpro.Admin.AdminLoginPageTest
 * (opsi -ea untuk mengaktifkan assert)
 */
public class AdminLoginPageTest {
    public static void main(String[] args) {
        // Admin default yang valid adalah "admin" (case-insensitive)
        assert AdminLoginPage.validateAdminLogin("admin") 
            : "\"admin\" seharusnya valid sebagai username Admin"; 
        assert !AdminLoginPage.validateAdminLogin("Admin") 
            : "\"Admin\" (case-sensitive) seharusnya tidak valid"; 

        // Nama lain tidak valid
        assert !AdminLoginPage.validateAdminLogin("invalidUser") 
            : "\"invalidUser\" seharusnya tidak valid sebagai Admin";

        System.out.println("AdminLoginPageTest: Semua assert berhasil.");
    }
}


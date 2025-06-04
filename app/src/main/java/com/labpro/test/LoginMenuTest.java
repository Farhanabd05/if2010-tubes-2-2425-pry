package com.labpro.test;

import com.labpro.Admin.LoginMenu;
import com.labpro.Admin.UserRole;
/**
 * LoginMenuTest – menguji logika selectRole(int).
 * Jalankan dengan:
 *   java -ea com.labpro.Admin.LoginMenuTest
 * (opsi –ea untuk mengaktifkan assert)
 */
public class LoginMenuTest {
    public static void main(String[] args) {
        // 1) Pilihan 1 harusnya menghasilkan ADMIN
        UserRole result1 = LoginMenu.selectRole(1);
        assert result1 == UserRole.ADMIN 
            : "selectRole(1) seharusnya ADMIN, tetapi: " + result1;

        // 2) Pilihan 2 harusnya menghasilkan COURIER
        UserRole result2 = LoginMenu.selectRole(2);
        assert result2 == UserRole.COURIER 
            : "selectRole(2) seharusnya COURIER, tetapi: " + result2;

        // 3) Angka lain (0, 3, –1) menghasilkan INVALID
        UserRole r0 = LoginMenu.selectRole(0);
        assert r0 == UserRole.INVALID 
            : "selectRole(0) seharusnya INVALID, tetapi: " + r0;

        UserRole r3 = LoginMenu.selectRole(3);
        assert r3 == UserRole.INVALID 
            : "selectRole(3) seharusnya INVALID, tetapi: " + r3;

        UserRole rNeg = LoginMenu.selectRole(-5);
        assert rNeg == UserRole.INVALID 
            : "selectRole(-5) seharusnya INVALID, tetapi: " + rNeg;

        System.out.println("LoginMenuTest: Semua assert berhasil.");
    }
}

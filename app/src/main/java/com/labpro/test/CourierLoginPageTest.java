package com.labpro.test;

import com.labpro.Admin.LoginMenu;
import com.labpro.Admin.UserRole;
import com.labpro.Controller.CourierLoginPage;
import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import java.time.LocalDate;

/**
 * CourierLoginPageTest – menguji metode validateCourierLogin(String).
 * Jalankan dengan:
 *   javac -d bin src/com/labpro/Admin/CourierLoginPage.java src/com/labpro/Admin/CourierLoginPageTest.java
 *   java -ea -cp bin com.labpro.Admin.CourierLoginPageTest
 */
public class CourierLoginPageTest {
    public static void main(String[] args) {
        Admin admin = Admin.getInstance();

        // 1) Tambahkan satu kurir ke dalam repository (misal id=1, name="TestCourier")
        Courier testCourier = new Courier(
            1,                      // id
            "TestCourier",          // nama
            Gender.MALE,            // gender (enum)
            "1234567890",          // nomor telepon (valid)
            null,                   // tanggal_lahir (placeholder: belum ada field)
            LocalDate.now(),       // foto (placeholder)
            false                   // isDeleted (default: false)
        );
        admin.addCourier(testCourier);

        // 2) Pengujian:
        //  - "TestCourier" harus valid
        assert CourierLoginPage.validateCourierLogin("TestCourier") 
            : "\"TestCourier\" seharusnya valid karena sudah ditambahkan ke repository";

        //  - Case-insensitive juga valid
        assert !CourierLoginPage.validateCourierLogin("testcourier") 
            : "\"testcourier\" (case-sensitive) seharusnya tidak valid";

        //  - Nama lain tidak valid
        assert !CourierLoginPage.validateCourierLogin("UnknownCourier") 
            : "\"UnknownCourier\" seharusnya tidak valid karena tidak terdaftar";

        System.out.println("CourierLoginPageTest: Semua assert berhasil.");
    }
}

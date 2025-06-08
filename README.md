# Tugas Besar 2 IF2010 — Purryvate Purropurrty 🐾

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-26A69A?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

## 📦 Deskripsi Aplikasi

**OWLMS (OWCA Logistics Management System)** adalah aplikasi desktop berbasis **JavaFX** yang dirancang untuk mempermudah pengelolaan alur pengiriman barang, mulai dari:

- **Pembuatan dan penugasan parsel ke kurir**
- **Pelacakan status pengiriman** secara real-time (Menunggu Konfirmasi, Diproses, Menunggu Kurir, Dikirim, Tiba di Tujuan, Gagal)

Semua data disimpan secara lokal menggunakan format **XML/JSON** yang diakses melalui pola desain **Adapter Pattern** dan **Generics Repository**, sehingga fleksibel dan mudah diperluas.

## ⚙️ Prasyarat

Pastikan Anda telah menginstal:

- ☕ **Java Development Kit (JDK)** versi 8 atau lebih tinggi  
- 🎨 **JavaFX SDK**  
- 🔧 **Apache Maven**

---

## 🚀 Cara Menjalankan

1. Buka terminal dan clone repository:

   ```bash
   git clone https://github.com/Labpro-21/if2010-tubes-2-2425-pry
   ```

2. Masuk ke directory /app/ lalu masukkan command berikut

   ```bash
   mvn compile exec:java -Dexec.mainClass="com.labpro.test.LoginControllerTest" -Dexec.args="--add-exports javafx.graphics/com.sun.javafx.application=ALL-UNNAMED"
   ```

---

## 👨‍💻 Tim Pengembang

| NIM        | Nama Lengkap                   |
|------------|--------------------------------|
| 13523006   | William Andrian Dharma T       |
| 13523022   | Kenneth Ricardo Chandra        |
| 13523032   | Nathan Jovial Hartono          |
| 13523042   | Abdullah Farhan                |
| 13523052   | Adhimas Aryo Bimo              |

---

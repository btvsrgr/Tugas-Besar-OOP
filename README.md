# Tugas-Besar-OOP

## Tentang Program

**Nangor Blast** adalah permainan bergaya Bomberman dengan tampilan GUI (Java Swing, gaya pixel art) yang dibuat dengan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek. Pemain mengendalikan Deeper yang menjelajahi map **Green Garden**: pasang bomb untuk menghancurkan block, kalahkan seluruh Normal Enemy dan Boss Draco, lalu capai pintu keluar sebelum waktu 300 detik habis.

### Kontrol

| Tombol          | Fungsi                                    |
|-----------------|-------------------------------------------|
| `W` `A` `S` `D` | Bergerak ke atas / kiri / bawah / kanan   |
| `E`             | Memasang bomb yang sedang dipilih         |
| `1` `2` `3`     | Memilih Normal / Pumped / Remote Bomb     |
| `Q`             | Meledakkan semua Remote Bomb yang aktif   |
| `R`             | Menendang bomb di petak depan (menghadap ke arah bomb) |
| `P`             | Menjeda permainan                         |

## Kebutuhan

- **JDK 21 atau lebih baru.** Perintah `java` harus dapat dipanggil dari terminal, atau `JAVA_HOME` sudah diatur.
- **GNU Make** (opsional, untuk memakai perintah `make`):
  - Windows: `winget install ezwinports.make`
  - macOS: `xcode-select --install`
  - Linux: pasang paket `make` (misalnya `sudo apt install make`)

Gradle tidak perlu dipasang. Proyek ini memakai Gradle wrapper (`gradlew` / `gradlew.bat`) yang otomatis mengunduh Gradle saat pertama kali dijalankan.

## Kompilasi dan Menjalankan Program

Semua perintah dijalankan dari folder utama repository.

### Dengan Make

| Perintah       | Fungsi                                       |
|----------------|----------------------------------------------|
| `make compile` | Mengompilasi source code                     |
| `make build`   | Mengompilasi, menjalankan test, dan membuat paket program |
| `make run`     | Menyiapkan program lalu menjalankannya       |
| `make clean`   | Menghapus seluruh hasil build                |

### Tanpa Make

**Windows**

```bat
gradlew.bat build
gradlew.bat installDist
build\install\nangor-blast\bin\nangor-blast.bat
```

**macOS / Linux**

```sh
./gradlew build
./gradlew installDist
build/install/nangor-blast/bin/nangor-blast
```

### Langkah Menjalankan Permainan

1. Pastikan JDK 21 sudah terpasang dengan mengetik `java -version` di terminal.
2. Buka terminal di folder utama repository ini.
3. Jalankan `make run`, atau perintah pada bagian "Tanpa Make" sesuai sistem operasi.
4. Pada percobaan pertama, Gradle dan library pendukung diunduh otomatis. Pastikan terhubung ke internet; proses ini bisa memakan waktu beberapa menit.
5. Permainan terbuka di **jendela baru berjudul "Nangor Blast"**, bukan di terminal tempat perintah diketik. Semua input diberikan di jendela tersebut (klik jendelanya jika tombol tidak merespons).
6. Di Menu Utama, tekan `1` (Start Game), `2` (How to Play), atau `3` (Exit). Pilihan juga bisa digeser dengan `W`/`S` lalu ENTER, atau diklik dengan mouse.
7. Saat bermain, tombol kontrol (lihat bagian [Kontrol](#kontrol)) langsung bekerja. Tahan tombol gerak agar player terus berjalan.
8. Tekan `P` untuk menjeda, lalu pilih `1` (lanjut), `2` (ulang dari awal), atau `3` (kembali ke Menu Utama). Tekan `P` atau ESC untuk langsung melanjutkan.
9. Setelah menang atau kalah, skor akhir ditampilkan. Tekan ENTER atau klik tombol "Menu Utama" untuk kembali.

## Pembagian Tugas

Kelompok K02-K

| Nama                            | NIM      | Tugas                                                    |
|---------------------------------|----------|----------------------------------------------------------|
| Nayyara Khashia Shafiqa         | 18225006 | F04 – F06                                                |
| Muhammad Al Farabi Subagja      | 18225056 | Struktur objek game (class diagram), F00 – F01           |
| Batavia Opero Siregar           | 18225070 | Repository kelompok, dokumen pembagian tugas, F02 – F03  |
| Alfonsus Jastin Dat Malem S.    | 18225076 | F07 – F09                                                |

## Daftar Fitur

| Kode | Fitur                    | Status     |
|------|--------------------------|------------|
| F00  | Inisialisasi Permainan   | ✅ Selesai |
| F01  | Player                   | ✅ Selesai |
| F02  | Bomb                     | ✅ Selesai |
| F03  | Explosion                | ✅ Selesai |
| F04  | Block                    | ✅ Selesai |
| F05  | Enemy (Normal Enemy dan Boss Draco) | ✅ Selesai |
| F06  | Power-Up                 | ✅ Selesai |
| F07  | Map (Green Garden)       | ✅ Selesai |
| F08  | Score                    | ✅ Selesai |
| F09  | Game Flow                | ✅ Selesai |
| B01  | GUI                      | ✅ Selesai |
| B02  | Bomb Kick                | ✅ Selesai |
| B03  | Map Maker                | ❌ Belum   |
| B04  | Local Multiplayer        | ❌ Belum   |
| B05  | Design Pattern           | ✅ Selesai |

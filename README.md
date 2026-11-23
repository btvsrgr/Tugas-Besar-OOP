# Tugas-Besar-OOP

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

Program dijalankan melalui skrip hasil `installDist`, bukan `gradlew run`, agar input keyboard terbaca langsung dari terminal.

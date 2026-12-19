# OOPs, I Spilled the Milk!

Game edukasi pemrograman Java 2D *side-scrolling* yang santai dan *cozy*. Pemain berperan sebagai kurir susu bersepeda di Lembah Hijau—merawat sapi peliharaan bernama **Milki**, mengantar susu ke warga, dan memecahkan puzzle kode Java lewat **Buku Sakti** dari materi dasar sampai OOP.

| | |
|---|---|
| **Genre** | Cozy Exploration, Delivery Simulation, Educational Puzzle |
| **Target Pemain** | Pemula Java (pelajar & mahasiswa) |
| **Teknologi** | Java 21, JavaFX 21, Maven |
| **Gaya Main** | Santai, tanpa *game over*, tanpa batas waktu

---

## Anggota Kelompok 

| Nama Mahasiswa | NIM |
|---|---|
| Felisha Hanna Ilvina | L0125012 |
| Alice Restituta Cynthia Dewi | L0125032 |
| Alyaa Nadhiifah Widyaningrum | L0125141 |

---

## Berkas Tugas Akhir

Seluruh kelengkapan luaran proyek Tugas Akhir dapat diakses pada tautan berikut:

- **Laporan Akhir:** [LaporanTugasAkhir_L0125012_L0125032_L0125141.pdf](docs/report/LaporanTugasAkhir_L0125012_L0125032_L0125141.pdf)
- **Slide Presentasi (PPT):** [PPTTugasAkhir_L0125012_L0125032_L0125141.pdf](docs/ppt/PPTTugasAkhir_L0125012_L0125032_L0125141.pdf)
- **Executable Game:** [Download di GitHub Releases](https://github.com/alicerestituta/oops-i-spilled-the-milk/releases/latest)

---

## Cara Menjalankan

### Opsi 1: Download & Mainkan File JAR
Tidak perlu memasang Maven atau mengompilasi kode sumber:
1. Pastikan komputer sudah terpasang **Java 21** (atau versi lebih baru).
2. Unduh file `oops-i-spilled-the-milk-0.1.0-playable.jar` dari halaman **[GitHub Releases](https://github.com/alicerestituta/oops-i-spilled-the-milk/releases/latest)**.
3. Jalankan file:
   - **macOS:** Klik kanan file `.jar` → pilih **Open** → klik **Open** (untuk melewati izin keamanan *Gatekeeper* di awal).
   - **Windows:** Cukup **Double-click** file `.jar`, atau jalankan via Command Prompt:
     ```cmd
     java -jar oops-i-spilled-the-milk-0.1.0-playable.jar
     ```

### Opsi 2: Jalankan dari Source Code (Developer / Maven)
Pastikan sudah terpasang **JDK 21** dan **Maven 3.8+**.

```bash
mvn clean javafx:run     # jalankan game
mvn test                 # jalankan unit test
mvn clean package        # build ulang executable fat JAR
```

Entry point utama ada di `com.oops.MainApp` (memanggil `Application.launch(MilkiApp.class)`), dengan `com.oops.Launcher` sebagai alias entry point untuk JAR mandiri. Proyek ini berjalan di classpath tanpa `module-info.java`.

---

## Cerita Singkat

Pemain memilih berperan sebagai **Fay** atau **Lay**, seorang kurir muda yang baru mewarisi peternakan sapi kecil beserta sepeda tua milik Kakek di **Lembah Hijau**.

Dulu, semua catatan peternakan dan rute pengantaran masih serba manual—susu sering salah kirim dan pakan sering berantakan. Untuk menghidupkan lagi peternakan ini, digunakan **Buku Sakti**, catatan peninggalan Kakek yang dipakai untuk mengatur rute, menghitung muatan, dan meng-upgrade peralatan menggunakan potongan kode Java.

Di awal permainan, tersedia pilihan karakter Fay atau Lay sebelum masuk ke peternakan.

| Loading screen | Pilih karakter |
|:---:|:---:|
| ![Loading screen](docs/screenshots/01-loading-screen.jpg) | ![Pemilihan karakter Fay/Lay](docs/screenshots/02-pilih-karakter.jpg) |

---

## Alur Permainan

Permainan berjalan dengan siklus yang santai:

1. **Rawat Milki & ambil stok susu** — Elus, beri rumput, lalu perah susu di peternakan.
2. **Keliling Lembah Hijau** — Bersepeda menyusuri desa, hutan, dan tepi sungai sambil memanen bahan seperti rumput, jamur, kerang, atau ikan.
3. **Antar pesanan & buka Buku Sakti** — Ngobrol dengan warga untuk mengantar susu atau menyelesaikan puzzle Java (*fill-in-the-blank*). Kalau jawaban benar, aksinya langsung jalan; kalau salah, muncul animasi lucu (susu tumpah, sepeda berputar, sapi bingung) lengkap dengan petunjuk perbaikannya.
4. **Upgrade & buka area baru** — Kumpulkan koin untuk memperbesar kapasitas kandang, mempercepat sepeda, dan membuka wilayah berikutnya.

```
┌──────────────── PETERNAKAN ───────────────┐
│ Rawat Milki (elus, beri rumput, perah)    │
│ → dapat botol susu                        │
│ → upgrade kandang & sepeda                │
└───────────────┬───────────────────────────┘
                ▼
┌──────────── PERJALANAN ───────────────────┐
│ Susuri Desa Padang Rumput                 │
│ → pilih rute: Simpang Sungai / Hutan      │
│ → kumpulkan bahan di sepanjang jalan      │
└───────────────┬───────────────────────────┘
                ▼
┌──────────── PENGANTARAN ──────────────────┐
│ Antar susu & selesaikan puzzle warga      │
│ → dapat koin, bahan, dan quest baru       │
└───────────────┬───────────────────────────┘
                ▼
       pulang ke peternakan
```

Setelah seluruh tantangan di Buku Sakti dan semua quest selesai, cerita ditutup dengan surat terakhir dari Kakek diikuti halaman rangkuman perjalanan di Lembah Hijau.

| Surat dari Kakek | Rangkuman pencapaian |
|:---:|:---:|
| ![Surat dari Kakek](docs/screenshots/11-surat-kakek.jpg) | ![Rangkuman pencapaian](docs/screenshots/12-rangkuman-pencapaian.jpg) |

---

## Materi Java & Progresi Act

Materi dibagi menjadi **4 Act** yang terbuka bertahap:

| Act | Wilayah | Materi Java |
|---|---|---|
| **Act 1** | Peternakan & Desa Padang Rumput | Komentar, `println`, tipe data primitif, `String`, variabel, operator `+ - * / %` |
| **Act 2** | Simpang Sungai & Hutan Kabut | Operator logika & perbandingan, `if/else`, `switch`, `for`, `while` |
| **Act 3** | Bengkel Rakit & Koperasi | `Array`, `ArrayList`, `Method` (parameter & `return`), manipulasi `String` |
| **Act 4** | Peternakan Modern | `Class`, `Object`, `Constructor`, `Encapsulation`, `Inheritance`, `Polymorphism` |

### Daftar Tantangan di Buku Sakti

| ID | Act | Judul | Pemberi Quest | Materi |
|---|---|---|---|---|
| `a1-halo` | 1 | Halo, Buka Buku Sakti! | Farmer | komentar & `println` |
| `a1-stok` | 1 | Pencatatan Stok | Farmer | `int`, `double`, `*` |
| `a1-segar` | 1 | Cek Kesegaran | Grandma Yuma | `String`, `boolean` |
| `a1-keranjang` | 1 | Muat Keranjang | Bus Driver | `/`, `%`, `char` |
| `a2-cuaca` | 2 | Navigasi Cuaca | Hermit | `if-else`, `.equals` |
| `a2-massal` | 2 | Pengiriman Massal | Brinelle | `for` |
| `a3-pesanan` | 3 | Keranjang Multi-Barang | Barista | `ArrayList` (`add`, `size`) |
| `a3-biaya` | 3 | Mesin Rakit Komponen | Yoyo | method, parameter, `return` |
| `a4-kendaraan` | 4 | Cetak Biru Kendaraan | Farmer | `extends`, `new` |
| `a4-saldo` | 4 | Keamanan Saldo Koperasi | Grandma Yuma | `private`, `+=` |

Area yang belum terbuka akan ditandai gembok di peta. Fitur upgrade sepeda terbuka setelah tantangan *Mesin Rakit Komponen* di Act 3 selesai.

---

## Kontrol

Semua interaksi di dalam game cukup pakai **mouse**:

| Aksi | Cara |
|---|---|
| Jalan / bersepeda | Klik titik mana saja di jalan atau tanah |
| Pindah lokasi | Klik papan jalan **ROAD ➜**, atau buka **Peta** lalu klik karakter/lokasi yang sudah terbuka dan tekan **Let's go!** |
| Ambil bahan | Klik rumput, jamur, kerang, atau ikan di jalan |
| Bicara dengan warga | Klik karakter NPC, lalu klik balon dialog untuk lanjut |
| Rawat Milki | Klik Milki untuk memilih *Elus*, *Beri rumput*, atau *Perah susu* |
| Upgrade | Klik kandang kayu di peternakan atau ikon kunci pas di HUD |
| Buku Sakti | Klik NPC bertanda **`</>`** → *Buka Buku Sakti* → pasang keping kode → **▶ Jalankan** |

---

## Dunia & Karakter

Rute utama terhubung dari **Peternakan Lembah Hijau** → **Desa Padang Rumput** → bercabang ke **Simpang Sungai** dan **Hutan Kabut**.

| Peternakan Lembah Hijau | Desa Padang Rumput |
|:---:|:---:|
| ![Peternakan Lembah Hijau](docs/screenshots/03-peternakan-lembah-hijau.jpg) | ![Desa Padang Rumput](docs/screenshots/04-desa-padang-rumput.jpg) |
| **Hutan Kabut** | **Simpang Sungai** |
| ![Hutan Kabut](docs/screenshots/05-hutan-kabut.jpg) | ![Simpang Sungai](docs/screenshots/06-simpang-sungai.jpg) |

### Warga Lembah Hijau

- **Fay / Lay** — Karakter utama yang dipilih di awal permainan.
- **Milki** — Sapi peliharaan di peternakan, penghasil susu segar.
- **Farmer** — Tetangga peternakan yang memandu di awal (`a1-halo`, `a1-stok`, `a4-kendaraan`).
- **Grandma Yuma** — Pemilik toko roti sekaligus pelanggan susu (`a1-segar`, `a4-saldo`).
- **Yoyo** — Pelanggan susu sekaligus montir di truk *Yoyo's Repair Shop* (`a3-biaya`).
- **Bus Driver** — Sopir di halte desa (`a1-keranjang`).
- **Hermit & Brinelle** — Warga di Hutan Kabut (`a2-cuaca`, `a2-massal`).
- **Barista & Fisherman** — Warga di Simpang Sungai (`a3-pesanan` & pesanan sampingan).

---

## Upgrade & Ekonomi

- **Koin** diperoleh dari mengantar susu dan menuntaskan tantangan Buku Sakti. Tidak ada penalti atau koin minus.
- **Susu** dihasilkan setiap kali Milki dirawat sampai senang dan kenyang, sesuai kapasitas kandang harian.

| Upgrade | Lv 1 | Lv 2 | Lv 3 | Kegunaan |
|---|---|---|---|---|
| **Kandang** | 2 botol | 4 botol | 6 botol | Batas produksi susu per hari |
| **Sepeda** | lambat | sedang | cepat | Kecepatan & kapasitas angkut (3 / 5 / 8 slot) |

---

## Antarmuka & Buku Sakti

HUD menampilkan pintasan cepat untuk **Quest**, **Peta**, **Ransel**, dan **Upgrade/Pulang** di sisi kiri, serta informasi koin, stok susu, dan indikator hari di sisi kanan. Setiap kali pulang ke peternakan, akan tampil ringkasan penghasilan harian (*Day Summary*).

| Peta rute | Quest log | Inventori |
|:---:|:---:|:---:|
| ![Peta](docs/screenshots/08-peta-rute.jpg) | ![Quest log](docs/screenshots/09-quest-log.jpg) | ![Inventori](docs/screenshots/10-inventori.jpg) |

### Sistem Puzzle Buku Sakti

Puzzle dikerjakan dengan memilih keping kode yang tersedia untuk mengisi slot kosong—tanpa perlu mengetik manual dan tanpa batas percobaan.

<p align="center"><img src="docs/screenshots/07-buku-sakti.jpg" alt="Buku Sakti" width="80%"></p>

Paket `com.oops.puzzle` sengaja dipisah dari JavaFX supaya logika kurikulum dan validasi jawaban bisa diuji langsung lewat unit test.

---

## Struktur Proyek

```text
src/main/java/com/oops/
├─ MainApp, Launcher, MilkiApp   # entry point & setup aplikasi
├─ core/    GameLoop, SceneManager, AssetManager, Assets, AudioManager, GameState, GameContext
├─ scene/   GameScene, FarmScene, TravelScene
├─ world/   Camera, ParallaxLayer, Location, RouteGraph, RouteNode, Junction
├─ entity/  Entity, SpriteEntity, SpriteView, Hero, Cow, Npc, ResourceNode, Prop, Signpost
├─ ui/      UiRoot, Hud, DialogBox, MapPanel, DaySummaryPanel, CodeTerminalPanel,
│           CharacterSelectPanel, EndingPanel, UpgradePanel, InventoryPanel, QuestLog, ActionMenu, Icons
├─ data/    DialogLine, DialogScript, Quest, Upgrade, UpgradeType, ResourceType
└─ puzzle/  Act, CodeChallenge, FillInBlankChallenge, CodeBlank, CodeValidator,
            ValidationResult, FailureKind, TokenKind, Curriculum

src/test/java/com/oops/puzzle/
└─ CodeValidatorTest.java        # unit test validasi puzzle
```

---

## Musik

Musik latar berganti otomatis dengan efek *crossfade* mengikuti lokasi:

| Lokasi / Suasana | Track |
|---|---|
| Peternakan | `Zakku - OOPs I Spilled the Milk Original Soundtrack - 01 Neha.mp3` |
| Desa Padang Rumput & Hutan Kabut | `Zakku - OOPs I Spilled the Milk Original Soundtrack - 07 The mushroom and the girl.mp3` |
| Simpang Sungai & kafe | `Zakku - OOPs I Spilled the Milk Original Soundtrack - 13 Coffee with a view.mp3` |
| Dialog & istirahat | `Zakku - OOPs I Spilled the Milk Original Soundtrack - 14 A calm stop by.mp3` |

---

## Credits & Atribusi

Proyek ini dikembangkan untuk keperluan akademik (Tugas Akhir) dan bersifat **non-komersial**.

- **Art & Visual Assets:** oleh **Blibloop (Doriane Randria)**.
- **Musik Latar (OST):** *Original Soundtrack* oleh **Zakku**.
- **Pengembangan Perangkat Lunak:** Seluruh implementasi kode berbasis Java/JavaFX, mekanisme pembelajaran pemrograman Java (**Buku Sakti**), kurikulum Act 1–4, sistem validasi puzzle, serta alur pengantaran dan quest dikembangkan khusus untuk proyek ini.

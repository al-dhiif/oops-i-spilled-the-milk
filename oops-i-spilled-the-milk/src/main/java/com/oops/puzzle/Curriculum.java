package com.oops.puzzle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Seluruh tantangan kode, disusun per Act sesuai Game Design Brief.
 * Satu tempat untuk menambah/mengubah materi tanpa menyentuh UI atau logika
 * game.
 *
 * <p>
 * Pemberi quest (nama NPC) harus sama persis dengan nama NPC di
 * {@code world.Location}.
 */
public final class Curriculum {

        public static final String FARMER = "Farmer";
        public static final String GRANDMA = "Grandma Yuma";
        public static final String BUS_DRIVER = "Penumpang Bus";
        public static final String HERMIT = "Hermit";
        public static final String BRINELLE = "Brinelle";
        public static final String BARISTA = "Barista";
        public static final String FISHERMAN = "Fisherman";
        public static final String YOYO = "Yoyo";

        /** ID tantangan yang membuka upgrade sepeda (Act 3, "Mesin Rakit Komponen"). */
        public static final String BIKE_UPGRADE_UNLOCK = "a3-biaya";

        private static final Map<String, CodeChallenge> BY_ID = new LinkedHashMap<>();

        static {
                // ================================================================ ACT 1
                add(FillInBlankChallenge.builder("a1-halo", Act.ACT_1, "Halo, Buka Buku Sakti!", FARMER)
                                .concept("Komentar & perintah cetak")
                                .story("Di halaman pertama Buka Buku Sakti peninggalan kakekmu ini, setiap program selalu diawali "
                                                + "catatan komentar dan perintah untuk menampilkan pesan ke layar. Coba lengkapi "
                                                + "baris komentarnya, lalu cetak sapaan pertamamu untuk Lembah Hijau!")
                                .code("{{0}} Catatan pertama di Buka Buku Sakti\n"
                                                + "System.out.{{1}}(\"Halo, Lembah Hijau!\");")
                                .blank(CodeBlank.accept("//")
                                                .wrong("#", "Tanda # itu komentar di Python. Di Java, komentar satu baris pakai //.")
                                                .wrong("--", "-- itu komentar di SQL. Java memakai //.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("println")
                                                .wrong("echo", "echo itu perintah PHP/terminal. Di Java: System.out.println(...).")
                                                .wrong("print_line",
                                                                "Hampir! Nama method-nya println, tanpa garis bawah.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens("//", "#", "--", "println", "echo", "print_line")
                                .output("Halo, Lembah Hijau!")
                                .explain("// membuat komentar: catatan untuk manusia, diabaikan komputer. "
                                                + "System.out.println() mencetak teks lalu pindah baris.")
                                .reward(8)
                                .build());

                add(FillInBlankChallenge.builder("a1-stok", Act.ACT_1, "Pencatatan Stok", FARMER)
                                .concept("Variabel int & double, operator *")
                                .story("Sekarang kita rapikan pembukuan kandang, ya. Misalnya hari ini ada 5 botol susu dengan "
                                                + "harga 12.5 koin per botol. Tolong lengkapi variabel stok dan hitung total "
                                                + "pendapatannya supaya catatan peternakan kita tidak selisih lagi!")
                                .code("// Hitung pendapatan susu hari ini\n"
                                                + "{{0}} stokSusu = 5;\n"
                                                + "double harga = {{1}};\n"
                                                + "double total = stokSusu {{2}} harga;\n"
                                                + "System.out.println(\"Pendapatan: \" + total);")
                                .blank(CodeBlank.accept("int")
                                                .wrong("String", "Stok susu itu angka untuk dihitung, bukan teks. Pakai int (bilangan bulat).")
                                                .wrong("boolean",
                                                                "boolean hanya bisa true/false. Jumlah botol butuh int.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("12.5")
                                                .wrong("\"12.5\"",
                                                                "Pakai tanda kutip berarti teks (String), bukan angka. Hapus kutipnya.")
                                                .wrong("12", "Harganya 12.5, ada komanya. Tipe double bisa menyimpan angka desimal.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("*")
                                                .wrong("+", "5 + 12.5 = 17.5. Total pendapatan = jumlah botol KALI harga.")
                                                .wrong("/", "Pembagian? Nanti pendapatannya malah mengecil. Pakai perkalian *.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .tokens("int", "String", "boolean", "12.5", "\"12.5\"", "12", "*", "+", "/")
                                .output("Pendapatan: 62.5")
                                .explain("int menyimpan bilangan bulat (5), double menyimpan desimal (12.5). "
                                                + "Hasil int * double otomatis menjadi double: 62.5.")
                                .reward(15)
                                .build());

                add(FillInBlankChallenge.builder("a1-segar", Act.ACT_1, "Cek Kesegaran", GRANDMA)
                                .concept("String & boolean")
                                .story("Untuk membuat puding roti yang lembut, setiap kiriman susu yang masuk ke dapur Grandma "
                                                + "harus dicatat dengan rapi: siapa nama penerimanya dan apakah susunya masih "
                                                + "benar-benar segar. Bantu Grandma melengkapi kode pencatatan ini, ya.")
                                .code("String pembeli = {{0}};\n"
                                                + "boolean apakahSegar = {{1}};\n"
                                                + "System.out.println(pembeli + \" menerima susu segar: \" + apakahSegar);")
                                .blank(CodeBlank.accept("\"Grandma Yuma\"")
                                                .wrong("Grandma Yuma",
                                                                "Teks (String) harus diapit tanda kutip ganda: \"Grandma Yuma\".")
                                                .wrong("'Grandma Yuma'",
                                                                "Kutip tunggal hanya untuk satu karakter (char). String pakai \"...\".")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("true")
                                                .wrong("\"true\"",
                                                                "Dengan kutip, \"true\" jadi teks. boolean memakai true tanpa kutip.")
                                                .wrong("1", "Di Java, boolean bukan angka. Gunakan true atau false.")
                                                .wrong("false", "Kalau false, artinya susunya tidak segar! Susu kita segar dari Milki.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .tokens("\"Grandma Yuma\"", "Grandma Yuma", "'Grandma Yuma'", "true", "\"true\"", "1",
                                                "false")
                                .output("Grandma Yuma menerima susu segar: true")
                                .explain("String menyimpan teks dan wajib diapit \"...\". boolean hanya punya dua nilai: true/false, "
                                                + "cocok untuk status ya/tidak seperti kesegaran susu.")
                                .reward(15)
                                .build());

                add(FillInBlankChallenge.builder("a1-keranjang", Act.ACT_1, "Muat Keranjang", BUS_DRIVER)
                                .concept("Operator / dan %, tipe char")
                                .story("Begini hitungannya: keranjang sepedamu berukuran 'M' yang cuma muat 3 botol sekali jalan. "
                                                + "Kalau hari ini ada 7 botol pesanan, berapa kali kamu harus bolak-balik penuh, "
                                                + "dan sisa berapa botol untuk kloter terakhir? Ayo hitung otomatis pakai Java!")
                                .code("int botol = 7;\n"
                                                + "int kapasitas = 3;\n"
                                                + "int perjalananPenuh = botol {{0}} kapasitas;\n"
                                                + "int sisaBotol = botol {{1}} kapasitas;\n"
                                                + "char ukuranKeranjang = {{2}};")
                                .blank(CodeBlank.accept("/")
                                                .wrong("%", "% memberi SISA bagi. Untuk jumlah perjalanan penuh, pakai pembagian /.")
                                                .wrong("*", "7 * 3 = 21 perjalanan? Capek sekali! Pakai pembagian /.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("%")
                                                .wrong("/", "Itu jumlah perjalanan lagi. Sisa bagi memakai operator modulo %.")
                                                .wrong("-", "7 - 3 = 4, bukan sisa bagi. Coba operator %.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("'M'")
                                                .wrong("\"M\"", "\"M\" adalah String. Tipe char memakai kutip tunggal: 'M'.")
                                                .wrong("M", "Tanpa kutip, Java mengira M adalah nama variabel. Pakai 'M'.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .tokens("/", "%", "*", "-", "'M'", "\"M\"", "M")
                                .output("perjalananPenuh = 2", "sisaBotol = 1", "ukuranKeranjang = M")
                                .explain("Pembagian int membuang desimal: 7 / 3 = 2. Modulo % memberi sisanya: 7 % 3 = 1. "
                                                + "char menyimpan tepat satu karakter dengan kutip tunggal.")
                                .reward(18)
                                .build());

                add(FillInBlankChallenge.builder("a1-baut", Act.ACT_1, "Stok Baut Bengkel", YOYO)
                                .concept("Operator - dan perbandingan <, tipe char")
                                .story("Di laci bengkelku tadinya ada 12 baut kelas 'A', lalu terpakai 5 baut buat mengencangkan "
                                                + "rak sepeda. Tolong buatkan kode untuk menghitung sisa bautnya, sekaligus memberi "
                                                + "peringatan kalau stoknya kurang dari 10 supaya aku tidak lupa belanja!")
                                .code("int baut = 12;\n"
                                                + "int terpakai = 5;\n"
                                                + "int sisa = baut {{0}} terpakai;\n"
                                                + "boolean perluBeli = sisa {{1}} 10;\n"
                                                + "char kelas = {{2}};")
                                .blank(CodeBlank.accept("-")
                                                .wrong("+", "12 + 5 = 17 malah bertambah. Sisa = baut dikurangi terpakai.")
                                                .wrong("*", "Perkalian membuat angkanya membengkak. Untuk sisa, pakai pengurangan -.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("<")
                                                .wrong(">", "sisa > 10 false (sisa 7). Kita ingin tahu apakah sisa KURANG dari 10, pakai <.")
                                                .wrong("==", "== hanya true bila sisa persis 10. Pakai < untuk 'kurang dari'.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("'A'")
                                                .wrong("\"A\"", "\"A\" adalah String. Tipe char memakai kutip tunggal: 'A'.")
                                                .wrong("A", "Tanpa kutip, Java mengira A adalah nama variabel. Pakai 'A'.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .tokens("-", "+", "*", "<", ">", "==", "'A'", "\"A\"", "A")
                                .output("sisa = 7", "perluBeli = true", "kelas = A")
                                .explain("Operator - mengurangi, jadi 12 - 5 = 7. Operator perbandingan < menghasilkan boolean: "
                                                + "7 < 10 bernilai true. char menyimpan satu karakter dengan kutip tunggal.")
                                .reward(16)
                                .build());

                // ================================================================ ACT 2
                add(FillInBlankChallenge.builder("a2-cuaca", Act.ACT_2, "Navigasi Cuaca", HERMIT)
                                .concept("if-else & perbandingan String")
                                .story("Cuaca di Hutan Kabut sering berubah mendadak. Kalau cuaca sedang \"Hujan\", "
                                                + "sepedamu harus memilih \"Jalur Batu\" agar ban tidak selip di lumpur; "
                                                + "kalau tidak, barulah lewat \"Jalan Pintas Hutan\". Susunlah percabangannya.")
                                .code("String cuaca = \"Hujan\";\n"
                                                + "String rute;\n"
                                                + "if (cuaca{{0}}(\"Hujan\")) {\n"
                                                + "    rute = \"Jalur Batu\";\n"
                                                + "} {{1}} {\n"
                                                + "    rute = \"Jalan Pintas Hutan\";\n"
                                                + "}")
                                .blank(CodeBlank.accept(".equals")
                                                .wrong(" ==", "== membandingkan alamat objek, bukan isi teks. Untuk String pakai .equals(...).")
                                                .wrong(".length",
                                                                ".length() memberi panjang teks, bukan membandingkan. Pakai .equals.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("else")
                                                .wrong("elif", "elif itu Python. Di Java tulis else.")
                                                .wrong("otherwise",
                                                                "Java tidak mengenal 'otherwise'. Kata kuncinya else.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens(".equals", " ==", ".length", "else", "elif", "otherwise")
                                .output("rute = Jalur Batu")
                                .explain("if menjalankan blok bila kondisi true, else menangani sisanya. "
                                                + "Isi String dibandingkan dengan .equals(), bukan ==.")
                                .reward(20)
                                .build());

                add(FillInBlankChallenge.builder("a2-massal", Act.ACT_2, "Pengiriman Massal", BRINELLE)
                                .concept("Perulangan for")
                                .story("Di sepanjang tepi hutan ada 5 rumah jamur bernomor 1 sampai 5. Daripada kamu menulis "
                                                + "perintah pengantaran satu per satu, gunakan perulangan for supaya sepedamu "
                                                + "menaruh susu otomatis ke rumah nomor 1 hingga 5 secara berurutan!")
                                .code("for (int i = {{0}}; i {{1}} 5; i{{2}}) {\n"
                                                + "    taruhSusuDiRumah(i);\n"
                                                + "}")
                                .blank(CodeBlank.accept("1")
                                                .wrong("0", "Rumahnya bernomor 1 sampai 5, jadi mulai dari i = 1.")
                                                .wrong("5", "Mulai dari 5? Rumah 1 sampai 4 jadi terlewat. Mulai dari 1.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("<=")
                                                .wrong("<", "Dengan <, rumah nomor 5 tidak kebagian. Pakai <= agar 5 ikut.")
                                                .wrong(">=", "1 >= 5 langsung false, perulangannya tidak jalan sama sekali.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("++")
                                                .wrong("--", "i-- membuat i makin kecil dan tidak pernah mencapai 5: perulangan tak berujung!")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .tokens("0", "1", "5", "<", "<=", ">=", "++", "--")
                                .output("Susu ditaruh di rumah 1", "Susu ditaruh di rumah 2", "Susu ditaruh di rumah 3",
                                                "Susu ditaruh di rumah 4", "Susu ditaruh di rumah 5")
                                .explain("for punya 3 bagian: nilai awal (i = 1), syarat lanjut (i <= 5), dan langkah (i++). "
                                                + "Kalau langkahnya salah arah, perulangan tidak pernah berhenti.")
                                .reward(22)
                                .build());

                // Simpang Sungai (Seaside): agar Fisherman & Barista juga memberi quest kode,
                // bukan cuma minta susu.
                add(FillInBlankChallenge.builder("a2-ombak", Act.ACT_2, "Jadwal Melaut", FISHERMAN)
                                .concept("switch-case & break")
                                .story("Setiap pagi Bapak memantau level ombak dulu. Kalau level 1 Bapak melaut jauh, kalau level 2 "
                                                + "cukup melaut dekat pantai, dan selain itu Bapak istirahat di rumah sambil minum "
                                                + "susu hangat. Tolong lengkapi percabangan switch-case untuk papan jadwal Bapak, ya!")
                                .code("int ombak = 2;\n"
                                                + "switch ({{0}}) {\n"
                                                + "    case 1:\n"
                                                + "        System.out.println(\"Melaut jauh!\");\n"
                                                + "        {{1}};\n"
                                                + "    case 2:\n"
                                                + "        System.out.println(\"Melaut dekat saja.\");\n"
                                                + "        break;\n"
                                                + "    {{2}}:\n"
                                                + "        System.out.println(\"Di rumah minum susu.\");\n"
                                                + "}")
                                .blank(CodeBlank.accept("ombak")
                                                .wrong("\"ombak\"",
                                                                "Dengan kutip, \"ombak\" jadi teks, bukan variabel. Tulis ombak tanpa kutip.")
                                                .wrong("2", "switch (2) selalu memilih case 2 walau ombaknya berubah. Periksa variabel ombak.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("break")
                                                .wrong("continue",
                                                                "continue dipakai di perulangan. Untuk keluar dari switch pakai break.")
                                                .wrong("stop", "Java tidak mengenal 'stop'. Kata kuncinya break.")
                                                .hint("Tanpa break, eksekusi 'jatuh' ke case berikutnya. Pakai break.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .blank(CodeBlank.accept("default")
                                                .wrong("else", "else milik if. Di switch, cabang 'selain itu' ditulis default:.")
                                                .wrong("case 3", "case 3 hanya menangkap ombak 3. Untuk semua nilai lain pakai default.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens("ombak", "\"ombak\"", "2", "break", "continue", "stop", "default", "else",
                                                "case 3")
                                .output("Melaut dekat saja.")
                                .explain("switch memilih case yang cocok dengan nilai variabel. break menghentikan switch agar "
                                                + "tidak jatuh ke case berikutnya, dan default menangkap semua nilai lainnya.")
                                .reward(20)
                                .build());

                add(FillInBlankChallenge.builder("a2-latte", Act.ACT_2, "Mesin Kopi Susu", BARISTA)
                                .concept("Perulangan while & operator logika &&")
                                .story("Mesin espresso di kafe Chowder ini harus terus menyeduh latte selama stok susu masih "
                                                + "lebih dari 0 DAN jumlah gelasnya masih di bawah 5. Setiap kali satu gelas selesai, "
                                                + "stok susu berkurang satu. Bantu aku menyetel perulangan while-nya supaya tidak meluber!")
                                .code("int susu = 3;\n"
                                                + "int gelas = 0;\n"
                                                + "while (susu {{0}} 0 {{1}} gelas < 5) {\n"
                                                + "    gelas++;\n"
                                                + "    susu{{2}};\n"
                                                + "}\n"
                                                + "System.out.println(\"Latte siap: \" + gelas + \" gelas\");")
                                .blank(CodeBlank.accept(">")
                                                .wrong("<", "susu < 0 langsung false (susu = 3), mesin tidak jalan sama sekali. Pakai >.")
                                                .wrong("==", "susu == 0 false di awal, jadi tidak ada latte. Selama susu masih ada: susu > 0.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("&&")
                                                .wrong("||", "Dengan ||, mesin tetap jalan walau susu habis selama gelas < 5. Susunya jadi minus! Pakai &&.")
                                                .wrong("!", "! membalik satu kondisi, bukan menggabungkan dua. Pakai && (DAN).")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("--")
                                                .wrong("++", "susu++ menambah susu terus sehingga tak pernah habis: perulangan nyaris tak berujung!")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .tokens(">", "<", "==", "&&", "||", "!", "--", "++")
                                .output("Latte siap: 3 gelas")
                                .explain("while mengulang blok selama kondisinya true. && bernilai true hanya bila KEDUA kondisi "
                                                + "benar. susu-- mengurangi susu tiap putaran sampai habis, sehingga perulangan berhenti.")
                                .reward(22)
                                .build());

                add(FillInBlankChallenge.builder("a2-karat", Act.ACT_2, "Pemeriksa Karat", YOYO)
                                .concept("else if (percabangan bertingkat)")
                                .story("Uap lembap dari sungai gampang bikin rantai sepeda berkarat! Kalau tingkat karatnya di atas 8 "
                                                + "harus ganti rantai baru, kalau di atas 3 cukup diamplas, dan selebihnya masih aman. "
                                                + "Ayo lengkapi kode pemeriksa bertingkat ini buat bengkelku!")
                                .code("int karat = 7;\n"
                                                + "String tindakan;\n"
                                                + "if (karat > 8) {\n"
                                                + "    tindakan = \"Ganti rantai\";\n"
                                                + "} {{0}} (karat {{1}} 3) {\n"
                                                + "    tindakan = \"Amplas\";\n"
                                                + "} else {\n"
                                                + "    tindakan = \"Aman\";\n"
                                                + "}")
                                .blank(CodeBlank.accept("else if")
                                                .wrong("elif", "elif itu Python. Di Java tulis else if (dua kata).")
                                                .wrong("elseif", "Java memisahkannya jadi dua kata: else if.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept(">")
                                                .wrong("<", "karat < 3 false untuk karat 7, jadi sepedamu dianggap aman padahal berkarat. Pakai >.")
                                                .wrong("==", "== hanya cocok bila karat persis 3. Pakai > untuk 'di atas 3'.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .tokens("else if", "elif", "elseif", ">", "<", "==")
                                .output("tindakan = Amplas")
                                .explain("else if menambah kondisi baru yang dicek hanya bila kondisi sebelumnya false. "
                                                + "Karat 7 tidak > 8, tetapi > 3, jadi hasilnya Amplas.")
                                .reward(22)
                                .build());

                // ================================================================ ACT 3
                add(FillInBlankChallenge.builder("a3-pesanan", Act.ACT_3, "Keranjang Multi-Barang", BARISTA)
                                .concept("ArrayList: add & size")
                                .story("Menu kafe Chowder makin berkembang! Sekarang kami tidak hanya memesan \"Susu\", tapi juga "
                                                + "\"Keju\" untuk kudapan pendamping kopi. Bantu aku menyimpan semua item pesanan ke "
                                                + "dalam ArrayList dan menampilkan jumlah jenis barangnya!")
                                .code("ArrayList<{{0}}> daftarPesanan = new ArrayList<>();\n"
                                                + "daftarPesanan.{{1}}(\"Susu\");\n"
                                                + "daftarPesanan.add(\"Keju\");\n"
                                                + "System.out.println(daftarPesanan.{{2}}());")
                                .blank(CodeBlank.accept("String")
                                                .wrong("int", "Isi daftarnya teks (\"Susu\", \"Keju\"), jadi tipenya String.")
                                                .wrong("string", "Java peka huruf besar-kecil: String dengan S besar.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("add")
                                                .wrong("push", "push itu JavaScript. ArrayList memakai add(...).")
                                                .wrong("append", "append untuk StringBuilder. Menambah isi ArrayList pakai add.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("size")
                                                .wrong("length", "length dipakai untuk array dan String. ArrayList memakai size().")
                                                .wrong("count", "Tidak ada count() di ArrayList. Gunakan size().")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens("String", "int", "string", "add", "push", "append", "size", "length", "count")
                                .output("2")
                                .explain("ArrayList seperti keranjang yang ukurannya bisa bertambah. add() menambah barang, "
                                                + "size() menghitung isinya. Tipe isinya ditulis di dalam <...>.")
                                .reward(25)
                                .build());

                add(FillInBlankChallenge.builder(BIKE_UPGRADE_UNLOCK, Act.ACT_3, "Mesin Rakit Komponen", YOYO)
                                .concept("Method dengan parameter & return")
                                .story("Aku sudah siap merakit Keranjang Pendingin dan Ban Anti-Selip untuk sepedamu! "
                                                + "Tapi sebelumnya, bantu aku membuat method penghitung biaya otomatis: tiap kayu "
                                                + "3 koin dan tiap besi 5 koin. Coba hitung total biaya untuk 4 kayu dan 2 besi!")
                                .code("{{0}} hitungBiayaUpgrade(int kayu, int besi) {\n"
                                                + "    {{1}} kayu * 3 + besi * 5;\n"
                                                + "}\n"
                                                + "int biaya = hitungBiayaUpgrade({{2}});")
                                .blank(CodeBlank.accept("int")
                                                .wrong("void", "void artinya tidak mengembalikan apa-apa, padahal kita butuh angka biaya. Pakai int.")
                                                .wrong("String", "Biayanya angka untuk dihitung. Tipe kembaliannya int.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("return")
                                                .wrong("print", "Mencetak saja tidak mengirim nilai kembali ke pemanggil. Pakai return.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("4, 2")
                                                .wrong("4 2", "Argumen method dipisah koma: (4, 2).")
                                                .wrong("kayu, besi",
                                                                "kayu dan besi hanya nama parameter. Saat memanggil, isi nilainya: 4, 2.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens("int", "void", "String", "return", "print", "4, 2", "4 2", "kayu, besi")
                                .output("biaya = 22")
                                .explain("Method membungkus perhitungan agar bisa dipakai ulang. Parameter (kayu, besi) adalah "
                                                + "input, return mengirim hasilnya. 4*3 + 2*5 = 22.")
                                .reward(30)
                                .build());

                // ================================================================ ACT 4
                add(FillInBlankChallenge.builder("a4-kendaraan", Act.ACT_4, "Cetak Biru Kendaraan", FARMER)
                                .concept("Inheritance & membuat object")
                                .story("Permintaan susu dari seluruh lembah makin pesat! Saatnya memperluas armada distribusi "
                                                + "peternakan kita dengan membuat class MobilBox yang mewarisi sifat dari class induk "
                                                + "Kendaraan, lalu mencetak satu objek armada baru.")
                                .code("class MobilBox {{0}} Kendaraan {\n"
                                                + "    // otomatis punya muatan() & jalan() milik Kendaraan\n"
                                                + "}\n"
                                                + "Kendaraan armadaBaru = {{1}} MobilBox();")
                                .blank(CodeBlank.accept("extends")
                                                .wrong("implements",
                                                                "implements untuk interface. Mewarisi class induk memakai extends.")
                                                .wrong("inherits", "Kata kuncinya extends, bukan inherits.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("new")
                                                .wrong("create", "Java membuat object dengan kata kunci new.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .tokens("extends", "implements", "inherits", "new", "create")
                                .output("armadaBaru: MobilBox siap mengantar 40 botol!")
                                .explain("extends membuat class anak mewarisi semua kemampuan class induk. new membuat object "
                                                + "dari cetak birunya. Variabel bertipe Kendaraan boleh berisi MobilBox (polymorphism).")
                                .reward(35)
                                .build());

                add(FillInBlankChallenge.builder("a4-saldo", Act.ACT_4, "Keamanan Saldo Koperasi", GRANDMA)
                                .concept("Encapsulation: private & method")
                                .story("Uang kas koperasi susu desa kita harus dijaga rapat-rapat, Nak. Kunci variabel "
                                                + "saldoPeternakan dengan akses private agar tidak bisa diubah sembarangan dari luar, "
                                                + "dan pastikan saldo hanya bertambah lewat method resmi tambahSaldo!")
                                .code("class Koperasi {\n"
                                                + "    {{0}} int saldoPeternakan;\n"
                                                + "    public void tambahSaldo(int jumlah) {\n"
                                                + "        saldoPeternakan {{1}} jumlah;\n"
                                                + "    }\n"
                                                + "}")
                                .blank(CodeBlank.accept("private")
                                                .wrong("public", "public berarti siapa saja bisa mengubah saldo langsung. Kunci dengan private.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .blank(CodeBlank.accept("+=")
                                                .wrong("=", "= mengganti saldo dengan jumlah baru, saldo lama hilang! Pakai += untuk menambah.")
                                                .wrong("-=", "-= malah mengurangi saldo. Pakai +=.")
                                                .failure(FailureKind.SPINNING_BIKE))
                                .tokens("private", "public", "+=", "=", "-=")
                                .output("saldoPeternakan aman: hanya berubah lewat tambahSaldo()")
                                .explain("Encapsulation menyembunyikan data (private) dan membuka akses lewat method (public). "
                                                + "saldo += jumlah sama dengan saldo = saldo + jumlah.")
                                .reward(35)
                                .build());

                add(FillInBlankChallenge.builder("a4-sepeda", Act.ACT_4, "Cetak Sepeda Baru", YOYO)
                                .concept("Constructor, this & getter")
                                .story("Bengkelku sekarang siap memproduksi sepeda kurir generasi baru! Lengkapi constructor "
                                                + "class Sepeda untuk menyimpan nilai kecepatan awal, serta buatkan method getter "
                                                + "resmi agar panel spidometer bisa membaca kecepatannya.")
                                .code("class Sepeda {\n"
                                                + "    private int kecepatan;\n"
                                                + "    public Sepeda(int kecepatan) {\n"
                                                + "        {{0}}.kecepatan = kecepatan;\n"
                                                + "    }\n"
                                                + "    public int {{1}}() {\n"
                                                + "        return kecepatan;\n"
                                                + "    }\n"
                                                + "}")
                                .blank(CodeBlank.accept("this")
                                                .wrong("self", "self itu Python. Di Java, object yang sedang dibuat disebut this.")
                                                .wrong("super", "super mengacu ke class induk. Untuk object ini sendiri pakai this.")
                                                .failure(FailureKind.CONFUSED_COW))
                                .blank(CodeBlank.accept("getKecepatan")
                                                .wrong("kecepatan",
                                                                "Itu nama variabelnya. Nama getter lazimnya diawali get: getKecepatan.")
                                                .wrong("get", "Hampir! Getter diberi nama get + nama atribut: getKecepatan.")
                                                .failure(FailureKind.SPILLED_MILK))
                                .tokens("this", "self", "super", "getKecepatan", "kecepatan", "get")
                                .output("new Sepeda(25).getKecepatan() = 25")
                                .explain("Constructor mengisi atribut saat object dibuat; this.kecepatan membedakan atribut dari "
                                                + "parameter bernama sama. Atribut private dibaca lewat getter publik.")
                                .reward(35)
                                .build());
        }

        private Curriculum() {
        }

        private static void add(CodeChallenge c) {
                if (BY_ID.put(c.id(), c) != null) {
                        throw new IllegalStateException("ID tantangan ganda: " + c.id());
                }
        }

        public static Collection<CodeChallenge> all() {
                return BY_ID.values();
        }

        public static CodeChallenge byId(String id) {
                return BY_ID.get(id);
        }

        public static List<CodeChallenge> forAct(Act act) {
                List<CodeChallenge> list = new ArrayList<>();
                for (CodeChallenge c : BY_ID.values()) {
                        if (c.act() == act) {
                                list.add(c);
                        }
                }
                return list;
        }

        /**
         * Tantangan berikutnya yang ditawarkan NPC: belum selesai dan Act-nya sudah
         * terbuka.
         *
         * @return null bila NPC tidak punya tantangan yang tersedia
         */
        public static CodeChallenge nextFor(String npc, Act unlocked, Collection<String> completed) {
                for (CodeChallenge c : BY_ID.values()) {
                        if (c.giverNpc().equals(npc) && c.act().number() <= unlocked.number()
                                        && !completed.contains(c.id())) {
                                return c;
                        }
                }
                return null;
        }
}

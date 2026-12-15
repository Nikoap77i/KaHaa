package com.example.kahaa.model

data class SeedQuizQuestion(
    val id: String,
    val category: String = "Pengetahuan Umum",
    val shortTitle: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object IndonesianQuizBank {
    val categories = listOf(
        "Pengetahuan Umum",
        "Budaya",
        "Makanan",
        "Sejarah",
        "Geografi & Pariwisata"
    )

    val allQuestions: List<SeedQuizQuestion> = listOf(
        SeedQuizQuestion(
            id = "pu-01",
            category = "Pengetahuan Umum",
            shortTitle = "Semboyan negara Indonesia",
            question = "Apa semboyan resmi negara Republik Indonesia yang tertulis pada lambang Garuda Pancasila?",
            options = listOf("Bhinneka Tunggal Ika", "Merdeka atau Mati", "Tut Wuri Handayani", "Pancasila Sakti"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-02",
            category = "Pengetahuan Umum",
            shortTitle = "Jumlah bulu sayap Garuda",
            question = "Berapa jumlah helai bulu pada masing-masing sayap burung Garuda Pancasila?",
            options = listOf("17", "45", "8", "19"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-03",
            category = "Pengetahuan Umum",
            shortTitle = "Lagu kebangsaan Indonesia",
            question = "Apa judul lagu kebangsaan Republik Indonesia?",
            options = listOf("Garuda Pancasila", "Tanah Airku", "Indonesia Pusaka", "Indonesia Raya"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "pu-04",
            category = "Pengetahuan Umum",
            shortTitle = "Mata uang resmi Indonesia",
            question = "Apa nama mata uang resmi yang berlaku di Indonesia?",
            options = listOf("Rupiah", "Baht", "Ringgit", "Peso"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-05",
            category = "Pengetahuan Umum",
            shortTitle = "Dasar negara Indonesia",
            question = "Apa nama dasar negara Republik Indonesia?",
            options = listOf("Pancasila", "Sumpah Pemuda", "UUD 1945", "Ketuhanan"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-06",
            category = "Pengetahuan Umum",
            shortTitle = "Hari Pendidikan Nasional",
            question = "Setiap tanggal berapakah Hari Pendidikan Nasional (Hardiknas) diperingati di Indonesia?",
            options = listOf("1 Juni", "2 Mei", "17 Agustus", "20 Mei"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "pu-07",
            category = "Pengetahuan Umum",
            shortTitle = "Warna bendera Indonesia",
            question = "Apa warna bendera negara Republik Indonesia?",
            options = listOf("Merah dan Putih", "Merah dan Biru", "Merah dan Kuning", "Putih dan Hijau"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-08",
            category = "Pengetahuan Umum",
            shortTitle = "Presiden pertama Indonesia",
            question = "Siapakah Presiden pertama Republik Indonesia?",
            options = listOf("Soeharto", "Ir. Soekarno", "B.J. Habibie", "Mohammad Hatta"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "pu-09",
            category = "Pengetahuan Umum",
            shortTitle = "Lembaga legislatif DPR",
            question = "Lembaga negara di Indonesia yang memiliki wewenang membentuk undang-undang bersama Presiden adalah?",
            options = listOf("MK", "BPK", "DPR", "KPK"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "pu-10",
            category = "Pengetahuan Umum",
            shortTitle = "Bandara utama Jakarta",
            question = "Apa nama bandar udara internasional utama yang melayani wilayah Jakarta di Tangerang?",
            options = listOf("Kualanamu", "Juanda", "Ngurah Rai", "Soekarno-Hatta"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "pu-11",
            category = "Pengetahuan Umum",
            shortTitle = "Organisasi Asia Tenggara",
            question = "Apa nama organisasi kawasan Asia Tenggara di mana Indonesia menjadi salah satu negara pendirinya?",
            options = listOf("NATO", "APEC", "ASEAN", "OPEC"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "pu-12",
            category = "Pengetahuan Umum",
            shortTitle = "Jumlah provinsi Indonesia",
            question = "Berapa jumlah provinsi di Indonesia setelah pemekaran wilayah Papua pada tahun 2022?",
            options = listOf("38 provinsi", "36 provinsi", "40 provinsi", "34 provinsi"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-13",
            category = "Pengetahuan Umum",
            shortTitle = "Satelit pertama Indonesia",
            question = "Apa nama satelit komunikasi pertama milik Indonesia yang diluncurkan pada tahun 1976?",
            options = listOf("Telkom-1", "Palapa A1", "Garuda-1", "Nusantara-1"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "pu-14",
            category = "Pengetahuan Umum",
            shortTitle = "Hari Kesaktian Pancasila",
            question = "Pada tanggal berapakah Hari Kesaktian Pancasila diperingati di Indonesia?",
            options = listOf("17 Agustus", "1 Juni", "1 Oktober", "10 November"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "pu-15",
            category = "Pengetahuan Umum",
            shortTitle = "Bahasa resmi Indonesia",
            question = "Apa bahasa resmi dan bahasa persatuan negara Republik Indonesia?",
            options = listOf("Bahasa Indonesia", "Bahasa Sunda", "Bahasa Melayu", "Bahasa Jawa"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-16",
            category = "Pengetahuan Umum",
            shortTitle = "Pelabuhan penyeberangan ke Bali",
            question = "Apa nama pelabuhan penyeberangan di Banyuwangi (ujung timur Jawa) menuju Pulau Bali?",
            options = listOf("Ketapang", "Merak", "Bakauheni", "Tanjung Perak"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-17",
            category = "Pengetahuan Umum",
            shortTitle = "Pencipta lagu Indonesia Raya",
            question = "Siapakah tokoh pencipta lagu kebangsaan Indonesia Raya?",
            options = listOf("W.R. Supratman", "Kusbini", "Ibu Sud", "Ismail Marzuki"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "pu-18",
            category = "Pengetahuan Umum",
            shortTitle = "Hari Sumpah Pemuda",
            question = "Setiap tanggal berapakah Hari Sumpah Pemuda diperingati di Indonesia?",
            options = listOf("20 Mei", "22 Desember", "28 Oktober", "1 Juni"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "pu-19",
            category = "Pengetahuan Umum",
            shortTitle = "Kepanjangan NKRI",
            question = "Apa kepanjangan dari singkatan NKRI?",
            options = listOf("Negara Kesatuan Rakyat Indonesia", "Negara Kedaulatan Rakyat Indonesia", "Negara Kesatuan Republik Indonesia", "Nasionalisme Kebangsaan Rakyat Indonesia"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "pu-20",
            category = "Pengetahuan Umum",
            shortTitle = "Lokasi Gedung Sate",
            question = "Di kota manakah ikon bangunan bersejarah Gedung Sate berada?",
            options = listOf("Semarang", "Medan", "Bandung", "Surabaya"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-01",
            category = "Budaya",
            shortTitle = "Asal Tari Saman",
            question = "Dari provinsi manakah tarian tradisional Tari Saman berasal?",
            options = listOf("Aceh", "Riau", "Sumatera Barat", "Sumatera Utara"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "bd-02",
            category = "Budaya",
            shortTitle = "Alat musik Angklung",
            question = "Alat musik tradisional dari bambu khas Jawa Barat yang dimainkan dengan cara digoyangkan adalah?",
            options = listOf("Sasando", "Kolintang", "Gamelan", "Angklung"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "bd-03",
            category = "Budaya",
            shortTitle = "Kain tradisional Batik",
            question = "Kain tradisional khas Indonesia yang dibuat dengan teknik menggambar menggunakan malam (lilin) dan canting adalah?",
            options = listOf("Batik", "Lurik", "Ulos", "Songket"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "bd-04",
            category = "Budaya",
            shortTitle = "Rumah adat Minangkabau",
            question = "Apa nama rumah adat masyarakat Minangkabau di Sumatera Barat yang atapnya menyerupai tanduk kerbau?",
            options = listOf("Joglo", "Tongkonan", "Rumah Gadang", "Honai"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-05",
            category = "Budaya",
            shortTitle = "Asal kesenian Reog",
            question = "Dari kabupaten manakah kesenian tradisional Reog berasal?",
            options = listOf("Solo", "Cirebon", "Banyuwangi", "Ponorogo"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "bd-06",
            category = "Budaya",
            shortTitle = "Alat musik Sasando",
            question = "Apa nama alat musik petik tradisional khas masyarakat Rote di Nusa Tenggara Timur?",
            options = listOf("Sasando", "Kecapi", "Sape", "Tifa"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "bd-07",
            category = "Budaya",
            shortTitle = "Upacara Ngaben Bali",
            question = "Upacara pembakaran jenazah umat Hindu di Bali disebut?",
            options = listOf("Kasada", "Ngaben", "Sekaten", "Rambu Solo"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "bd-08",
            category = "Budaya",
            shortTitle = "Asal Tari Kecak",
            question = "Tari Kecak yang terkenal dengan seruan 'cak-cak-cak' secara serempak berasal dari provinsi mana?",
            options = listOf("Nusa Tenggara Barat", "Jawa Timur", "Bali", "Lampung"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-09",
            category = "Budaya",
            shortTitle = "Rumah adat Tongkonan",
            question = "Apa nama rumah adat tradisional masyarakat suku Toraja di Sulawesi Selatan?",
            options = listOf("Tongkonan", "Baileo", "Limas", "Lamin"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "bd-10",
            category = "Budaya",
            shortTitle = "Pemimpin pertunjukan wayang",
            question = "Dalam pertunjukan wayang kulit tradisional, orang yang memainkan wayang sekaligus bercerita disebut?",
            options = listOf("Empu", "Niyaga", "Dalang", "Sinden"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-11",
            category = "Budaya",
            shortTitle = "Asal Tari Pendet",
            question = "Tari Pendet merupakan tarian penyambutan tradisional yang berasal dari daerah mana?",
            options = listOf("Gorontalo", "Bali", "Banten", "Madura"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "bd-12",
            category = "Budaya",
            shortTitle = "Senjata tradisional Keris",
            question = "Apa nama senjata tradisional khas Jawa yang bilahnya berbentuk berkelok-kelok?",
            options = listOf("Rencong", "Keris", "Mandau", "Kujang"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "bd-13",
            category = "Budaya",
            shortTitle = "Asal alat musik Kolintang",
            question = "Alat musik pukul tradisional Kolintang yang terbuat dari bilah kayu berasal dari provinsi mana?",
            options = listOf("Bengkulu", "Kalimantan Timur", "Maluku", "Sulawesi Utara"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "bd-14",
            category = "Budaya",
            shortTitle = "Tradisi lompat batu Nias",
            question = "Apa nama tradisi lompat batu setinggi sekitar dua meter yang dilakukan pemuda di Pulau Nias?",
            options = listOf("Tabuik", "Karapan Sapi", "Pasola", "Fahombo"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "bd-15",
            category = "Budaya",
            shortTitle = "Asal Tari Jaipong",
            question = "Tari Jaipong merupakan seni tari tradisional yang dinamis dan berasal dari provinsi mana?",
            options = listOf("DKI Jakarta", "DI Yogyakarta", "Jawa Barat", "Jawa Tengah"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-16",
            category = "Budaya",
            shortTitle = "Kain tenun Ulos",
            question = "Apa nama kain tenun tradisional khas masyarakat Batak di Sumatera Utara?",
            options = listOf("Ulos", "Gringsing", "Tapis", "Sasirangan"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "bd-17",
            category = "Budaya",
            shortTitle = "Pakaian adat Beskap",
            question = "Pakaian adat pria Jawa Tengah yang umumnya dipadukan dengan kain jarik dan blangkon adalah?",
            options = listOf("Payas Agung", "Teluk Belanga", "Beskap", "Ulee Balang"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "bd-18",
            category = "Budaya",
            shortTitle = "Ikon budaya Ondel-ondel",
            question = "Kesenian boneka raksasa Ondel-ondel merupakan ikon budaya tradisional masyarakat mana?",
            options = listOf("Sunda", "Betawi", "Banjar", "Sasak"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "bd-19",
            category = "Budaya",
            shortTitle = "Alat musik tiup Suling",
            question = "Apa nama alat musik tiup tradisional khas masyarakat Sunda yang terbuat dari bambu?",
            options = listOf("Bonang", "Suling", "Rebab", "Kendang"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "bd-20",
            category = "Budaya",
            shortTitle = "Asal Tari Piring",
            question = "Tari Piring yang penarinya mengayunkan piring di kedua telapak tangan berasal dari provinsi mana?",
            options = listOf("Kalimantan Barat", "Jambi", "Sumatera Barat", "Bangka Belitung"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "mk-01",
            category = "Makanan",
            shortTitle = "Rendang Minangkabau",
            question = "Hidangan daging sapi berbumbu santan dan rempah khas Minangkabau yang dimasak hingga kering disebut?",
            options = listOf("Empal", "Gulai", "Semur", "Rendang"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-02",
            category = "Makanan",
            shortTitle = "Asal makanan Gudeg",
            question = "Dari kota manakah makanan tradisional Gudeg yang terbuat dari nangka muda berasal?",
            options = listOf("Yogyakarta", "Cirebon", "Malang", "Surakarta"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-03",
            category = "Makanan",
            shortTitle = "Pempek khas Palembang",
            question = "Makanan khas Palembang berbahan olahan ikan dan sagu yang disajikan bersama kuah cuko adalah?",
            options = listOf("Siomay", "Tekwan", "Pempek", "Otak-otak"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "mk-04",
            category = "Makanan",
            shortTitle = "Kerak Telor Betawi",
            question = "Makanan khas Betawi berbahan beras ketan putih, telur bebek, dan serundeng yang dimasak di atas tungku arang adalah?",
            options = listOf("Kerak Telor", "Soto Betawi", "Lontong Sayur", "Ketoprak"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-05",
            category = "Makanan",
            shortTitle = "Bumbu hitam Rawon",
            question = "Bumbu apakah yang memberikan warna hitam pekat khas pada kuah Rawon dari Jawa Timur?",
            options = listOf("Kluwek", "Asam jawa", "Terasi", "Kecap manis"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-06",
            category = "Makanan",
            shortTitle = "Asal makanan Papeda",
            question = "Makanan pokok tradisional Papeda yang terbuat dari tepung sagu dan bertekstur lengket berasal dari wilayah timur Indonesia, terutama?",
            options = listOf("Bali", "Papua", "Lampung", "Banten"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-07",
            category = "Makanan",
            shortTitle = "Bahan saus Gado-gado",
            question = "Gado-gado adalah hidangan sayuran rebus khas Indonesia yang disiram dengan saus berbahan dasar apa?",
            options = listOf("Tauco", "Kacang tanah", "Petis udang", "Santan kelapa"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-08",
            category = "Makanan",
            shortTitle = "Asal Ayam Betutu",
            question = "Dari provinsi manakah hidangan Ayam Betutu yang dimasak dengan bumbu rempah lengkap (base genep) berasal?",
            options = listOf("Sulawesi Tengah", "Bali", "Jawa Tengah", "Nusa Tenggara Barat"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-09",
            category = "Makanan",
            shortTitle = "Asal Coto Makassar",
            question = "Coto Makassar merupakan hidangan soto daging berkuah kental kacang tanah khas dari provinsi mana?",
            options = listOf("Sulawesi Tenggara", "Sulawesi Barat", "Gorontalo", "Sulawesi Selatan"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-10",
            category = "Makanan",
            shortTitle = "Minuman Bir Pletok",
            question = "Apa nama minuman tradisional hangat khas Betawi berwarna merah dari kayu secang dan jahe yang tidak mengandung alkohol?",
            options = listOf("Bir Pletok", "Sarabba", "Sekoteng", "Bajigur"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-11",
            category = "Makanan",
            shortTitle = "Lumpia khas Semarang",
            question = "Lumpia berisi rebung, telur, dan daging ayam atau udang merupakan jajanan ikonik dari kota mana?",
            options = listOf("Semarang", "Tegal", "Kediri", "Bandung"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-12",
            category = "Makanan",
            shortTitle = "Asal Bika Ambon",
            question = "Bika Ambon adalah kue tradisional bersarang berwarna kuning yang terkenal sebagai oleh-oleh khas kota mana?",
            options = listOf("Ambon", "Medan", "Padang", "Pekanbaru"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-13",
            category = "Makanan",
            shortTitle = "Jajanan Sunda Cireng",
            question = "Singkatan dari makanan ringan khas Sunda yang terbuat dari aci (tepung tapioka) yang digoreng adalah?",
            options = listOf("Cireng", "Batagor", "Cimol", "Cilok"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "mk-14",
            category = "Makanan",
            shortTitle = "Sambal Matah khas Bali",
            question = "Apa nama sambal mentah khas Bali yang terbuat dari irisan bawang merah, cabai, serai, dan daun jeruk?",
            options = listOf("Sambal Roa", "Sambal Dabu-dabu", "Sambal Ijo", "Sambal Matah"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-15",
            category = "Makanan",
            shortTitle = "Asal Soto Banjar",
            question = "Soto Banjar yang kaya rempah kayu manis, cengkeh, dan kapulaga berasal dari provinsi mana?",
            options = listOf("Kalimantan Utara", "Kalimantan Selatan", "Kalimantan Timur", "Kalimantan Tengah"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-16",
            category = "Makanan",
            shortTitle = "Kue tradisional Klepon",
            question = "Jajanan pasar berbentuk bulat hijau dari tepung ketan berisi gula merah cair dan dibaluri kelapa parut disebut?",
            options = listOf("Nagasari", "Onde-onde", "Putu Ayu", "Klepon"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-17",
            category = "Makanan",
            shortTitle = "Bakpia Pathok",
            question = "Kue Bakpia Pathok yang umumnya berisi kacang hijau merupakan oleh-oleh legendaris dari kota mana?",
            options = listOf("Madiun", "Magelang", "Purwokerto", "Yogyakarta"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-18",
            category = "Makanan",
            shortTitle = "Asal Mie Aceh",
            question = "Mie Aceh adalah hidangan mi kuning tebal berbumbu kari pedas yang berasal dari provinsi mana?",
            options = listOf("Riau", "Aceh", "Sumatera Selatan", "Jambi"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "mk-19",
            category = "Makanan",
            shortTitle = "Nasi Liwet khas Solo",
            question = "Nasi Liwet gurih bersantan yang disajikan dengan sayur labu siam, ayam suwir, dan areh merupakan kuliner khas kota mana?",
            options = listOf("Bogor", "Cirebon", "Tasikmalaya", "Solo"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "mk-20",
            category = "Makanan",
            shortTitle = "Rujak Cingur Surabaya",
            question = "Rujak Cingur yang memadukan irisan mulut sapi dengan sayuran dan bumbu petis merupakan kuliner khas kota mana?",
            options = listOf("Gresik", "Surabaya", "Sidoarjo", "Malang"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-01",
            category = "Sejarah",
            shortTitle = "Tanggal Proklamasi",
            question = "Pada tanggal berapakah Proklamasi Kemerdekaan Indonesia dibacakan?",
            options = listOf("10 November 1945", "17 Agustus 1945", "1 Juni 1945", "18 Agustus 1945"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-02",
            category = "Sejarah",
            shortTitle = "Lokasi pembacaan Proklamasi",
            question = "Di jalan manakah teks Proklamasi Kemerdekaan Indonesia dibacakan oleh Ir. Soekarno?",
            options = listOf("Jl. Diponegoro No. 10", "Jl. Pegangsaan Timur No. 56", "Jl. Merdeka Utara No. 1", "Jl. Imam Bonjol No. 1"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-03",
            category = "Sejarah",
            shortTitle = "Pengetik naskah Proklamasi",
            question = "Siapakah tokoh yang mengetik naskah Proklamasi Kemerdekaan Indonesia?",
            options = listOf("Sayuti Melik", "Sukarni", "Ahmad Soebardjo", "Latief Hendraningrat"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-04",
            category = "Sejarah",
            shortTitle = "Kerajaan maritim Sriwijaya",
            question = "Kerajaan maritim bercorak Buddha yang berpusat di Sumatera dan berjaya pada abad ke-7 hingga ke-11 M adalah?",
            options = listOf("Majapahit", "Singasari", "Sriwijaya", "Tarumanegara"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "sj-05",
            category = "Sejarah",
            shortTitle = "Sumpah Palapa Gajah Mada",
            question = "Siapakah mahapatih Kerajaan Majapahit yang terkenal mengucapkan Sumpah Palapa untuk menyatukan Nusantara?",
            options = listOf("Gajah Mada", "Hayam Wuruk", "Raden Wijaya", "Ken Arok"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-06",
            category = "Sejarah",
            shortTitle = "Peristiwa Rengasdengklok",
            question = "Peristiwa pengamanan Soekarno dan Hatta oleh golongan muda menjelang proklamasi dikenal sebagai peristiwa apa?",
            options = listOf("Bandung Lautan Api", "Palagan Ambarawa", "Puputan Margarana", "Rengasdengklok"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "sj-07",
            category = "Sejarah",
            shortTitle = "Hari Pahlawan 10 November",
            question = "Setiap tanggal berapakah Hari Pahlawan diperingati untuk mengenang Pertempuran Surabaya tahun 1945?",
            options = listOf("20 Mei", "10 November", "19 Desember", "5 Oktober"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-08",
            category = "Sejarah",
            shortTitle = "Pahlawan wanita Aceh",
            question = "Siapakah pahlawan nasional wanita dari Aceh yang gigih memimpin perang gerilya melawan Belanda?",
            options = listOf("Cut Nyak Dien", "Dewi Sartika", "Nyi Ageng Serang", "Martha Christina Tiahahu"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-09",
            category = "Sejarah",
            shortTitle = "Organisasi Budi Utomo",
            question = "Organisasi pergerakan nasional modern pertama di Indonesia yang berdiri pada 20 Mei 1908 adalah?",
            options = listOf("Indische Partij", "Sarekat Islam", "Budi Utomo", "Perhimpunan Indonesia"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "sj-10",
            category = "Sejarah",
            shortTitle = "Pendiri Taman Siswa",
            question = "Siapakah tokoh Bapak Pendidikan Nasional Indonesia yang mendirikan Perguruan Taman Siswa?",
            options = listOf("Dr. Soetomo", "K.H. Ahmad Dahlan", "H.O.S. Tjokroaminoto", "Ki Hajar Dewantara"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "sj-11",
            category = "Sejarah",
            shortTitle = "Lokasi Kongres Pemuda II",
            question = "Di kota manakah Kongres Pemuda II yang melahirkan ikrar Sumpah Pemuda pada 1928 diselenggarakan?",
            options = listOf("Bandung", "Jakarta (Batavia)", "Yogyakarta", "Surabaya"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-12",
            category = "Sejarah",
            shortTitle = "Perlawanan Pattimura",
            question = "Siapakah pahlawan nasional asal Maluku yang memimpin perlawanan terhadap Belanda di Saparua tahun 1817?",
            options = listOf("Sultan Hasanuddin", "Pangeran Antasari", "Tuanku Imam Bonjol", "Kapitan Pattimura"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "sj-13",
            category = "Sejarah",
            shortTitle = "Konferensi Meja Bundar",
            question = "Perjanjian di Den Haag pada tahun 1949 di mana Belanda secara resmi mengakui kedaulatan Indonesia adalah?",
            options = listOf("Konferensi Meja Bundar", "Perjanjian Roem-Royen", "Perjanjian Renville", "Perjanjian Linggarjati"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-14",
            category = "Sejarah",
            shortTitle = "Habis Gelap Terbitlah Terang",
            question = "Siapakah tokoh emansipasi wanita yang surat-suratnya dibukukan dalam 'Habis Gelap Terbitlah Terang'?",
            options = listOf("Rasuna Said", "Fatmawati", "R.A. Kartini", "Dewi Sartika"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "sj-15",
            category = "Sejarah",
            shortTitle = "Pemimpin Perang Jawa",
            question = "Siapakah pemimpin perlawanan besar melawan kolonial Belanda dalam Perang Jawa tahun 1825–1830?",
            options = listOf("Pangeran Diponegoro", "Teuku Umar", "Untung Suropati", "Sultan Agung"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-16",
            category = "Sejarah",
            shortTitle = "Kerajaan Hindu tertua Kutai",
            question = "Apa nama kerajaan bercorak Hindu tertua di Indonesia yang terletak di Kalimantan Timur?",
            options = listOf("Kutai", "Mataram Kuno", "Pajajaran", "Kediri"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-17",
            category = "Sejarah",
            shortTitle = "Penjahit bendera pusaka",
            question = "Siapakah tokoh yang menjahit bendera pusaka Merah Putih yang dikibarkan saat Proklamasi 1945?",
            options = listOf("Siti Hartinah", "Fatmawati", "Rahmawati", "Inggit Garnasih"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "sj-18",
            category = "Sejarah",
            shortTitle = "Konferensi Asia Afrika",
            question = "Di kota manakah Konferensi Asia Afrika (KAA) tahun 1955 diselenggarakan?",
            options = listOf("Bandung", "Denpasar", "Bogor", "Jakarta"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-19",
            category = "Sejarah",
            shortTitle = "Wakil Presiden pertama RI",
            question = "Siapakah Wakil Presiden pertama Republik Indonesia?",
            options = listOf("Mohammad Hatta", "Adam Malik", "Sri Sultan Hamengkubuwono IX", "Sutan Sjahrir"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "sj-20",
            category = "Sejarah",
            shortTitle = "Ketua & badan BPUPKI",
            question = "Badan penyelidik usaha persiapan kemerdekaan yang dibentuk pada 1945 dan diketuai dr. Radjiman Wedyodiningrat adalah?",
            options = listOf("BPUPKI", "PETA", "TKR", "KNIP"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-01",
            category = "Geografi & Pariwisata",
            shortTitle = "Danau terbesar Indonesia",
            question = "Apa nama danau vulkanik terbesar di Indonesia yang terletak di Provinsi Sumatera Utara?",
            options = listOf("Danau Poso", "Danau Singkarak", "Danau Toba", "Danau Sentani"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-02",
            category = "Geografi & Pariwisata",
            shortTitle = "Gunung tertinggi Indonesia",
            question = "Apa nama puncak gunung tertinggi di Indonesia yang terletak di Papua?",
            options = listOf("Gunung Kerinci", "Gunung Semeru", "Gunung Rinjani", "Puncak Jaya (Carstensz Pyramid)"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-03",
            category = "Geografi & Pariwisata",
            shortTitle = "Candi Borobudur Magelang",
            question = "Candi Buddha terbesar di dunia yang berada di Kabupaten Magelang, Jawa Tengah, adalah?",
            options = listOf("Candi Mendut", "Candi Sewu", "Candi Borobudur", "Candi Muaro Jambi"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-04",
            category = "Geografi & Pariwisata",
            shortTitle = "Habitat asli Komodo",
            question = "Di pulau manakah habitat asli satwa langka Komodo berada di Provinsi Nusa Tenggara Timur?",
            options = listOf("Pulau Alor", "Pulau Rote", "Pulau Sumba", "Pulau Komodo"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-05",
            category = "Geografi & Pariwisata",
            shortTitle = "Pemisah Jawa dan Sumatera",
            question = "Apa nama selat yang memisahkan Pulau Jawa dan Pulau Sumatera?",
            options = listOf("Selat Makassar", "Selat Malaka", "Selat Sunda", "Selat Bali"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-06",
            category = "Geografi & Pariwisata",
            shortTitle = "Wisata bahari Raja Ampat",
            question = "Kepulauan wisata bahari kelas dunia dengan gugusan karst Piaynemo dan Wayag di Papua Barat Daya adalah?",
            options = listOf("Raja Ampat", "Derawan", "Wakatobi", "Karimunjawa"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-07",
            category = "Geografi & Pariwisata",
            shortTitle = "Gunung Bromo Jawa Timur",
            question = "Gunung berapi di Jawa Timur yang terkenal dengan lautan pasir dan panorama matahari terbitnya adalah?",
            options = listOf("Gunung Papandayan", "Gunung Bromo", "Gunung Merapi", "Gunung Agung"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "gp-08",
            category = "Geografi & Pariwisata",
            shortTitle = "Sungai terpanjang Indonesia",
            question = "Apa nama sungai terpanjang di Indonesia yang mengalir di Provinsi Kalimantan Barat?",
            options = listOf("Sungai Kapuas", "Sungai Musi", "Sungai Mahakam", "Sungai Barito"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-09",
            category = "Geografi & Pariwisata",
            shortTitle = "Habitat badak bercula satu",
            question = "Taman nasional di Banten yang menjadi habitat alami badak jawa bercula satu adalah?",
            options = listOf("Taman Nasional Kerinci Seblat", "Taman Nasional Baluran", "Taman Nasional Way Kambas", "Taman Nasional Ujung Kulon"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-10",
            category = "Geografi & Pariwisata",
            shortTitle = "Kota Khatulistiwa Pontianak",
            question = "Kota di Kalimantan Barat yang dilalui garis khatulistiwa sehingga dijuluki Kota Khatulistiwa adalah?",
            options = listOf("Banjarmasin", "Samarinda", "Pontianak", "Palangka Raya"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-11",
            category = "Geografi & Pariwisata",
            shortTitle = "Pulau terluas penuh milik RI",
            question = "Pulau terbesar yang seluruh wilayah daratannya berada di dalam kedaulatan Indonesia adalah?",
            options = listOf("Pulau Sumatera", "Pulau Jawa", "Pulau Halmahera", "Pulau Sulawesi"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-12",
            category = "Geografi & Pariwisata",
            shortTitle = "Candi Hindu Prambanan",
            question = "Kompleks candi Hindu terbesar di Indonesia yang berada di perbatasan Yogyakarta dan Klaten adalah?",
            options = listOf("Candi Prambanan", "Candi Dieng", "Candi Penataran", "Candi Gedong Songo"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-13",
            category = "Geografi & Pariwisata",
            shortTitle = "Pemisah Jawa dan Bali",
            question = "Apa nama selat yang memisahkan Pulau Jawa dan Pulau Bali?",
            options = listOf("Selat Madura", "Selat Lombok", "Selat Alas", "Selat Bali"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-14",
            category = "Geografi & Pariwisata",
            shortTitle = "Blue Fire Kawah Ijen",
            question = "Kawah gunung berapi di Jawa Timur yang terkenal di dunia dengan fenomena api biru (blue fire) adalah?",
            options = listOf("Kawah Ratu", "Kawah Putih", "Kawah Ijen", "Kawah Sikidang"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-15",
            category = "Geografi & Pariwisata",
            shortTitle = "Lokasi Taman Nasional Bunaken",
            question = "Di provinsi manakah kawasan wisata selam Taman Nasional Bunaken berada?",
            options = listOf("Sulawesi Tenggara", "Nusa Tenggara Timur", "Maluku Utara", "Sulawesi Utara"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-16",
            category = "Geografi & Pariwisata",
            shortTitle = "Danau tiga warna Kelimutu",
            question = "Apa nama danau kawah tiga warna di Pulau Flores, Nusa Tenggara Timur?",
            options = listOf("Danau Batur", "Danau Ranau", "Danau Kelimutu", "Danau Matano"),
            correctIndex = 2
        ),
        SeedQuizQuestion(
            id = "gp-17",
            category = "Geografi & Pariwisata",
            shortTitle = "Gunung tertinggi Pulau Jawa",
            question = "Apa nama gunung tertinggi di Pulau Jawa?",
            options = listOf("Gunung Semeru", "Gunung Ciremai", "Gunung Slamet", "Gunung Lawu"),
            correctIndex = 0
        ),
        SeedQuizQuestion(
            id = "gp-18",
            category = "Geografi & Pariwisata",
            shortTitle = "Pantai Pink Indonesia",
            question = "Destinasi wisata Pink Beach (Pantai Merah Muda) yang terkenal di Indonesia berada di kawasan mana?",
            options = listOf("Pantai Parangtritis", "Taman Nasional Komodo", "Kepulauan Seribu", "Kepulauan Karimunjawa"),
            correctIndex = 1
        ),
        SeedQuizQuestion(
            id = "gp-19",
            category = "Geografi & Pariwisata",
            shortTitle = "Pulau lokasi Kota Makassar",
            question = "Di pulau manakah Kota Makassar berada?",
            options = listOf("Pulau Flores", "Pulau Halmahera", "Pulau Kalimantan", "Pulau Sulawesi"),
            correctIndex = 3
        ),
        SeedQuizQuestion(
            id = "gp-20",
            category = "Geografi & Pariwisata",
            shortTitle = "Garis Wallace fauna Indonesia",
            question = "Garis khayal yang memisahkan fauna Indonesia bagian barat (Asiatis) dan bagian tengah (Peralihan) disebut?",
            options = listOf("Garis Bujur", "Garis Weber", "Garis Khatulistiwa", "Garis Wallace"),
            correctIndex = 3
        ),
    )
}

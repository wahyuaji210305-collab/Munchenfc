package com.example.data

object CareerData {
    val modules: List<CareerModule> = listOf(
        CareerModule(
            id = "car_factory",
            sectorId = "Pabrik & Manufaktur",
            sectorJp = "工場・製造",
            summaryId = "Prosedur keselamatan, pemeriksaan kualitas, APD, dan pelaporan masalah di lini produksi.",
            vocab = listOf(
                Triple("検品", "けんぴん", "Pemeriksaan barang"),
                Triple("異常", "いじょう", "Kelainan / Abnormal"),
                Triple("非常停止", "ひじょうていし", "Berhenti darurat")
            ),
            dialogue = listOf(
                CareerDialogLine("作業員", "主任、Aラインの機械から変な音がします。", "しゅにん、えーらいんの きかいから へんな おとが します。", "Supervisor, terdengar suara aneh dari mesin lini A."),
                CareerDialogLine("主任", "すぐ停止して、安全を確認しましょう。報告ありがとう。", "すぐ ていしして、あんぜんを かくにんしましょう。ほうこく ありがとう。", "Segera hentikan dan kita cek keamanannya. Terima kasih laporannya.")
            ),
            simulationTipId = "Jangan ragu menghentikan mesin bila melihat potensi bahaya (ストップ・コール・ウェイト).",
            practiceQuestion = QuizQuestion(
                "car_q_fac", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Karier Jepang",
                "Apa yang harus segera dilakukan saat melihat 「異常」 pada mesin?",
                options = listOf("Abaikan sampai istirahat", "Berhenti & lapor atasan", "Matikan lampu pabrik", "Pulang lebih awal"),
                correctIndex = 1,
                explanationId = "Saat menemukan keabnormalan (異常), segera hentikan operasi dan lapor (報告) kepada supervisor."
            )
        ),
        CareerModule(
            id = "car_restaurant",
            sectorId = "Restoran & Kafe",
            sectorJp = "外食・レストラン",
            summaryId = "Melayani tamu dengan Keigo dasar, menerima pesanan, dan menanyakan alergi.",
            vocab = listOf(
                Triple("お会計", "おかいけい", "Pembayaran tagihan"),
                Triple("アレルギー", "あれるぎー", "Alergi makanan"),
                Triple("少々お待ちください", "しょうしょう おまちください", "Mohon tunggu sebentar")
            ),
            dialogue = listOf(
                CareerDialogLine("店員", "いらっしゃいませ。何名様でしょうか。", "いらっしゃいませ。なんめいさま でしょうか。", "Selamat datang. Untuk berapa orang?"),
                CareerDialogLine("客", "二人です。窓際の席はありますか。", "ふたりです。まどぎわの せきは ありますか。", "Berdua. Apakah ada kursi dekat jendela?")
            ),
            simulationTipId = "Gunakan senyum dan nada hangat (接客用語): いらっしゃいませ, かしこまりました.",
            practiceQuestion = QuizQuestion(
                "car_q_res", StudyLevel.JFT, SkillCategory.BUNPOU, Difficulty.EASY, "Karier Jepang",
                "Balasan sopan staf restoran saat menerima pesanan pelanggan adalah ...",
                options = listOf("わかったよ", "かしこまりました", "だめです", "おつかれさま"),
                correctIndex = 1,
                explanationId = "かしこまりました adalah bentuk sangat sopan untuk 'baik, saya mengerti'."
            )
        ),
        CareerModule(
            id = "car_hotel",
            sectorId = "Hotel & Perhotelan",
            sectorJp = "宿泊・ホテル",
            summaryId = "Check-in, layanan kamar, housekeeping, dan membantu tamu mancanegara.",
            vocab = listOf(
                Triple("チェックイン", "ちぇっくいん", "Check-in"),
                Triple("ご予約", "ごよやく", "Reservasi"),
                Triple("清掃", "せいそう", "Pembersihan kamar")
            ),
            dialogue = listOf(
                CareerDialogLine("フロント", "ご予約のお名前をお伺いできますか。", "ごよやくの おなまえを おうかがい できますか。", "Boleh saya tahu nama reservasi Anda?"),
                CareerDialogLine("客", "アリ・プラタマと申します。", "あり・ぷらたまと もうします。", "Nama saya Ali Pratama.")
            ),
            simulationTipId = "Selalu sebutkan lokasi lift, jam sarapan, dan kata sandi Wi-Fi dengan jelas.",
            practiceQuestion = QuizQuestion(
                "car_q_hot", StudyLevel.JFT, SkillCategory.GOI, Difficulty.MEDIUM, "Karier Jepang",
                "Istilah Jepang untuk pembersihan kamar hotel adalah ...",
                options = listOf("清掃 (せいそう)", "検品 (けんぴん)", "通勤 (つうきん)", "診察 (しんさつ)"),
                correctIndex = 0,
                explanationId = "清掃 (seisō) berarti pembersihan profesional."
            )
        ),
        CareerModule(
            id = "car_kaigo",
            sectorId = "Perawatan Lansia (Kaigo)",
            sectorJp = "介護",
            summaryId = "Menyapa lansia penuh empati, membantu makan/mandi, dan memastikan kenyamanan.",
            vocab = listOf(
                Triple("車いす", "くるまいす", "Kursi roda"),
                Triple("体調", "たいちょう", "Kondisi tubuh"),
                Triple("声かけ", "こえかけ", "Menyapa / memberi tahu sebelum tindakan")
            ),
            dialogue = listOf(
                CareerDialogLine("介護士", "佐藤さん、お体をお起こししますね。痛くないですか。", "さとうさん、おからだを おおこししますね。いたくないですか。", "Pak Sato, saya bantu duduk ya. Tidak sakit?"),
                CareerDialogLine("利用者", "はい、大丈夫だよ。ありがとう。", "はい、だいじょうぶだよ。ありがとう。", "Ya, tidak apa-apa. Terima kasih.")
            ),
            simulationTipId = "Selalu lakukan 声かけ (memberi aba-aba lembut) sebelum menyentuh atau menggeser pasien.",
            practiceQuestion = QuizQuestion(
                "car_q_kai", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Karier Jepang",
                "Arti 「体調はどうですか」 yang sering ditanyakan perawat lansia adalah ...",
                options = listOf("Siapa nama Anda?", "Bagaimana kondisi tubuh Anda?", "Kapan pulang?", "Di mana kamarnya?"),
                correctIndex = 1,
                explanationId = "体調 (taichō) = kondisi kesehatan/fisik tubuh."
            )
        ),
        CareerModule(
            id = "car_hospital",
            sectorId = "Rumah Sakit & Medis",
            sectorJp = "病院・医療",
            summaryId = "Menjelaskan gejala sakit, pendaftaran pasien, asuransi kesehatan, dan apotek.",
            vocab = listOf(
                Triple("保険証", "ほけんしょう", "Kartu asuransi kesehatan"),
                Triple("熱があります", "ねつが あります", "Demam"),
                Triple("処方箋", "しょほうせん", "Resep dokter")
            ),
            dialogue = listOf(
                CareerDialogLine("受付", "今日はどうされましたか。", "きょうは どうされましたか。", "Ada keluhan apa hari ini?"),
                CareerDialogLine("患者", "昨夜から頭が痛くて、熱があります。", "さくやから あたまが いたくて、ねつが あります。", "Sejak semalam kepala sakit dan demam.")
            ),
            simulationTipId = "Selalu bawa kartu 在留カード dan 保険証 saat berobat ke klinik di Jepang.",
            practiceQuestion = QuizQuestion(
                "car_q_hos", StudyLevel.JFT, SkillCategory.GOI, Difficulty.MEDIUM, "Karier Jepang",
                "Dokumen dari dokter yang dibawa ke apotek untuk menebus obat adalah ...",
                options = listOf("処方箋 (しょほうせん)", "領収書 (りょうしゅうしょ)", "住民票 (じゅうみんひょう)", "履歴書 (りれきしょ)"),
                correctIndex = 0,
                explanationId = "処方箋 (shohōsen) adalah resep obat resmi."
            )
        ),
        CareerModule(
            id = "car_transport",
            sectorId = "Transportasi",
            sectorJp = "交通・電車",
            summaryId = "Naik kereta, transfer jalur, IC Card, dan meminta surat keterlambatan.",
            vocab = listOf(
                Triple("乗り換え", "のりかえ", "Ganti jalur / transit"),
                Triple("遅延証明書", "ちえんしょうめいしょ", "Surat keterangan kereta terlambat"),
                Triple("改札", "かいさつ", "Gerbang tiket stasiun")
            ),
            dialogue = listOf(
                CareerDialogLine("乗客", "すみません、渋谷へ行くにはどこで乗り換えますか。", "すみません、しぶやへ いくには どこで のりかえますか。", "Permisi, untuk ke Shibuya transit di mana?"),
                CareerDialogLine("駅員", "次の新宿駅で山手線にお乗り換えください。", "つぎの しんじゅくえきで やまのてせんに おのりかえ ください。", "Silakan transit ke jalur Yamanote di stasiun Shinjuku berikutnya.")
            ),
            simulationTipId = "Jika kereta terlambat ke kantor, minta 遅延証明書 di pintu keluar stasiun.",
            practiceQuestion = QuizQuestion(
                "car_q_tr", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Karier Jepang",
                "Surat resmi bukti kereta terlambat untuk kantor disebut ...",
                options = listOf("遅延証明書", "運転免許証", "保険証", "卒業証明書"),
                correctIndex = 0,
                explanationId = "遅延 (keterlambatan) + 証明書 (surat keterangan)."
            )
        ),
        CareerModule(
            id = "car_shopping",
            sectorId = "Belanja & Pembayaran",
            sectorJp = "買い物",
            summaryId = "Membayar di kasir, menanyakan ukuran, diskon, dan pemakaian poin/kartu.",
            vocab = listOf(
                Triple("割引", "わりびき", "Diskon / potongan harga"),
                Triple("レシート", "れしーと", "Struk belanja"),
                Triple("試着", "しちゃく", "Mencoba pakaian")
            ),
            dialogue = listOf(
                CareerDialogLine("客", "すみません、これを試着してもいいですか。", "すみません、これを しちゃく してもいいですか。", "Permisi, boleh saya coba baju ini?"),
                CareerDialogLine("店員", "はい、試着室はあちらです。", "はい、しちゃくしつは あちらです。", "Ya, ruang pas ada di sebelah sana.")
            ),
            simulationTipId = "Bawa tas belanja sendiri (マイバッグ) untuk menghemat biaya kantong plastik.",
            practiceQuestion = QuizQuestion(
                "car_q_sh", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Karier Jepang",
                "Label 「半額」 pada produk supermarket berarti ...",
                options = listOf("Gratis", "Setengah harga (50%)", "Kadaluarsa", "Khusus member"),
                correctIndex = 1,
                explanationId = "半 (setengah) + 額 (nominal) = diskon 50%."
            )
        ),
        CareerModule(
            id = "car_housing",
            sectorId = "Tempat Tinggal",
            sectorJp = "住まい・生活",
            summaryId = "Aturan apartemen, jadwal sampah, membayar tagihan utilitas, dan menjaga ketenangan.",
            vocab = listOf(
                Triple("家賃", "やちん", "Uang sewa rumah"),
                Triple("管理人", "かんりにん", "Pengelola apartemen"),
                Triple("分別", "ぶんべつ", "Pemilahan sampah")
            ),
            dialogue = listOf(
                CareerDialogLine("管理人", "ペットボトルはキャップを外して捨ててください。", "ぺっとぼとるは きゃっぷを はずして すててください。", "Tolong lepas tutup botol plastik sebelum membuangnya."),
                CareerDialogLine("住民", "はい、気をつけます。", "はい、きを つけます。", "Baik, saya akan memperhatikannya.")
            ),
            simulationTipId = "Jaga volume suara setelah pukul 22.00 agar hubungan dengan tetangga tetap harmonis.",
            practiceQuestion = QuizQuestion(
                "car_q_ho", StudyLevel.JFT, SkillCategory.GOI, Difficulty.MEDIUM, "Karier Jepang",
                "Biaya sewa apartemen bulanan dalam bahasa Jepang adalah ...",
                options = listOf("家賃 (やちん)", "残業 (ざんぎょう)", "給料 (きゅうりょう)", "税金 (ぜいきん)"),
                correctIndex = 0,
                explanationId = "家賃 (yachin) = sewa rumah/apartemen."
            )
        ),
        CareerModule(
            id = "car_workplace",
            sectorId = "Etika Lingkungan Kerja",
            sectorJp = "職場のマナー",
            summaryId = "Disiplin 5 menit lebih awal, absensi, 5S, dan budaya kerja sama tim Jepang.",
            vocab = listOf(
                Triple("整理整頓", "せいりせいとん", "Merapikan & menata (bagian 5S)"),
                Triple("有給休暇", "ゆうきゅうきゅうか", "Cuti berbayar"),
                Triple("お疲れ様です", "おつかれさまです", "Terima kasih atas kerja kerasnya")
            ),
            dialogue = listOf(
                CareerDialogLine("先輩", "帰る前に机の上を整理整頓してくださいね。", "かえるまえに つくえのうえを せいりせいとん してくださいね。", "Sebelum pulang rapikan meja kerjamu ya."),
                CareerDialogLine("新人", "はい、承知しました。お先に失礼します。", "はい、しょうちしました。おさきに しつれいします。", "Baik, saya mengerti. Saya permisi duluan.")
            ),
            simulationTipId = "Saat pulang lebih dulu daripada rekan kerja, ucapkan お先に失礼します.",
            practiceQuestion = QuizQuestion(
                "car_q_wp", StudyLevel.JFT, SkillCategory.BUNPOU, Difficulty.EASY, "Karier Jepang",
                "Sapaan yang tepat saat pulang kantor mendahului rekan kerja adalah ...",
                options = listOf("ただいま", "お先に失礼します", "ごちそうさま", "いってきます"),
                correctIndex = 1,
                explanationId = "お先に失礼します (osaki ni shitsurei shimasu) = permisi pulang duluan."
            )
        ),
        CareerModule(
            id = "car_boss",
            sectorId = "Komunikasi Atasan & Rekan",
            sectorJp = "上司・同僚との会話",
            summaryId = "Menguasai Hou-Ren-So, meminta bantuan, mengakui kesalahan, dan berdiskusi sopan.",
            vocab = listOf(
                Triple("報告・連絡・相談", "ほうこく・れんらく・そうだん", "Lapor, Hubungi, Konsultasi"),
                Triple("申し訳ございません", "もうしわけ ございません", "Mohon maaf sebesar-besarnya"),
                Triple("よろしければ", "よろしければ", "Jika berkenan")
            ),
            dialogue = listOf(
                CareerDialogLine("社員", "課長、今少しよろしいでしょうか。納期の件でご相談があります。", "かちょう、いますこし よろしいでしょうか。のうきのけんで ごそうだんが あります。", "Pak Manager, apakah ada waktu sebentar? Ada yang ingin saya konsultasikan soal tenggat."),
                CareerDialogLine("課長", "いいよ。座って話そう。", "いいよ。すわって はなそう。", "Boleh. Mari duduk dan bicarakan.")
            ),
            simulationTipId = "Mulai konsultasi dengan 今少しよろしいでしょうか (apakah ada waktu sebentar?).",
            practiceQuestion = QuizQuestion(
                "car_q_bo", StudyLevel.JFT, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Karier Jepang",
                "Prinsip inti komunikasi kerja di Jepang 「報連相」 terdiri dari ...",
                options = listOf("Lapor, Hubungi, Konsultasi", "Makan, Minum, Istirahat", "Cepat, Murah, Banyak", "Diam, Ikut, Pulang"),
                correctIndex = 0,
                explanationId = "報連相 = 報告 (lapor), 連絡 (hubungi/kabar), 相談 (konsultasi)."
            )
        )
    )
}

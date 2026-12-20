package com.example.data

object QuestionBankN5N4 {
    val questions: List<QuizQuestion> = listOf(
        // === N5 (16 distinct questions covering all 5 skills & 3 difficulties) ===
        QuizQuestion("n5_m1", StudyLevel.N5, SkillCategory.MOJI, Difficulty.EASY, "Hiragana & Kanji",
            "Apa cara baca dari Kanji 「水」?",
            options = listOf("みず (mizu)", "ひ (hi)", "き (ki)", "つち (tsuchi)"),
            correctIndex = 0,
            explanationId = "Kanji 「水」 dibaca みず (mizu) yang berarti air. 火 (hi/api), 木 (ki/pohon), 土 (tsuchi/tanah)."
        ),
        QuizQuestion("n5_m2", StudyLevel.N5, SkillCategory.MOJI, Difficulty.EASY, "Hiragana & Kanji",
            "Pilih Kanji yang tepat untuk kata 「やま」 (gunung).",
            options = listOf("川", "山", "田", "口"),
            correctIndex = 1,
            explanationId = "「山」 dibaca やま (yama) = gunung. 川 (kawa/sungai), 田 (ta/sawah), 口 (kuchi/mulut)."
        ),
        QuizQuestion("n5_m3", StudyLevel.N5, SkillCategory.MOJI, Difficulty.MEDIUM, "Hiragana & Kanji",
            "Apa arti dan cara baca gabungan Kanji 「毎日」?",
            options = listOf("まいにち (setiap hari)", "まいしゅう (setiap minggu)", "まいつき (setiap bulan)", "まいとし (setiap tahun)"),
            correctIndex = 0,
            explanationId = "毎 (setiap) + 日 (hari) = まいにち (mainichi), artinya setiap hari."
        ),
        QuizQuestion("n5_m4", StudyLevel.N5, SkillCategory.MOJI, Difficulty.HARD, "Hiragana & Kanji",
            "Bagaimana cara baca waktu 「四時三十分」?",
            options = listOf("しじ さんじゅっぷん", "よじ さんじゅっぷん", "よんじ さんじゅうふん", "よじ みっつふん"),
            correctIndex = 1,
            explanationId = "Jam 4 wajib dibaca よじ (yoji), bukan しじ atau よんじ. Menit 30 dibaca さんじゅっぷん."
        ),
        QuizQuestion("n5_g1", StudyLevel.N5, SkillCategory.GOI, Difficulty.EASY, "Kosakata Harian",
            "Kata bahasa Jepang untuk 「minum」 adalah ...",
            options = listOf("たべます", "みます", "のみます", "ききます"),
            correctIndex = 2,
            explanationId = "のみます (nomimasu) = minum. たべます = makan, みます = melihat, ききます = mendengar."
        ),
        QuizQuestion("n5_g2", StudyLevel.N5, SkillCategory.GOI, Difficulty.EASY, "Katakana",
            "「コンビニ」 adalah singkatan dari kata serapan yang berarti ...",
            options = listOf("Komputer", "Minimarket", "Kantor pos", "Apartemen"),
            correctIndex = 1,
            explanationId = "コンビニ (konbini) berasal dari 'convenience store' yang berarti minimarket buka 24 jam."
        ),
        QuizQuestion("n5_g3", StudyLevel.N5, SkillCategory.GOI, Difficulty.MEDIUM, "Kosakata Harian",
            "Lawan kata dari 「あつい」 (panas untuk cuaca) adalah ...",
            options = listOf("つめたい", "さむい", "おそい", "たかい"),
            correctIndex = 1,
            explanationId = "Untuk cuaca/udara digunakan さむい (dingin). つめたい dipakai untuk benda/minuman dingin."
        ),
        QuizQuestion("n5_g4", StudyLevel.N5, SkillCategory.GOI, Difficulty.HARD, "Kosakata Harian",
            "Pilih kata yang paling alami untuk kalimat: 「つくえの (   ) に ねこが います。」",
            options = listOf("うえ", "あした", "ひとり", "かようび"),
            correctIndex = 0,
            explanationId = "うえ (ue) berarti atas. Kalimatnya berarti 'Di atas meja ada kucing'."
        ),
        QuizQuestion("n5_b1", StudyLevel.N5, SkillCategory.BUNPOU, Difficulty.EASY, "Partikel",
            "わたしは バス (   ) がっこうへ いきます。",
            options = listOf("を", "で", "に", "の"),
            correctIndex = 1,
            explanationId = "Partikel で menandai alat atau sarana transportasi (naik bus)."
        ),
        QuizQuestion("n5_b2", StudyLevel.N5, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Partikel",
            "まいにち 7じ (   ) おきます。",
            options = listOf("が", "を", "に", "で"),
            correctIndex = 2,
            explanationId = "Partikel に dipakai setelah penanda waktu spesifik seperti jam 7 (7時に)."
        ),
        QuizQuestion("n5_b3", StudyLevel.N5, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Bentuk Lampau",
            "きのうは (   ) でした。",
            options = listOf("あめ", "あめい", "あめの", "あめに"),
            correctIndex = 0,
            explanationId = "Kata benda (あめ = hujan) langsung disambungkan dengan でした untuk bentuk lampau sopan."
        ),
        QuizQuestion("n5_b4", StudyLevel.N5, SkillCategory.BUNPOU, Difficulty.HARD, "Ajakan",
            "いっしょに ごはんを (   ) か。",
            options = listOf("たべましょう", "たべません", "たべました", "たべて"),
            correctIndex = 1,
            explanationId = "Pola ajakan sopan dalam bahasa Jepang adalah 「〜ませんか」(tidakkah mau makan bersama?)."
        ),
        QuizQuestion("n5_d1", StudyLevel.N5, SkillCategory.DOKKAI, Difficulty.EASY, "Memo Pendek",
            "Kapan rapat dimulai menurut memo?",
            contextPassage = "あしたの かいぎは ごご 2じから です。へやは 301 です。",
            options = listOf("Pagi jam 2", "Siang/sore jam 2", "Siang jam 3", "Besok malam jam 9"),
            correctIndex = 1,
            explanationId = "ごご (gogo) berarti PM (siang/sore/malam), sehingga ごご 2じ adalah pukul 14.00."
        ),
        QuizQuestion("n5_d2", StudyLevel.N5, SkillCategory.DOKKAI, Difficulty.MEDIUM, "Memo Pendek",
            "Apa yang dibeli Ali pada hari Minggu?",
            contextPassage = "アリさんは にちようびに デパートへ いきました。あたらしい くつと かばんを かいました。",
            options = listOf("Baju dan topi", "Sepatu dan tas", "Buku dan pena", "Makanan dan air"),
            correctIndex = 1,
            explanationId = "くつ (kutsu) = sepatu dan かばん (kaban) = tas. あたらしい artinya baru."
        ),
        QuizQuestion("n5_c1", StudyLevel.N5, SkillCategory.CHOUKAI, Difficulty.EASY, "Mendengarkan Harga",
            "Berapa total harga yang harus dibayar pelanggan?",
            audioScriptJp = "いらっしゃいませ。りんごをひとつください。はい、百五十円です。",
            options = listOf("105 yen", "150 yen", "510 yen", "1.500 yen"),
            correctIndex = 1,
            explanationId = "百五十円 (hyaku gojū en) berarti 150 yen."
        ),
        QuizQuestion("n5_c2", StudyLevel.N5, SkillCategory.CHOUKAI, Difficulty.MEDIUM, "Mendengarkan Dialog",
            "Jam berapa mereka akan bertemu di stasiun?",
            audioScriptJp = "あした、えきで 9じに あいましょう。あ、すみません、9じはんに できますか。はい、いいですよ。",
            options = listOf("08.30", "09.00", "09.30", "10.00"),
            correctIndex = 2,
            explanationId = "Semula disepakati 9じ (09.00), lalu diubah menjadi 9じはん (09.30) dan lawan bicara setuju."
        ),

        // === N4 (14 distinct questions) ===
        QuizQuestion("n4_m1", StudyLevel.N4, SkillCategory.MOJI, Difficulty.EASY, "Kanji Kota",
            "Cara baca kata 「病院」 adalah ...",
            options = listOf("びよういん", "びょういん", "びょうき", "ぶよういん"),
            correctIndex = 1,
            explanationId = "病院 (rumah sakit) dibaca びょういん. Jangan tertukar dengan 美容院 (びよういん = salon kecantikan)."
        ),
        QuizQuestion("n4_m2", StudyLevel.N4, SkillCategory.MOJI, Difficulty.MEDIUM, "Kanji Kerja",
            "Apa arti kata 「約束」 (やくそく)?",
            options = listOf("Persiapan", "Janji", "Perjalanan", "Pembayaran"),
            correctIndex = 1,
            explanationId = "約束 berarti janji atau kesepakatan waktu bertemu."
        ),
        QuizQuestion("n4_m3", StudyLevel.N4, SkillCategory.MOJI, Difficulty.HARD, "Kanji Abstrak",
            "Pilih bacaan tepat untuk kalimat: 「新しい 漢字の 意味を 調べます。」",
            options = listOf("いみ / しらべます", "いけん / ならべます", "ゆめ / おしえます", "いみ / くらべます"),
            correctIndex = 0,
            explanationId = "意味 = いみ (arti/makna), 調べる = しらべる (mencari tahu/memeriksa)."
        ),
        QuizQuestion("n4_g1", StudyLevel.N4, SkillCategory.GOI, Difficulty.EASY, "Kosakata N4",
            "Kata 「便利」 (べんり) paling tepat berarti ...",
            options = listOf("Berbahaya", "Praktis / Nyaman", "Berisik", "Mahal"),
            correctIndex = 1,
            explanationId = "便利 = praktis/mudah digunakan. Lawan katanya adalah 不便 (ふべん = tidak praktis)."
        ),
        QuizQuestion("n4_g2", StudyLevel.N4, SkillCategory.GOI, Difficulty.MEDIUM, "Transitif/Intransitif",
            "Pilih kata kerja yang tepat: 「ドアが (   ) いますから、閉めてください。」",
            options = listOf("あけて", "あいて", "しめて", "おきて"),
            correctIndex = 1,
            explanationId = "Karena partikelnya が, gunakan kata kerja intransitif 開く → あいて (dalam keadaan terbuka)."
        ),
        QuizQuestion("n4_g3", StudyLevel.N4, SkillCategory.GOI, Difficulty.HARD, "Kosakata N4",
            "Arti ungkapan 「お大事に」 adalah ...",
            options = listOf("Selamat makan", "Semoga lekas sembuh", "Hati-hati di jalan", "Terima kasih banyak"),
            correctIndex = 1,
            explanationId = "お大事に diucapkan kepada orang yang sedang sakit agar lekas pulih."
        ),
        QuizQuestion("n4_b1", StudyLevel.N4, SkillCategory.BUNPOU, Difficulty.EASY, "Izin",
            "ここで 写真を (   ) もいいですか。",
            options = listOf("とる", "とって", "とった", "とらない"),
            correctIndex = 1,
            explanationId = "Pola meminta izin adalah bentuk て + もいいですか (撮ってもいいですか)."
        ),
        QuizQuestion("n4_b2", StudyLevel.N4, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Pengalaman",
            "わたしは まだ ふじさんに (   ) ことが ありません。",
            options = listOf("のぼる", "のぼって", "のぼった", "のぼらない"),
            correctIndex = 2,
            explanationId = "Pola menyatakan pengalaman adalah KK bentuk た + ことがあります / ありません."
        ),
        QuizQuestion("n4_b3", StudyLevel.N4, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Kewajiban",
            "あした テストが あるので、今夜 勉強 (   )。",
            options = listOf("しなくてもいいです", "しなければなりません", "してもいいです", "したことがあります"),
            correctIndex = 1,
            explanationId = "Karena besok ada ujian, konteksnya adalah kewajiban: しなければなりません (harus belajar)."
        ),
        QuizQuestion("n4_b4", StudyLevel.N4, SkillCategory.BUNPOU, Difficulty.HARD, "Memberi/Menerima",
            "友だちが わたしに 日本の本を (   )。",
            options = listOf("あげました", "もらいました", "くれました", "かしました"),
            correctIndex = 2,
            explanationId = "Ketika subjeknya adalah orang lain (友だちが) dan penerimanya 'saya' (わたしに), gunakan くれました."
        ),
        QuizQuestion("n4_d1", StudyLevel.N4, SkillCategory.DOKKAI, Difficulty.MEDIUM, "Bacaan Pendek",
            "Mengapa penulis tidak bisa ikut makan malam hari Jumat?",
            contextPassage = "金曜日の ばんごはん、さそってくれて ありがとう。でも、6時から 病院へ いかないと いけません。来週の 月曜日なら だいじょうぶです。",
            options = listOf("Harus bekerja lembur", "Harus pergi ke rumah sakit", "Harus menjemput keluarga", "Sedang sakit gigi"),
            correctIndex = 1,
            explanationId = "Kalimat 「6時から 病院へ いかないと いけません」 menyatakan ia harus ke rumah sakit."
        ),
        QuizQuestion("n4_d2", StudyLevel.N4, SkillCategory.DOKKAI, Difficulty.HARD, "Bacaan Pendek",
            "Apa saran yang tertulis pada pengumuman kelas?",
            contextPassage = "来週から 授業が 9時15分に 始まります。5分前には 教室に 入って、テキストを 準備しておいてください。",
            options = listOf("Masuk kelas tepat 09.15", "Masuk sebelum 09.10 dan siapkan buku", "Kelas pindah ke gedung lain", "Bawa kamus elektronik"),
            correctIndex = 1,
            explanationId = "5分前 dari 9時15分 adalah 9時10分, dan 準備しておいてください berarti siapkan buku terlebih dahulu."
        ),
        QuizQuestion("n4_c1", StudyLevel.N4, SkillCategory.CHOUKAI, Difficulty.MEDIUM, "Perubahan Jadwal",
            "Di mana rapat akhirnya dilaksanakan?",
            audioScriptJp = "今日の会議ですが、第二会議室はエアコンが壊れたので、第四会議室に変更します。時間はそのまま二時からです。",
            options = listOf("Ruang rapat 1", "Ruang rapat 2", "Ruang rapat 3", "Ruang rapat 4"),
            correctIndex = 3,
            explanationId = "Ruang 2 AC-nya rusak, sehingga diubah menjadi 第四会議室 (ruang rapat 4)."
        ),
        QuizQuestion("n4_c2", StudyLevel.N4, SkillCategory.CHOUKAI, Difficulty.HARD, "Urutan Aksi",
            "Apa yang akan dilakukan pria itu pertama kali?",
            audioScriptJp = "じゃあ、先にメールを送っておいてくれる？それから資料をコピーしよう。あ、その前に電話して確認するね。",
            options = listOf("Fotokopi dokumen", "Mengirim email", "Menelepon untuk konfirmasi", "Pergi makan siang"),
            correctIndex = 2,
            explanationId = "Kalimat terakhir 「その前に電話して確認するね」 menyatakan ia akan menelepon terlebih dahulu sebelum mengirim email."
        )
    )
}

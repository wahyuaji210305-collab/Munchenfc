package com.example.data

object CurriculumData {

    val chapters: List<LessonChapter> = listOf(
        // === N5 ===
        LessonChapter(
            id = "n5_moji_1",
            level = StudyLevel.N5,
            category = SkillCategory.MOJI,
            chapterNumber = 1,
            title = "Hiragana & Katakana Dasar",
            summaryId = "Mengenal huruf vokal, konsonan dasar, dakuten, serta fungsi Katakana untuk kata serapan.",
            notesId = "Hiragana dipakai untuk kata asli Jepang dan akhiran tata bahasa. Katakana dipakai untuk kata asing (外来語), nama negara, dan penekanan.",
            entries = listOf(
                LessonEntry("あ・い・う・え・お", "a・i・u・e・o", "a, i, u, e, o", "5 Vokal Dasar Hiragana", null, "おはよう。", "おはよう。", "Selamat pagi."),
                LessonEntry("か・き・く・け・こ", "ka・ki・ku・ke・ko", "ka, ki, ku, ke, ko", "Baris K Hiragana", null, "ここ は かいしゃ です。", "ここは かいしゃ です。", "Di sini adalah perusahaan."),
                LessonEntry("コーヒー", "こーひー", "kōhī", "Kopi (Katakana panjang)", "ー memperpanjang vokal", "コーヒー を のみます。", "こーひー を のみます。", "Saya minum kopi."),
                LessonEntry("コンビニ", "こんびに", "konbini", "Minimarket", null, "コンビニ で かいます。", "こんびに で かいます。", "Membeli di minimarket.")
            )
        ),
        LessonChapter(
            id = "n5_goi_1",
            level = StudyLevel.N5,
            category = SkillCategory.GOI,
            chapterNumber = 2,
            title = "Kosakata Waktu & Kegiatan Harian",
            summaryId = "Kata kerja dan keterangan waktu esensial untuk rutinitas harian pemula.",
            notesId = "Gunakan partikel に setelah jam spesifik (7時に), namun jangan pakai に setelah 毎日 atau 今日.",
            entries = listOf(
                LessonEntry("起きます", "おきます", "okimasu", "Bangun tidur", "Kata Kerja Gol. 2", "毎朝 6時に 起きます。", "まいあさ 6じに おきます。", "Setiap pagi bangun jam 6."),
                LessonEntry("食べます", "たべます", "tabemasu", "Makan", "Kata Kerja Gol. 2", "朝ごはんを 食べます。", "あさごはんを たべます。", "Saya makan sarapan."),
                LessonEntry("行きます", "いきます", "ikimasu", "Pergi", "Kata Kerja Gol. 1", "駅へ 行きます。", "えきへ いきます。", "Saya pergi ke stasiun."),
                LessonEntry("毎日", "まいにち", "mainichi", "Setiap hari", null, "毎日 日本語を 勉強します。", "まいにち にほんごを べんきょうします。", "Setiap hari belajar bahasa Jepang.")
            )
        ),
        LessonChapter(
            id = "n5_bunpou_1",
            level = StudyLevel.N5,
            category = SkillCategory.BUNPOU,
            chapterNumber = 3,
            title = "Partikel は, が, を, に, で",
            summaryId = "Fondasi struktur kalimat Jepang: topik, subjek, objek, tujuan, dan lokasi aksi.",
            notesId = "は menandai topik pembicaraan. を menandai objek langsung. で dipakai untuk lokasi aktivitas dan alat transportasi.",
            entries = listOf(
                LessonEntry("〜は 〜です", "〜は 〜です", "~wa ~desu", "A adalah B", "[Topik] は [Kata Benda] です", "わたしは エンジニア です。", "わたしは えんじにあ です。", "Saya adalah seorang insinyur."),
                LessonEntry("〜で 〜します", "〜で 〜します", "~de ~shimasu", "Melakukan di [tempat] / dengan [alat]", "[Tempat/Alat] で [Kata Kerja]", "バスで 会社へ 行きます。", "ばすで かいしゃへ いきます。", "Pergi ke perusahaan dengan bus."),
                LessonEntry("〜に あります / います", "〜に あります / います", "~ni arimasu / imasu", "Ada (benda mati / makhluk hidup)", "[Tempat] に [Subjek] が あります/います", "机の上に 本が あります。", "つくえのうえに ほんが あります。", "Ada buku di atas meja.")
            )
        ),
        LessonChapter(
            id = "n5_dokkai_1",
            level = StudyLevel.N5,
            category = SkillCategory.DOKKAI,
            chapterNumber = 4,
            title = "Memo Pendek & Jadwal",
            summaryId = "Memahami informasi waktu, tempat, dan harga dari pesan pendek sehari-hari.",
            notesId = "Cari kata kunci berupa angka, hari (曜日), dan kata kerja aksi di akhir kalimat.",
            entries = listOf(
                LessonEntry("あしたの かいぎ", "あしたの かいぎ", "ashita no kaigi", "Rapat besok", "Bentuk の kepemilikan", "あしたの かいぎは 10じからです。", "あしたの かいぎは 10じからです。", "Rapat besok mulai pukul 10."),
                LessonEntry("休み", "やすみ", "yasumi", "Libur / Istirahat", null, "日曜日は 休みです。", "にちようびは やすみです。", "Hari Minggu adalah hari libur.")
            )
        ),
        LessonChapter(
            id = "n5_choukai_1",
            level = StudyLevel.N5,
            category = SkillCategory.CHOUKAI,
            chapterNumber = 5,
            title = "Mendengarkan Salam & Belanja",
            summaryId = "Menangkap nominal harga, sapaan, serta permintaan sederhana dalam dialog pelan.",
            notesId = "Perhatikan angka puluhan/ratusan (百 = hyaku, 千 = sen) serta kata tanya いくら (berapa harga).",
            entries = listOf(
                LessonEntry("いくらですか", "いくらですか", "ikura desu ka", "Berapa harganya?", null, "この かばんは いくらですか。3,500円です。", "この かばんは いくらですか。3,500えんです。", "Tas ini berapa? 3.500 yen."),
                LessonEntry("すみません、これをください", "すみません、これをください", "sumimasen, kore o kudasai", "Permisi, minta yang ini.", null, "すみません、水を ひとつ ください。", "すみません、みずを ひとつ ください。", "Permisi, minta satu air mineral.")
            ),
            audioScriptJp = "いらっしゃいませ。すみません、このりんごはいくらですか。一つ百五十円です。じゃ、三つください。"
        ),

        // === N4 ===
        LessonChapter(
            id = "n4_moji_1",
            level = StudyLevel.N4,
            category = SkillCategory.MOJI,
            chapterNumber = 1,
            title = "Kanji Kegiatan & Kota",
            summaryId = "Kanji frekuensi tinggi untuk transportasi, fasilitas umum, dan pengalaman.",
            notesId = "Pelajari bacaan gabungan (熟語) seperti 病院 (びょういん) agar lebih cepat membaca wacana N4.",
            entries = listOf(
                LessonEntry("病院", "びょういん", "byōin", "Rumah sakit", "病 (sakit) + 院 (institusi)", "昨日 病院へ 行きました。", "きのう びょういんへ いきました。", "Kemarin saya pergi ke rumah sakit."),
                LessonEntry("図書館", "としょかん", "toshokan", "Perpustakaan", "図 + 書 + 館", "図書館で 本を 借ります。", "としょかんで ほんを かります。", "Meminjam buku di perpustakaan."),
                LessonEntry("地下鉄", "ちかてつ", "chikatetsu", "Kereta bawah tanah", "地 + 下 + 鉄", "地下鉄は とても 便利です。", "ちかてつは とても べんりです。", "Kereta bawah tanah sangat praktis.")
            )
        ),
        LessonChapter(
            id = "n4_goi_1",
            level = StudyLevel.N4,
            category = SkillCategory.GOI,
            chapterNumber = 2,
            title = "Kata Kerja Transitif & Intransitif",
            summaryId = "Membedakan pasangan kata kerja seperti 開ける/開く dan 閉める/閉まる.",
            notesId = "Transitif menggunakan を (aksi sengaja), sedangkan intransitif menggunakan が (keadaan yang terjadi).",
            entries = listOf(
                LessonEntry("開ける / 開く", "あける / あく", "akeru / aku", "Membuka / Terbuka", "〜を開ける vs 〜が開く", "窓を 開けます。/ ドアが 開きました。", "まどを あけます。/ どあが あきました。", "Membuka jendela. / Pintu terbuka."),
                LessonEntry("準備する", "じゅんびする", "junbi suru", "Mempersiapkan", null, "会議の 資料を 準備します。", "かいぎの しりょうを じゅんびします。", "Menyiapkan dokumen rapat.")
            )
        ),
        LessonChapter(
            id = "n4_bunpou_1",
            level = StudyLevel.N4,
            category = SkillCategory.BUNPOU,
            chapterNumber = 3,
            title = "Bentuk 〜てもいい, 〜てはいけない, 〜なければならない",
            summaryId = "Ekspresi izin, larangan, dan kewajiban dalam aturan sekolah/tempat kerja.",
            notesId = "〜なければなりません sering disingkat 〜なきゃ dalam percakapan santai.",
            entries = listOf(
                LessonEntry("〜てもいいです", "〜てもいいです", "~temo ii desu", "Boleh melakukan ~", "Bentuk て + もいい", "ここで 写真を 撮ってもいいですか。", "ここで しゃしんを とってもいいですか。", "Bolehkah mengambil foto di sini?"),
                LessonEntry("〜なければなりません", "〜なければなりません", "~nakereba narimasen", "Harus melakukan ~", "Bentuk ない (hapus い) + ければなりません", "靴を 脱がなければなりません。", "くつを ぬがなければなりません。", "Harus melepas sepatu."),
                LessonEntry("〜ことがあります", "〜ことがあります", "~koto ga arimasu", "Pernah melakukan ~", "Bentuk た + ことがあります", "日本へ 行った ことが あります。", "にほんへ いった ことが あります。", "Saya pernah pergi ke Jepang.")
            )
        ),
        LessonChapter(
            id = "n4_choukai_1",
            level = StudyLevel.N4,
            category = SkillCategory.CHOUKAI,
            chapterNumber = 4,
            title = "Perubahan Jadwal & Pengumuman",
            summaryId = "Menangkap urutan aksi (〜てから) dan perubahan waktu/tempat dalam dialog N4.",
            notesId = "Waspadai kata じゃなくて (bukan yang itu) atau 変更 (perubahan) yang membalik jawaban.",
            entries = listOf(
                LessonEntry("変更する", "へんこうする", "henkō suru", "Mengubah (jadwal/rencana)", null, "会議の 時間を 変更しました。", "かいぎの じかんを へんこうしました。", "Saya telah mengubah jam rapat.")
            ),
            audioScriptJp = "田中さん、今日のミーティングですが、二時からじゃなくて三時半からになりました。場所は第三会議室です。"
        ),

        // === N3 ===
        LessonChapter(
            id = "n3_moji_1",
            level = StudyLevel.N3,
            category = SkillCategory.MOJI,
            chapterNumber = 1,
            title = "Kanji Sosial & Pekerjaan",
            summaryId = "Kanji kunci untuk membaca artikel berita ringan, pengumuman kantor, dan email.",
            notesId = "Perhatikan bacaan onyomi yang mirip agar tidak salah memilih opsi pada tes Moji/Goi.",
            entries = listOf(
                LessonEntry("確認", "かくにん", "kakunin", "Konfirmasi / Memastikan", "確 + 認", "メールを 確認してください。", "めーるを かくにんしてください。", "Tolong periksa/konfirmasi email."),
                LessonEntry("経験", "けいけん", "keiken", "Pengalaman", "経 + 験", "良い 経験を しました。", "いい けいけんを しました。", "Mendapat pengalaman yang baik."),
                LessonEntry("責任", "せきにん", "sekinin", "Tanggung jawab", "責 + 任", "最後まで 責任を 持ちます。", "さいごまで せきにんを もちます。", "Bertanggung jawab sampai akhir.")
            )
        ),
        LessonChapter(
            id = "n3_bunpou_1",
            level = StudyLevel.N3,
            category = SkillCategory.BUNPOU,
            chapterNumber = 2,
            title = "Nuansa Alasan & Harapan",
            summaryId = "Pola 〜おかげで, 〜せいで, 〜ように, dan 〜わけではない untuk memahami maksud pembicara.",
            notesId = "〜おかげで dipakai untuk hasil positif (berkat), sedangkan 〜せいで untuk hasil negatif (gara-gara).",
            entries = listOf(
                LessonEntry("〜おかげで", "〜おかげで", "~okage de", "Berkat ~ (hasil positif)", "KB の / KK biasa + おかげで", "先生のおかげで 合格できました。", "せんせいのおかげで ごうかくできました。", "Berkat sensei saya bisa lulus."),
                LessonEntry("〜せいで", "〜せいで", "~sei de", "Gara-gara ~ (hasil negatif)", "KB の / KK biasa + せいで", "雨のせいで 電車が 遅れました。", "あめのせいで でんしゃが おくれました。", "Gara-gara hujan kereta terlambat."),
                LessonEntry("〜わけではない", "〜わけではない", "~wake de wa nai", "Bukan berarti bahwa ~", "Bentuk biasa + わけではない", "甘いものが 嫌いな わけではない。", "あまいものが きらいな わけではない。", "Bukan berarti saya benci makanan manis.")
            )
        ),
        LessonChapter(
            id = "n3_dokkai_1",
            level = StudyLevel.N3,
            category = SkillCategory.DOKKAI,
            chapterNumber = 3,
            title = "Pesan Email & Hubungan Konteks",
            summaryId = "Memahami alasan tersirat, kata penghubung (しかし, そのため), dan rujukan kata ganti.",
            notesId = "Saat bertemu 「つまり」 atau 「要するに」, kalimat berikutnya adalah inti argumen penulis.",
            entries = listOf(
                LessonEntry("つまり", "つまり", "tsumari", "Dengan kata lain / Intinya", null, "つまり、計画を 見直す 必要が ある。", "つまり、けいかくを みなおす ひつようが ある。", "Dengan kata lain, rencana perlu ditinjau ulang.")
            )
        ),

        // === N2 ===
        LessonChapter(
            id = "n2_bunpou_1",
            level = StudyLevel.N2,
            category = SkillCategory.BUNPOU,
            chapterNumber = 1,
            title = "Tata Bahasa Formal & Argumentasi",
            summaryId = "Struktur akademik & bisnis: 〜に際して, 〜にもかかわらず, 〜ざるを得ない.",
            notesId = "Digunakan dalam artikel koran, laporan perusahaan, dan pidato formal.",
            entries = listOf(
                LessonEntry("〜にもかかわらず", "〜にもかかわらず", "~ni mo kakawarazu", "Meskipun / Terlepas dari", "KB/KSな/KK biasa + にもかかわらず", "悪天候にもかかわらず、イベントは 予定通り 行われた。", "あくてんこうにもかかわらず、いべんとは よていどおり おこなわれた。", "Meski cuaca buruk, acara tetap berjalan sesuai jadwal."),
                LessonEntry("〜ざるを得ない", "〜ざるをえない", "~zaru o enai", "Mau tidak mau harus ~", "KK ない (hapus ない) + ざるを得ない", "予算が 足りず、計画を 中止せざるを得ない。", "よさんが たりず、けいかくを ちゅうしせざるをえない。", "Karena anggaran kurang, mau tak mau rencana harus dibatalkan."),
                LessonEntry("〜に際して", "〜にさいして", "~ni saishite", "Pada kesempatan / Saat ~", "KB の / KK kamus + に際して", "ご契約に際して、注意事項を ご確認ください。", "ごけいやくにさいして、ちゅういじこうを ごかくにんください。", "Saat melakukan kontrak, mohon periksa poin perhatian.")
            )
        ),
        LessonChapter(
            id = "n2_goi_1",
            level = StudyLevel.N2,
            category = SkillCategory.GOI,
            chapterNumber = 2,
            title = "Kosakata Formal & Bisnis",
            summaryId = "Istilah evaluasi, kebijakan, dan komunikasi tertulis profesional.",
            notesId = "Perhatikan kolokasi (kata pasangan alami), seperti 課題を解決する (memecahkan masalah).",
            entries = listOf(
                LessonEntry("配慮", "はいりょ", "hairyo", "Pertimbangan / Perhatian terhadap orang lain", null, "環境への 配慮が 求められている。", "かんきょうへの はいりょが もとめられている。", "Perhatian terhadap lingkungan sedang dituntut."),
                LessonEntry("改善", "かいぜん", "kaizen", "Perbaikan berkelanjutan", null, "業務効率を 改善する。", "ぎょうむこうりつを かいぜんする。", "Meningkatkan efisiensi kerja.")
            )
        ),

        // === N1 ===
        LessonChapter(
            id = "n1_bunpou_1",
            level = StudyLevel.N1,
            category = SkillCategory.BUNPOU,
            chapterNumber = 1,
            title = "Nuansa Sastra & Kesimpulan Implisit",
            summaryId = "Pola tingkat mahir: 〜ともなると, 〜を余儀なくされる, 〜にかたくない.",
            notesId = "N1 menuntut kepekaan konteks tinggi, nada penulis, dan logika kontras halus.",
            entries = listOf(
                LessonEntry("〜を余儀なくされる", "〜をよぎなくされる", "~o yoginaku sareru", "Terpaksa melakukan ~ (karena situasi)", "KB + を余儀なくされる", "市場の変化により、企業は 戦略の 転換を 余儀なくされた。", "しじょうのへんかにより、きぎょうは せんりゃくの てんかんを よぎなくされた。", "Akibat perubahan pasar, perusahaan terpaksa mengubah strategi."),
                LessonEntry("〜にかたくない", "〜にかたくない", "~ni katakunai", "Tidak sulit untuk ~ (membayangkan/mengerti)", "KB / KK kamus + にかたくない", "その当時の 苦労は 想像に かたくない。", "そのとうじの くろうは そうぞうに かたくない。", "Tidak sulit membayangkan kesulitan pada masa itu."),
                LessonEntry("〜ともなると", "〜ともなると", "~to mo naru to", "Jika sudah mencapai tingkat ~", "KB + ともなると", "全国大会ともなると、緊張感が 違う。", "ぜんこくたいかいともなると、きんちょうかんが ちがう。", "Kalau sudah skala turnamen nasional, rasa tegangnya berbeda.")
            )
        ),
        LessonChapter(
            id = "n1_goi_1",
            level = StudyLevel.N1,
            category = SkillCategory.GOI,
            chapterNumber = 2,
            title = "Kosakata Editorial & Abstrak",
            summaryId = "Kosakata presisi tinggi untuk esai, kritik sosial, dan analisis kebijakan.",
            notesId = "Bedakan makna bernuansa serupa seperti 曖昧 (ambigu) vs 漠然 (samar/kabur).",
            entries = listOf(
                LessonEntry("懸念", "けねん", "kenen", "Kekhawatiran / Kecemasan", null, "少子化に対する 懸念が 深まっている。", "しょうしかにたいする けねんが ふかまっている。", "Kekhawatiran terhadap penurunan angka kelahiran kian mendalam."),
                LessonEntry("妥協", "だきょう", "dakyō", "Kompromi", null, "品質に関しては 決して 妥協しない。", "ひんしつにかんしては けっして だきょうしない。", "Terkait kualitas, tidak pernah berkompromi.")
            )
        ),

        // === JFT-BASIC (IRODORI) ===
        LessonChapter(
            id = "jft_life_1",
            level = StudyLevel.JFT,
            category = SkillCategory.GOI,
            chapterNumber = 1,
            title = "IRODORI: Hidup Sehari-hari & Balai Kota",
            summaryId = "Kosakata praktis untuk belanja, sampah terpilah, layanan pos, dan registrasi penduduk.",
            notesId = "Pendekatan JFT-Basic menguji kemampuan Can-do nyata di Jepang setara CEFR A2.",
            entries = listOf(
                LessonEntry("燃えるゴミ / 燃えないゴミ", "もえるごみ / もえないごみ", "moeru gomi / moenai gomi", "Sampah mudah terbakar / tidak terbakar", null, "燃えるゴミは 火曜日と 金曜日です。", "もえるごみは かようびと きんようびです。", "Sampah bakar dibuang hari Selasa dan Jumat."),
                LessonEntry("住民票", "じゅうみんひょう", "jūminhyō", "Surat keterangan penduduk", null, "市役所で 住民票を もらいます。", "しやくしょで じゅうみんひょうを もらいます。", "Mengambil surat penduduk di balai kota.")
            )
        ),
        LessonChapter(
            id = "jft_work_1",
            level = StudyLevel.JFT,
            category = SkillCategory.CHOUKAI,
            chapterNumber = 2,
            title = "IRODORI: Instruksi & Pengumuman Kerja",
            summaryId = "Memahami perintah atasan, jadwal shift, dan pengumuman keselamatan kerja.",
            notesId = "Selalu biasakan konfirmasi dengan 復唱 (mengulang poin penting) dan はい、わかりました。",
            entries = listOf(
                LessonEntry("シフト", "しふと", "shifuto", "Jadwal shift kerja", null, "来週の シフトを 確認してください。", "らいしゅうの しふとを かくにんしてください。", "Tolong cek jadwal shift minggu depan."),
                LessonEntry("安全第一", "あんぜんだいいち", "anzen daiichi", "Keselamatan nomor satu", null, "作業前に ヘルメットを かぶってください。", "さぎょうまえに へるめっとを かぶってください。", "Pakai helm sebelum mulai bekerja.")
            ),
            audioScriptJp = "皆さん、おはようございます。今日の作業は9時から始まります。まず倉庫の在庫を確認してから、Aラインの準備をしてください。"
        ),
        LessonChapter(
            id = "jft_read_1",
            level = StudyLevel.JFT,
            category = SkillCategory.DOKKAI,
            chapterNumber = 3,
            title = "Membaca Papan Informasi & Resep",
            summaryId = "Menangkap informasi jam operasional, larangan masuk, dan aturan minum obat.",
            notesId = "Perhatikan tanda 食後 (sesudah makan), 1日3回 (3 kali sehari), 立入禁止 (dilarang masuk).",
            entries = listOf(
                LessonEntry("営業時間", "えいぎょうじかん", "eigyō jikan", "Jam operasional", null, "営業時間: 10:00〜21:00（年中無休）", "えいぎょうじかん: 10:00〜21:00", "Jam buka 10.00–21.00 (buka setiap hari)."),
                LessonEntry("食後", "しょくご", "shokugo", "Sesudah makan", null, "この薬は 食後に 飲んでください。", "このくすりは しょくごに のんでください。", "Obat ini diminum sesudah makan.")
            )
        )
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("WELCOME", "First Dawn", "Bergabung dan memulai perjalanan di Nihonverse.", "Login pertama"),
        AchievementBadge("FIRST_QUIZ", "Ronin Initiate", "Menyelesaikan latihan pertama Anda.", "5+ soal dijawab"),
        AchievementBadge("SCHOLAR_50", "Dedicated Scholar", "Menjawab total 50 soal latihan atau ujian.", "50 soal dijawab"),
        AchievementBadge("SHARPSHOOTER", "Gold Precision", "Meraih skor 90% atau lebih pada satu sesi.", "Skor >= 90%"),
        AchievementBadge("STREAK_3", "Rising Flame", "Menjaga konsistensi belajar selama 3 hari beruntun.", "Streak 3 hari"),
        AchievementBadge("STREAK_7", "Shogun Discipline", "Belajar tanpa putus selama 7 hari berturut-turut.", "Streak 7 hari"),
        AchievementBadge("GOLD_500", "Midnight Sovereign", "Mengumpulkan minimal 500 XP pembelajaran.", "500 XP"),
        AchievementBadge("EXAM_CHALLENGER", "Exam Vanguard", "Menyelesaikan simulasi ujian JLPT atau JFT-Basic.", "1 simulasi ujian")
    )

    val roleplayScenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "daily_cafe",
            title = "Pesan di Kafe Tokyo",
            roleLabel = "Barista / Pelayan",
            levelHint = StudyLevel.N5,
            descriptionId = "Latihan memesan minuman, ukuran, take-out vs makan di tempat, dan pembayaran.",
            starterPromptJp = "いらっしゃいませ！ご注文はお決まりですか？",
            starterPromptId = "Selamat datang! Apakah sudah menentukan pesanan?",
            systemInstructionAddon = "Act as a polite cafe barista in Tokyo. Keep responses natural and brief (1-3 sentences)."
        ),
        RoleplayScenario(
            id = "self_intro",
            title = "Perkenalan Diri (Jikoshoukai)",
            roleLabel = "Rekan Baru Jepang",
            levelHint = StudyLevel.JFT,
            descriptionId = "Berlatih memperkenalkan nama, asal negara, pengalaman, dan hobi dengan sopan.",
            starterPromptJp = "はじめまして！佐藤と申します。お名前とご出身を教えていただけますか？",
            starterPromptId = "Salam kenal! Saya Sato. Boleh tahu nama dan asal Anda?",
            systemInstructionAddon = "Act as a friendly Japanese coworker meeting a new colleague from Indonesia for the first time."
        ),
        RoleplayScenario(
            id = "workplace_hourensou",
            title = "Laporan ke Atasan (Hou-Ren-So)",
            roleLabel = "Manajer / Senpai",
            levelHint = StudyLevel.N4,
            descriptionId = "Simulasi melapor keterlambatan bahan atau kesalahan kecil dengan bahasa sopan.",
            starterPromptJp = "お疲れ様です。午後の作業の進捗はどうですか？",
            starterPromptId = "Terima kasih atas kerja kerasnya. Bagaimana progres pekerjaan siang ini?",
            systemInstructionAddon = "Act as a supportive Japanese workplace supervisor practicing Hou-Ren-So (report, contact, consult)."
        ),
        RoleplayScenario(
            id = "job_interview",
            title = "Wawancara Kerja (Mensetsu)",
            roleLabel = "HRD Perusahaan",
            levelHint = StudyLevel.N3,
            descriptionId = "Simulasi wawancara kerja resmi dengan Keigo, alasan melamar, dan kekuatan diri.",
            starterPromptJp = "本日はお越しいただきありがとうございます。まず、弊社を志望された理由をお聞かせください。",
            starterPromptId = "Terima kasih telah hadir hari ini. Pertama, silakan ceritakan alasan melamar ke perusahaan kami.",
            systemInstructionAddon = "Act as a professional HR interviewer in Japan using polite Keigo. Evaluate clarity, keigo usage, and answer structure."
        )
    )

    val shadowingTracks: List<ShadowingTrack> = listOf(
        ShadowingTrack(
            id = "sh_n5_greeting",
            level = StudyLevel.N5,
            title = "Sapaan Pagi & Rutinitas",
            speakerRole = "Rekan Kerja",
            lines = listOf(
                CareerDialogLine("A", "おはようございます。今日もいい天気ですね。", "おはようございます。きょうもいい てんきですね。", "Selamat pagi. Hari ini cuacanya cerah ya."),
                CareerDialogLine("B", "おはようございます。本当に気持ちがいいですね。", "おはようございます。ほんとうに きもちがいいですね。", "Selamat pagi. Benar-benar terasa menyegarkan ya."),
                CareerDialogLine("A", "朝ごはんは食べましたか。", "あさごはんは たべましたか。", "Apakah sudah sarapan?"),
                CareerDialogLine("B", "はい、パンとコーヒーをいただきました。", "はい、ぱんと こーひーを いただきました。", "Ya, saya sudah makan roti dan minum kopi.")
            )
        ),
        ShadowingTrack(
            id = "sh_jft_konbini",
            level = StudyLevel.JFT,
            title = "Di Kasir Minimarket",
            speakerRole = "Kasir",
            lines = listOf(
                CareerDialogLine("店員", "お弁当は温めますか。", "おべんとうは あたためますか。", "Apakah bento-nya mau dihangatkan?"),
                CareerDialogLine("客", "はい、お願いします。", "はい、おねがいします。", "Ya, tolong."),
                CareerDialogLine("店員", "レジ袋はご利用になりますか。", "れじぶくろは ごりように なりますか。", "Apakah memerlukan kantong plastik?"),
                CareerDialogLine("客", "いいえ、大丈夫です。マイバッグがあります。", "いいえ、だいじょうぶです。まいばっぐがあります。", "Tidak usah, saya bawa tas sendiri.")
            )
        ),
        ShadowingTrack(
            id = "sh_n3_delay",
            level = StudyLevel.N3,
            title = "Telepon Izin Terlambat Kereta",
            speakerRole = "Karyawan → Atasan",
            lines = listOf(
                CareerDialogLine("部下", "お疲れ様です。電車の遅延で、15分ほど遅れそうです。", "おつかれさまです。でんしゃのちえんで、15ふんほど おくれそうです。", "Permisi. Karena kereta terlambat, sepertinya saya telat sekitar 15 menit."),
                CareerDialogLine("上司", "わかりました。気をつけて来てくださいね。", "わかりました。きをつけて きてくださいね。", "Baik, hati-hati di jalan ya."),
                CareerDialogLine("部下", "申し訳ございません。到着しましたらすぐにご連絡します。", "もうしわけございません。とうちゃくしましたら すぐに ごれんらくします。", "Mohon maaf. Begitu tiba saya akan segera menghubungi.")
            )
        ),
        ShadowingTrack(
            id = "sh_n2_meeting",
            level = StudyLevel.N2,
            title = "Mengusulkan Ide dalam Rapat",
            speakerRole = "Presentator",
            lines = listOf(
                CareerDialogLine("発表者", "この点について、私から一つ提案させていただきたいのですが、よろしいでしょうか。", "このてんについて、わたしから ひとつ ていあんさせて いただきたいのですが、よろしいでしょうか。", "Mengenai poin ini, izinkan saya mengajukan satu usulan, apakah boleh?"),
                CareerDialogLine("課長", "はい、ぜひ聞かせてください。", "はい、ぜひ きかせてください。", "Ya, silakan sampaikan."),
                CareerDialogLine("発表者", "手順を簡略化することで、作業時間を約2割削減できると見込んでおります。", "てじゅんを かんりゃくかすることで、さぎょうじかんを やく2わり さくげんできると みこんでおります。", "Dengan menyederhanakan prosedur, kami memperkirakan waktu kerja dapat dipangkas sekitar 20%.")
            )
        )
    )
}

package com.example.data

object DictionaryAndReadingData {
    val dictionary: List<DictionaryEntry> = listOf(
        DictionaryEntry("d_01", "勉強", "べんきょう", "benkyō", "Belajar", "Kata Benda / KK", StudyLevel.N5, "ベン・キョウ", "つと(める)", "毎日日本語を勉強します。", "Setiap hari saya belajar bahasa Jepang."),
        DictionaryEntry("d_02", "ありがとう", "ありがとう", "arigatō", "Terima kasih", "Ungkapan", StudyLevel.N5, null, null, "いつもありがとうございます。", "Terima kasih selalu."),
        DictionaryEntry("d_03", "食べる", "たべる", "taberu", "Makan", "KK Gol. 2", StudyLevel.N5, "ショク", "た(べる)", "朝ごはんを食べます。", "Saya makan sarapan."),
        DictionaryEntry("d_04", "飲む", "のむ", "nomu", "Minum", "KK Gol. 1", StudyLevel.N5, "イン", "の(む)", "お茶を飲みます。", "Saya minum teh."),
        DictionaryEntry("d_05", "駅", "えき", "eki", "Stasiun", "Kata Benda", StudyLevel.N5, "エキ", null, "駅まで歩きます。", "Berjalan sampai stasiun."),
        DictionaryEntry("d_06", "会社", "かいしゃ", "kaisha", "Perusahaan", "Kata Benda", StudyLevel.N5, "カイ・シャ", null, "東京の会社で働いています。", "Bekerja di perusahaan di Tokyo."),
        DictionaryEntry("d_07", "病院", "びょういん", "byōin", "Rumah sakit", "Kata Benda", StudyLevel.N4, "ビョウ・イン", null, "病院へ行きました。", "Saya pergi ke rumah sakit."),
        DictionaryEntry("d_08", "約束", "やくそく", "yakusoku", "Janji / Kesepakatan", "Kata Benda / KK", StudyLevel.N4, "ヤク・ソク", null, "約束の時間を守ります。", "Menepati waktu janji."),
        DictionaryEntry("d_09", "準備", "じゅんび", "junbi", "Persiapan", "Kata Benda / KK", StudyLevel.N4, "ジュン・ビ", null, "面接の準備をしています。", "Sedang mempersiapkan wawancara."),
        DictionaryEntry("d_10", "便利", "べんり", "benri", "Praktis / Nyaman", "KS-na", StudyLevel.N4, "ベン・リ", null, "このアプリは便利です。", "Aplikasi ini sangat praktis."),
        DictionaryEntry("d_11", "確認", "かくにん", "kakunin", "Konfirmasi / Memastikan", "Kata Benda / KK", StudyLevel.N3, "カク・ニン", "たし(かめる)", "メールを確認してください。", "Tolong periksa email Anda."),
        DictionaryEntry("d_12", "経験", "けいけん", "keiken", "Pengalaman", "Kata Benda / KK", StudyLevel.N3, "ケイ・ケン", null, "素晴らしい経験になりました。", "Menjadi pengalaman yang luar biasa."),
        DictionaryEntry("d_13", "責任", "せきにん", "sekinin", "Tanggung jawab", "Kata Benda", StudyLevel.N3, "セキ・ニン", null, "責任を持って仕事します。", "Bekerja dengan penuh tanggung jawab."),
        DictionaryEntry("d_14", "改善", "かいぜん", "kaizen", "Perbaikan berkelanjutan", "Kata Benda / KK", StudyLevel.N2, "カイ・ゼン", "あらた(める)", "工程を改善しましょう。", "Mari perbaiki proses kerja."),
        DictionaryEntry("d_15", "配慮", "はいりょ", "hairyo", "Pertimbangan / Empati", "Kata Benda / KK", StudyLevel.N2, "ハイ・リョ", null, "周囲への配慮が必要です。", "Diperlukan perhatian pada sekitar."),
        DictionaryEntry("d_16", "削減", "さくげん", "sakugen", "Pemangkasan / Pengurangan", "Kata Benda / KK", StudyLevel.N2, "サク・ゲン", "けず(る)", "コストを削減する。", "Mengurangi biaya."),
        DictionaryEntry("d_17", "懸念", "けねん", "kenen", "Kekhawatiran mendalam", "Kata Benda / KK", StudyLevel.N1, "ケ・ネン", null, "安全面への懸念がある。", "Ada kekhawatiran terkait aspek keselamatan."),
        DictionaryEntry("d_18", "妥協", "だきょう", "dakyō", "Kompromi", "Kata Benda / KK", StudyLevel.N1, "ダ・キョウ", null, "品質に妥協しません。", "Tidak berkompromi pada kualitas."),
        DictionaryEntry("d_19", "保護具", "ほごぐ", "hogogu", "Alat pelindung diri (APD)", "Kata Benda", StudyLevel.JFT, "ホ・ゴ・グ", null, "保護具を着用してください。", "Harap kenakan APD."),
        DictionaryEntry("d_20", "シフト", "しふと", "shifuto", "Jadwal shift kerja", "Kata Benda", StudyLevel.JFT, null, null, "来週のシフトを見ます。", "Melihat jadwal shift minggu depan."),
        DictionaryEntry("d_21", "燃えるゴミ", "もえるごみ", "moeru gomi", "Sampah mudah terbakar", "Kata Benda", StudyLevel.JFT, null, "も(える)", "燃えるゴミは火曜日です。", "Sampah bakar hari Selasa."),
        DictionaryEntry("d_22", "報連相", "ほうれんそう", "hōrensō", "Lapor–Hubungi–Konsultasi", "Istilah Kerja", StudyLevel.JFT, "ホウ・レン・ソウ", null, "仕事では報連相が大切です。", "Dalam bekerja, Hou-Ren-So sangat penting.")
    )

    val articles: List<ReadingArticle> = listOf(
        ReadingArticle(
            id = "rd_n5_morning",
            level = StudyLevel.N5,
            titleJp = "わたしの まいにち",
            titleId = "Rutinitas Harianku",
            linesJp = listOf(
                "わたしは まいあさ 6じに おきます。",
                "あさごはんは パンと たまごです。",
                "7じはんに うちを でて、でんしゃで かいしゃへ いきます。",
                "よる 8じから 日本語を べんきょうします。"
            ),
            linesFurigana = listOf(
                "わたしは 毎朝(まいあさ) 6時(じ)に 起(お)きます。",
                "朝(あさ)ごはんは パンと たまごです。",
                "7時半(じはん)に 家(うち)を 出(で)て、電車(でんしゃ)で 会社(かいしゃ)へ 行(い)きます。",
                "夜(よる) 8時(じ)から 日本語(にほんご)を 勉強(べんきょう)します。"
            ),
            translationId = "Saya bangun setiap pagi pukul 6. Sarapannya roti dan telur. Pukul 07.30 saya keluar rumah dan pergi ke perusahaan dengan kereta. Malam pukul 8 saya belajar bahasa Jepang.",
            grammarNotes = listOf(
                "〜に 起きます" to "Partikel に menunjukkan titik waktu spesifik (jam 6).",
                "〜で 行きます" to "Partikel で menunjukkan sarana transportasi (kereta).",
                "〜から" to "Menunjukkan waktu mulai aktivitas (mulai pukul 8 malam)."
            ),
            vocabNotes = listOf(
                ReadingVocabNote("毎朝", "まいあさ", "Setiap pagi", true),
                ReadingVocabNote("家を出る", "うちを でる", "Keluar rumah", false),
                ReadingVocabNote("電車", "でんしゃ", "Kereta listrik", true)
            ),
            question = QuizQuestion(
                id = "rd_q_n5",
                level = StudyLevel.N5,
                category = SkillCategory.DOKKAI,
                difficulty = Difficulty.EASY,
                chapterTag = "Reading Mode",
                prompt = "Bagaimana penulis pergi ke perusahaan?",
                contextPassage = "7じはんに うちを でて、でんしゃで かいしゃへ いきます。",
                options = listOf("Jalan kaki", "Naik sepeda", "Naik kereta", "Naik taksi"),
                correctIndex = 2,
                explanationId = "Kalimat 「でんしゃで かいしゃへ いきます」 berarti pergi ke perusahaan dengan kereta."
            )
        ),
        ReadingArticle(
            id = "rd_n3_focus",
            level = StudyLevel.N3,
            titleJp = "少しずつ続ける力",
            titleId = "Kekuatan Konsistensi Sedikit Demi Sedikit",
            linesJp = listOf(
                "外国語を学ぶとき、一度に長時間勉強するより、毎日15分でも続けるほうが効果的だと言われている。",
                "脳は繰り返し触れる情報を「重要だ」と判断し、長期記憶に移しやすいからである。",
                "忙しい日こそ、単語を3つ覚えるだけでも十分だ。継続こそが最も確かな近道なのである。"
            ),
            linesFurigana = listOf(
                "外国語(がいこくご)を 学(まな)ぶとき、一度(いちど)に 長時間(ちょうじかん) 勉強(べんきょう)するより、毎日(まいにち)15分(ふん)でも 続(つづ)けるほうが 効果的(こうかてき)だと 言(い)われている。",
                "脳(のう)は 繰(く)り返(かえ)し 触(ふ)れる 情報(じょうほう)を 「重要(じゅうよう)だ」と 判断(はんだん)し、長期記憶(ちょうききおく)に 移(うつ)しやすいからである。",
                "忙(いそが)しい 日(ひ)こそ、単語(たんご)を 3つ 覚(おぼ)えるだけでも 十分(じゅうぶん)だ。継続(けいぞく)こそが 最(もっと)も 確(たし)かな 近道(ちかみち)なのである。"
            ),
            translationId = "Saat belajar bahasa asing, dikatakan bahwa belajar 15 menit setiap hari lebih efektif dibanding belajar lama sekaligus. Itu karena otak menilai informasi yang sering ditemui sebagai hal penting dan mudah memindahkannya ke memori jangka panjang. Justru pada hari sibuk, menghafal 3 kata pun cukup. Konsistensi adalah jalan pintas paling pasti.",
            grammarNotes = listOf(
                "〜より、〜ほうが" to "Perbandingan: lebih efektif melakukan B daripada A.",
                "〜からである" to "Penjelasan alasan bernuansa tulisan/artikel.",
                "〜こそ" to "Penekanan kuat ('justru ~lah yang paling...')."
            ),
            vocabNotes = listOf(
                ReadingVocabNote("効果的", "こうかてき", "Efektif", true),
                ReadingVocabNote("長期記憶", "ちょうききおく", "Memori jangka panjang", true),
                ReadingVocabNote("継続", "けいぞく", "Keberlanjutan / Konsistensi", true)
            ),
            question = QuizQuestion(
                id = "rd_q_n3",
                level = StudyLevel.N3,
                category = SkillCategory.DOKKAI,
                difficulty = Difficulty.MEDIUM,
                chapterTag = "Reading Mode",
                prompt = "Menurut artikel, mengapa belajar singkat tiap hari lebih efektif?",
                contextPassage = "脳は繰り返し触れる情報を「重要だ」と判断し、長期記憶に移しやすいからである。",
                options = listOf("Karena tidak butuh tidur", "Karena otak menyimpan informasi berulang ke memori jangka panjang", "Karena guru melarang belajar lama", "Karena buku lebih murah"),
                correctIndex = 1,
                explanationId = "Pengulangan rutin membuat otak menandai informasi tersebut penting sehingga mudah masuk memori jangka panjang."
            )
        ),
        ReadingArticle(
            id = "rd_n1_craft",
            level = StudyLevel.N1,
            titleJp = "余白の美学",
            titleId = "Estetika Ruang Kosong (Yohaku)",
            linesJp = listOf(
                "日本の伝統美において、「余白」は単なる未完成の空間ではない。",
                "情報を詰め込むことをあえて避けることで、受け手の想像力が入り込む余地を生み出しているのである。",
                "過剰な演出に慣れた現代社会だからこそ、引き算の美学を改めて見直す意義は大きいと言えよう。"
            ),
            linesFurigana = listOf(
                "日本(にほん)の 伝統美(でんとうび)において、「余白(よはく)」は 単(たん)なる 未完成(みかんせい)の 空間(くうかん)ではない。",
                "情報(じょうほう)を 詰(つ)め込(こ)むことを あえて 避(さ)けることで、受(う)け手(て)の 想像力(そうぞうりょく)が 入(はい)り込(こ)む 余地(よち)を 生(う)み出(だ)しているのである。",
                "過剰(かじょう)な 演出(えんしゅつ)に 慣(な)れた 現代社会(げんだいしゃかい)だからこそ、引(ひ)き算(ざん)の 美学(びがく)を 改(あらた)めて 見直(みなお)す 意義(いぎ)は 大(おお)きいと 言(い)えよう。"
            ),
            translationId = "Dalam estetika tradisional Jepang, 'yohaku' (ruang kosong) bukan sekadar ruang yang belum selesai. Dengan sengaja menghindari menjejalkan informasi, hal itu menciptakan ruang bagi imajinasi penikmatnya. Justru di masyarakat modern yang terbiasa dengan presentasi berlebihan, meninjau kembali estetika pengurangan memiliki makna besar.",
            grammarNotes = listOf(
                "〜において" to "Dalam lingkup / pada (gaya formal tulisan).",
                "〜あえて" to "Dengan sengaja / berani mengambil langkah kontras.",
                "〜と言えよう" to "Ungkapan dugaan formal penulis ('dapat dikatakan bahwa...')."
            ),
            vocabNotes = listOf(
                ReadingVocabNote("余白", "よはく", "Ruang kosong / margin", true),
                ReadingVocabNote("余地", "よち", "Celah / ruang bagi sesuatu", true),
                ReadingVocabNote("過剰", "かじょう", "Berlebihan", false)
            ),
            question = QuizQuestion(
                id = "rd_q_n1",
                level = StudyLevel.N1,
                category = SkillCategory.DOKKAI,
                difficulty = Difficulty.HARD,
                chapterTag = "Reading Mode",
                prompt = "Apa fungsi utama 「余白」 menurut penulis?",
                contextPassage = "情報を詰め込むことをあえて避けることで、受け手の想像力が入り込む余地を生み出しているのである。",
                options = listOf("Menyembunyikan kesalahan cetak", "Memberi ruang bagi imajinasi audiens", "Menghemat tinta saja", "Menambah kerumitan visual"),
                correctIndex = 1,
                explanationId = "Ruang kosong sengaja dipertahankan untuk membuka ruang imajinasi bagi pembaca/penikmat karya."
            )
        )
    )
}

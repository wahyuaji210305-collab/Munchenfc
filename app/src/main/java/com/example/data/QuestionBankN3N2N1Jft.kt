package com.example.data

object QuestionBankN3N2N1Jft {
    val questions: List<QuizQuestion> = listOf(
        // === N3 (12 questions) ===
        QuizQuestion("n3_m1", StudyLevel.N3, SkillCategory.MOJI, Difficulty.EASY, "Kanji Kerja",
            "Cara baca 「確認」 adalah ...",
            options = listOf("かくにん", "せきにん", "きょか", "あんしん"),
            correctIndex = 0,
            explanationId = "確認 (かくにん) = konfirmasi/memastikan. 責任 (せきにん) = tanggung jawab."
        ),
        QuizQuestion("n3_m2", StudyLevel.N3, SkillCategory.MOJI, Difficulty.MEDIUM, "Kanji Harian",
            "Pilih kata berkanji yang sesuai untuk bacaan 「きぶんがわるい」.",
            options = listOf("気分が悪い", "気温が低い", "規則が厳しい", "記録が遅い"),
            correctIndex = 0,
            explanationId = "気分 (きぶん) = kondisi perasaan/tubuh. 気分が悪い artinya merasa kurang enak badan."
        ),
        QuizQuestion("n3_g1", StudyLevel.N3, SkillCategory.GOI, Difficulty.MEDIUM, "Kosakata N3",
            "Sinonim terdekat dari 「ちゃんと」 adalah ...",
            options = listOf("きちんと", "そろそろ", "たまたま", "だんだん"),
            correctIndex = 0,
            explanationId = "ちゃんと dan きちんと sama-sama bermakna dengan rapi, benar, atau sebagaimana mestinya."
        ),
        QuizQuestion("n3_g2", StudyLevel.N3, SkillCategory.GOI, Difficulty.HARD, "Kolokasi",
            "Pasangan kata kerja yang tepat: 「約束を (   )。」 (melanggar janji)",
            options = listOf("守る", "破る", "決める", "開く"),
            correctIndex = 1,
            explanationId = "約束を破る (yaburu) = melanggar janji. Lawan katanya 約束を守る (menepati janji)."
        ),
        QuizQuestion("n3_b1", StudyLevel.N3, SkillCategory.BUNPOU, Difficulty.EASY, "Alasan",
            "皆さんの応援の (   ) で、優勝することができました。",
            options = listOf("せい", "おかげ", "ため", "わけ"),
            correctIndex = 1,
            explanationId = "Karena hasilnya positif (berhasil juara), gunakan おかげ (berkat)."
        ),
        QuizQuestion("n3_b2", StudyLevel.N3, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Nuansa",
            "日本語が 嫌いな (   ) が、漢字が 難しくて 疲れます。",
            options = listOf("わけではない", "に違いない", "はずがない", "つもりではない"),
            correctIndex = 0,
            explanationId = "〜わけではない = 'bukan berarti bahwa ~', dipakai untuk menyangkal kesimpulan mutlak."
        ),
        QuizQuestion("n3_b3", StudyLevel.N3, SkillCategory.BUNPOU, Difficulty.HARD, "Perubahan Kebiasaan",
            "毎日 練習しているうちに、だんだん 上手に (   ) きました。",
            options = listOf("なって", "して", "いって", "おいて"),
            correctIndex = 0,
            explanationId = "〜てきた menggambarkan perubahan yang berlangsung bertahap dari dulu hingga sekarang (menjadi semakin mahir)."
        ),
        QuizQuestion("n3_d1", StudyLevel.N3, SkillCategory.DOKKAI, Difficulty.MEDIUM, "Email Kantor",
            "Apa maksud utama email ini?",
            contextPassage = "明日の打ち合わせ資料をお送りいたします。なお、3ページ目の数値は現在最終確認中のため、変更になる可能性がございます。",
            options = listOf("Rapat dibatalkan besok", "Angka di halaman 3 mungkin berubah", "File lupa dilampirkan", "Semua data sudah final"),
            correctIndex = 1,
            explanationId = "Frasa 「変更になる可能性がございます」 menegaskan angka di halaman 3 masih berpeluang berubah."
        ),
        QuizQuestion("n3_d2", StudyLevel.N3, SkillCategory.DOKKAI, Difficulty.HARD, "Opini Ringan",
            "Apa sikap penulis tentang kerja jarak jauh (telework)?",
            contextPassage = "在宅勤務は通勤時間がなくなるという利点がある一方、同僚との気軽な相談が減りやすいという課題も指摘されている。",
            options = listOf("Sepenuhnya menolak", "Melihat ada kelebihan sekaligus tantangan", "Menganggap tidak punya kelebihan", "Hanya cocok untuk pelajar"),
            correctIndex = 1,
            explanationId = "Pola 「〜がある一方、〜という課題もある」 menunjukkan pandangan berimbang."
        ),
        QuizQuestion("n3_c1", StudyLevel.N3, SkillCategory.CHOUKAI, Difficulty.MEDIUM, "Maksud Pembicara",
            "Apa maksud kalimat penutup wanita tersebut?",
            audioScriptJp = "佐藤さん、週末のバーベキュー来る？あー、その日はちょっと親戚が来ることになっていて…",
            options = listOf("Ia akan datang lebih awal", "Ia menolak secara halus", "Ia ingin mengajak saudaranya", "Ia belum tahu jadwalnya"),
            correctIndex = 1,
            explanationId = "Dalam budaya Jepang, 「ちょっと〜ことになっていて…」 adalah penolakan halus tanpa berkata langsung 「行きません」."
        ),
        QuizQuestion("n3_c2", StudyLevel.N3, SkillCategory.CHOUKAI, Difficulty.HARD, "Instruksi",
            "Apa yang diminta oleh pimpinan proyek?",
            audioScriptJp = "この報告書、内容は悪くないんだけど、結論を最初にもってきたほうが読み手に伝わりやすいと思うよ。",
            options = listOf("Menghapus seluruh laporan", "Memindahkan kesimpulan ke bagian awal", "Menambah grafik warna-warni", "Mengganti bahasa ke Inggris"),
            correctIndex = 1,
            explanationId = "「結論を最初にもってきたほうが」 berarti menyarankan kesimpulan diletakkan di depan agar mudah dipahami."
        ),
        QuizQuestion("n3_b4", StudyLevel.N3, SkillCategory.BUNPOU, Difficulty.HARD, "Kondisional",
            "もっと 早く 出発していれば、終電に (   ) のに。",
            options = listOf("間に合った", "間に合う", "間に合わない", "間に合えば"),
            correctIndex = 0,
            explanationId = "〜ていれば〜たのに menyatakan penyesalan atas kejadian di masa lalu (andai berangkat lebih awal, pasti terkejar)."
        ),

        // === N2 (10 questions) ===
        QuizQuestion("n2_m1", StudyLevel.N2, SkillCategory.MOJI, Difficulty.MEDIUM, "Kanji Formal",
            "Cara baca kata 「配慮」 adalah ...",
            options = listOf("はいりょ", "はいふ", "はいき", "はいち"),
            correctIndex = 0,
            explanationId = "配慮 (はいりょ) = pertimbangan/perhatian terhadap perasaan atau situasi pihak lain."
        ),
        QuizQuestion("n2_g1", StudyLevel.N2, SkillCategory.GOI, Difficulty.MEDIUM, "Kolokasi Bisnis",
            "「コストを (   ) しつつ、品質を維持する。」",
            options = listOf("削減", "拡張", "発見", "推薦"),
            correctIndex = 0,
            explanationId = "削減 (さくげん) berarti memangkas/mengurangi secara terencana (biaya, jam kerja, emisi)."
        ),
        QuizQuestion("n2_g2", StudyLevel.N2, SkillCategory.GOI, Difficulty.HARD, "Nuansa Kata",
            "Kalimat mana yang menggunakan kata 「徹底」 dengan paling tepat?",
            options = listOf("衛生管理を徹底する", "友だちに徹底を贈る", "今日は徹底が寒い", "駅から徹底に歩く"),
            correctIndex = 0,
            explanationId = "徹底する berarti menerapkan/menegakkan secara menyeluruh dan konsisten (misal manajemen kebersihan)."
        ),
        QuizQuestion("n2_b1", StudyLevel.N2, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Formal",
            "台風が 近づいている (   )、大会は 予定通り 実施された。",
            options = listOf("にもかかわらず", "おかげで", "にしたがって", "をきっかけに"),
            correctIndex = 0,
            explanationId = "〜にもかかわらず = 'meskipun demikian', dipakai untuk menyatakan kontras kuat."
        ),
        QuizQuestion("n2_b2", StudyLevel.N2, SkillCategory.BUNPOU, Difficulty.HARD, "Formal",
            "取引先の 要望が 厳しく、従来の 方法では 対応し (   )。",
            options = listOf("かねる", "うる", "かける", "ぬく"),
            correctIndex = 0,
            explanationId = "〜かねる = 'sulit / tidak mampu melakukan' (sering dipakai dalam bahasa bisnis sopan)."
        ),
        QuizQuestion("n2_b3", StudyLevel.N2, SkillCategory.BUNPOU, Difficulty.HARD, "Keterpaksaan",
            "資金難のため、新規事業を 延期 (   )。",
            options = listOf("せざるを得ない", "する恐れがない", "しがちである", "するに限る"),
            correctIndex = 0,
            explanationId = "〜ざるを得ない = 'mau tidak mau terpaksa melakukan' akibat kondisi yang tidak terhindarkan."
        ),
        QuizQuestion("n2_d1", StudyLevel.N2, SkillCategory.DOKKAI, Difficulty.HARD, "Artikel Opini",
            "Menurut teks, apa inti kesalahpahaman tentang efisiensi?",
            contextPassage = "効率化とは単に作業速度を上げることではない。本来、人間が創造的な判断に時間を割けるように、不要な手順を省くことこそが目的である。",
            options = listOf("Kecepatan kerja adalah satu-satunya target", "Menghapus langkah tak perlu demi fokus kreatif", "Semua pekerjaan harus diotomasi penuh", "Kualitas harus dikorbankan demi biaya"),
            correctIndex = 1,
            explanationId = "Penulis menegaskan efisiensi bertujuan memangkas proses tak perlu agar manusia fokus pada keputusan kreatif."
        ),
        QuizQuestion("n2_d2", StudyLevel.N2, SkillCategory.DOKKAI, Difficulty.HARD, "Pemberitahuan Formal",
            "Siapa yang wajib mendaftar ulang?",
            contextPassage = "新システムの移行に伴い、昨年以前にアカウントを作成されたお客様におかれましては、再認証のお手続きをお願い申し上げます。",
            options = listOf("Pengguna baru hari ini", "Pengguna yang membuat akun tahun lalu atau sebelumnya", "Seluruh staf internal saja", "Pengguna yang sudah menghapus akun"),
            correctIndex = 1,
            explanationId = "「昨年以前にアカウントを作成されたお客様」 merujuk pada pelanggan dengan akun lama (tahun lalu atau sebelumnya)."
        ),
        QuizQuestion("n2_c1", StudyLevel.N2, SkillCategory.CHOUKAI, Difficulty.MEDIUM, "Rapat",
            "Keputusan apa yang diambil tim?",
            audioScriptJp = "アンケート結果を見る限り、価格よりもアフターサポートの充実を重視する顧客が多いようです。なので、今回はサポート体制の強化を最優先にしましょう。",
            options = listOf("Menurunkan harga drastis", "Memperkuat layanan purnajual", "Menghentikan survei", "Menambah iklan TV"),
            correctIndex = 1,
            explanationId = "「サポート体制の強化を最優先にしましょう」 berarti prioritas utama adalah memperkuat dukungan purnajual."
        ),
        QuizQuestion("n2_b4", StudyLevel.N2, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Kesempatan",
            "ご入学 (   )、お祝いを 申し上げます。",
            options = listOf("に際し", "をめぐり", "をよそに", "にひきかえ"),
            correctIndex = 0,
            explanationId = "〜に際し adalah bentuk formal dari 'pada kesempatan / saat'."
        ),

        // === N1 (9 questions) ===
        QuizQuestion("n1_m1", StudyLevel.N1, SkillCategory.MOJI, Difficulty.HARD, "Kanji Akademik",
            "Cara baca kata 「懸念」 (kekhawatiran mendalam) adalah ...",
            options = listOf("けねん", "かんねん", "きねん", "ぎねん"),
            correctIndex = 0,
            explanationId = "懸念 = けねん (kecemasan/kekhawatiran). 観念 = かんねん, 記念 = きねん, 疑念 = ぎねん."
        ),
        QuizQuestion("n1_g1", StudyLevel.N1, SkillCategory.GOI, Difficulty.HARD, "Nuansa Kosakata",
            "Apa perbedaan nuansa utama 「曖昧」 dan 「漠然」?",
            options = listOf("曖昧 = bermakna ganda/tidak tegas; 漠然 = samar/kabur tanpa bentuk jelas", "Keduanya selalu berarti palsu", "漠然 hanya untuk warna", "曖昧 hanya dipakai untuk angka"),
            correctIndex = 0,
            explanationId = "曖昧 (aimai) menyorot ketidaktegasan sikap/pernyataan; 漠然 (bakuzen) menyorot gambaran/gagasan yang masih samar."
        ),
        QuizQuestion("n1_g2", StudyLevel.N1, SkillCategory.GOI, Difficulty.HARD, "Idiom",
            "Makna ungkapan 「妥協を許さない」 adalah ...",
            options = listOf("Mudah memaafkan kesalahan", "Tidak mentoleransi kompromi/penurunan standar", "Cepat menyerah", "Suka bernegosiasi santai"),
            correctIndex = 1,
            explanationId = "Secara harfiah berarti 'tidak mengizinkan kompromi', lazim dipakai untuk ketelitian kualitas atau prinsip."
        ),
        QuizQuestion("n1_b1", StudyLevel.N1, SkillCategory.BUNPOU, Difficulty.HARD, "Editorial",
            "長年の努力が実を結んだのだから、彼の喜びは 想像に (   )。",
            options = listOf("かたくない", "たえない", "およばない", "すぎない"),
            correctIndex = 0,
            explanationId = "〜にかたくない berarti 'tidak sulit untuk membayangkan/mengerti'."
        ),
        QuizQuestion("n1_b2", StudyLevel.N1, SkillCategory.BUNPOU, Difficulty.HARD, "Formal Tingkat Tinggi",
            "急激な為替変動を受け、同社は 事業計画の 見直しを (   )。",
            options = listOf("余儀なくされた", "もってのほかとした", "ないとも限らない", "きらいがある"),
            correctIndex = 0,
            explanationId = "〜を余儀なくされる = terpaksa melakukan sesuatu akibat tekanan eksternal."
        ),
        QuizQuestion("n1_b3", StudyLevel.N1, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Konsekuensi",
            "一度でも信頼を失った (   )、回復するのは 容易ではない。",
            options = listOf("からには", "なりに", "ものを", "つつも"),
            correctIndex = 0,
            explanationId = "〜からには (setelah/karena sudah terjadi demikian) menegaskan konsekuensi yang tak terelakkan."
        ),
        QuizQuestion("n1_d1", StudyLevel.N1, SkillCategory.DOKKAI, Difficulty.HARD, "Analisis Implisit",
            "Apa kritik tersirat penulis dalam kutipan berikut?",
            contextPassage = "多様性を掲げる声が高まる一方で、実際に異なる視点が提示されると「和を乱す」と退けられてしまう風潮は、依然として根強い。",
            options = listOf("Masyarakat sudah sangat terbuka terhadap beda pendapat", "Slogan keberagaman belum sejalan dengan praktik menerima perbedaan", "Harmoni selalu lebih penting daripada inovasi", "Perbedaan pandangan selalu merusak organisasi"),
            correctIndex = 1,
            explanationId = "Kontras antara 「掲げる声」 (slogan) dan 「退けられてしまう」 (tetap ditolak) mengungkap ketidakselarasan retorika dan kenyataan."
        ),
        QuizQuestion("n1_c1", StudyLevel.N1, SkillCategory.CHOUKAI, Difficulty.HARD, "Implikasi Wacana",
            "Apa evaluasi pembicara terhadap rancangan baru?",
            audioScriptJp = "着眼点そのものは斬新で評価に値するのだが、実現可能性という観点からは、まだ詰めが甘いと言わざるを得ない。",
            options = listOf("Sangat sempurna tanpa celah", "Idenya orisinal, tetapi eksekusinya belum matang", "Idenya kuno dan tak layak dibahas", "Sudah siap diluncurkan besok"),
            correctIndex = 1,
            explanationId = "「着眼点は斬新」 (sudut pandang segar) dikontraskan dengan 「詰めが甘い」 (perhitungan akhir masih kurang matang)."
        ),
        QuizQuestion("n1_b4", StudyLevel.N1, SkillCategory.BUNPOU, Difficulty.HARD, "Pola Tingkat Lanjut",
            "プロ (   )、本番前の 小さな 不安は 消えないものだ。",
            options = listOf("といえども", "はおろか", "と相まって", "を皮切りに"),
            correctIndex = 0,
            explanationId = "〜といえども bermakna 'meskipun seorang ~ sekalipun'."
        ),

        // === JFT-BASIC / IRODORI (12 questions) ===
        QuizQuestion("jft_m1", StudyLevel.JFT, SkillCategory.MOJI, Difficulty.EASY, "Tanda Umum",
            "Papan bertuliskan 「立入禁止」 berarti ...",
            options = listOf("Pintu keluar darurat", "Dilarang masuk", "Khusus staf wanita", "Toilet di lantai 2"),
            correctIndex = 1,
            explanationId = "立入禁止 (たちいりきんし) = dilarang masuk (sering ditemukan di pabrik dan area konstruksi)."
        ),
        QuizQuestion("jft_m2", StudyLevel.JFT, SkillCategory.MOJI, Difficulty.MEDIUM, "Aturan Obat",
            "Petunjuk 「食後30分以内に服用」 berarti ...",
            options = listOf("Minum 30 menit sebelum makan", "Minum dalam 30 menit sesudah makan", "Minum saat perut kosong", "Simpan di kulkas 30 menit"),
            correctIndex = 1,
            explanationId = "食後 (しょくご) = sesudah makan, 以内 (いない) = dalam jangka waktu kurang dari/hingga."
        ),
        QuizQuestion("jft_g1", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Sampah Jepang",
            "Sampah sisa makanan dan kertas kotor masuk kategori ...",
            options = listOf("燃えるゴミ", "資源ゴミ", "粗大ゴミ", "電池ゴミ"),
            correctIndex = 0,
            explanationId = "燃えるゴミ (moeru gomi) adalah sampah yang dapat dibakar."
        ),
        QuizQuestion("jft_g2", StudyLevel.JFT, SkillCategory.GOI, Difficulty.EASY, "Balai Kota",
            "Untuk membuat kartu tanda tinggal penduduk di Jepang, pergi ke ...",
            options = listOf("市役所 (Shiyakusho)", "郵便局 (Yūbinkyoku)", "図書館 (Toshokan)", "薬局 (Yakkyoku)"),
            correctIndex = 0,
            explanationId = "市役所 = balai kota/kantor pemerintahan daerah."
        ),
        QuizQuestion("jft_g3", StudyLevel.JFT, SkillCategory.GOI, Difficulty.MEDIUM, "Pabrik",
            "Arti kata 「保護具」 (ほごぐ) di lingkungan pabrik adalah ...",
            options = listOf("Surat cuti", "Alat pelindung diri (APD)", "Jadwal makan", "Mesin pemotong"),
            correctIndex = 1,
            explanationId = "保護具 mencakup helm, kacamata safety, sarung tangan, dan sepatu keselamatan."
        ),
        QuizQuestion("jft_b1", StudyLevel.JFT, SkillCategory.BUNPOU, Difficulty.EASY, "IRODORI A2",
            "すみません、この 近くに ATM は (   ) か。",
            options = listOf("います", "あります", "します", "いきます"),
            correctIndex = 1,
            explanationId = "ATM adalah benda mati, sehingga gunakan あります."
        ),
        QuizQuestion("jft_b2", StudyLevel.JFT, SkillCategory.BUNPOU, Difficulty.MEDIUM, "Sopan Kerja",
            "Saat meminta atasan memeriksa laporan, mana kalimat yang paling tepat?",
            options = listOf("これ、見て。", "確認していただけますか。", "見るべきだよ。", "確認しなさい。"),
            correctIndex = 1,
            explanationId = "「確認していただけますか」 adalah ungkapan permintaan sopan standar di tempat kerja Jepang."
        ),
        QuizQuestion("jft_d1", StudyLevel.JFT, SkillCategory.DOKKAI, Difficulty.EASY, "Pengumuman Toko",
            "Hari apa restoran ini tutup?",
            contextPassage = "営業時間: 11:00〜22:00 / 定休日: 毎週水曜日",
            options = listOf("Senin", "Selasa", "Rabu", "Minggu"),
            correctIndex = 2,
            explanationId = "定休日 = hari libur tetap, 水曜日 = hari Rabu."
        ),
        QuizQuestion("jft_d2", StudyLevel.JFT, SkillCategory.DOKKAI, Difficulty.MEDIUM, "Jadwal Shift",
            "Shift Budi pada hari Kamis adalah ...",
            contextPassage = "シフト表（今週）\nブディ: 火(早番) / 木(遅番) / 土(休み)",
            options = listOf("Shift pagi", "Shift sore/malam", "Libur", "Lembur penuh"),
            correctIndex = 1,
            explanationId = "木 = Kamis, 遅番 (おそばん) = shift sore/malam. 早番 = shift pagi."
        ),
        QuizQuestion("jft_c1", StudyLevel.JFT, SkillCategory.CHOUKAI, Difficulty.EASY, "Pengumuman Stasiun",
            "Apa yang diminta oleh petugas stasiun?",
            audioScriptJp = "まもなく1番線に電車がまいります。危ないですから、黄色い点字ブロックの内側までお下がりください。",
            options = listOf("Berdiri di tepi rel", "Mundur ke dalam garis blok kuning", "Lari ke peron 3", "Lepas masker"),
            correctIndex = 1,
            explanationId = "黄色い点字ブロックの内側までお下がりください meminta penumpang mundur demi keselamatan."
        ),
        QuizQuestion("jft_c2", StudyLevel.JFT, SkillCategory.CHOUKAI, Difficulty.MEDIUM, "Instruksi Kerja",
            "Apa langkah pertama sebelum memasuki ruang produksi?",
            audioScriptJp = "作業場に入る前に、必ず手を洗って、消毒をしてから、新しい手袋をつけてください。",
            options = listOf("Langsung pakai sarung tangan", "Cuci tangan dan disinfeksi dulu", "Makan siang dulu", "Matikan lampu"),
            correctIndex = 1,
            explanationId = "「まず必ず手を洗って、消毒をしてから」 menegaskan wajib cuci tangan & disinfeksi sebelum memakai sarung tangan."
        ),
        QuizQuestion("jft_c3", StudyLevel.JFT, SkillCategory.CHOUKAI, Difficulty.HARD, "Pesan Telepon",
            "Kapan dokter dapat ditemui jika datang sore ini?",
            audioScriptJp = "午後ですね。受付は三時からですが、先生がいらっしゃるのは三時半からです。",
            options = listOf("14.30", "15.00", "15.30", "16.00"),
            correctIndex = 2,
            explanationId = "Pendaftaran buka pukul 15.00, namun dokter baru hadir pukul 15.30 (三時半)."
        )
    )
}

package com.example.data

object KanjiData {
    val items: List<KanjiStudyItem> = listOf(
        KanjiStudyItem(
            character = "日",
            level = StudyLevel.N5,
            meaningId = "Matahari / Hari",
            onyomi = "ニチ・ジツ",
            kunyomi = "ひ・か",
            strokeCount = 4,
            exampleWords = listOf(
                Triple("日本", "にほん", "Jepang"),
                Triple("毎日", "まいにち", "Setiap hari"),
                Triple("日曜日", "にちようび", "Hari Minggu")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.28f to 0.18f, 0.28f to 0.84f)),
                KanjiStroke(listOf(0.28f to 0.20f, 0.72f to 0.20f, 0.72f to 0.84f)),
                KanjiStroke(listOf(0.30f to 0.51f, 0.70f to 0.51f)),
                KanjiStroke(listOf(0.28f to 0.81f, 0.72f to 0.81f))
            )
        ),
        KanjiStudyItem(
            character = "山",
            level = StudyLevel.N5,
            meaningId = "Gunung",
            onyomi = "サン",
            kunyomi = "やま",
            strokeCount = 3,
            exampleWords = listOf(
                Triple("富士山", "ふじさん", "Gunung Fuji"),
                Triple("火山", "かざん", "Gunung berapi"),
                Triple("山道", "やまみち", "Jalan pegunungan")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.50f to 0.16f, 0.50f to 0.80f)),
                KanjiStroke(listOf(0.20f to 0.42f, 0.20f to 0.80f, 0.80f to 0.78f)),
                KanjiStroke(listOf(0.80f to 0.42f, 0.80f to 0.86f))
            )
        ),
        KanjiStudyItem(
            character = "川",
            level = StudyLevel.N5,
            meaningId = "Sungai",
            onyomi = "セン",
            kunyomi = "かわ",
            strokeCount = 3,
            exampleWords = listOf(
                Triple("川口", "かわぐち", "Muara sungai"),
                Triple("小川", "おがわ", "Sungai kecil"),
                Triple("河川", "かせん", "Sungai (formal)")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.27f to 0.20f, 0.27f to 0.58f, 0.18f to 0.84f)),
                KanjiStroke(listOf(0.51f to 0.22f, 0.51f to 0.72f)),
                KanjiStroke(listOf(0.76f to 0.18f, 0.76f to 0.85f))
            )
        ),
        KanjiStudyItem(
            character = "人",
            level = StudyLevel.N5,
            meaningId = "Orang / Manusia",
            onyomi = "ジン・ニン",
            kunyomi = "ひと",
            strokeCount = 2,
            exampleWords = listOf(
                Triple("日本人", "にほんじん", "Orang Jepang"),
                Triple("一人", "ひとり", "Sendirian"),
                Triple("人気", "にんき", "Populer")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.50f to 0.16f, 0.44f to 0.46f, 0.28f to 0.70f, 0.16f to 0.84f)),
                KanjiStroke(listOf(0.45f to 0.42f, 0.62f to 0.64f, 0.84f to 0.84f))
            )
        ),
        KanjiStudyItem(
            character = "口",
            level = StudyLevel.N5,
            meaningId = "Mulut / Pintu Masuk",
            onyomi = "コウ・ク",
            kunyomi = "くち",
            strokeCount = 3,
            exampleWords = listOf(
                Triple("入口", "いりぐち", "Pintu masuk"),
                Triple("出口", "でぐち", "Pintu keluar"),
                Triple("人口", "じんこう", "Populasi")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.24f to 0.26f, 0.28f to 0.78f)),
                KanjiStroke(listOf(0.24f to 0.28f, 0.76f to 0.28f, 0.72f to 0.76f)),
                KanjiStroke(listOf(0.28f to 0.75f, 0.72f to 0.75f))
            )
        ),
        KanjiStudyItem(
            character = "水",
            level = StudyLevel.N5,
            meaningId = "Air",
            onyomi = "スイ",
            kunyomi = "みず",
            strokeCount = 4,
            exampleWords = listOf(
                Triple("水曜日", "すいようび", "Hari Rabu"),
                Triple("お水", "おみず", "Air minum"),
                Triple("水道", "すいどう", "Saluran air")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.50f to 0.14f, 0.50f to 0.84f, 0.41f to 0.76f)),
                KanjiStroke(listOf(0.18f to 0.42f, 0.39f to 0.42f, 0.20f to 0.76f)),
                KanjiStroke(listOf(0.76f to 0.28f, 0.55f to 0.49f)),
                KanjiStroke(listOf(0.52f to 0.45f, 0.68f to 0.66f, 0.84f to 0.78f))
            )
        ),
        KanjiStudyItem(
            character = "木",
            level = StudyLevel.N5,
            meaningId = "Pohon / Kayu",
            onyomi = "ボク・モク",
            kunyomi = "き",
            strokeCount = 4,
            exampleWords = listOf(
                Triple("木曜日", "もくようび", "Hari Kamis"),
                Triple("大木", "たいぼく", "Pohon besar"),
                Triple("木材", "もくざい", "Bahan kayu")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.18f to 0.38f, 0.82f to 0.38f)),
                KanjiStroke(listOf(0.50f to 0.14f, 0.50f to 0.86f)),
                KanjiStroke(listOf(0.49f to 0.39f, 0.32f to 0.62f, 0.16f to 0.78f)),
                KanjiStroke(listOf(0.51f to 0.39f, 0.68f to 0.62f, 0.84f to 0.78f))
            )
        ),
        KanjiStudyItem(
            character = "心",
            level = StudyLevel.N4,
            meaningId = "Hati / Pikiran",
            onyomi = "シン",
            kunyomi = "こころ",
            strokeCount = 4,
            exampleWords = listOf(
                Triple("安心", "あんしん", "Lega / Tenang"),
                Triple("中心", "ちゅうしん", "Pusat"),
                Triple("心配", "しんぱい", "Khawatir")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.20f to 0.52f, 0.14f to 0.72f)),
                KanjiStroke(listOf(0.32f to 0.42f, 0.36f to 0.76f, 0.68f to 0.78f, 0.72f to 0.62f)),
                KanjiStroke(listOf(0.48f to 0.24f, 0.56f to 0.39f)),
                KanjiStroke(listOf(0.76f to 0.40f, 0.86f to 0.56f))
            )
        ),
        KanjiStudyItem(
            character = "本",
            level = StudyLevel.N5,
            meaningId = "Buku / Asal / Dasar",
            onyomi = "ホン",
            kunyomi = "もと",
            strokeCount = 5,
            exampleWords = listOf(
                Triple("日本", "にほん", "Jepang"),
                Triple("本屋", "ほんや", "Toko buku"),
                Triple("本当", "ほんとう", "Sungguh / Benar")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.18f to 0.34f, 0.82f to 0.34f)),
                KanjiStroke(listOf(0.50f to 0.14f, 0.50f to 0.86f)),
                KanjiStroke(listOf(0.49f to 0.35f, 0.32f to 0.58f, 0.16f to 0.74f)),
                KanjiStroke(listOf(0.51f to 0.35f, 0.68f to 0.58f, 0.84f to 0.74f)),
                KanjiStroke(listOf(0.31f to 0.68f, 0.69f to 0.68f))
            )
        ),
        KanjiStudyItem(
            character = "中",
            level = StudyLevel.N5,
            meaningId = "Tengah / Dalam",
            onyomi = "チュウ",
            kunyomi = "なか",
            strokeCount = 4,
            exampleWords = listOf(
                Triple("一日中", "いちにちじゅう", "Sepanjang hari"),
                Triple("中学", "ちゅうがく", "SMP"),
                Triple("真ん中", "まんなか", "Tepat di tengah")
            ),
            strokes = listOf(
                KanjiStroke(listOf(0.22f to 0.32f, 0.25f to 0.64f)),
                KanjiStroke(listOf(0.22f to 0.33f, 0.78f to 0.33f, 0.75f to 0.62f)),
                KanjiStroke(listOf(0.25f to 0.61f, 0.75f to 0.61f)),
                KanjiStroke(listOf(0.50f to 0.14f, 0.50f to 0.88f))
            )
        )
    )
}

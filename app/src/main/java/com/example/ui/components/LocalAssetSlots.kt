package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyElevated
import java.io.File

/**
 * Daftar resmi 18 slot foto lokal di folder `app/src/main/assets/`.
 * Foto asli pengguna cukup ditaruh dengan nama file ini agar langsung tampil otomatis.
 */
object MediaSlots {
    const val PROFIL = "01-profil.jpg"
    const val BANNER_UTAMA = "02-banner-utama.jpg"
    const val SPLASH = "03-splash.jpg"
    const val N5 = "04-n5.jpg"
    const val N4 = "05-n4.jpg"
    const val N3 = "06-n3.jpg"
    const val N2 = "07-n2.jpg"
    const val N1 = "08-n1.jpg"
    const val PERCAKAPAN = "09-percakapan.jpg"
    const val BELANJA_STASIUN = "10-belanja-stasiun.jpg"
    const val MAKAN = "11-makan.jpg"
    const val PABRIK = "12-pabrik.jpg"
    const val KAIGO = "13-kaigo.jpg"
    const val RESTORAN_HOTEL = "14-restoran-hotel.jpg"
    const val KONSTRUKSI = "15-konstruksi.jpg"
    const val WAWANCARA = "16-wawancara.jpg"
    const val TEMEN = "17-temen.jpg"
    const val PENCAPAIAN = "18-pencapaian.jpg"

    fun jlptSlot(levelCode: String): String = when (levelCode.uppercase()) {
        "N5" -> N5
        "N4" -> N4
        "N3" -> N3
        "N2" -> N2
        "N1" -> N1
        else -> BANNER_UTAMA
    }

    fun careerSlot(sectorId: String): String = when (sectorId) {
        "car_factory" -> PABRIK
        "car_kaigo" -> KAIGO
        "car_restaurant", "car_hotel" -> RESTORAN_HOTEL
        "car_shopping", "car_transport" -> BELANJA_STASIUN
        "car_workplace" -> KONSTRUKSI
        "car_boss" -> WAWANCARA
        else -> PERCAKAPAN
    }

    val allSlots: List<Pair<String, String>> = listOf(
        PROFIL to "Foto Profil",
        BANNER_UTAMA to "Banner Utama",
        SPLASH to "Splash / Welcome",
        N5 to "JLPT N5",
        N4 to "JLPT N4",
        N3 to "JLPT N3",
        N2 to "JLPT N2",
        N1 to "JLPT N1",
        PERCAKAPAN to "Percakapan Harian",
        BELANJA_STASIUN to "Belanja / Stasiun / Jalan",
        MAKAN to "Makan",
        PABRIK to "Kerja Pabrik / Manufaktur",
        KAIGO to "Kaigo / Bantu Orang",
        RESTORAN_HOTEL to "Restoran / Hotel",
        KONSTRUKSI to "Konstruksi / Lapangan",
        WAWANCARA to "Wawancara",
        TEMEN to "Bareng Citra / Teman",
        PENCAPAIAN to "Wisuda / Pencapaian"
    )
}

private fun decodeSampledBitmap(
    openStream: () -> java.io.InputStream?,
    maxDim: Int = 960
): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openStream()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    openStream()?.use { BitmapFactory.decodeStream(it, null, opts) }
}.getOrNull()

fun loadLocalAssetBitmap(context: Context, fileName: String, maxDim: Int = 960): ImageBitmap? {
    val baseName = fileName.substringBeforeLast(".")
    val candidates = listOf(
        fileName,
        "$baseName.jpeg",
        "$baseName.png",
        "$baseName.webp"
    ).distinct()
    for (candidate in candidates) {
        val bmp = decodeSampledBitmap(
            openStream = {
                runCatching { context.assets.open(candidate) }.getOrNull()
            },
            maxDim = maxDim
        )
        if (bmp != null) return bmp.asImageBitmap()
    }
    return null
}

fun loadUserProfileBitmap(context: Context, customPath: String?, maxDim: Int = 512): ImageBitmap? {
    if (!customPath.isNullOrBlank()) {
        val file = File(customPath)
        if (file.exists()) {
            val bmp = decodeSampledBitmap(
                openStream = { runCatching { file.inputStream() }.getOrNull() },
                maxDim = maxDim
            )
            if (bmp != null) return bmp.asImageBitmap()
        }
    }
    return loadLocalAssetBitmap(context, MediaSlots.PROFIL, maxDim = maxDim)
}

fun hasLocalAssetSlot(context: Context, fileName: String): Boolean {
    val baseName = fileName.substringBeforeLast(".")
    val files = runCatching { context.assets.list("")?.toSet().orEmpty() }.getOrDefault(emptySet())
    return listOf(fileName, "$baseName.jpeg", "$baseName.png", "$baseName.webp").any { it in files }
}

/**
 * Menampilkan foto asli pengguna dari `app/src/main/assets/<fileName>`.
 * Jika file belum dimasukkan, otomatis menampilkan latar gradasi Midnight Gold yang bersih.
 */
@Composable
fun LocalAssetSlotBox(
    slotFileName: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    contentScale: ContentScale = ContentScale.Crop,
    scrimAlpha: Float = 0f,
    showGoldBorder: Boolean = false,
    fallback: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val bitmap = remember(slotFileName) { loadLocalAssetBitmap(context, slotFileName) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(NavyElevated.copy(alpha = 0.92f), MidnightNavy.copy(alpha = 0.94f), DeepBlack.copy(alpha = 0.92f))
                )
            )
            .then(
                if (showGoldBorder) Modifier.border(1.dp, GoldBorder, shape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
            if (scrimAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = scrimAlpha))
                )
            }
        } else {
            fallback()
        }
    }
}

package com.saino.twomanga

import android.graphics.Bitmap
import android.graphics.Color
import com.saino.twomanga.reader.engine.ComicFormat
import com.saino.twomanga.reader.engine.ImageEnhancer
import com.saino.twomanga.reader.engine.ImageQuality
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.reader.engine.ZipComicReader
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReaderEngineTest {

    @Test
    fun naturalSortOrdersNumericPagesAndSkipsMacOsJunk() {
        val raw = listOf(
            "__MACOSX/._page_1.jpg",
            "page_10.jpg",
            "page_2.jpg",
            "page_01.jpg",
            ".DS_Store",
            "page_3.webp"
        )
        val sorted = raw.filter { NaturalSort.isImageEntry(it) }
            .sortedWith(NaturalSort.pathComparator)

        assertEquals(
            listOf("page_01.jpg", "page_2.jpg", "page_3.webp", "page_10.jpg"),
            sorted
        )
    }

    @Test
    fun detectsAllSupportedFormatsAndParsesChapters() {
        assertEquals(ComicFormat.CBZ, ComicFormat.fromFileName("Manga.CBZ"))
        assertEquals(ComicFormat.CBR, ComicFormat.fromFileName("Manhwa.cbr"))
        assertEquals(ComicFormat.ZIP, ComicFormat.fromFileName("archive.zip"))
        assertEquals(ComicFormat.PDF, ComicFormat.fromFileName("volume1.pdf"))

        val meta = NaturalSort.parseComicMetadata("Solo_Leveling_Ch-12.5.cbz")
        assertEquals("Solo Leveling", meta.seriesTitle)
        assertEquals(12.5, meta.chapterNumber, 0.001)
        assertEquals("چپتر ۱۲.۵", NaturalSort.formatChapterFa(meta.chapterNumber))
    }

    @Test
    fun zipComicReaderOpensCbzAndEnhancesBitmap() = runBlocking {
        val tempCbz = File.createTempFile("test_comic", ".cbz")
        try {
            ZipOutputStream(tempCbz.outputStream()).use { zos ->
                listOf("010.png" to Color.BLUE, "002.png" to Color.RED).forEach { (name, color) ->
                    val bmp = Bitmap.createBitmap(24, 36, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(color)
                    val baos = ByteArrayOutputStream()
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
                    bmp.recycle()

                    zos.putNextEntry(ZipEntry(name))
                    zos.write(baos.toByteArray())
                    zos.closeEntry()
                }
            }

            ZipComicReader.open(tempCbz).use { reader ->
                assertEquals(2, reader.pageCount)
                assertFalse(reader.detectWebtoonLayout())

                val page0 = reader.renderPageBitmap(0, maxWidth = 800, maxPixels = 2_000_000)
                assertNotNull(page0)
                assertEquals(24, page0!!.width)
                assertEquals(36, page0.height)

                val enhanced = ImageEnhancer.enhanceBitmapIfNeeded(
                    source = page0,
                    quality = ImageQuality.HD,
                    linesBoost = true,
                    strengthPercent = 100,
                    isLongStrip = false
                )
                assertEquals(24, enhanced.width)
                assertEquals(36, enhanced.height)
                assertTrue(enhanced !== page0)
                page0.recycle()
                enhanced.recycle()
            }
        } finally {
            tempCbz.delete()
        }
    }
}

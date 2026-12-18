package com.saino.twomanga.reader.engine

import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import net.sf.sevenzipjbinding.ExtractAskMode
import net.sf.sevenzipjbinding.ExtractOperationResult
import net.sf.sevenzipjbinding.IArchiveExtractCallback
import net.sf.sevenzipjbinding.IInArchive
import net.sf.sevenzipjbinding.ISequentialOutStream
import net.sf.sevenzipjbinding.PropID
import net.sf.sevenzipjbinding.SevenZip
import net.sf.sevenzipjbinding.impl.RandomAccessFileInStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile

class RarComicReader private constructor(
    private val raf: RandomAccessFile,
    private val inArchive: IInArchive,
    private val pageItemIndices: List<Int>
) : ComicArchiveReader {

    private val mutex = Mutex()
    private val dimensionsCache = HashMap<Int, PageDimensions>()

    override val pageCount: Int get() = pageItemIndices.size

    private fun extractItemBytes(archiveItemIndex: Int): ByteArray? {
        val baos = ByteArrayOutputStream()
        var opResult: ExtractOperationResult? = null
        val callback = object : IArchiveExtractCallback {
            override fun getStream(index: Int, extractAskMode: ExtractAskMode): ISequentialOutStream? {
                if (index != archiveItemIndex || extractAskMode != ExtractAskMode.EXTRACT) return null
                return ISequentialOutStream { data ->
                    baos.write(data)
                    data.size
                }
            }

            override fun prepareOperation(extractAskMode: ExtractAskMode) {}
            override fun setOperationResult(extractOperationResult: ExtractOperationResult) {
                opResult = extractOperationResult
            }

            override fun setTotal(total: Long) {}
            override fun setCompleted(complete: Long) {}
        }
        inArchive.extract(intArrayOf(archiveItemIndex), false, callback)
        return if (opResult == ExtractOperationResult.OK || baos.size() > 0) baos.toByteArray() else null
    }

    override suspend fun getPageDimensions(index: Int): PageDimensions? = withContext(Dispatchers.IO) {
        if (index !in pageItemIndices.indices) return@withContext null
        dimensionsCache[index]?.let { return@withContext it }

        mutex.withLock {
            dimensionsCache[index]?.let { return@withLock it }
            val bytes = extractItemBytes(pageItemIndices[index]) ?: return@withLock null
            val dim = BitmapDecoderUtil.decodeBounds(bytes)
            if (dim != null) dimensionsCache[index] = dim
            dim
        }
    }

    override suspend fun renderPageBitmap(
        index: Int,
        maxWidth: Int,
        maxPixels: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (index !in pageItemIndices.indices) return@withContext null
        val bytes = mutex.withLock {
            extractItemBytes(pageItemIndices[index])
        } ?: return@withContext null

        val decoded = BitmapDecoderUtil.decodeSampled(bytes, maxWidth, maxPixels)
        if (decoded != null && !dimensionsCache.containsKey(index)) {
            BitmapDecoderUtil.decodeBounds(bytes)?.let { dimensionsCache[index] = it }
        }
        decoded
    }

    override suspend fun detectWebtoonLayout(): Boolean {
        if (pageItemIndices.isEmpty()) return false
        val sampleIndices = listOf(0, pageItemIndices.size / 3, (pageItemIndices.size * 2) / 3)
            .distinct()
            .filter { it in pageItemIndices.indices }
        var tallCount = 0
        var checked = 0
        for (idx in sampleIndices) {
            val dim = getPageDimensions(idx) ?: continue
            checked++
            if (dim.height.toFloat() / dim.width.coerceAtLeast(1) >= 2.0f) {
                tallCount++
            }
        }
        return checked > 0 && tallCount >= (checked + 1) / 2
    }

    override suspend fun extractCoverThumbnail(maxWidth: Int): Bitmap? {
        if (pageItemIndices.isEmpty()) return null
        return renderPageBitmap(0, maxWidth = maxWidth, maxPixels = maxWidth * maxWidth * 2)
    }

    override fun close() {
        runCatching { inArchive.close() }
        runCatching { raf.close() }
    }

    companion object {
        @Volatile
        private var initialized = false

        private fun ensureInitialized() {
            if (!initialized) {
                synchronized(this) {
                    if (!initialized) {
                        SevenZip.initSevenZipFromPlatformJAR()
                        initialized = true
                    }
                }
            }
        }

        suspend fun open(file: File): RarComicReader = withContext(Dispatchers.IO) {
            ensureInitialized()
            val raf = RandomAccessFile(file, "r")
            try {
                val archive = SevenZip.openInArchive(null, RandomAccessFileInStream(raf))
                val items = ArrayList<Pair<Int, String>>()
                val count = archive.numberOfItems
                for (i in 0 until count) {
                    val isFolder = archive.getProperty(i, PropID.IS_FOLDER) as? Boolean ?: false
                    if (isFolder) continue
                    val path = archive.getProperty(i, PropID.PATH)?.toString().orEmpty()
                    if (NaturalSort.isImageEntry(path)) {
                        items.add(i to path)
                    }
                }
                val sorted = items.sortedWith { a, b -> NaturalSort.pathComparator.compare(a.second, b.second) }
                    .map { it.first }
                RarComicReader(raf, archive, sorted)
            } catch (t: Throwable) {
                runCatching { raf.close() }
                throw t
            }
        }
    }
}

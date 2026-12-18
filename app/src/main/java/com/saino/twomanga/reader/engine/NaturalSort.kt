package com.saino.twomanga.reader.engine

import java.util.Locale

enum class ComicFormat(val extension: String, val label: String) {
    CBZ("cbz", "CBZ"),
    CBR("cbr", "CBR"),
    ZIP("zip", "ZIP"),
    PDF("pdf", "PDF");

    companion object {
        fun fromFileName(name: String): ComicFormat? {
            val lower = name.lowercase(Locale.ROOT)
            return when {
                lower.endsWith(".cbz") -> CBZ
                lower.endsWith(".cbr") -> CBR
                lower.endsWith(".zip") -> ZIP
                lower.endsWith(".pdf") -> PDF
                else -> null
            }
        }

        fun fromMimeType(mimeType: String?): ComicFormat? {
            val lower = mimeType?.lowercase(Locale.ROOT) ?: return null
            return when {
                lower.contains("pdf") -> PDF
                lower.contains("comicbook+zip") || lower.endsWith("/x-cbz") || lower.endsWith("/cbz") -> CBZ
                lower.contains("comicbook-rar") || lower.contains("rar") || lower.endsWith("/x-cbr") || lower.endsWith("/cbr") -> CBR
                lower.contains("zip") -> ZIP
                else -> null
            }
        }
    }
}

object NaturalSort {
    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "bmp", "gif")

    fun isImageEntry(path: String): Boolean {
        val normalized = path.replace('\\', '/')
        val fileName = normalized.substringAfterLast('/')
        if (fileName.isEmpty() || fileName.startsWith(".") || fileName.startsWith("._")) return false
        if (normalized.contains("__MACOSX/", ignoreCase = true)) return false
        if (fileName.equals("Thumbs.db", ignoreCase = true) || fileName.equals("desktop.ini", ignoreCase = true)) return false
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in IMAGE_EXTENSIONS
    }

    val pathComparator: Comparator<String> = Comparator { a, b ->
        compareNatural(a.replace('\\', '/'), b.replace('\\', '/'))
    }

    fun compareNatural(a: String, b: String): Int {
        val sa = toAsciiDigits(a).lowercase(Locale.ROOT)
        val sb = toAsciiDigits(b).lowercase(Locale.ROOT)
        var ia = 0
        var ib = 0
        val la = sa.length
        val lb = sb.length

        while (ia < la && ib < lb) {
            val ca = sa[ia]
            val cb = sb[ib]
            if (ca.isDigit() && cb.isDigit()) {
                var za = ia
                while (za < la && sa[za] == '0') za++
                var zb = ib
                while (zb < lb && sb[zb] == '0') zb++

                var ea = za
                while (ea < la && sa[ea].isDigit()) ea++
                var eb = zb
                while (eb < lb && sb[eb].isDigit()) eb++

                val lenA = ea - za
                val lenB = eb - zb
                if (lenA != lenB) return lenA.compareTo(lenB)

                for (k in 0 until lenA) {
                    val diff = sa[za + k].compareTo(sb[zb + k])
                    if (diff != 0) return diff
                }

                // More leading zeros sorts slightly first if numeric value is equal
                val leadDiff = (za - ia).compareTo(zb - ib)
                if (leadDiff != 0) return leadDiff

                ia = ea
                ib = eb
            } else {
                if (ca != cb) return ca.compareTo(cb)
                ia++
                ib++
            }
        }
        return la.compareTo(lb)
    }

    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toFaDigits(value: Any?): String {
        val s = value?.toString() ?: ""
        val sb = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '0'..'9') sb.append(('۰'.code + (ch.code - '0'.code)).toChar())
            else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatChapterFa(chapterNumber: Double): String {
        if (chapterNumber <= 0.0) return "تک‌جلدی"
        val rounded = Math.round(chapterNumber * 100.0) / 100.0
        val text = if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            rounded.toString().trimEnd('0').trimEnd('.')
        }
        return "چپتر ${toFaDigits(text)}"
    }

    data class ParsedComicMeta(
        val seriesTitle: String,
        val chapterNumber: Double
    )

    private val CHAPTER_REGEX = Regex(
        """(?i)(?:ch(?:apter)?|ep(?:isode)?|فصل|چپتر|شماره|vol\.?\s*\d+\s*ch(?:apter)?)\s*[-_.:#]?\s*(\d+(?:\.\d+)?)"""
    )
    private val TRAILING_NUM_REGEX = Regex("""(?i)[-_.\s#](\d+(?:\.\d+)?)\s*$""")

    fun parseComicMetadata(fileName: String, folderName: String? = null): ParsedComicMeta {
        val base = fileName.substringBeforeLast('.').trim()
        val ascii = toAsciiDigits(base)
        val match = CHAPTER_REGEX.find(ascii) ?: TRAILING_NUM_REGEX.find(ascii)
        val chNum = match?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.0

        val derivedSeries = if (match != null) {
            ascii.substring(0, match.range.first)
                .replace(Regex("""[-_.\s#]+$"""), "")
                .replace('_', ' ')
                .trim()
        } else {
            ""
        }

        val cleanFolder = folderName?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("Download", true) && !it.equals("Documents", true)
        }
        val series = when {
            derivedSeries.isNotEmpty() -> derivedSeries
            !cleanFolder.isNullOrEmpty() -> cleanFolder
            else -> base.replace('_', ' ')
        }

        return ParsedComicMeta(
            seriesTitle = series.ifBlank { base },
            chapterNumber = chNum
        )
    }
}

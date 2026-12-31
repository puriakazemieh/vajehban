package com.kazemieh.vajehban.storage

import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.StringReader
import java.net.URI
import java.util.zip.ZipInputStream
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler

private const val MAX_ARCHIVE = 8 * 1024 * 1024
private const val MAX_EXPANDED = 16 * 1024 * 1024

private fun InputStream.bounded(limit: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val n = read(buffer)
        if (n == -1) break
        require(out.size() + n <= limit)
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}

/** Read only plain UTF-8 or reflowable EPUB text. Never unpack to disk or fetch linked resources. */
fun readBookText(input: InputStream): String {
    val data = input.bounded(MAX_ARCHIVE)
    if (data.size < 4 || data[0] != 80.toByte() || data[1] != 75.toByte() ||
        data[2] != 3.toByte() || data[3] != 4.toByte()
    ) {
        val text = decodeTextImport(data)
        require(!text.startsWith("%PDF-"))
        return text
    }
    val files = mutableMapOf<String, ByteArray>()
    ZipInputStream(data.inputStream()).use { zip ->
        var remaining = MAX_EXPANDED
        var count = 0
        while (true) {
            val entry = zip.nextEntry ?: break
            require(++count <= 2048)
            val path = entry.name
            require(path.length <= 1024 && !path.startsWith('/') && ".." !in path.split('/'))
            val content = zip.bounded(remaining)
            remaining -= content.size
            if (!entry.isDirectory) require(files.put(path, content) == null)
        }
    }
    require(files["mimetype"]?.decodeToString()?.trim() == "application/epub+zip")
    var packagePath: String? = null
    parseBookXml(files.getValue("META-INF/container.xml")) { tag, attrs ->
        if (tag == "rootfile" && packagePath == null) packagePath = attrs.getValue("full-path")
    }
    val path = requireNotNull(packagePath)
    val base = URI(null, null, "/$path", null)
    val manifest = mutableMapOf<String, String>()
    val spine = mutableListOf<String>()
    parseBookXml(files.getValue(path)) { tag, attrs ->
        when (tag) {
            "item" -> {
                val href = URI(attrs.getValue("href"))
                if (!href.isAbsolute && href.authority == null) {
                    manifest[attrs.getValue("id")] = base.resolve(href).path.removePrefix("/")
                }
            }
            "itemref" -> if (attrs.getValue("linear") != "no") spine.add(attrs.getValue("idref"))
        }
    }
    val text = StringBuilder()
    val visited = mutableSetOf<String>()
    for (id in spine) {
        val chapter = manifest.getValue(id)
        require(visited.add(chapter) && chapter != path)
        parseBookXml(files.getValue(chapter), text) { _, _ -> }
        require(text.length <= MAX_TEXT_IMPORT_BYTES)
    }
    val normalized = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
    return decodeTextImport(normalized.encodeToByteArray())
}

private val blockTags = setOf("p", "div", "li", "br", "section", "h1", "h2", "h3", "h4", "h5", "h6", "tr", "body")
private val hiddenTags = setOf("script", "style", "svg", "math", "noscript")
private val spaces = Regex("\\s+")

private fun parseBookXml(
    bytes: ByteArray,
    text: StringBuilder? = null,
    onTag: (String, Attributes) -> Unit,
) {
    val xml = bytes.decodeToString(throwOnInvalidSequence = true)
        .removePrefix("\uFEFF").replace("<!DOCTYPE html>", "")
    require(!xml.contains("<!DOCTYPE", true) && !xml.contains("<!ENTITY", true))
    val parser = SAXParserFactory.newInstance().apply { isNamespaceAware = true }.newSAXParser()
    parser.parse(InputSource(StringReader(xml)), object : DefaultHandler() {
        private var depth = 0
        private var body = false
        private var hidden = 0

        override fun resolveEntity(publicId: String?, systemId: String?): InputSource = error("External reference")

        override fun startElement(uri: String, local: String, qName: String, attributes: Attributes) {
            require(++depth <= 96)
            onTag(local, attributes)
            if (local == "body") body = true
            if (local in hiddenTags) hidden++
            if (body && hidden == 0 && local in blockTags) text?.append('\n')
        }

        override fun characters(ch: CharArray, start: Int, length: Int) {
            if (text != null && body && hidden == 0) text.append(String(ch, start, length).replace(spaces, " "))
        }

        override fun endElement(uri: String, local: String, qName: String) {
            if (body && hidden == 0 && local in blockTags) text?.append('\n')
            if (local in hiddenTags) hidden--
            if (local == "body") body = false
            depth--
        }
    })
}

package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.domain.usecase.validateStudyPack
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption

fun main(args: Array<String>) {
    require(args.size == 2) { "Usage: ExportStudyPackKt <new-file.json> <release-version>" }
    val bundled = BundledStudySource().read()
    val releaseVersion = args[1].toInt()
    require(releaseVersion > bundled.version) { "The update version must exceed the bundled version (${bundled.version})" }
    val pack = bundled.copy(version = releaseVersion)
    validateStudyPack(pack)
    Files.writeString(Path.of(args[0]), Json.encodeToString(pack), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
}

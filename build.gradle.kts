// Top-level build file where you can add configuration options common to all sub-projects/modules.
import groovy.json.JsonSlurper

plugins {
    alias(libs.plugins.android.application) apply false
}

tasks.register("buildWeb") {
    description = "Build the local web prototype using the stable bundled content."
    group = "build"
    val webProjectRoot = layout.projectDirectory.asFile
    doLast {
        val source = webProjectRoot.resolve("app\\src\\main\\assets")
        val web = webProjectRoot.resolve("web")
        val site = web.resolve("site")
        val copies = linkedMapOf<String, java.io.File>()
        val melodies = linkedSetOf<String>()

        fun addText(path: String) {
            val file = source.resolve(path.replace('/', java.io.File.separatorChar))
            check(file.isFile) { "Ontbrekend tekstbestand: $file" }
            copies[path] = file
            val text = JsonSlurper().parse(file, "UTF-8") as? Map<*, *>
                ?: error("Ongeldig tekstbestand: $file")
            fun addMelody(value: Any?) {
                if (value == null || value == "") return
                val melody = value as? String ?: error("Ongeldig melodiepad in $file")
                check(Regex("""content/melodies/[A-Za-z0-9._-]+\.json""").matches(melody)) {
                    "Ongeldig melodiepad in $file: $melody"
                }
                melodies.add(melody)
            }
            addMelody(text["melodyFile"])
            for (key in listOf("verses", "tunes")) {
                for (item in (text[key] as? List<*>).orEmpty()) {
                    addMelody((item as? Map<*, *>)?.get("melodyFile"))
                }
            }
        }

        for (number in 1..150) {
            val name = "Psalm${number.toString().padStart(3, '0')}.json"
            for (version in listOf("", "datheen/", "revius/", "marnix/")) {
                addText("content/psalms/${version}texts/$name")
            }
        }
        for (number in 1..13) {
            addText("content/gezangen/texts/Gezang${number.toString().padStart(3, '0')}.json")
        }
        for (path in melodies) {
            val file = source.resolve(path.replace('/', java.io.File.separatorChar))
            check(file.isFile) { "Ontbrekende melodie: $file" }
            copies[path] = file
        }
        val shellFiles = listOf("index.html", "style.css", "app.js", "sw.js", "manifest.webmanifest")
        val fontFiles = listOf("fonts/NotoMusic-Regular.ttf", "fonts/OFL.txt")
        val expected = copies.keys.map { "assets/$it" }.toSet() +
            shellFiles + fontFiles + setOf("icon.png", "icon-192.png", "assets/score_renderer.html")
        if (site.exists()) {
            for (file in site.walkTopDown().filter { it.isFile }) {
                val relative = file.relativeTo(site).invariantSeparatorsPath
                check(relative in expected) {
                    "Onverwacht bestand in de website-uitvoer: $file. Verwijder of verplaats dit zelf voordat je opnieuw bouwt."
                }
            }
        }
        site.mkdirs()
        for (name in shellFiles) {
            web.resolve(name).copyTo(site.resolve(name), overwrite = true)
        }
        for (name in fontFiles) {
            val destination = site.resolve(name.replace('/', java.io.File.separatorChar))
            destination.parentFile.mkdirs()
            web.resolve(name.replace('/', java.io.File.separatorChar)).copyTo(destination, overwrite = true)
        }
        val icon = webProjectRoot.resolve("app\\src\\main\\ic_launcher-playstore.png")
        icon.copyTo(site.resolve("icon.png"), overwrite = true)
        val sourceIcon = javax.imageio.ImageIO.read(icon) ?: error("Het app-icoon kan niet worden gelezen.")
        val smallIcon = java.awt.image.BufferedImage(192, 192, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        val graphics = smallIcon.createGraphics()
        try {
            graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            graphics.drawImage(sourceIcon, 0, 0, 192, 192, null)
        } finally {
            graphics.dispose()
        }
        check(javax.imageio.ImageIO.write(smallIcon, "png", site.resolve("icon-192.png"))) { "Het kleine app-icoon kon niet worden geschreven." }
        site.resolve("assets").mkdirs()
        source.resolve("score_renderer.html").copyTo(site.resolve("assets\\score_renderer.html"), overwrite = true)
        for ((path, file) in copies) {
            val destination = site.resolve("assets").resolve(path.replace('/', java.io.File.separatorChar))
            destination.parentFile.mkdirs()
            file.copyTo(destination, overwrite = true)
        }
        println("Website gebouwd in $site (${copies.size} tekst- en melodiebestanden). Er is niets gepubliceerd.")
    }
}
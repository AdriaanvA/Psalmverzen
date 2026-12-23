import java.io.FileInputStream
import java.util.Properties
import java.net.URI
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.util.GradleVersion
import groovy.json.JsonSlurper

plugins {
    alias(libs.plugins.android.application)
}

// Release-ondertekening: leest een (niet in versiebeheer opgenomen) keystore.properties.
// Bestaat dat bestand niet, dan blijft de release-build onondertekend (voor CI/lokaal testen).
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { load(it) }
    }
}

android {
    namespace = "nl.psalmbladmuziek.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "nl.psalmbladmuziek.app"
        minSdk = 31
        targetSdk = 37
        versionCode = 13
        versionName = "1.2.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val sFile = keystoreProperties.getProperty("storeFile")
            val sPass = keystoreProperties.getProperty("storePassword")
            val kAlias = keystoreProperties.getProperty("keyAlias")
            val kPass = keystoreProperties.getProperty("keyPassword")

            if (sFile != null && sPass != null && kAlias != null && kPass != null) {
                storeFile = rootProject.file(sFile)
                storePassword = sPass
                keyAlias = kAlias
                keyPassword = kPass
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".devtest"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    androidResources {
        // De app is Nederlandstalig; beperk de meegeleverde bibliotheek-vertalingen
        // (AppCompat/Material bundelen ~80 talen) tot Nederlands + Engelse fallback.
        // Dit verkleint resources.arsc aanzienlijk.
        localeFilters += listOf("en", "nl")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // View-gebaseerde bibliotheken, beheerd via gradle/libs.versions.toml
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)

    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}

abstract class CheckBuildVersions : DefaultTask() {
    @get:Input
    abstract val currentGradleVersion: Property<String>

    @get:Classpath
    abstract val kotlinCompilerClasspath: ConfigurableFileCollection

    @TaskAction
    fun checkVersions() {
        fun download(url: String): String {
            val connection = URI(url).toURL().openConnection()
            connection.connectTimeout = 30_000
            connection.readTimeout = 30_000
            return connection.getInputStream().bufferedReader(Charsets.UTF_8).use { it.readText() }
        }

        fun report(name: String, current: String, latest: String) {
            println("$name: gebruikt $current; nieuwste stabiele versie $latest")
            if (!current.matches(Regex("""\d+(\.\d+){1,3}"""))) {
                println("  Geen gewone stabiele versie; vergelijk deze handmatig.")
            } else {
                val comparison = GradleVersion.version(current).compareTo(GradleVersion.version(latest))
                println(
                    when {
                        comparison < 0 -> "  Een nieuwere stabiele versie is beschikbaar."
                        comparison > 0 -> "  De gebruikte versie is nieuwer dan de gemelde stabiele versie."
                        else -> "  De gebruikte versie is actueel."
                    }
                )
            }
        }

        val gradleRelease = JsonSlurper().parseText(download("https://services.gradle.org/versions/current")) as? Map<*, *>
            ?: error("Gradle gaf geen herkenbare versie-informatie terug.")
        val latestGradle = gradleRelease["version"] as? String
            ?: error("Gradle gaf geen versie terug.")
        require(latestGradle.matches(Regex("""\d+(\.\d+){1,3}"""))) {
            "Gradle gaf geen herkenbare stabiele versie terug: $latestGradle"
        }
        report("Gradle", currentGradleVersion.get(), latestGradle)

        val compilers = kotlinCompilerClasspath.files
            .mapNotNull { Regex("""^kotlin-compiler-embeddable-(.+)\.jar$""").matchEntire(it.name)?.groupValues?.get(1) }
        check(compilers.size == 1) { "De gebruikte Kotlin-compiler kon niet eenduidig worden bepaald." }

        val metadata = download("https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-compiler-embeddable/maven-metadata.xml")
        val factory = DocumentBuilderFactory.newInstance()
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        val versions = factory.newDocumentBuilder().parse(metadata.byteInputStream(Charsets.UTF_8)).getElementsByTagName("version")
        val latestKotlin = (0 until versions.length)
            .map { versions.item(it).textContent }
            .filter { it.matches(Regex("""\d+\.\d+\.\d+""")) }
            .maxByOrNull { GradleVersion.version(it) }
            ?: error("Maven Central gaf geen herkenbare stabiele Kotlin-versie terug.")
        report("Kotlin-compiler", compilers.single(), latestKotlin)
        println("Controleer voor een upgrade altijd de compatibiliteit met Android Gradle Plugin en andere afhankelijkheden.")
    }
}

tasks.register<CheckBuildVersions>("checkBuildVersions") {
    group = "verification"
    description = "Reports the current and latest stable Gradle and Kotlin compiler versions."
    currentGradleVersion.set(gradle.gradleVersion)
    kotlinCompilerClasspath.from(configurations.named("kotlinCompilerClasspath"))
}
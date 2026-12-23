package nl.psalmbladmuziek.app

import android.content.Context
import java.io.IOException

object ContentStorage {
    fun readBundledAsset(context: Context, fileName: String): String {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            throw IOException("Kan bestand $fileName niet lezen", e)
        }
    }
}
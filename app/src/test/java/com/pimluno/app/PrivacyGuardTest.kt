package com.pimluno.app

import com.pimluno.app.domain.ActivityCatalog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guardas de privacidad: si alguien anade red, analiticas o publicidad por error, el CI falla.
 * (Las pruebas corren con el directorio de trabajo en app/.)
 */
class PrivacyGuardTest {
    private val manifest get() = File("src/main/AndroidManifest.xml").readText()
    private val gradle get() = File("build.gradle.kts").readText().lowercase()

    @Test fun manifest_declaresNoNetworkPermissions() {
        assertTrue(File("src/main/AndroidManifest.xml").exists())
        for (p in listOf("INTERNET", "ACCESS_NETWORK_STATE", "ACCESS_WIFI_STATE", "ACCESS_FINE_LOCATION", "READ_CONTACTS", "RECORD_AUDIO", "CAMERA")) {
            assertFalse("permiso $p no permitido", manifest.contains("android.permission.$p"))
        }
        assertFalse(manifest.contains("usesCleartextTraffic"))
    }

    @Test fun dependencies_haveNoTrackersAdsOrBilling() {
        assertTrue(File("build.gradle.kts").exists())
        val forbidden = listOf(
            "firebase", "crashlytics", "play-services", "gms.ads", "admob", "analytics", "sentry",
            "appsflyer", "adjust", "facebook", "mixpanel", "amplitude", "segment", "billing", "okhttp", "retrofit",
        )
        for (f in forbidden) assertFalse("dependencia no permitida: $f", gradle.contains(f))
    }

    @Test fun sources_useNoNetworkOrWebApis() {
        val root = File("src/main/java")
        assertTrue(root.exists())
        val forbidden = listOf("java.net.", "okhttp", "retrofit", "HttpURLConnection", "android.webkit", "Firebase")
        for (f in root.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            val text = f.readText()
            for (token in forbidden) assertFalse("${f.name} usa $token", text.contains(token))
        }
    }

    @Test fun parentPanel_isNotInTheChildActivityCatalog() {
        assertTrue(ActivityCatalog.all.none { it.id.contains("parent", true) || it.glyph.contains("⚙") })
    }
}

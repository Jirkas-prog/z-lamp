package cz.zlamp

import android.app.Application
import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowAlertDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = LampApp::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LanguageTest {
    private val app get() = RuntimeEnvironment.getApplication() as LampApp
    @Before fun reset() {
        app.getSharedPreferences("language", Context.MODE_PRIVATE).edit().clear().commit()
        Language.refresh(app)
    }
    @Test fun cleanProfileAndMigrationPreserveUserData() {
        for (migrated in listOf(false, true)) {
            val saved = app.getSharedPreferences("appearance", Context.MODE_PRIVATE)
            saved.edit().putString("customScene", "Čtení / My scene").putString("lampName", "Lampa u dveří")
                .putBoolean("legacyProfile", migrated).commit()
            val lamp = app.getSharedPreferences("lamp", Context.MODE_PRIVATE)
            lamp.edit().putString("address", "12:34:56:78:9A:BC").putString("name", "Lampa u dveří").commit()
            val data = DemoLamp()
            for (language in listOf("cs", "en", "cs")) {
                Language.set(app, language)
                // Re-read only the persisted preference, as after process recreation.
                Language.refresh(app.createConfigurationContext(Configuration(app.resources.configuration)))
                assertEquals(language, Language.code(app))
                assertEquals(if (language == "cs") "Světla" else "Lights", tr(R.string.ui_138))
                assertEquals("Čtení / My scene", saved.getString("customScene", ""))
                assertEquals("Lampa u dveří", saved.getString("lampName", ""))
                assertEquals("12:34:56:78:9A:BC", BleClient(app).savedAddress)
                assertEquals("Lampa u dveří", BleClient(app).savedName)
                assertEquals("Večer", data.groups.getValue("g1").getString("name"))
                assertEquals("Modrá a růžová", data.scenes.getValue("s1").getString("name"))
            }
        }
    }
    @Test fun resourcesHaveMatchingParametersAndFormatAllMessages() {
        for (field in R.string::class.java.fields.filter { it.name.startsWith("ui_") }) {
            val id = field.getInt(null)
            Language.set(app, "cs"); val cs = tr(id)
            Language.set(app, "en"); val en = tr(id)
            val params = Regex("%[0-9]+\\\$s")
            assertEquals(field.name, params.findAll(cs).map { it.value }.toList().sorted(), params.findAll(en).map { it.value }.toList().sorted())
            for (language in listOf("cs", "en")) {
                Language.set(app, language)
                if (params.containsMatchIn(tr(id))) tr(id, *Array<Any>(12) { "Test % Č" })
            }
        }
    }
    @Test fun freshStartOffersLanguageBeforePairing() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup()
        val dialog = ShadowAlertDialog.getLatestAlertDialog()
        assertTrue(dialog.isShowing)
        assertEquals("Choose language / Vyber jazyk", shadowOf(dialog).title.toString())
        activity.pause().stop().destroy()
    }
    private fun allViews(view: View): List<View> = listOf(view) +
        if (view is ViewGroup) (0 until view.childCount).flatMap { allViews(view.getChildAt(it)) } else emptyList()
    private fun demo(language: String) {
        Language.set(app, language)
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val views = { allViews(activity.window.decorView) }
        views().filterIsInstance<TextView>().single { it.text.toString() == tr(R.string.ui_176) }.performClick()
        val texts = views().filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(texts.contains(if(language == "cs") "Světla" else "Lights"))
        assertTrue(texts.contains(tr(R.string.ui_140)))
        val width = activity.resources.displayMetrics.widthPixels
        val height = activity.resources.displayMetrics.heightPixels
        activity.window.decorView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        activity.window.decorView.layout(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        activity.window.decorView.draw(Canvas(bitmap))
        val output = java.io.File("build/previews/android-$language-${width}x$height.png")
        output.parentFile!!.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        controller.pause().stop().destroy()
    }
    @Test @Config(qualifiers = "w390dp-h844dp") fun phoneDemoInBothLanguages() { demo("cs"); demo("en") }
    @Test @Config(qualifiers = "sw600dp-w800dp-h1280dp") fun tabletDemoInBothLanguages() { demo("en"); demo("cs") }
    @Test fun errorsAndServiceRestartUseSavedLanguage() {
        Language.set(app, "en")
        assertEquals("Bluetooth permission is missing.", tr(R.string.ui_022))
        assertEquals("Bluetooth is off on your phone.", tr(R.string.ui_036))
        assertTrue(tr(R.string.ui_069, "pairing", " (19)").contains("pairing (19)"))
        app.arrivalPrefs.edit().putBoolean("enabled", false).commit()
        ArrivalBootReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertFalse(app.arrivalRunning)
        assertEquals("en", Language.code(app))
    }
    @Test fun permissionDenialAndOptInRestoreInBothLanguages() {
        for (code in listOf("cs", "en")) {
            Language.set(app, code)
            val shadow = shadowOf(app)
            shadow.denyPermissions(Manifest.permission.BLUETOOTH_CONNECT)
            assertFalse(ArrivalService.permitted(app))
            app.arrivalPrefs.edit().putBoolean("enabled", true).commit()
            ArrivalBootReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
            assertNull(shadow.nextStartedService)
            shadow.grantPermissions(Manifest.permission.BLUETOOTH_CONNECT)
            ArrivalBootReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
            assertEquals(ArrivalService::class.java.name, shadow.nextStartedService.component!!.className)
            shadowOf(BluetoothAdapter.getDefaultAdapter()).setState(BluetoothAdapter.STATE_OFF)
            assertFalse(BleClient(app).bluetoothEnabled)
            assertEquals(code, Language.code(app))
        }
    }
    @Test fun launcherIncludesAdaptiveAndLegacyArtwork() {
        assertTrue(app.getDrawable(R.mipmap.ic_launcher) is AdaptiveIconDrawable)
        for (id in listOf(R.mipmap.ic_launcher, R.drawable.ic_lamp)) {
            val drawable = app.getDrawable(id)!!
            val bitmap = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
            drawable.setBounds(0, 0, 108, 108); drawable.draw(Canvas(bitmap))
            assertTrue(drawable.intrinsicWidth > 0)
        }
    }
}

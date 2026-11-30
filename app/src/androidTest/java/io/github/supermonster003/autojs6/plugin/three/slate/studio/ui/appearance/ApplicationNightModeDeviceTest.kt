package io.github.supermonster003.autojs6.plugin.three.slate.studio.ui.appearance

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.three.slate.studio.ui.settings.SettingsActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The night mode recorded with the system on API 31+ (3-Stone AI D224). Each case saves an appearance, opens the
 * settings screen and checks the mode this process recorded and the night mode the screen is drawn with; the appearance
 * is put back afterwards. [choosingToFollowTheSystemInTheSettingsDrawsTheSystem] matters in a process that started under
 * a recorded mode differing from the system: run `-e held DARK|LIGHT -e class ...#hold` before it, in its own process.
 * zh-CN: API 31 及以上记到系统的夜间模式 (3-Stone AI D224). 每个用例保存一种外观, 打开设置页, 检查本进程记下的模式与该页画成的深浅色,
 * 结束后恢复外观. [choosingToFollowTheSystemInTheSettingsDrawsTheSystem] 针对在与系统不同的已记录模式下启动的进程: 先在另一个进程里
 * 运行 `-e held DARK|LIGHT -e class ...#hold`.
 */
@RunWith(AndroidJUnit4::class)
class ApplicationNightModeDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private lateinit var before: AppearancePreferences
    private var hostBefore: HostAppearance? = null

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        before = AppearancePreferences.read(context)
        hostBefore = HostAppearanceReader.cached(context)
    }

    @After
    fun restore() {
        if (!::before.isInitialized || held != null) return
        HostAppearanceReader.accept(context, hostBefore)
        before.save(context)
        openSettings()
    }

    @Test
    fun theChosenModeAndFollowingTheSystemAreRecorded() {
        assumeTrue(held == null)
        save(AppearancePreferences.DARK)
        assertEquals(true, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        save(AppearancePreferences.LIGHT)
        assertEquals(false, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        save(AppearancePreferences.FOLLOW_SYSTEM)
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun followingAutoJs6RecordsItsAppearance() {
        assumeTrue(held == null)
        val host = HostAppearanceReader.read(context)
        assumeTrue("AutoJs6 must be installed and expose its settings", host != null)
        HostAppearanceReader.accept(context, host)
        save(AppearancePreferences.FOLLOW_HOST)
        val dark = checkNotNull(host).dark
        assertEquals(dark, openSettings())
        assertEquals(if (dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        val host = HostAppearanceReader.read(context)
        assumeTrue("AutoJs6 must be installed and expose its settings", host != null)
        save(AppearancePreferences.FOLLOW_SYSTEM)
        openSettings()
        // The copy of an earlier process: the screen starts from it and follows the host once it is read again.
        // zh-CN: 此前进程的副本: 页面从它开始, 重新读到宿主后跟随宿主.
        HostAppearanceReader.accept(context, checkNotNull(host).copy(dark = !host.dark))
        save(AppearancePreferences.FOLLOW_HOST)
        assertEquals(host.dark, openSettings())
        assertEquals(if (host.dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun choosingToFollowTheSystemInTheSettingsDrawsTheSystem() {
        assumeTrue(held == null)
        // Starts as the process was left by hold(): drawn in the recorded mode.
        // zh-CN: 从 hold() 留下的状态开始, 按已记录的模式绘制.
        val dark = openSettings { it.applyAppearanceChangeTo(AppearancePreferences.FOLLOW_SYSTEM) }
        assertSystem(dark)
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
        assertFalse(ApplicationNightModeSync.pending(context))
    }

    /** Records [held] for the next process (device scripts only). zh-CN: 为下一个进程记录 [held] (仅供设备脚本). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        save(if (held == "DARK") AppearancePreferences.DARK else AppearancePreferences.LIGHT)
        assertEquals(held == "DARK", openSettings())
    }

    private fun save(darkMode: String) {
        AppearancePreferences.read(context).copy(darkMode = darkMode).save(context)
    }

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertEquals("system dark", true, dark)
            UiModeManager.MODE_NIGHT_NO -> assertEquals("system light", false, dark)
            else -> Unit
        }
    }

    private fun SettingsActivity.applyAppearanceChangeTo(darkMode: String) {
        save(darkMode)
        applyAppearanceChange()
    }

    /**
     * Opens the settings screen, lets the host refresh settle, runs [change] and returns whether the screen is drawn dark.
     * zh-CN: 打开设置页, 等宿主刷新完成, 执行 [change], 返回页面是否画成深色.
     */
    private fun openSettings(change: ((SettingsActivity) -> Unit)? = null): Boolean {
        var dark = false
        ActivityScenario.launch<SettingsActivity>(Intent(context, SettingsActivity::class.java)).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            if (change != null) {
                scenario.onActivity(change)
                SystemClock.sleep(2 * SETTLE_MILLIS)
            }
            scenario.onActivity { activity ->
                dark = activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
                assertEquals("the palette follows the configuration", dark, activity.appearance.dark)
            }
        }
        return dark
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}

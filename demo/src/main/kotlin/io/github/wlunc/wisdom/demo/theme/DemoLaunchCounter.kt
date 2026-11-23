package io.github.wlunc.wisdom.demo.theme

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PREFS_NAME = "wd.demo"
private const val KEY_LAUNCH_COUNT = "wd.demo.launchCount"

/** 启动次数：SharedPreferences 启动时 +1；切换主题不影响该值。 */
public object DemoLaunchCounter {
    private val _launchCount = MutableStateFlow(0)
    public val launchCount: StateFlow<Int> = _launchCount.asStateFlow()

    /** MainActivity.onCreate 调用一次。 */
    public fun initialize(context: Context) {
        if (_launchCount.value != 0) return
        val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val next = prefs.getInt(KEY_LAUNCH_COUNT, 0) + 1
        prefs.edit().putInt(KEY_LAUNCH_COUNT, next).apply()
        _launchCount.value = next
    }
}

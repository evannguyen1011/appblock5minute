package com.hoang.appblock5min

import android.accessibilityservice.AccessibilityService
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * Theo dõi app đang hiển thị trên màn hình (foreground). Nếu app đó nằm trong
 * danh sách bị chặn, cho phép dùng bình thường nhưng nếu ở LIÊN TỤC trong app
 * đó đủ 5 phút thì tự bấm Home. Nếu người dùng rời sang app/màn hình khác rồi
 * quay lại thì phiên 5 phút được tính lại từ đầu.
 *
 * AccessibilityService không gắn với task nào trong Recents nên không bị tắt
 * khi vuốt danh sách app gần đây; hệ thống Android tự khởi động lại service
 * này sau khi khởi động máy nếu người dùng đã bật quyền trong Settings.
 */
class BlockAccessibilityService : AccessibilityService(), SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var prefs: SharedPreferences
    private var blockedPackages: MutableSet<String> = mutableSetOf()

    private var lastPackage: String? = null
    private var currentTrackedPackage: String? = null

    private val handler = Handler(Looper.getMainLooper())
    private val timeoutRunnable = Runnable {
        currentTrackedPackage = null
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onServiceConnected() {
        prefs = PrefsHelper.prefs(this)
        blockedPackages = PrefsHelper.getBlockedSet(this)
        prefs.registerOnSharedPreferenceChangeListener(this)
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        if (key == PrefsHelper.KEY_BLOCKED) {
            blockedPackages = PrefsHelper.getBlockedSet(this)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == lastPackage) return
        lastPackage = pkg

        // Rời khỏi app đang bị theo dõi -> huỷ đếm giờ, coi như lần vào tiếp theo là phiên mới
        if (currentTrackedPackage != null && pkg != currentTrackedPackage) {
            handler.removeCallbacks(timeoutRunnable)
            currentTrackedPackage = null
        }

        // Vừa vào (hoặc đang ở) app bị chặn -> bắt đầu phiên 5 phút mới
        if (pkg != packageName && blockedPackages.contains(pkg) && currentTrackedPackage == null) {
            currentTrackedPackage = pkg
            handler.postDelayed(timeoutRunnable, SESSION_MILLIS)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timeoutRunnable)
        if (::prefs.isInitialized) {
            prefs.unregisterOnSharedPreferenceChangeListener(this)
        }
    }

    companion object {
        private const val SESSION_MILLIS = 5 * 60 * 1000L
    }
}

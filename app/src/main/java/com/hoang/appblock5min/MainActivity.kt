package com.hoang.appblock5min

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.ListView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var btnAccessibility: Button
    private lateinit var btnBattery: Button
    private lateinit var btnAutostart: Button
    private lateinit var listApps: ListView

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnAccessibility = findViewById(R.id.btnAccessibility)
        btnBattery = findViewById(R.id.btnBattery)
        btnAutostart = findViewById(R.id.btnAutostart)
        listApps = findViewById(R.id.listApps)

        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnBattery.setOnClickListener {
            requestIgnoreBatteryOptimizations()
        }

        btnAutostart.setOnClickListener {
            openMiuiAutostartSettings()
        }

        loadAppsAsync()
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionButtons()
    }

    private fun refreshPermissionButtons() {
        btnAccessibility.text = if (isAccessibilityServiceEnabled())
            getString(R.string.status_accessibility_on) else getString(R.string.status_accessibility_off)

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        btnBattery.text = if (pm.isIgnoringBatteryOptimizations(packageName))
            getString(R.string.status_battery_on) else getString(R.string.status_battery_off)
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(this, BlockAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun requestIgnoreBatteryOptimizations() {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    private fun openMiuiAutostartSettings() {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.securitycenter.permission.AutoStartManagementActivity"
                )
            )
        )
        for (intent in candidates) {
            try {
                startActivity(intent)
                return
            } catch (e: Exception) {
                // thử intent tiếp theo
            }
        }
        // Không mở được màn hình Tự khởi động riêng của MIUI -> mở trang thông tin app
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
            Toast.makeText(
                this,
                "Vào mục Quyền > Tự khởi động và bật cho app này",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Không tìm thấy cài đặt Tự khởi động trên máy này", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadAppsAsync() {
        Thread {
            val apps = queryLaunchableApps()
            mainHandler.post {
                if (!isFinishing) {
                    listApps.adapter = AppListAdapter(this, apps) { app, blocked ->
                        PrefsHelper.setBlocked(this, app.packageName, blocked)
                    }
                }
            }
        }.start()
    }

    private fun queryLaunchableApps(): List<AppInfo> {
        val pm = packageManager
        val blocked = PrefsHelper.getBlockedSet(this)
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)

        return resolveInfos
            .mapNotNull { ri ->
                val pkg = ri.activityInfo.packageName
                if (pkg == packageName) return@mapNotNull null
                AppInfo(
                    packageName = pkg,
                    label = ri.loadLabel(pm).toString(),
                    icon = ri.loadIcon(pm),
                    isBlocked = blocked.contains(pkg)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

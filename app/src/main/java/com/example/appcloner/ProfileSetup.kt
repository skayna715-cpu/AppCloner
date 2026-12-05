package com.example.appcloner

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager

/** يُنفَّذ داخل الملف الشخصي للعمل بعد إنشائه. */
object ProfileSetup {
    fun run(context: Context) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        if (!dpm.isProfileOwnerApp(context.packageName)) return
        val admin = ComponentName(context, AdminReceiver::class.java)

        dpm.setProfileName(admin, "Clones")

        // تفعيل نشاط الاستنساخ داخل الملف فقط
        context.packageManager.setComponentEnabledSetting(
            ComponentName(context, ClonerActivity::class.java),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        // السماح للتطبيق الأصلي بإرسال طلب الاستنساخ إلى الملف
        val filter = IntentFilter(ClonerActivity.ACTION_CLONE).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        dpm.addCrossProfileIntentFilter(admin, filter, DevicePolicyManager.FLAG_PARENT_CAN_ACCESS)

        dpm.setProfileEnabled(admin)
    }
}

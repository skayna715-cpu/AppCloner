package com.example.appcloner

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast

/** يعمل داخل الملف الشخصي للعمل: يثبّت نسخة من تطبيق موجود في الهاتف الأساسي. */
class ClonerActivity : Activity() {
    companion object {
        const val ACTION_CLONE = "com.example.appcloner.action.CLONE"
        const val EXTRA_PACKAGE = "package_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE)
        val dpm = getSystemService(DevicePolicyManager::class.java)
        val admin = ComponentName(this, AdminReceiver::class.java)

        val msg = when {
            pkg.isNullOrBlank() -> R.string.clone_failed
            !dpm.isProfileOwnerApp(packageName) -> R.string.not_profile
            else -> try {
                if (dpm.installExistingPackage(admin, pkg)) R.string.clone_ok else R.string.clone_failed
            } catch (e: Exception) {
                R.string.clone_failed
            }
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        finish()
    }
}

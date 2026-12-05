package com.example.appcloner

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var btnCreate: Button
    private lateinit var list: RecyclerView
    private var loaded = false

    private val provision = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            Toast.makeText(this, R.string.provision_failed, Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        btnCreate = findViewById(R.id.btnCreate)
        list = findViewById(R.id.list)
        list.layoutManager = LinearLayoutManager(this)
        btnCreate.setOnClickListener { startProvisioning() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val dpm = getSystemService(DevicePolicyManager::class.java)
        when {
            dpm.isProfileOwnerApp(packageName) -> show(R.string.status_in_profile, create = false, apps = false)
            hasWorkProfile() -> {
                show(R.string.status_ready, create = false, apps = true)
                loadApps()
            }
            else -> show(R.string.status_need_profile, create = true, apps = false)
        }
    }

    private fun show(msg: Int, create: Boolean, apps: Boolean) {
        status.setText(msg)
        btnCreate.visibility = if (create) View.VISIBLE else View.GONE
        list.visibility = if (apps) View.VISIBLE else View.GONE
    }

    private fun hasWorkProfile(): Boolean =
        getSystemService(LauncherApps::class.java).profiles.size > 1

    private fun startProvisioning() {
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            ComponentName(this, AdminReceiver::class.java)
        )
        try {
            provision.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.provision_unsupported, Toast.LENGTH_LONG).show()
        }
    }

    private fun loadApps() {
        if (loaded) return
        loaded = true
        Thread {
            val pm = packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val items = pm.queryIntentActivities(launcher, 0)
                .map { AppItem(it.activityInfo.packageName, it.loadLabel(pm).toString(), it.loadIcon(pm)) }
                .filter { it.pkg != packageName }
                .distinctBy { it.pkg }
                .sortedBy { it.label.lowercase() }
            runOnUiThread { list.adapter = AppAdapter(items) { cloneApp(it) } }
        }.start()
    }

    private fun cloneApp(item: AppItem) {
        val intent = Intent(ClonerActivity.ACTION_CLONE)
            .putExtra(ClonerActivity.EXTRA_PACKAGE, item.pkg)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.clone_failed, Toast.LENGTH_LONG).show()
        }
    }
}

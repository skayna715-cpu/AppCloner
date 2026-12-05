package com.example.appcloner

import android.app.Activity
import android.os.Bundle

class PolicyComplianceActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProfileSetup.run(this)
        setResult(RESULT_OK)
        finish()
    }
}

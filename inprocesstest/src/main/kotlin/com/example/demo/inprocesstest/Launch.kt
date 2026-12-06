package com.example.demo.inprocesstest

import android.app.Activity
import android.content.Intent
import androidx.test.core.app.ActivityScenario

internal const val APP_PACKAGE = "com.example.demo.inprocess"

/** Launches the demo's MainActivity. The tests already run inside this app's process. */
internal fun launchMainActivity(): ActivityScenario<Activity> =
    ActivityScenario.launch(Intent().setClassName(APP_PACKAGE, "com.example.demo.MainActivity"))

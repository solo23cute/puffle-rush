package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

fun configureAppCheck(context: Context, intent: Intent? = null) {
    val app = if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context)
    } else {
        FirebaseApp.getInstance()
    } ?: return

    val firebaseAppCheck = FirebaseAppCheck.getInstance(app)
    if (BuildConfig.DEBUG) {
        val debugToken = intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")
        if (!debugToken.isNullOrEmpty()) {
            val persistenceKey = app.persistenceKey
            val prefs = context.getSharedPreferences(
                "com.google.firebase.appcheck.debug.store.$persistenceKey",
                Context.MODE_PRIVATE
            )
            prefs.edit()
                .putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", debugToken)
                .commit()
        }
        firebaseAppCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
    } else {
        val resId = context.resources.getIdentifier("recaptcha_site_key", "string", context.packageName)
        val siteKey = if (resId != 0) context.getString(resId) else ""
        if (siteKey.isNotEmpty()) {
            firebaseAppCheck.installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
        } else {
            Log.e("AppCheck", "Missing recaptcha_site_key string resource for release App Check.")
        }
    }
}

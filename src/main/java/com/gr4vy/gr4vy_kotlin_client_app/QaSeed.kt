package com.gr4vy.gr4vy_kotlin_client_app

import android.app.Activity
import android.content.pm.ApplicationInfo
import com.gr4vy.gr4vy_kotlin_client_app.data.PreferencesRepository
import java.io.File
import kotlinx.coroutines.runBlocking

fun Activity.applyQaSeed() {
    if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
    val extras = intent?.extras ?: return
    val session = extras.getString("qa_session") ?: return
    val tokenFile = File(filesDir, "qa_token")
    val token = tokenFile.takeIf { it.exists() }?.readText()?.trim()
    tokenFile.delete()
    val repo = PreferencesRepository(this)
    runBlocking {
        repo.saveServerEnvironment("sandbox")
        repo.saveTimeout("")
        extras.getString("qa_gr4vy_id")?.let { repo.saveGr4vyId(it) }
        extras.getString("qa_merchant_id")?.let { repo.saveMerchantId(it) }
        token?.let { repo.saveApiToken(it) }
        repo.saveFieldsCheckoutSessionId(session)
        repo.saveFieldsPaymentMethodType("card")
        repo.saveFieldsTestCard("custom")
        extras.getString("qa_pan")?.let { repo.saveFieldsCardNumber(it) }
        repo.saveFieldsExpirationDate("01/30")
        extras.getString("qa_cvv")?.let { repo.saveFieldsSecurityCode(it) }
        repo.saveFieldsAuthenticate(extras.getString("qa_authenticate") != "false")
        repo.saveFieldsPreferredScheme(extras.getString("qa_preferred_scheme")?.trim('\'') ?: "")
    }
}

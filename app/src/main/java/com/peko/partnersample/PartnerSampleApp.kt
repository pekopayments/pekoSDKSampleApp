package com.peko.partnersample

import android.app.Application
import com.pekopayment.client.PekoEnvironment
import com.pekopayment.client.PekoSdk
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PartnerSampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PekoSdk.initialize(if (BuildConfig.DEBUG) PekoEnvironment.STAGING else PekoEnvironment.PRODUCTION)
    }
}

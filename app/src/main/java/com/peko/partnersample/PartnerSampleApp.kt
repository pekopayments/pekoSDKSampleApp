package com.peko.partnersample

import android.app.Application
import androidx.compose.ui.graphics.Color
import com.pekopayment.client.PekoAppearance
import com.pekopayment.client.PekoEnvironment
import com.pekopayment.client.PekoSdk
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PartnerSampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PekoSdk.initialize(
            environment = if (BuildConfig.DEBUG) PekoEnvironment.STAGING else PekoEnvironment.PRODUCTION,
            // Optional: without it, the Peko screens use Peko's own colors.
            appearance = PekoAppearance(
                primary = Color(0xFF0069B1),
                primaryContainer = Color(0xFFE0EEF7),
                secondary = Color(0xFFE12E56),
                secondaryContainer = Color(0xFFFCE4EA),
                onSecondaryContainer = Color(0xFF8A1531),
                background = Color(0xFFF5F9FC),
                surfaceContainerLow = Color(0xFFF0F5F9),
                surfaceContainer = Color(0xFFEAF2F8),
                surfaceContainerHigh = Color(0xFFE3EDF5),
                surfaceContainerHighest = Color(0xFFDCE8F2),
                inverseSurface = Color(0xFF1F2D38),
            ),
        )
    }
}

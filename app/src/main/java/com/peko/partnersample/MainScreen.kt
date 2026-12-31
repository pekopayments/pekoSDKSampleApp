package com.peko.partnersample

import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.peko.partnersample.ui.theme.PekoPartnerSampleAppTheme
import com.pekopayment.client.PekoSdk
import com.pekopayment.client.PekoSdkContract
import com.pekopayment.client.PekoSdkResult
import kotlinx.coroutines.launch

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    val pekoLauncher = rememberLauncherForActivityResult(PekoSdkContract()) { result ->
        isBusy = false
        message = when (result) {
            PekoSdkResult.Closed -> null
            is PekoSdkResult.Failed -> context.getString(R.string.peko_error, result.error.name, result.ref ?: "-")
        }
    }

    MainContent(
        message = message,
        isBusy = isBusy,
        onOpenPekoClick = {
            isBusy = true
            message = null
            scope.launch {
                val token = PekoTokenProvider.fetchToken()
                if (token != null) {
                    pekoLauncher.launch(token)
                } else {
                    isBusy = false
                    message = context.getString(R.string.token_missing)
                }
            }
        },
        onLogoutClick = {
            isBusy = true
            message = null
            PekoSdk.logout(context) {
                isBusy = false
                message = context.getString(R.string.logged_out)
            }
        },
    )
}

@Composable
private fun MainContent(
    message: String?,
    isBusy: Boolean,
    onOpenPekoClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Button(onClick = onOpenPekoClick, enabled = !isBusy) {
                Text(stringResource(R.string.open_peko))
            }
            TextButton(onClick = onLogoutClick, enabled = !isBusy) {
                Text(stringResource(R.string.log_out))
            }
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
    PekoPartnerSampleAppTheme {
        MainContent(message = null, isBusy = false, onOpenPekoClick = {}, onLogoutClick = {})
    }
}

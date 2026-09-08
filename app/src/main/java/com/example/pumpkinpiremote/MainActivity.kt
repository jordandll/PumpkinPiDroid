package com.example.pumpkinpiremote

import android.R.color
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.pumpkinpiremote.ui.theme.PumpkinPiRemoteTheme
import com.example.pumpkinpiremote.ui.theme.SpookyFont
import kotlinx.coroutines.launch


private const val PREFS_NAME = "pumpkinpi"
private const val PREF_HOST = "host"
private const val PREF_PORT = "port"
private const val DEFAULT_HOST = "192.168.1.1"
private const val DEFAULT_PORT = "9001"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PumpkinPiRemoteTheme {
                PumpkinPiRemoteApp()
            }
        }
    }
}

@Composable
fun PumpkinPiRemoteApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var host by remember { mutableStateOf(prefs.getString(PREF_HOST, DEFAULT_HOST) ?: DEFAULT_HOST) }
    var portText by remember {
        mutableStateOf(prefs.getString(PREF_PORT, DEFAULT_PORT) ?: DEFAULT_PORT)
    }
    var litIds by remember { mutableStateOf(setOf<String>()) }
    val idleStatus = stringResource(R.string.status_idle)
    val sendingTemplate = stringResource(R.string.status_sending)
    val sentTemplate = stringResource(R.string.status_sent)
    val errorTemplate = stringResource(R.string.status_error)
    var status by remember { mutableStateOf(idleStatus) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(host, portText) {
        prefs.edit {
            putString(PREF_HOST, host)
            putString(PREF_PORT, portText)
        }
    }

    val colors = MaterialTheme.colorScheme
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 45.sp,
                    fontFamily = SpookyFont,
                    /*shadow = Shadow(
                        color = colors.primary,
                        offset = Offset(0f,0f),
                        blurRadius = 15f)*/
                ),
                // fontWeight = FontWeight.Bold,
                color = colors.primary,
            )
            Text(
                text = stringResource(R.string.tap_an_led),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text(stringResource(R.string.host_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(2f),
                    colors = pumpkinFieldColors(),
                )
                OutlinedTextField(
                    value = portText,
                    onValueChange = { portText = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text(stringResource(R.string.port_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = pumpkinFieldColors(),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            PumpkinBoard(
                litIds = litIds,
                onLedTapped = { led ->
                    val port = portText.toIntOrNull() ?: DEFAULT_PORT.toInt()
                    status = sendingTemplate.format(led.command)
                    scope.launch {
                        try {
                            PumpkinClient.send(host, port, led.command)
                            litIds = if (led.id in litIds) litIds - led.id else litIds + led.id
                            status = sentTemplate.format(led.command)
                        } catch (e: Exception) {
                            status = errorTemplate.format(e.message ?: e.javaClass.simpleName)
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun pumpkinFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
)

@Preview(showBackground = true, backgroundColor = 0xFF12080A)
@Composable
fun PumpkinPiRemotePreview() {
    PumpkinPiRemoteTheme {
        PumpkinPiRemoteApp()
    }
}

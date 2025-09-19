package com.example.myapplication

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        mediaPlayer = MediaPlayer.create(this, R.raw.success)

        setContent {
            MaterialTheme {
                WalletApp(
                    onPlaySound = {
                        mediaPlayer?.start()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

@Composable
fun WalletApp(onPlaySound: () -> Unit) {
    var balance by remember { mutableStateOf(100.0) }
    var recipient by remember { mutableStateOf("") }
    var amountToSend by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "💳 Billetera Electrónica",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Monto Actual: S/. %.2f".format(balance),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = recipient,
            onValueChange = { recipient = it },
            label = { Text("Nombre destinatario") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = amountToSend,
            onValueChange = { amountToSend = it },
            label = { Text("Cantidad a enviar") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val amount = amountToSend.toDoubleOrNull()
                if (recipient.isBlank()) {
                    message = "⚠️ Ingresa un destinatario"
                } else if (amount == null || amount <= 0) {
                    message = "⚠️ Ingresa un monto válido"
                } else if (amount > balance) {
                    message = "❌ Saldo insuficiente"
                } else {
                    balance -= amount
                    history = history + "✅ Enviados S/. %.2f a %s".format(amount, recipient)

                    // Reproducir sonido
                    onPlaySound()

                    recipient = ""
                    amountToSend = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar Dinero 🚀")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (message.isNotEmpty()) {
            Text(
                text = message,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(8.dp)
            )

            LaunchedEffect(message) {
                delay(3000)
                message = ""
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "📜 Historial de Transacciones",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = item,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WalletPreview() {
    MaterialTheme {
        WalletApp(onPlaySound = {})
    }
}

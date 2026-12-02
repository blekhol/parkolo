package com.example.parkolo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class ReceiptActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val plate = intent.getStringExtra("PLATE") ?: "Ismeretlen"
        val arrival = intent.getIntExtra("ARRIVAL", 0)
        val departure = intent.getIntExtra("DEPARTURE", 0)
        val duration = intent.getIntExtra("DURATION", 0)
        val fee = intent.getIntExtra("FEE", 0)

        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Fizetési bizonylat", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(8.dp))

                        Text("Autó rendszáma: $plate", style = MaterialTheme.typography.bodyLarge)
                        Text("Érkezés időpontja: $arrival:00", style = MaterialTheme.typography.bodyLarge)
                        Text("Távozás időpontja: $departure:00", style = MaterialTheme.typography.bodyLarge)
                        Text("Parkolási idő: $duration óra", style = MaterialTheme.typography.bodyLarge)
                        Text("Fizetendő összeg: $fee Ft", style = MaterialTheme.typography.titleLarge)

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = { finish() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Vissza a parkolóhoz")
                        }
                    }
                }
            }
        }
    }
}
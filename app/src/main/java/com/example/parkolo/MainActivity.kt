package com.example.parkolo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                CarScreen()
            }
        }
    }
}

@Composable
fun CarScreen() {
    val context = LocalContext.current
    val db = remember { DBHelper(context.applicationContext) }
    val sharedPreferences = remember {
        context.getSharedPreferences("parking_prefs", android.content.Context.MODE_PRIVATE)
    }

    var cars by remember { mutableStateOf(db.getAllActiveCars()) }
    var plate by remember { mutableStateOf("") }

    var hourlyRateStr by remember {
        mutableStateOf(sharedPreferences.getInt("HOURLY_RATE", 600).toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Parkolás nyilvántartó",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = hourlyRateStr,
            onValueChange = { newValue ->
                if (newValue.all { it.isDigit() }) {
                    hourlyRateStr = newValue
                    val rate = newValue.toIntOrNull() ?: 600
                    sharedPreferences.edit().putInt("HOURLY_RATE", rate).apply()
                }
            },
            label = { Text("Óradíj (Ft/óra)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = plate,
            onValueChange = { plate = it },
            label = { Text("Rendszám") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))

        Button(
            enabled = plate.isNotBlank(),
            onClick = {
                if (!cars.any { c -> c.plate.equals(plate.trim(), ignoreCase = true) }) {
                    val currentHour = SimpleDateFormat("HH", Locale.getDefault()).format(Date()).toInt()
                    db.addCar(
                        plate = plate.trim().uppercase(),
                        arrivalTime = currentHour,
                        departureTime = null,
                        fee = null
                    )
                    cars = db.getAllActiveCars()
                    plate = ""
                } else {
                    Toast.makeText(context, "Már parkol ilyen rendszámú autó!", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Autó felvétele (Behajtás)")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Jelenleg parkoló autók (${cars.size} db)",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(8.dp))

        if (cars.isEmpty()) {
            Text("Még nem parkol autó")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(cars, key = { it.id }) { car ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Rendszám: ${car.plate}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Érkezett: ${car.arrivalTime}:00",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val currentHour = SimpleDateFormat("HH", Locale.getDefault()).format(Date()).toInt()
                                var duration = currentHour - car.arrivalTime
                                if (duration <= 0) duration += 24 // Egyszerű átfordulás kezelés
                                if (duration < 1) duration = 1

                                val hourlyRate = sharedPreferences.getInt("HOURLY_RATE", 600)
                                val fee = duration * hourlyRate

                                db.updateCarDeparture(car.id, currentHour, fee)

                                cars = db.getAllActiveCars()

                                val intent = Intent(context, ReceiptActivity::class.java).apply {
                                    putExtra("PLATE", car.plate)
                                    putExtra("ARRIVAL", car.arrivalTime)
                                    putExtra("DEPARTURE", currentHour)
                                    putExtra("DURATION", duration)
                                    putExtra("FEE", fee)
                                }
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Távozás")
                        }
                    }
                }
            }
        }
    }
}
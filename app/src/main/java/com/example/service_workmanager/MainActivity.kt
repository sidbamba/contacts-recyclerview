package com.example.service_workmanager

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.example.service_workmanager.service.CounterService
import com.example.service_workmanager.service.formatTime
import com.example.service_workmanager.ui.theme.Service_WorkmanagerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 200)
        }

        setContent {
            Service_WorkmanagerTheme {

                val secondLeft by CounterService.secondsLeft.collectAsState()
                val context = LocalContext.current

                Column(modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    if (secondLeft > 0) {
                        Text(formatTime(secondLeft), fontSize = 64.sp)
                        Button(onClick = { CounterService.stop(context) }) {
                            Text("Stop", fontSize = 32.sp)
                        }
                    } else {
                        Text("Pick a duration", fontSize = 32.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10,30,60).forEach { second ->
                                Button(onClick = { CounterService.start(context, second)}) {
                                    Text("${second}s")
                                }

                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.krisshrosjoystick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import okhttp3.*
import kotlin.math.roundToInt

const val TOPIC = "/turtle1/cmd_vel"

class RosClient {
    var status by mutableStateOf("Not connected")
    private val client = OkHttpClient()
    private var socket: WebSocket? = null

    fun connect() {
        socket?.cancel()
        status = "Connecting..."
        val request = Request.Builder().url("ws://127.0.0.1:9090").build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send("""{"op":"advertise","topic":"$TOPIC","type":"geometry_msgs/msg/Twist"}""")
                status = "Connected"
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (webSocket === socket) status = "Error: ${t.message}"
            }
        })
    }

    fun drive(linear: Float, angular: Float) {
        socket?.send(
            """{"op":"publish","topic":"$TOPIC","msg":{"linear":{"x":$linear,"y":0.0,"z":0.0},"angular":{"x":0.0,"y":0.0,"z":$angular}}}"""
        )
    }

    fun close() {
        socket?.cancel()
    }
}

class MainActivity : ComponentActivity() {
    private val ros = RosClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JoystickScreen(ros) }
    }

    override fun onDestroy() {
        ros.close()
        super.onDestroy()
    }
}

@Composable
fun JoystickScreen(ros: RosClient) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    var radius by remember { mutableStateOf(1f) }

    // Send the speed 10 times per second, plus one stop message on release
    LaunchedEffect(Unit) {
        var wasMoving = false
        while (true) {
            val moving = knob != Offset.Zero
            if (moving || wasMoving) {
                ros.drive(-knob.y / radius * 2f, -knob.x / radius * 2f)
            }
            wasMoving = moving
            delay(100)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(ros.status, color = Color.Black)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { ros.connect() }) { Text("Connect") }
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .size(260.dp)
                .background(Color.LightGray, CircleShape)
                .pointerInput(Unit) {
                    radius = size.width / 2f
                    detectDragGestures(
                        onDragEnd = { knob = Offset.Zero },
                        onDragCancel = { knob = Offset.Zero }
                    ) { change, drag ->
                        change.consume()
                        val next = knob + drag
                        val distance = next.getDistance()
                        knob = if (distance > radius) next * (radius / distance) else next
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                    .size(90.dp)
                    .background(Color(0xFF1976D2), CircleShape)
            )
        }
    }
}
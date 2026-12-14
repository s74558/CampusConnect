
package com.example.campusconnect.partC

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.databinding.ActivityWebSocketBinding
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WebSocketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWebSocketBinding

    private val client = OkHttpClient()
    private var socket: WebSocket? = null

    private val listener = object : WebSocketListener() {

        override fun onOpen(webSocket: WebSocket, response: Response) {
            log("Connected")
            runOnUiThread {
                binding.tvStatus.text = "Status: connected"
            }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            log("Received: $text")
        }

        override fun onClosing(
            webSocket: WebSocket,
            code: Int,
            reason: String
        ) {
            webSocket.close(1000, null)
            log("Closing: $code")
        }

        override fun onClosed(
            webSocket: WebSocket,
            code: Int,
            reason: String
        ) {
            runOnUiThread {
                binding.tvStatus.text = "Status: closed"
            }
        }

        override fun onFailure(
            webSocket: WebSocket,
            t: Throwable,
            response: Response?
        ) {
            log("Failure: ${t.message}")
            runOnUiThread {
                binding.tvStatus.text = "Status: failed"
            }
        }
    }

    private fun log(line: String) {
        runOnUiThread {
            binding.tvLog.append("$line\n")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityWebSocketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnConnect.setOnClickListener {
            if (socket != null) {
                log("Already connected or connecting")
            } else {
                val request = Request.Builder()
                    .url("wss://ws.postman-echo.com/raw")
                    .build()

                binding.tvStatus.text = "Status: connecting..."
                socket = client.newWebSocket(request, listener)
            }
        }

        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()

            if (message.isEmpty()) {
                log("Please enter a message")
            } else {
                val sent = socket?.send(message) ?: false

                log(
                    if (sent) "Sent: $message"
                    else "Not connected"
                )
            }
        }

        binding.btnDisconnect.setOnClickListener {
            socket?.close(1000, "bye")
            socket = null
            binding.tvStatus.text = "Status: disconnected"
        }
    }

    override fun onStop() {
        super.onStop()
        socket?.close(1000, "screen hidden")
        socket = null
    }

    override fun onDestroy() {
        super.onDestroy()
        client.dispatcher.executorService.shutdown()
    }
}

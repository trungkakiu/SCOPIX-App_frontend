import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.myfirstappkotlin.MainActivity
import com.example.myfirstappkotlin.R
import okhttp3.*
import okio.ByteString
import org.json.JSONObject

class WSClient(private val context: Context) {
    var user = SessionManager.currentUser
    private val client = OkHttpClient()
    private lateinit var webSocket: WebSocket


    private fun showMessage(title: String, message: String) {
        Toast.makeText(context, "$title: $message", Toast.LENGTH_LONG).show()
    }
    fun connect(userID: Int) {
        val request = Request.Builder()
            .url("ws://192.168.110.196:3001/ws")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                Log.d("WS", ">>> Connected to server")
                val initMsg = """{"userId": "${userID ?: -1}"}"""
                ws.send(initMsg)
            }

            override fun onMessage(ws: WebSocket, text: String) {
                val json = JSONObject(text)
                val type = json.getString("type")
                val title = json.getString("title")
                val message = json.getString("message")
                showMessage(title, message)
            }

            override fun onMessage(ws: WebSocket, bytes: ByteString) {
                println("Byte message: ${bytes.hex()}")
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                ws.close(1000, null)
                println("Closing: $code / $reason")
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                println("Error: ${t.message}")
            }
        })
    }
}

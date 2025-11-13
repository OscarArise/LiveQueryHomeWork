package com.example.livequery

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.parse.ParseObject
import com.parse.ParseQuery
import com.parse.livequery.ParseLiveQueryClient
import com.parse.livequery.SubscriptionHandling
import java.net.URI
import java.text.SimpleDateFormat
import java.util.*


class MainActivity : AppCompatActivity() {

    private lateinit var tvLog: TextView
    private lateinit var btnCreate: Button
    private var liveClient: ParseLiveQueryClient? = null
    private val tag = "LiveQuery"

    private fun appendLog(text: String){
        runOnUiThread { tvLog.append("$text\n") }
        Log.d(tag, text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvLog = findViewById(R.id.tvLog)
        btnCreate = findViewById(R.id.btnCreate)

//        Iniciar LiveQuery
        val liveClient = ParseLiveQueryClient.Factory.getClient(URI(getString(R.string.back4app_livequery_url)))
        val query = ParseQuery.getQuery<ParseObject>("Mensajes")

        val subscription = liveClient.subscribe(query)

        subscription.handleEvent(SubscriptionHandling.Event.CREATE) { _, obj ->
            appendLog("CREATE -> ${obj.getString("texto")}")
        }

        subscription.handleEvent(SubscriptionHandling.Event.UPDATE) { _, obj ->
            appendLog("UPDATE -> ${obj.getString("texto")}")
        }

        subscription.handleSubscribe {
            appendLog("Suscrito correctamente a LiveQuery en 'Mensajes'")
        }

        subscription.handleUnsubscribe {
            appendLog("Desuscrito del canal LiveQuery")
        }


        subscription.handleSubscribe { appendLog("Suscrito a liveQuery en Mensajes") }

        subscription.handleEvent(SubscriptionHandling.Event.CREATE){
            _, obj -> appendLog("CREATE -> ${obj.getString("texto")}")
        }

        subscription.handleEvent(SubscriptionHandling.Event.UPDATE){
            _, obj -> appendLog("UPDATE -> ${obj.getString("texto")}")
        }

        btnCreate.setOnClickListener {
            val text = "Hola @ " + SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            val mensaje = ParseObject("Mensajes").apply { put("texto", text) }
            mensaje.saveInBackground {
                if (it == null) appendLog("Guardado → $text")
                else appendLog("Error: ${it.localizedMessage}")
            }
        }


    }

    override fun onDestroy() {
        super.onDestroy()
        liveClient?.disconnect()
    }

}

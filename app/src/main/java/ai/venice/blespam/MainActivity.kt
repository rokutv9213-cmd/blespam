package ai.venice.blespam

import android.Manifest
import android.bluetooth.BluetoothManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: DeviceAdapter
    private lateinit var logView: TextView
    private lateinit var profileView: TextView
    private lateinit var scanBtn: Button
    private lateinit var attackBtn: Button

    private var scan: BleScan? = null
    private var engine: SpamEngine? = null
    private var selected: Device? = null

    private val perms = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { r ->
        if (r.values.all { it }) startScan() else log("r", "permissões negadas")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        logView = findViewById(R.id.log)
        profileView = findViewById(R.id.profile)
        scanBtn = findViewById(R.id.scan)
        attackBtn = findViewById(R.id.attack)

        adapter = DeviceAdapter { d ->
            selected = d
            engine?.setFamily(d.family)
            profileView.text = getString(R.string.profile, d.label, d.family.name)
            log("g", "alvo ${d.mac} · perfil ${d.family.name}")
        }

        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        val bt = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
        if (bt == null || !bt.isEnabled) {
            log("r", "bluetooth desligado")
        } else {
            scan = BleScan(bt, { d -> adapter.upsert(d) }, ::log)
            engine = SpamEngine(this, ::log)
        }

        scanBtn.setOnClickListener { ensurePermissions() }
        attackBtn.setOnClickListener { toggleAttack() }
        log("g", "pronto")
    }

    private fun ensurePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.launch(arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT
            ))
        } else startScan()
    }

    private fun startScan() {
        engine?.stop()
        attackBtn.isActivated = false
        adapter.clear()
        selected = null
        profileView.text = getString(R.string.no_victim)
        scan?.start()
        scanBtn.isActivated = true
    }

    private fun toggleAttack() {
        val e = engine ?: return
        if (e.isRunning) {
            e.stop()
            attackBtn.isActivated = false
            attackBtn.text = getString(R.string.attack)
            return
        }
        val v = selected
        if (v == null) { log("r", "nenhuma vítima selecionada"); return }
        scan?.stop()
        scanBtn.isActivated = false
        e.setFamily(v.family)
        e.start()
        attackBtn.isActivated = true
        attackBtn.text = getString(R.string.stop)
    }

    private fun log(tag: String, msg: String) {
        val prefix = when (tag) { "g" -> "$ "; "r" -> "! "; "a" -> "* "; else -> "  " }
        logView.append("$prefix$msg\n")
        if (logView.lineCount > 200) {
            logView.text = logView.text.toString().substringAfter('\n', "")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        engine?.stop()
        scan?.stop()
    }
}

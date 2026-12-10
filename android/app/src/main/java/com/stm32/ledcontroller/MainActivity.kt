package com.stm32.ledcontroller

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager
import com.stm32.ledcontroller.databinding.ActivityMainBinding
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity(), SerialInputOutputManager.Listener {

    private lateinit var binding: ActivityMainBinding
    private var usbManager: UsbManager? = null
    private var serialPort: UsbSerialPort? = null
    private var ioManager: SerialInputOutputManager? = null

    private var isConnected = false
    private var ledState = false

    private val handler = Handler(Looper.getMainLooper())
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    companion object {
        private const val ACTION_USB_PERMISSION = "com.stm32.ledcontroller.USB_PERMISSION"
        private const val BAUD_RATE = 115200
    }

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                ACTION_USB_PERMISSION -> {
                    synchronized(this) {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            device?.let { connectToDevice(it) }
                        } else {
                            log("Brak uprawnien USB")
                        }
                    }
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    disconnect()
                    log("Urzadzenie odlaczone")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager

        setupUI()
        registerUsbReceiver()

        log("Aplikacja uruchomiona")

        // Auto-connect if device attached
        if (intent?.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
            handler.postDelayed({ findAndConnect() }, 500)
        }
    }

    private fun setupUI() {
        binding.btnConnect.setOnClickListener {
            if (isConnected) {
                disconnect()
            } else {
                findAndConnect()
            }
        }

        binding.btnOn.setOnClickListener { sendCommand("1") }
        binding.btnOff.setOnClickListener { sendCommand("0") }

        updateUI()
    }

    private fun registerUsbReceiver() {
        val filter = IntentFilter().apply {
            addAction(ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        ContextCompat.registerReceiver(
            this, usbReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun findAndConnect() {
        log("Szukam urzadzenia...")
        updateStatus("Laczenie...", false)

        val drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)

        if (drivers.isEmpty()) {
            log("Nie znaleziono urzadzen USB Serial")
            updateStatus("Brak urzadzenia", false)
            return
        }

        val driver = drivers[0]
        val device = driver.device

        log("Znaleziono: ${device.deviceName}")

        if (usbManager?.hasPermission(device) == true) {
            connectToDevice(device)
        } else {
            log("Prosze o uprawnienia USB...")
            val flags = PendingIntent.FLAG_MUTABLE
            val permissionIntent = PendingIntent.getBroadcast(
                this, 0, Intent(ACTION_USB_PERMISSION), flags
            )
            usbManager?.requestPermission(device, permissionIntent)
        }
    }

    private fun connectToDevice(device: UsbDevice) {
        try {
            val drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
            val driver = drivers.find { it.device == device } ?: return

            val connection = usbManager?.openDevice(device)
            if (connection == null) {
                log("Nie mozna otworzyc polaczenia")
                return
            }

            serialPort = driver.ports[0]
            serialPort?.open(connection)
            serialPort?.setParameters(BAUD_RATE, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)

            ioManager = SerialInputOutputManager(serialPort, this)
            Executors.newSingleThreadExecutor().submit(ioManager)

            isConnected = true
            updateUI()
            log("Polaczono!")

            // Check LED state
            handler.postDelayed({ sendCommand("?") }, 300)

        } catch (e: IOException) {
            log("Blad polaczenia: ${e.message}")
            disconnect()
        }
    }

    private fun disconnect() {
        try {
            ioManager?.listener = null
            ioManager?.stop()
            ioManager = null

            serialPort?.close()
            serialPort = null

            isConnected = false
            ledState = false
            updateUI()
            log("Rozlaczono")
        } catch (e: Exception) {
            log("Blad rozlaczania: ${e.message}")
        }
    }

    private fun sendCommand(cmd: String) {
        if (!isConnected || serialPort == null) return

        try {
            serialPort?.write(cmd.toByteArray(), 100)
            log("TX: $cmd")
        } catch (e: IOException) {
            log("Blad wysylania: ${e.message}")
        }
    }

    override fun onNewData(data: ByteArray) {
        val message = String(data).trim()
        if (message.isEmpty()) return

        handler.post {
            log("RX: $message")

            when {
                message.contains("LED:ON") -> {
                    ledState = true
                    updateLedIndicator()
                }
                message.contains("LED:OFF") -> {
                    ledState = false
                    updateLedIndicator()
                }
            }
        }
    }

    override fun onRunError(e: Exception) {
        handler.post {
            log("Blad: ${e.message}")
            disconnect()
        }
    }

    private fun updateUI() {
        handler.post {
            if (isConnected) {
                updateStatus("Polaczony", true)
                binding.btnConnect.text = getString(R.string.disconnect)
            } else {
                updateStatus("Rozlaczony", false)
                binding.btnConnect.text = getString(R.string.connect)
            }

            binding.btnOn.isEnabled = isConnected
            binding.btnOff.isEnabled = isConnected
            updateLedIndicator()
        }
    }

    private fun updateStatus(text: String, ok: Boolean) {
        binding.tvStatus.text = text
        binding.tvStatus.setTextColor(
            ContextCompat.getColor(this, if (ok) R.color.status_ok else R.color.status_error)
        )
    }

    private fun updateLedIndicator() {
        binding.ledIndicator.setBackgroundResource(
            if (ledState) R.drawable.led_on else R.drawable.led_off
        )
    }

    private fun log(message: String) {
        val time = timeFormat.format(Date())
        val logText = "[$time] $message\n${binding.tvLog.text}"
        binding.tvLog.text = logText.take(2000)
    }

    override fun onDestroy() {
        super.onDestroy()
        disconnect()
        try {
            unregisterReceiver(usbReceiver)
        } catch (_: Exception) {}
    }
}

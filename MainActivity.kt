package com.example.mazeRobotController

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class MainActivity : AppCompatActivity() {
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private lateinit var bluetoothSocket: BluetoothSocket
    private lateinit var inputStream: InputStream
    private lateinit var outputStream: OutputStream
    private lateinit var connectButton: Button
    private lateinit var stopButton: Button
    private lateinit var resumeButton: Button
    private lateinit var clearButton: Button
    private lateinit var distanceFrontTextView: TextView
    private lateinit var distanceLeftTextView: TextView
    private lateinit var distanceRightTextView: TextView
    private lateinit var robotStateTextView: TextView
    private lateinit var batteryVoltageTextView: TextView

    private val deviceAddress = "00:11:22:33:44:55" // Replace with your HC-05 address
    private val uuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB") // Standard SPP UUID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        connectButton = findViewById(R.id.connect_button)
        stopButton = findViewById(R.id.stop_button)
        resumeButton = findViewById(R.id.resume_button)
        clearButton = findViewById(R.id.clear_button)
        distanceFrontTextView = findViewById(R.id.distance_front)
        distanceLeftTextView = findViewById(R.id.distance_left)
        distanceRightTextView = findViewById(R.id.distance_right)
        robotStateTextView = findViewById(R.id.robot_state)
        batteryVoltageTextView = findViewById(R.id.battery_voltage)

        connectButton.setOnClickListener { connectToDevice() }
        stopButton.setOnClickListener { stopRobot() }
        resumeButton.setOnClickListener { resumeRobot() }
        clearButton.setOnClickListener { clearData() }
    }

    private fun connectToDevice() {
        val device: BluetoothDevice = bluetoothAdapter.getRemoteDevice(deviceAddress)
        bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
        bluetoothSocket.connect()
        inputStream = bluetoothSocket.inputStream
        outputStream = bluetoothSocket.outputStream
        readSensorData() // Start reading data
    }

    private fun readSensorData() {
        val buffer = ByteArray(1024) // Buffer for incoming data
        var bytes: Int
        Thread(Runnable { 
            while (true) {
                bytes = inputStream.read(buffer)
                val receivedData = String(buffer, 0, bytes)
                updateUIWithSensorData(receivedData)
            }
        }).start()
    }

    private fun updateUIWithSensorData(data: String) {
        // Parse and update UI elements according to the received data format
        val sensorValues = data.split(":")
        distanceFrontTextView.text = "Front: ${sensorValues[0]} cm"
        distanceLeftTextView.text = "Left: ${sensorValues[1]} cm"
        distanceRightTextView.text = "Right: ${sensorValues[2]} cm"
        robotStateTextView.text = "State: ${sensorValues[3]}"
        batteryVoltageTextView.text = "Battery: ${sensorValues[4]} V"
    }

    private fun stopRobot() { 
        outputStream.write("STOP\n".toByteArray())
    }

    private fun resumeRobot() {
        outputStream.write("RESUME\n".toByteArray())
    }

    private fun clearData() {
        distanceFrontTextView.text = ""
        distanceLeftTextView.text = ""
        distanceRightTextView.text = ""
        robotStateTextView.text = ""
        batteryVoltageTextView.text = ""
    }
}
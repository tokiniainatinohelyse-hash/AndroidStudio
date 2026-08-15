package com.example.bluetooth;


import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    // UUID Standard ho an'ny Serial Port Profile (SPP) - mitovy amin'ny ESP32 BluetoothSerial
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final int REQUEST_BT_PERMISSIONS = 1;

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;

    private TextView tvStatus;
    private ListView lvDevices;
    private ArrayList<BluetoothDevice> deviceList = new ArrayList<>();
    private ArrayAdapter<String> deviceAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        lvDevices = findViewById(R.id.lvDevices);
        Button btnScan = findViewById(R.id.btnScan);
        Button btnOn = findViewById(R.id.btnOn);
        Button btnOff = findViewById(R.id.btnOff);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        deviceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        lvDevices.setAdapter(deviceAdapter);

        checkPermissions();

        btnScan.setOnClickListener(v -> listPairedDevices());

        lvDevices.setOnItemClickListener((parent, view, position, id) ->
                connectToDevice(deviceList.get(position)));

        btnOn.setOnClickListener(v -> sendCommand("1"));   // "1" = mamirapiratra jiro
        btnOff.setOnClickListener(v -> sendCommand("0"));  // "0" = mamono jiro
    }

    private void checkPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN},
                        REQUEST_BT_PERMISSIONS);
            }
        } else {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_BT_PERMISSIONS);
            }
        }
    }

    private void listPairedDevices() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Tsy misy Bluetooth amin'ity finday ity", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "Alefaso aloha ny Bluetooth", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Set<BluetoothDevice> paired = bluetoothAdapter.getBondedDevices();
            deviceList.clear();
            ArrayList<String> names = new ArrayList<>();
            for (BluetoothDevice device : paired) {
                deviceList.add(device);
                names.add(device.getName() + "\n" + device.getAddress());
            }
            deviceAdapter.clear();
            deviceAdapter.addAll(names);
            deviceAdapter.notifyDataSetChanged();

            if (names.isEmpty()) {
                Toast.makeText(this, "Tsy misy appareil voa-pair. Ataovy pair amin'ny \"ESP32_Light\" ao amin'ny Paramaetatra Bluetooth aloha.", Toast.LENGTH_LONG).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Ilaina ny alalana Bluetooth", Toast.LENGTH_SHORT).show();
        }
    }

    private void connectToDevice(BluetoothDevice device) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        tvStatus.setText("Mifandray amin'i " + device.getName() + "...");
        new Thread(() -> {
            try {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                bluetoothAdapter.cancelDiscovery();
                bluetoothSocket.connect();
                outputStream = bluetoothSocket.getOutputStream();

                runOnUiThread(() -> {
                    tvStatus.setText("Voafandray amin'i " + device.getName());
                    tvStatus.setTextColor(0xFF66BB6A);
                });
            } catch (IOException | SecurityException e) {
                runOnUiThread(() -> {
                    tvStatus.setText("Tsy tafiditra: " + e.getMessage());
                    tvStatus.setTextColor(0xFFFF5252);
                });
            }
        }).start();
    }

    private void sendCommand(String command) {
        if (outputStream == null) {
            Toast.makeText(this, "Mifandraisa amin'ny ESP32 aloha", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try {
                outputStream.write(command.getBytes());
                runOnUiThread(() -> Toast.makeText(this,
                        command.equals("1") ? "Jiro mirehitra" : "Jiro maty",
                        Toast.LENGTH_SHORT).show());
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, "Tsy nety ny fandefasana", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (bluetoothSocket != null) bluetoothSocket.close();
        } catch (IOException ignored) {}
    }
}
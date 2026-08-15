package com.example.a2elec;

import android.Manifest;
import android.bluetooth.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.OutputStream;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    Button on, off;
    TextView status;

    BluetoothSocket socket;
    OutputStream out;

    String NAME = "toky";
    UUID UUID_BT = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        on = findViewById(R.id.btnOn);
        off = findViewById(R.id.btnOff);
        status = findViewById(R.id.txtStatus);

        new Thread(() -> connect()).start();

        on.setOnClickListener(v -> send("1"));
        off.setOnClickListener(v -> send("0"));
    }

    void connect() {

        try {

            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();

            BluetoothDevice device = null;

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {

                return;
            }
            for (BluetoothDevice d : adapter.getBondedDevices()) {
                if (d.getName().equals(NAME)) {
                    device = d;
                    break;
                }
            }

            if (device == null) {
                runOnUiThread(() -> status.setText("ESP32 tsy hita"));
                return;
            }

            socket = device.createRfcommSocketToServiceRecord(UUID_BT);
            adapter.cancelDiscovery();
            socket.connect();

            out = socket.getOutputStream();

            runOnUiThread(() -> status.setText("Connecté"));

        } catch (Exception e) {
            runOnUiThread(() -> status.setText("TSAVNORM"));
        }
    }

    void send(String s) {
        try {
            if (out != null)
                out.write(s.getBytes());
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (socket != null)
                socket.close();
        } catch (Exception ignored) {
        }
    }
}
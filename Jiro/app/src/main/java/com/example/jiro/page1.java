package com.example.jiro;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

public class page1 extends AppCompatActivity {

    Button btnConnect, btnOn, btnOff;

    BluetoothAdapter bluetoothAdapter;
    BluetoothSocket socket;
    OutputStream outputStream;

    String deviceName = "ESP32BT";

    UUID uuid = UUID.fromString(
            "00001101-0000-1000-8000-00805F9B34FB"
    );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page1);


        btnConnect = findViewById(R.id.btnConnect);
        btnOn = findViewById(R.id.btnOn);
        btnOff = findViewById(R.id.btnOff);


        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();


        // Permission Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN
                        },
                        100
                );
            }
        }


        btnConnect.setOnClickListener(v -> connectESP32());


        btnOn.setOnClickListener(v -> sendData("1"));


        btnOff.setOnClickListener(v -> sendData("0"));

    }



    private void connectESP32() {


        if (bluetoothAdapter == null) {

            Toast.makeText(this,
                    "Bluetooth tsy misy",
                    Toast.LENGTH_SHORT).show();

            return;
        }


        if (!bluetoothAdapter.isEnabled()) {

            Toast.makeText(this,
                    "Alefaso Bluetooth aloha",
                    Toast.LENGTH_SHORT).show();

            return;
        }



        Set<BluetoothDevice> devices =
                bluetoothAdapter.getBondedDevices();



        for (BluetoothDevice device : devices) {


            if (device.getName().equals(deviceName)) {


                try {


                    socket =
                            device.createRfcommSocketToServiceRecord(uuid);


                    socket.connect();


                    outputStream =
                            socket.getOutputStream();



                    Toast.makeText(this,
                            "Mifandray amin'ny ESP32BT",
                            Toast.LENGTH_SHORT).show();



                } catch (IOException e) {


                    Toast.makeText(this,
                            "Tsy tafiditra",
                            Toast.LENGTH_SHORT).show();


                    e.printStackTrace();
                }


                return;
            }

        }



        Toast.makeText(this,
                "ESP32BT tsy hita. Ataovy Pair aloha.",
                Toast.LENGTH_SHORT).show();

    }




    private void sendData(String data) {


        if (outputStream == null) {

            Toast.makeText(this,
                    "Tsy mbola Connected",
                    Toast.LENGTH_SHORT).show();

            return;
        }



        try {


            outputStream.write(data.getBytes());


        } catch (IOException e) {


            e.printStackTrace();

        }

    }




    @Override
    protected void onDestroy() {

        super.onDestroy();


        try {

            if (outputStream != null)
                outputStream.close();


            if (socket != null)
                socket.close();


        } catch (IOException e) {

            e.printStackTrace();

        }

    }

}
package com.example.myfirstapp;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.widget.Toast;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;
import android.content.pm.PackageManager;
import androidx.core.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ultrason extends AppCompatActivity {
Button trn,tktn,conx,rtr;
String esp32="192.1681.4.1:44";
ImageView sary,sr;
    TextView txtStatus;
    BluetoothAdapter btAdapter;
    BluetoothSocket btSocket;
    OutputStream outputStream;
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final String DEVICE_NAME = "esp32BT";
    private static final int  REQUEST_BT_PERMISSIONS = 100;
    boolean jr=false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ultrason);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        trn=findViewById(R.id.button1);
        tktn=findViewById(R.id.button2);
        conx=findViewById(R.id.button3);
        rtr=findViewById(R.id.button4);
        sary=findViewById(R.id.img);
        sr=findViewById(R.id.img2);
        checkPermission();

        trn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendComand("/tran");
                jr=!jr;
                if(jr){
                    sary.setImageResource(R.drawable.ledalm);
                }
                else{
                    sary.setImageResource(R.drawable.ledmt);
                }

            }
        });
       tktn.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               sendComand("/tran");
               jr=!jr;
               if(jr){
                   sr.setImageResource(R.drawable.ledalm);
               }
               else{
                   sr.setImageResource(R.drawable.ledmt);
               }
           }
       });
       new Thread(()->{
         while(true){
             String status=getStatus();
             runOnUiThread(()->{updateLamp(status);});
             try{
                 Thread.sleep(500);
             }
             catch (Exception e){}
         }
       }).start();

        btAdapter = BluetoothAdapter.getDefaultAdapter();

        conx.setOnClickListener(v -> connectToESP32());
        trn.setOnClickListener(v -> sendData("ON\n"));
        tktn.setOnClickListener(v -> sendData("OFF\n"));
 rtr.setOnClickListener(new View.OnClickListener() {
     @Override
     public void onClick(View v) {
         Intent otherActivity=new Intent(getApplicationContext(),MainActivity.class);
     }
 });
    }
    void sendComand(String command){
        new Thread(()->{

                try {
                    URL url = new URL("http://"+esp32+"/command");
                    HttpURLConnection con = (HttpURLConnection) url.openConnection();
                    con.getResponseCode();
                    con.disconnect();

                } catch (Exception e) {
                    e.printStackTrace();
                }

        }).start();
    }
    String getStatus(){
        try{
            URL url = new URL("http://"+esp32+"/ultra");
            HttpURLConnection con=(HttpURLConnection) url.openConnection();
            BufferedReader reader=new BufferedReader(new InputStreamReader(con.getInputStream()));
            String result=reader.readLine();
            reader.close();
            con.disconnect();
            return result;
        }
        catch (Exception e){
            return "OFF";
        }
    }
    void updateLamp(String status){
        if(status.equals("auto")){
            sr.setImageResource(R.drawable.mirhtr);
        }
        else if(status.equals("manuel")){
            sr.setImageResource(R.drawable.ledalm);
        }
        else{
            sr.setImageResource(R.drawable.ledmt);
        }
    }private void checkPermission(){
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.BLUETOOTH_CONNECT)!=
                PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this,new String[]{
                    Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_SCAN
            },REQUEST_BT_PERMISSIONS);
        }
    }
    private void connectToESP32() {
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.BLUETOOTH_CONNECT)!= PackageManager.PERMISSION_GRANTED){
            return;
        }
        if (btAdapter == null) {
            Toast.makeText(this, "Tsy connecter", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!btAdapter.isEnabled()) {
            startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
        }

        Set<BluetoothDevice> pairedDevices = btAdapter.getBondedDevices();
        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                if (device.getName().equals(DEVICE_NAME)) {
                    try {
                        btSocket = device.createRfcommSocketToServiceRecord(MY_UUID);
                        btSocket.connect();
                        outputStream = btSocket.getOutputStream();
                        txtStatus.setText("Status: CONNECTE @ " + DEVICE_NAME);
                        Toast.makeText(this, "Connecte!", Toast.LENGTH_SHORT).show();
                        return;
                    } catch (IOException e) {
                        Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
        Toast.makeText(this, "Tsy hita ny ESP32_LED. Mivady aloha ao @ Parametre", Toast.LENGTH_LONG).show();
    }

    private void sendData(String data) {
        if (outputStream != null) {
            try {
                outputStream.write(data.getBytes());
            } catch (IOException e) {
                Toast.makeText(this, "Erreur d'envoi", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Apifandraiso @ bt na wifi aloha Maitre a!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if(btSocket != null) btSocket.close();
        } catch (IOException e) { e.printStackTrace(); }
    }


}
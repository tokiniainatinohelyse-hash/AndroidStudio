package com.example.myapk1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
Button on,off;
boolean jiro=false;
ImageView img;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        on=findViewById(R.id.btnON);
        off=findViewById(R.id.btnoff);
        on.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                img.setImageResource(R.drawable.ledalm);

                new Thread(() -> {
                    try {
                        URL url = new URL("http://192.168.4.1:44/on");

                        HttpURLConnection connection =
                                (HttpURLConnection) url.openConnection();

                        connection.setRequestMethod("GET");
                        connection.getResponseCode();
                        connection.disconnect();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }).start();

            }


        });
        off.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                img.setImageResource(R.drawable.ledmt);

                new Thread(() -> {
                    try {
                        URL url = new URL("http://192.168.4.1:44/off");

                        HttpURLConnection connection =
                                (HttpURLConnection) url.openConnection();

                        connection.setRequestMethod("GET");
                        connection.getResponseCode();
                        connection.disconnect();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        });

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
    }
}
package com.example.mymesure;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.credentials.Action;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView txtDistance;
    private Handler handler;
    private Runnable runnable;
    Button ok;
    int clq=0;
    boolean jiro=false;
    ImageView sary;

    // --- Soloy ny IP-ny ESP32-nao eto ---
    private static final String ESP32_URL = "http://192.168.4.1:80/readDistance";

    // Executor hiandraikitra ny travail en arrière-plan (Network)
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
ok=findViewById(R.id.ok);
sary=findViewById(R.id.image);
sary=findViewById(R.id.image2);
ok.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        jiro=!jiro;
        if(jiro){
            sary.setImageResource(R.drawable.ledmt);
            clq++;
            ok.setText("clique"+clq);
        } else {
            sary.setImageResource(R.drawable.ledalm);
        }

    }
});
        txtDistance = findViewById(R.id.txtDistance);
        handler = new Handler(Looper.getMainLooper());

        // Mamorona boucle hiseho isaky ny 1000ms (1s)
        runnable = new Runnable() {
            @Override
            public void run() {
                fetchDistanceData(); // Maka ny valeur
                handler.postDelayed(this, 1000); // Averina isaky ny 1s
            }
        };

        // Atombohy ny boucle
        handler.post(runnable);
    }

    private void fetchDistanceData() {
        executor.execute(() -> {
            String result = "";
            try {
                URL url = new URL(ESP32_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(2000); // 2s timeout
                conn.setReadTimeout(2000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    result = sb.toString() + " cm";
                } else {
                    result = "Erreur server";
                }
            } catch (Exception e) {
                result = "Tsy tafandray...";
            }

            // Havaozina amin'ny Main Thread (UI) ny TextView
            final String finalResult = result;
            handler.post(() -> txtDistance.setText(finalResult));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Atsato ny handler rehefa hidiana ny App mba tsy handany Batterie
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
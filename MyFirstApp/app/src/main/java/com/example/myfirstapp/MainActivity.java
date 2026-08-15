package com.example.myfirstapp;

import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import java.net.URL;
import java.net.HttpURLConnection;
import android.os.UserHandle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button btn,action;
    Button bot;
    ImageView sary;
    boolean img1=true;
    @Override
    public boolean bindServiceAsUser(Intent service, ServiceConnection conn, @NonNull BindServiceFlags flags, UserHandle user) {
        return super.bindServiceAsUser(service, conn, flags, user);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        btn=findViewById(R.id.bouton);
        bot=findViewById(R.id.bot);
        action=findViewById(R.id.action);
        sary=findViewById(R.id.sary);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(img1){
                    sary.setImageResource(R.drawable.ledmt);
                }else{
                    sary.setImageResource(R.drawable.ledalm);
                }
                img1 =!img1;
            }

        });
        bot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();   // Manakatona ity Activity ity
            }});


        btn.setOnClickListener(v -> {

            new Thread(() -> {
                try {
                    URL url = new URL("http://192.168.4.1:44");

                    HttpURLConnection connection =
                            (HttpURLConnection) url.openConnection();

                    connection.setRequestMethod("GET");
                    connection.getResponseCode();
                    connection.disconnect();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        });
        action.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              Intent otherActivity=new Intent(getApplicationContext(),ultrason.class);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);


            return insets;

        });

    }
}
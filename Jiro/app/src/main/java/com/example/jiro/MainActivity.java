package com.example.jiro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
Button chmbr,dch,vr;
ImageView img,sary;
int clq=0;
boolean jiro=false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        chmbr=findViewById(R.id.button1);
        dch=findViewById(R.id.button2);
        vr=findViewById(R.id.button3);
        img=findViewById(R.id.image1);
        sary=findViewById(R.id.image2);
        chmbr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                jiro=!jiro;

                if(jiro){
                    img.setImageResource(R.drawable.ledmt);
                    clq++;
                }
                else if(clq==2){
                    img.setImageResource(R.drawable.mirhtr);
                }
                else{
                    img.setImageResource(R.drawable.ledalm);
                }
            }
        });
        dch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                jiro=!jiro;
                if(jiro){
                    sary.setImageResource(R.drawable.ledmt);
                }
                else{
                    sary.setImageResource(R.drawable.ledalm);
                }
            }
        });
        vr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               Intent otherActivity=new Intent(getApplicationContext(),page1.class);
               startActivity(otherActivity);
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
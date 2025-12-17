package com.example.notesapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.notesapp.R;
import com.example.notesapp.databinding.ActivityLauncherBinding;

public class LauncherActivity extends AppCompatActivity {
    ActivityLauncherBinding binding;
    SharedPreferences sharedPreferences;
    boolean state;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLauncherBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(getString(R.string.app_name), Context.MODE_PRIVATE);
        state = sharedPreferences.getBoolean("state",false);
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(() -> {
            if (state){
                startActivity(new Intent(this,MainActivity.class));
            }else {
                startActivity(new Intent(this,LoginActivity.class).putExtra("email","null"));
            }
            finish();
        },3000);
    }
}
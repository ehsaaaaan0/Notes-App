package com.example.notesapp.activities;

import static android.content.ContentValues.TAG;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.notesapp.R;
import com.example.notesapp.databinding.ActivityLoginBinding;
import com.example.notesapp.models.UserModel;
import com.example.notesapp.roomDatabase.Database;

import java.util.ArrayList;

public class LoginActivity extends AppCompatActivity {
    ActivityLoginBinding binding;
    SharedPreferences sharedPreferences;
    String email;
    UserModel userModel;
    ArrayList<UserModel> userArrayList;
    Intent intent;
    Database db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(getString(R.string.app_name), Context.MODE_PRIVATE);
        db = Database.getDatabase(this);
        userArrayList = new ArrayList<>();
        email = sharedPreferences.getString("email","");
        binding.email.setText(email);
        if(!getIntent().getStringExtra("email").equals("null")){
            binding.email.setText(getIntent().getStringExtra("email"));
        }

        binding.login.setOnClickListener(v -> {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.loginText.setVisibility(View.GONE);
            login();
        });

        binding.signup.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this,RegistrationActivity.class);
            overridePendingTransition(0,0);
            startActivity(intent);
            finish();
        });
    }

    private void login() {
        if (!TextUtils.isEmpty(binding.email.getText().toString())){
            if (!TextUtils.isEmpty(binding.password.getText().toString())){
                                    // Sign in success, update UI with the signed-in user's information
                                    Log.d(TAG, "signInWithEmail:success");

                Handler handler = new Handler(Looper.getMainLooper());
                new Thread(() -> {
                    userArrayList = new ArrayList<UserModel>(db.dao().getAllUsers());
                    handler.post(() -> {
                        for (int i = 0;i<userArrayList.size();i++){
                            if (binding.email.getText().toString().equals(userArrayList.get(i).getEmail())){
                                userModel = userArrayList.get(i);
                            }
                        }
                        if (userModel!=null){
                            if (userModel.getPassword().equals(binding.password.getText().toString())){
                                sharedPreferences.edit().putBoolean("state",true).apply();
                                sharedPreferences.edit().putString("email",binding.email.getText().toString().trim()).apply();
                                hideProgress();
                                intent = new Intent(LoginActivity.this, MainActivity.class);
                                intent.putExtra("email",binding.email.getText().toString());
                                intent.putExtra("userModel",userModel);
                                overridePendingTransition(0,0);
                                startActivity(intent);
                                finish();
                            }else{
                                toast("Incorrect Password!");
                                hideProgress();
                            }
                        }else {
                            toast("Email not Registered!");
                            hideProgress();
                        }
                    });
                }).start();
            }else{
                binding.password.setError("Please enter password");
                hideProgress();
            }
        }else{
            binding.email.setError("Please enter email");
            hideProgress();
        }
    }

    private void hideProgress(){
        binding.progressBar.setVisibility(View.GONE);
        binding.loginText.setVisibility(View.VISIBLE);
    }

    private void toast(String message){
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast,
                findViewById(R.id.toast_layout_root));
        TextView toastTextView = layout.findViewById(R.id.toastTextView);
        toastTextView.setText(message);
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }
}
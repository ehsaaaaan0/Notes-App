package com.example.notesapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.notesapp.R;
import com.example.notesapp.databinding.ActivityRegistrationBinding;
import com.example.notesapp.models.UserModel;
import com.example.notesapp.roomDatabase.Database;

public class RegistrationActivity extends AppCompatActivity {

    private ActivityRegistrationBinding binding;
    Database db;
    private SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(getString(R.string.app_name), Context.MODE_PRIVATE);
        db = Database.getDatabase(this);
        binding.signUp.setOnClickListener(view -> {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.signupText.setVisibility(View.GONE);
            signUpCheck();
        });
        binding.back.setOnClickListener(v -> onBackPressed());
    }

    private boolean checkEmpty(){
        return !TextUtils.isEmpty(getText(binding.fName)) &&
                !TextUtils.isEmpty(getText(binding.lName)) &&
                !TextUtils.isEmpty(getText(binding.email)) &&
                !TextUtils.isEmpty(getText(binding.password)) &&
                !TextUtils.isEmpty(getText(binding.cPassword));
    }
    private void signUpCheck() {
        if (checkEmpty()){
                if (binding.password.getText().toString().equals(binding.cPassword.getText().toString())){
                    signUp();
                }else{
                    hideProgress();
                    toast("Password doesn't match!");
                }
        }else {
            hideProgress();
            toast("Please filling missing data");
        }
    }
    private void signUp(){
        UserModel userModel;
        userModel = new UserModel(getText(binding.email),getText(binding.fName),
                getText(binding.lName),binding.password.getText().toString());

        Handler handler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            db.dao().insertUser(userModel);
            handler.post(() -> {
                sharedPreferences.edit().putString("email",getText(binding.email)).apply();
                Intent intent = new Intent(RegistrationActivity.this,LoginActivity.class);
                overridePendingTransition(0,0);
                intent.putExtra("email",getText(binding.email));
                intent.putExtra("delete",false);
                startActivity(intent);
                finish();
            });
        }).start();
    }
    private void hideProgress(){
        binding.progressBar.setVisibility(View.GONE);
        binding.signupText.setVisibility(View.VISIBLE);
    }
    private String getText(EditText etText){
        return etText.getText().toString();
    }

    private void toast(String message){
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast,
                findViewById(R.id.toast_layout_root));
        TextView toastTextView =  layout.findViewById(R.id.toastTextView);
        toastTextView.setText(message);
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(RegistrationActivity.this,LoginActivity.class);
        overridePendingTransition(0,0);
        intent.putExtra("email","null");
        intent.putExtra("delete",false);
        startActivity(intent);
        finish();
    }
}
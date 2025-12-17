package com.example.notesapp.activities;

import static android.Manifest.permission.READ_CONTACTS;
import static android.Manifest.permission.WRITE_CONTACTS;
import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.notesapp.adapter.NotesAdapter;
import com.example.notesapp.R;
import com.example.notesapp.databinding.ActivityMainBinding;
import com.example.notesapp.models.ContactsModel;
import com.example.notesapp.models.NotesModel;
import com.example.notesapp.models.UserModel;
import com.example.notesapp.roomDatabase.Database;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    private String filename = "SampleFile.txt";
    private String filepath = "MyFileStorage";
    File myExternalFile;
    String email;
    private static final int PERMISSION_REQUEST_CODE = 200;

    SharedPreferences sharedPreferences;
    ArrayList<NotesModel> arrayList;
    ArrayList<UserModel> userArrayList;
    NotesAdapter adapter;
    long backClicked = 0;
    Database database;
    ArrayList<ContactsModel>list;
//    Cursor cursor;
    UserModel userModel;
    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (!checkPermission()) {
            requestPermission();
        }else{
            getContactList();
        }




        database = Database.getDatabase(this);
        arrayList = new ArrayList<>();
        userArrayList = new ArrayList<>();
        sharedPreferences = getSharedPreferences(getString(R.string.app_name), Context.MODE_PRIVATE);
        email = sharedPreferences.getString("email","null");
        binding.addNote.setOnClickListener(v -> startActivity(new Intent(MainActivity.this,AddNoteActivity.class).putExtra("Extra",false)));
        setAdapter();
        binding.back.setOnClickListener(v -> onBackPressed());
        binding.logout.setOnClickListener(v -> logout());
        binding.appBarLayout.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            if (Math.abs(verticalOffset) == appBarLayout.getTotalScrollRange()) {
                binding.detailData.setVisibility(View.GONE);
            } else {
                binding.detailData.setVisibility(View.VISIBLE);
            }
        });
    }

    private void logout(){
        sharedPreferences.edit().putBoolean("state",false).apply();
        startActivity(new Intent(MainActivity.this,LoginActivity.class).putExtra("email","null"));
        finish();
    }
    private void getData(){
        Handler handler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            userArrayList = new ArrayList<UserModel>(database.dao().getAllUsers());
            arrayList = new ArrayList<NotesModel>(database.dao().getAllNotes(email));
            //Update the value background thread to UI thread
            handler.post(() -> {
                for (int i = 0;i<userArrayList.size();i++){
                    if (email.equals(userArrayList.get(i).getEmail())){
                        userModel = userArrayList.get(i);
                    }
                }
                binding.name.setText(userModel.fName+" "+userModel.getlName());
                binding.email.setText(userModel.getEmail());
                binding.notes.setText(arrayList.size()+" notes");
                Collections.reverse(arrayList);
                if (arrayList.size()!=0){
                    Log.d(TAG, "getData: "+arrayList.size());
                    binding.animationView1.setVisibility(View.GONE);
                    setAdapter();
                } else{
                    binding.animationView1.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        arrayList.clear();
        getData();
    }

    private void setAdapter(){
        binding.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2,StaggeredGridLayoutManager.VERTICAL));
        adapter = new NotesAdapter(arrayList, MainActivity.this,binding.animationView1);
        binding.recyclerView.setAdapter(adapter);
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressedTime: "+System.currentTimeMillis());
        if (backClicked==0){
            toast();
            backClicked = System.currentTimeMillis();
        }else {
            if (System.currentTimeMillis()<backClicked+500){
                finish();
            }else {
                toast();
                backClicked = System.currentTimeMillis();
            }
        }
    }

    private void toast(){
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast,
                findViewById(R.id.toast_layout_root));
        TextView toastTextView =  layout.findViewById(R.id.toastTextView);
        toastTextView.setText("Press back again to exit!");
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }


    @SuppressLint("Range")
    private void getContactList() {
        list = new ArrayList<>();
        ContentResolver cr = getContentResolver();
        Cursor cur = cr.query(ContactsContract.Contacts.CONTENT_URI,
                null, null, null, null);

        if ((cur != null ? cur.getCount() : 0) > 0) {
            while (cur != null && cur.moveToNext()) {
                String id = cur.getString(
                        cur.getColumnIndex(ContactsContract.Contacts._ID));
                String name = cur.getString(cur.getColumnIndex(
                        ContactsContract.Contacts.DISPLAY_NAME));

                if (cur.getInt( cur.getColumnIndex(
                        ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0) {
                    Cursor pCur = cr.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            new String[]{id}, null);
                    while (pCur.moveToNext()) {
                        String phoneNo = pCur.getString(pCur.getColumnIndex(
                                ContactsContract.CommonDataKinds.Phone.NUMBER));
//                        Log.d(TAG, "Name: " + name+" Phone Number: " + phoneNo);
                        ContactsModel model = new ContactsModel(name,phoneNo);
                        list.add(model);

                    }
                    pCur.close();
                }
            }
        }
        if(cur!=null){
            cur.close();
        }

        try {
            File root = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + "/", "Contacts.pdf");
            if (!root.exists()) {
                root.mkdirs();
            }
            File gpxfile = new File(root, "Contacts.txt");
            FileWriter writer = new FileWriter(gpxfile);
            for (int i=0; i<list.size(); i++) {
                Log.d(TAG, "Name: " + list.get(i).getName()+" Phone Number: " + list.get(i).getPhone());
                writer.append("Name : "+list.get(i).getName()+" Phone Number : "+list.get(i).getPhone());
            }
//            writer.append(sBody);
            writer.flush();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private boolean checkPermission() {
        // checking of permissions.
        int permission1 = ContextCompat.checkSelfPermission(getApplicationContext(), READ_CONTACTS);
        int permission2 = ContextCompat.checkSelfPermission(getApplicationContext(), WRITE_CONTACTS);
        return permission1 == PackageManager.PERMISSION_GRANTED && permission2 == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        // requesting permissions if not provided.
        ActivityCompat.requestPermissions(this, new String[]{READ_CONTACTS, WRITE_CONTACTS}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0) {
                boolean writeStorage = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                boolean readStorage = grantResults[1] == PackageManager.PERMISSION_GRANTED;

                if (writeStorage && readStorage) {
                    getContactList();
                } else {
                    finishAffinity();
                }
            }
        }
    }


}
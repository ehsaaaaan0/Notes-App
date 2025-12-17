package com.example.notesapp.utility;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.text.format.DateFormat;

public class Utils {
    public static String convertDate(String dateInMilliseconds) {
        String dateFormat = "dd/MM/yyyy";
        return DateFormat.format(dateFormat, Long.parseLong(dateInMilliseconds)).toString();
    }
}

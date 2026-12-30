package com.example.mascart.utils;

import android.content.Context;
import android.widget.Toast;
public class Ui {

    public static void toast(Context c, String s){
        Toast.makeText(c,s, Toast.LENGTH_SHORT).show();
    }

}


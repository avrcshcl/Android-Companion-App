package com.hcl.demo.myownalexa;

import android.app.AlertDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;

import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.hcl.demo.myownalexa.sharedpref.Util;

public class MainActivity extends AppCompatActivity {
    private Toolbar toolbar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar);
        
        setSupportActionBar(toolbar);
        setTitle("Companion App");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        NavigationFragment navigationFragment = (NavigationFragment) getSupportFragmentManager().findFragmentById(R.id.navigation_fragment);
        navigationFragment.setUp(R.id.navigation_fragment, (DrawerLayout) findViewById(R.id.drawer_layout), toolbar);

        TextView account = findViewById(R.id.loginname);
        account.setText("Welcome " + Util.getaccountname(this));
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
            Log.d("avrcs", "Network present");
        }
        else {
            new AlertDialog.Builder(this)
                    .setTitle("Message")
                    .setMessage("No network available, please check your WiFi or Data connection")
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
             }
        }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("avrcs", "MainActivity onResume");
    }
}

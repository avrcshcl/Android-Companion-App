package com.hcl.demo.myownalexa;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ListActivity;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class WifiList extends ListActivity {
    WifiManager mainWifiObj;
    WifiScanReceiver wifiReciever;
    ListView list;
    List<String> wifis = new ArrayList<>();

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;
    private ProgressBar pgsBar;
    String ipAddress;
    EditText pass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi_list);
        pgsBar = findViewById(R.id.pBar);
        pgsBar.setVisibility(View.VISIBLE);
        ipAddress = this.getIntent().getStringExtra("IP_ADDRESS");
        list = getListView();
        list.setAdapter(null);
        mainWifiObj = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiReciever = new WifiScanReceiver();
        registerReceiver(wifiReciever, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));
        mainWifiObj.startScan();
        // addScanResult();

        // listening to single list item on click
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // selected item
                String ssid = ((TextView) view).getText().toString();
                connectToWifi(ssid);
                Toast.makeText(WifiList.this, "Wifi SSID : " + ssid, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addScanResult() {
        List<ScanResult> wifiScanList = mainWifiObj.getScanResults();
        Log.d("avrcs", "WifiScanReciever onReseave" + wifiScanList.size());
        for (int i = 0; i < wifiScanList.size(); i++) {
            if (wifiScanList.get(i).frequency > 2400 && wifiScanList.get(i).frequency < 2500)
                wifis.add(wifiScanList.get(i).SSID);
        }
        //list.setAdapter(null);
        list.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.list_item, R.id.label, wifis));
        pgsBar.setVisibility(View.INVISIBLE);

    }

    protected void onPause() {
        unregisterReceiver(wifiReciever);
        super.onPause();
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        list.setAdapter(null);
    }

    protected void onResume() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> permissionsList = new ArrayList<String>();

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_WIFI_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissionsList.add(Manifest.permission.ACCESS_WIFI_STATE);
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CHANGE_WIFI_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissionsList.add(Manifest.permission.CHANGE_WIFI_STATE);
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionsList.add(Manifest.permission.ACCESS_COARSE_LOCATION);
            }

            if (permissionsList.size() > 0) {
                ActivityCompat.requestPermissions(this, permissionsList.toArray(new String[permissionsList.size()]),
                        1);
            }
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 87);
            }
        }
        super.onResume();
    }

    class WifiScanReceiver extends BroadcastReceiver {
        @SuppressLint("UseValueOf")
        public void onReceive(Context c, Intent intent) {
            Log.d("avrcs", "WifiScanReciever onReseave");
            addScanResult();
        }
    }

    private void openSocketConnection() {
        try {
            socket = new Socket(ipAddress, 12346);
            output = new PrintWriter(socket.getOutputStream());
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void finallyConnect(String networkPass, String networkSSID) {
        openSocketConnection();
        try {
            output.write("setup_wifi");
            output.flush();
            String option = input.readLine();
            Log.d("avrcs", "First Read" + option);
            if (option.equalsIgnoreCase("get_ssid")) {
                Log.d("avrcs", "First Write Start" + option);
                output.flush();
                output.write(networkSSID);
                output.flush();
            }
            Log.d("avrcs", "First Write End" + option);
            option = input.readLine();
            Log.d("avrcs", "Second Read" + option);
            if (option.equalsIgnoreCase("get_passwd")) {
                output.write(networkPass);
                output.flush();
            }
            Log.d("avrcs", "Second Write End" + option);
            Log.d("avrcs", "Wifi SSID" + networkSSID + " Pass: " + networkPass);

            //Todo: Screen should be in Loading till result.
            option = input.readLine();
            if (option.equalsIgnoreCase("Success")) {
                pgsBar.setVisibility(View.INVISIBLE);
                Intent x = new Intent(WifiList.this, Introductionscreen.class);
                x.putExtra("IP_ADDRESS", ipAddress);
                startActivity(x);
            }
        } catch (IOException e) {
            throw new RuntimeException("Your JRE does not support the required "
                    + "SHA-256" + " algorithm.", e);
        }
    }

    private void connectToWifi(final String wifiSSID) {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.connect);
        dialog.setTitle("Connect to Network");
        TextView textSSID = dialog.findViewById(R.id.textSSID1);

        Button dialogButton = dialog.findViewById(R.id.okButton);
        pass = dialog.findViewById(R.id.textPassword);
        textSSID.setText(wifiSSID);

        // if button is clicked, connect to the network;
        dialogButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String checkPassword = pass.getText().toString();
                final ProgressDialog progress = ProgressDialog.show(WifiList.this,
                        "Connecting to product", "Please wait...", true, false);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d("avrcs", "finallyConnect");
                        finallyConnect(checkPassword, wifiSSID);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                progress.cancel();
                            }
                        });
                        Log.d("avrcs", " end finallyConnect");
                    }
                }).start();
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}

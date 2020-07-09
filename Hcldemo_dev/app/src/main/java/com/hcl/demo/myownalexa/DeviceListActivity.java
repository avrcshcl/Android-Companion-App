package com.hcl.demo.myownalexa;

import android.content.Context;
import android.content.Intent;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.net.InetAddress;
import java.util.ArrayList;

public class DeviceListActivity extends AppCompatActivity {

    private NsdManager mNsdManager;
    private NsdManager.DiscoveryListener mDiscoveryListener;
    private NsdManager.ResolveListener mResolveListener;
    private NsdServiceInfo mServiceInfo;
    public String mRPiAddress;
    private Toolbar toolbar;

    // The NSD service type that the RPi exposes.
    private static final String SERVICE_TYPE = "_hcldemoalexa._tcp.";

    private ListView listView;
    ArrayList<NsdServiceInfo> listItems = new ArrayList<>();
    ArrayAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_list);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("DeviceList");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        mRPiAddress = "";
        mNsdManager = (NsdManager)(getApplicationContext().getSystemService(Context.NSD_SERVICE));
        initializeResolveListener();
        initializeDiscoveryListener();
        mNsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, mDiscoveryListener);
        listView = findViewById(R.id.device_list);
        adapter= new ArrayAdapter(this, android.R.layout.simple_list_item_2, android.R.id.text1, listItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);
                text1.setText(listItems.get(position).getServiceName());
                text2.setText(listItems.get(position).getHost().getHostAddress());
                return view;
            }
        };

        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String ipAddress = listItems.get(position).getHost().getHostAddress();
                //Intent x = new Intent(DeviceListActivity.this, Introductionscreen.class);
                Intent x = new Intent(DeviceListActivity.this, WifiList.class);
                x.putExtra("IP_ADDRESS",ipAddress);
                startActivity(x);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
                default:
                    return super.onOptionsItemSelected(item);
        }

    }

    private void initializeDiscoveryListener() {

        // Instantiate a new DiscoveryListener
        mDiscoveryListener = new NsdManager.DiscoveryListener() {

            //  Called as soon as service discovery begins.
            @Override
            public void onDiscoveryStarted(String regType) {
                Log.d("avrcs NSD", "Discovery Started = " + regType);
            }

            @Override
            public void onServiceFound(final NsdServiceInfo service) {
                // A service was found!  Do something with it.

                String type = service.getServiceType();
                if (type.equals(SERVICE_TYPE)) {
                    mNsdManager.resolveService(service, mResolveListener);
                }
                    Log.d("avrcs NSD", "Discovery found but other service " + type);
            }

            @Override
            public void onServiceLost(final NsdServiceInfo service) {
                final String name = service.getServiceName();
                // When the network service is no longer available.
                // Internal bookkeeping code goes here.
                if (service.getServiceType().equals(SERVICE_TYPE)) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            listItems.remove(service);
                            adapter.notifyDataSetChanged();
                        }
                    });
                }
                Log.d("avrcs NSD", "onServiceLost " + name);
            }

            @Override
            public void onDiscoveryStopped(String serviceType) {
                Log.d("avrcs NSD", "onDiscoveryStopped " + serviceType);
            }

            @Override
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                mNsdManager.stopServiceDiscovery(this);
                Log.d("avrcs NSD", "onStartDiscoveryFailed " + errorCode);
            }

            @Override
            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                mNsdManager.stopServiceDiscovery(this);
                Log.d("avrcs NSD", "onStopDiscoveryFailed " + errorCode);
            }
        };
    }

    private void initializeResolveListener() {
        mResolveListener = new NsdManager.ResolveListener() {

            @Override
            public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {
                // Called when the resolve fails.  Use the error code to debug.
                Log.e("avrcs NSD", "Resolve failed" + errorCode);
            }

            @Override
            public void onServiceResolved(final NsdServiceInfo serviceInfo) {
                mServiceInfo = serviceInfo;

                // Port is being returned as 9. Not needed.
                //int port = mServiceInfo.getPort();

                InetAddress host = mServiceInfo.getHost();
                String address = host.getHostAddress();
                Log.d("avrcs NSD", "Resolved address = " + address);
                mRPiAddress = address;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        listItems.add(serviceInfo);
                        adapter.notifyDataSetChanged();
                    }
                });
            }
        };
    }
}

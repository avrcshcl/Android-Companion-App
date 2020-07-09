package com.hcl.demo.myownalexa;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.amazon.identity.auth.device.AuthError;
import com.amazon.identity.auth.device.api.Listener;
import com.amazon.identity.auth.device.api.authorization.AuthCancellation;
import com.amazon.identity.auth.device.api.authorization.AuthorizationManager;
import com.amazon.identity.auth.device.api.authorization.AuthorizeListener;
import com.amazon.identity.auth.device.api.authorization.AuthorizeRequest;
import com.amazon.identity.auth.device.api.authorization.AuthorizeResult;
import com.amazon.identity.auth.device.api.authorization.ScopeFactory;
import com.amazon.identity.auth.device.api.workflow.RequestContext;
import com.hcl.demo.myownalexa.AccessConstant.CodeVerifierandChallengeMethods;
import com.hcl.demo.myownalexa.sharedpref.Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.NoSuchAlgorithmException;

import static com.hcl.demo.myownalexa.AccessConstant.CodeVerifierandChallengeMethods.generateCodeChallenge;

public class login extends AppCompatActivity {
    private static final String TAG = login.class.getName();
    private static final String ALEXA_ALL_SCOPE = "alexa:all";
    private static final String DEVICE_SERIAL_NUMBER = "deviceSerialNumber";
    private static final String PRODUCT_INSTANCE_ATTRIBUTES = "productInstanceAttributes";
    private static final String PRODUCT_ID = "productID";
    private static String PRODUCT_DSN;
    private static String CODE_CHALLENGE_METHOD = "S256";
    private RequestContext mRequestContext;
    String codeVerifier;
    String codeChallenge;
    private static final String BUNDLE_KEY_MESSAGE = "message";
    private static final String BUNDLE_KEY_EXCEPTION = "exception";
    private ProvisioningClient mProvisioningClient;
    private DeviceProvisioningInfo mDeviceProvisioningInfo;
    private Toolbar toolbar;
    TextView textView,textView1,textView2,clientid,authcode,redirectionurl,mAddressTextView,mLoginMessage;
    private Button mConnectButton;
    private ProgressBar mConnectProgress;
    private static final int MIN_CONNECT_PROGRESS_TIME_MS = 1*1000;
    public int callbackId;
    private String str;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        callbackId=this.getIntent().getIntExtra("callbackId",0);
        switch (callbackId) {
            case 0:
                str = "Settings";
                break;
            case 1:
                str = "Connect";
                break;
            case 2:
                str = "Login";
                break;
            case 3:
                str = "Logout";
                break;
        }

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(str);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        mRequestContext = RequestContext.create(this);

        clientid = findViewById(R.id.clientid);
        authcode = findViewById(R.id.authcode);
        redirectionurl = findViewById(R.id.redirectionurl);
        textView =  findViewById(R.id.textView1);
        textView1 =  findViewById(R.id.textView2);
        textView2 =  findViewById(R.id.textView3);
        mAddressTextView = findViewById(R.id.addressTextView);
        mConnectButton =  findViewById(R.id.connectButton);
        mConnectProgress =  findViewById(R.id.connectProgressBar);
        mLoginMessage = findViewById(R.id.loginMessage);



        mRequestContext.registerListener(new AuthorizeListenerImpl());
        try {
            mProvisioningClient = new ProvisioningClient(this);
        } catch(Exception e) {
            showAlertDialog(e);
            Log.e(TAG, "Unable to use Provisioning Client. CA Certificate is incorrect or does not exist.", e);
        }
        if(!isNetworkAvailable()) {
            showinfoAlertDialog("No network available, please check your WiFi or Data connection");
        }
        next(callbackId);
    }
    @Override
    protected void onResume() {
        super.onResume();
        mRequestContext.onResume();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle item selection
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public void next(int callbackId) {
        switch (callbackId) {
            case 0: {
                settings();
                break;
            }
            case 1: {
                connect();
                break;
            }
            case 2: {
//                signinbtn.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        login();
//                    }
//                });

                break;
            }
            case 3: {
                logout();
                break;
            }
        }
    }

    private void settings() {
        clearallui();
        String ip = getAddressLog(this,8080);
        Log.d("avrcs",ip);
        Toast.makeText(this, "Open http://" + ip, Toast.LENGTH_LONG).show();

    }
    private void connect() {
       //clearconnectui();
        settextview();
        //Toast.makeText(this, "connect", Toast.LENGTH_SHORT).show();
        mConnectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String address = mAddressTextView.getText().toString();
                if(TextUtils.isEmpty(address)) {
                    mAddressTextView.setError("The Device address cannot be empty");
                    return;
                }
                mProvisioningClient.setEndpoint(address);

                mConnectButton.setVisibility(View.GONE);
                mConnectProgress.setVisibility(View.VISIBLE);
                mConnectProgress.setIndeterminate(true);

                new AsyncTask<Void, Void, DeviceProvisioningInfo>() {
                    private Exception errorInBackground;

                    @Override
                    protected void onPreExecute() {
                        super.onPreExecute();
                    }

                    @Override
                    protected DeviceProvisioningInfo doInBackground(Void... voids) {
                        try {
                            long startTime = System.currentTimeMillis();
                            DeviceProvisioningInfo response = mProvisioningClient.getDeviceProvisioningInfo();
                            long duration = System.currentTimeMillis() - startTime;

                            if (duration < MIN_CONNECT_PROGRESS_TIME_MS) {
                                try {
                                    Thread.sleep(MIN_CONNECT_PROGRESS_TIME_MS - duration);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }

                            return response;
                        } catch (Exception e) {
                            errorInBackground = e;
                        }
                        return null;
                    }

                    @Override
                    protected void onPostExecute(DeviceProvisioningInfo deviceProvisioningInfo) {
                        super.onPostExecute(deviceProvisioningInfo);
                        if (deviceProvisioningInfo != null) {
                            mDeviceProvisioningInfo = deviceProvisioningInfo;
                            Util.setdeviceAddress(login.this,address);
                            mConnectProgress.setVisibility(View.GONE);
                        } else {
                            //connectCleanState();
                            mConnectProgress.setVisibility(View.GONE);
                            mConnectButton.setVisibility(View.VISIBLE);
                            showAlertDialog(errorInBackground);
                        }
                    }
                }.execute();
            }
        });
    }
    private void login() {
       // Toast.makeText(this, "login", Toast.LENGTH_SHORT).show();
        if(isNetworkAvailable()) {
            final JSONObject scopeData = new JSONObject();
            final JSONObject productInstanceAttributes = new JSONObject();
            //
//                    String codeChallenge = mDeviceProvisioningInfo.getCodeChallenge();
//                    String codeChallengeMethod = mDeviceProvisioningInfo.getCodeChallengeMethod();
            PRODUCT_DSN = Settings.Secure.getString(getApplicationContext().getContentResolver(),Settings.Secure.ANDROID_ID);
            try {
                codeVerifier = CodeVerifierandChallengeMethods.generateCodeVerifier();
                codeChallenge = generateCodeChallenge(codeVerifier, "S256");
                Log.d("avrcs", "codeVerifier = " + codeVerifier);
                Log.d("avrcs", "codeChallenge = " + codeChallenge);
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("Your JRE does not support the required "
                        + "SHA-256" + " algorithm.", e);
            }

            try {
                //productInstanceAttributes.put(DEVICE_SERIAL_NUMBER, mDeviceProvisioningInfo.getDsn());
                //scopeData.put(PRODUCT_ID,"mDeviceProvisioningInfo.getProductId());
                productInstanceAttributes.put(DEVICE_SERIAL_NUMBER,PRODUCT_DSN);
                scopeData.put(PRODUCT_INSTANCE_ATTRIBUTES, productInstanceAttributes);
                scopeData.put(PRODUCT_ID, "Hcldemonew");

                AuthorizationManager.authorize(new AuthorizeRequest.Builder(mRequestContext)
                        //Enable the below line and disable 2nd line to use the AVS Hosted Splash screen
                        //for final we need to enable and test with this change.
                      // .addScopes(ScopeFactory.scopeNamed("alexa:voice_service:pre_auth"),ScopeFactory.scopeNamed(ALEXA_ALL_SCOPE, scopeData))
                       .addScope(ScopeFactory.scopeNamed("alexa:voice_service:pre_auth"))
                        //ScopeFactory.scopeNamed(ALEXA_ALL_SCOPE, scopeData))
                        //.addScope(ScopeFactory.scopeNamed(ALEXA_ALL_SCOPE, scopeData))
                        .forGrantType(AuthorizeRequest.GrantType.AUTHORIZATION_CODE)
                        .withProofKeyParameters(codeChallenge,CODE_CHALLENGE_METHOD)
                        .build());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {
            showinfoAlertDialog("Network is Not avilable");
        }
    }
    private void logout() {
        AuthorizationManager.signOut(login.this, new Listener<Void, AuthError>() {
            @Override
            public void onSuccess(Void aVoid) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Util.clearPreference(login.this);
                        startActivity(new Intent(login.this,Introductionscreen.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                        overridePendingTransition(R.anim.fadein, R.anim.fadeout);
                        finish();
                        Toast.makeText(login.this, "logged out successfully", Toast.LENGTH_SHORT).show();
                    }
                });

            }

            @Override
            public void onError(final AuthError authError) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showAlertDialog(authError);
                    }
                });

            }
        });
    }
    private class AuthorizeListenerImpl extends AuthorizeListener {
        @Override
        public void onSuccess(final AuthorizeResult authorizeResult) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Log.d("avrcs RedirectURI", authorizeResult.getRedirectURI());
                    Log.d("avrcs AuthorizationCode", authorizeResult.getAuthorizationCode());
                    Log.d("avrcs Clien", authorizeResult.getClientId());
                }
            });
            final String authorizationCode = authorizeResult.getAuthorizationCode();
            final String redirectUri = authorizeResult.getRedirectURI();
            final String clientId = authorizeResult.getClientId();
            // final String sessionId =

            Util.setauthCode(login.this,authorizeResult.getAuthorizationCode());
            Util.setclientId(login.this,authorizeResult.getClientId());
            Util.setredirectUri(login.this,authorizeResult.getRedirectURI());

            //final String sessionId = mDeviceProvisioningInfo.getSessionId(); //temp commented need to check enable with H/w
           // showinfoAlertDialog("AuthorizationCode :\n "+authorizationCode +"\nredirectUri : \n"+redirectUri +"\nclientId :\n" + clientId);
            final CompanionProvisioningInfo companionProvisioningInfo = new CompanionProvisioningInfo("chandra", clientId, redirectUri, authorizationCode);

            new AsyncTask<Void, Void, Void>() {
                private Exception errorInBackground;

                @Override
                protected void onPreExecute() {
                    super.onPreExecute();
                    //loginInProgressState();
                }

                @Override
                protected Void doInBackground(Void... voids) {
                    try {
                        mProvisioningClient.postCompanionProvisioningInfo(companionProvisioningInfo);
                    } catch (Exception e) {
                        errorInBackground = e;
                    }
                    return null;
                }

                @Override
                protected void onPostExecute(Void result) {
                    super.onPostExecute(result);
                    if (errorInBackground != null) {
                        //connectCleanState();
                        //logoutSuccessState();
                        showAlertDialog(errorInBackground);
                        Util.clearPreference(login.this);
                    } else {
                        //loginSuccessState();
                       // settextview();

                    }
                }
            }.execute();
        }

        @Override
        public void onError(final AuthError authError) {
            Log.e(TAG, "AuthError during authorization", authError);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showAlertDialog(authError);
                }
            });
        }

        @Override
        public void onCancel(final AuthCancellation authCancellation) {
            Log.e(TAG, "User cancelled authorization");
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(login.this, "User cancelled authorization", Toast.LENGTH_LONG).show();
                }
            });

        }
    }
    public void settextview() {

        textView.setText(Util.getauthCode(login.this));
        textView1.setText(Util.getclientId(login.this));
        textView2.setText(Util.getredirectUri(login.this));
        mLoginMessage.setText(R.string.success_message);
    }
    public void clearallui() {
        textView.setVisibility(View.GONE);
        textView1.setVisibility(View.GONE);
        textView2.setVisibility(View.GONE);
        clientid.setVisibility(View.GONE);
        authcode.setVisibility(View.GONE);
        redirectionurl.setVisibility(View.GONE);
        mConnectButton.setVisibility(View.GONE);
        mConnectProgress.setVisibility(View.GONE);
        mConnectProgress.setVisibility(View.GONE);
        mAddressTextView.setVisibility(View.GONE);
        mLoginMessage.setVisibility(View.GONE);

    }
    public void clearconnectui() {
        textView.setVisibility(View.GONE);
        textView1.setVisibility(View.GONE);
        textView2.setVisibility(View.GONE);
        clientid.setVisibility(View.GONE);
        authcode.setVisibility(View.GONE);
        redirectionurl.setVisibility(View.GONE);
    }
    public void showAlertDialog(Exception exception) {
        exception.printStackTrace();
        ErrorDialogFragment dialogFragment = new ErrorDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_KEY_EXCEPTION, exception);
        dialogFragment.setArguments(args);
        FragmentManager fm = getSupportFragmentManager();
        dialogFragment.show(fm, "error_dialog");
    }

    protected void showinfoAlertDialog(String message) {

        ErrorDialogFragment dialogFragment = new ErrorDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_KEY_MESSAGE, message);
        dialogFragment.setArguments(args);
        FragmentManager fm = getSupportFragmentManager();
        dialogFragment.show(fm, "info_dialog");
    }
    public static class ErrorDialogFragment extends DialogFragment {
        String message;
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            Bundle args = getArguments();
            if(!args.containsKey(BUNDLE_KEY_MESSAGE)) {
                Exception exception = (Exception) args.getSerializable(BUNDLE_KEY_EXCEPTION);
                message = exception.getMessage();
            } else {

                message = (String) args.getSerializable(BUNDLE_KEY_MESSAGE);
            }
            return new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.error)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dismiss();
                        }
                    })
                    .create();
        }
    }
    public boolean isNetworkAvailable() {

        ConnectivityManager connectivity = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity == null) {
            return false;
        } else {
            NetworkInfo[] info = connectivity.getAllNetworkInfo();
            if (info != null) {
                for (int i = 0; i < info.length; i++) {
                    if (info[i].getState() == NetworkInfo.State.CONNECTED) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //get the ip address
    public static String getAddressLog(Context context, int port) {
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        int ipAddress = wifiManager.getConnectionInfo().getIpAddress();

        @SuppressLint("DefaultLocale")
        final String formattedIpAddress = String.format("%d.%d.%d.%d",
                (ipAddress & 0xff),
                (ipAddress >> 8 & 0xff),
                (ipAddress >> 16 & 0xff),
                (ipAddress >> 24 & 0xff));
        return "Open http://" + formattedIpAddress + ":" + port + " in your browser";
    }
}

package com.hcl.demo.myownalexa;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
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
import com.hcl.demo.myownalexa.sharedpref.Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;


public class Introductionscreen extends AppCompatActivity {

    private static final String TAG = Introductionscreen.class.getName();
    int callbackId;
    Button signinbtn;
    String codeVerifier;
	String ipAddress;
    String codeChallenge;
    private Toolbar toolbar;
    private ProvisioningClient mProvisioningClient;

    private static final String DEVICE_SERIAL_NUMBER = "deviceSerialNumber";
    private static final String PRODUCT_INSTANCE_ATTRIBUTES = "productInstanceAttributes";
    private static final String PRODUCT_ID = "productID";
    private static String CODE_CHALLENGE_METHOD = "S256";
    private static final String BUNDLE_KEY_MESSAGE = "message";
    private static final String BUNDLE_KEY_EXCEPTION = "exception";
    private RequestContext mRequestContext;

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;
    public String mRPiAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_introductionscreen);
        signinbtn = findViewById(R.id.signinButton);
        callbackId=this.getIntent().getIntExtra("logout",0);
        if(callbackId == 200) {
            logout();
        }
        mRequestContext = RequestContext.create(this);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        //getSupportActionBar().setTitle("");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        mRequestContext.registerListener(new AuthorizeListenerImpl());
        try {
            mProvisioningClient = new ProvisioningClient(this);
        } catch(Exception e) {
            showAlertDialog(e);
            Log.e("Introductionscreen", "Unable to use Provisioning Client. CA Certificate is incorrect or does not exist.", e);
        }
        ipAddress = this.getIntent().getStringExtra("IP_ADDRESS");
        signinbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Log.d("avrcs", "Login");
                        login();
                    }
                }).start();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mRequestContext.onResume();
        Log.d("avrcs", "Introductionscreen onResume");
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
            case R.id.action_skip:
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void openSocketConnection() {
        try {
            socket = new Socket(ipAddress, 5757);
            output = new PrintWriter(socket.getOutputStream());
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void login() {
        if(isNetworkAvailable()) {
            openSocketConnection();
            final JSONObject scopeData = new JSONObject();
            final JSONObject productInstanceAttributes = new JSONObject();
            try {
                output.write("get_codechallange");
                output.flush();
                codeChallenge = input.readLine();
                Log.d("avrcs", "codeChallenge = " + codeChallenge);

                output.write("get_dns_id");
                output.flush();
                String dns = input.readLine();
                Log.d("avrcs", "dns = " + dns);
                productInstanceAttributes.put(DEVICE_SERIAL_NUMBER, dns);
                scopeData.put(PRODUCT_INSTANCE_ATTRIBUTES, productInstanceAttributes);
                output.write("get_product_id");
                output.flush();
                String productId = input.readLine();
                Log.d("avrcs", "product ID = " + productId);
                scopeData.put(PRODUCT_ID, productId);

                AuthorizationManager.authorize(new AuthorizeRequest.Builder(mRequestContext)
                        .addScopes(ScopeFactory.scopeNamed("alexa:voice_service:pre_auth"),ScopeFactory.scopeNamed("alexa:all", scopeData))
                        .forGrantType(AuthorizeRequest.GrantType.AUTHORIZATION_CODE)
                        .withProofKeyParameters(codeChallenge,CODE_CHALLENGE_METHOD)
                        .build());
            } catch (JSONException | IOException e) {
                e.printStackTrace();
            }
        } else {
            showinfoAlertDialog("Network is Not avilable");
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

    private class AuthorizeListenerImpl extends AuthorizeListener {
        @Override
        public void onSuccess(final AuthorizeResult authorizeResult) {

            final String authorizationCode = authorizeResult.getAuthorizationCode();
            final String redirectUri = authorizeResult.getRedirectURI();
            final String clientId = authorizeResult.getClientId();
            // final String sessionId =

            Util.setauthCode(Introductionscreen.this,authorizeResult.getAuthorizationCode());
            Util.setclientId(Introductionscreen.this,authorizeResult.getClientId());
            Util.setredirectUri(Introductionscreen.this,authorizeResult.getRedirectURI());
            try {
                output.write("set_comp_data");
                output.flush();
                Log.d("avrcs", "set_comp_data = " + input.readLine());
                output.write("set_client_id");
                output.flush();
                Log.d("avrcs", "set_client_id = " + input.readLine());
                output.write(authorizeResult.getClientId());
                output.flush();
                Log.d("avrcs", "authorizeResult.getClientId() = " + input.readLine());
                output.write("set_auth_code");
                output.flush();
                Log.d("avrcs", "set_auth_code = " + input.readLine());
                output.write(authorizeResult.getAuthorizationCode());
                output.flush();
                Log.d("avrcs", "authorizeResult.getAuthorizationCode() = " + input.readLine());
                output.write("set_redirect_url");
                output.flush();
                Log.d("avrcs", "set_redirect_url = " + input.readLine());
                output.write(authorizeResult.getRedirectURI());
                output.flush();
                Log.d("avrcs", "authorizeResult.getRedirectURI() = " + input.readLine());
                output.write("start_auth");
                output.flush();
                Log.d("avrcs", "start_auth = " + input.readLine());
            } catch (IOException e) {
                e.printStackTrace();
            }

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
                        Util.clearPreference(Introductionscreen.this);
                    } else {
                       //loginclass.settextview();

                        showCustomerEducationScreen();

                    }
                }
            }.execute();
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Log.d("avrcs RedirectURI", authorizeResult.getRedirectURI());
                    Log.d("avrcs AuthorizationCode", authorizeResult.getAuthorizationCode());
                    Log.d("avrcs Clien", authorizeResult.getClientId());
                   // showCustomerEducationScreen();
                }
            });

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
                    Toast.makeText(Introductionscreen.this, "User cancelled authorization", Toast.LENGTH_LONG).show();
                }
            });

        }
    }

    private void showCustomerEducationScreen() {
        startActivity(new Intent(this,CustomerEducationScreen.class));
        overridePendingTransition(R.anim.fadein, R.anim.fadeout);
        finish();
    }

    protected void showinfoAlertDialog(String message) {

        ErrorDialogFragment dialogFragment = new ErrorDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_KEY_MESSAGE, message);
        dialogFragment.setArguments(args);
        FragmentManager fm = getSupportFragmentManager();
        dialogFragment.show(fm, "info_dialog");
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

    private void logout() {
        AuthorizationManager.signOut(Introductionscreen.this, new Listener<Void, AuthError>() {
            @Override
            public void onSuccess(Void aVoid) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Util.clearPreference(Introductionscreen.this);
                        startActivity(new Intent(Introductionscreen.this,Introductionscreen.class)/*.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)*/);
                        overridePendingTransition(R.anim.fadein, R.anim.fadeout);
                        finish();
                        Toast.makeText(Introductionscreen.this, "logged out successfully", Toast.LENGTH_SHORT).show();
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
}

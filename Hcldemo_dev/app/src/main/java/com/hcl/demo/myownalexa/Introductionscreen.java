package com.hcl.demo.myownalexa;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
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
import com.amazon.identity.auth.device.authorization.api.AmazonAuthorizationManager;
import com.hcl.demo.myownalexa.AccessConstant.CodeVerifierandChallengeMethods;
import com.hcl.demo.myownalexa.sharedpref.Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.NoSuchAlgorithmException;

import static com.hcl.demo.myownalexa.AccessConstant.CodeVerifierandChallengeMethods.generateCodeChallenge;


public class Introductionscreen extends AppCompatActivity {

    private static final String TAG = Introductionscreen.class.getName();
    int callbackId;
    Button signinbtn;
    String codeVerifier;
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
        signinbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                login();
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
    private void login() {
        if(isNetworkAvailable()) {
            final JSONObject scopeData = new JSONObject();
            final JSONObject productInstanceAttributes = new JSONObject();
            //Need to get from H/W so commented for now
//                    String codeChallenge = mDeviceProvisioningInfo.getCodeChallenge();
//                    String codeChallengeMethod = mDeviceProvisioningInfo.getCodeChallengeMethod();
            String PRODUCT_DSN = Settings.Secure.getString(getApplicationContext().getContentResolver(),Settings.Secure.ANDROID_ID);
            try {
                codeVerifier = CodeVerifierandChallengeMethods.generateCodeVerifier();
                codeChallenge = generateCodeChallenge(codeVerifier, "S256");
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

            //final String sessionId = mDeviceProvisioningInfo.getSessionId(); //temp need to check enable laterØ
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

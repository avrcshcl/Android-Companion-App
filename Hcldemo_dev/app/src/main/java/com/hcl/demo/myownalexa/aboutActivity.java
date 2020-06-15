package com.hcl.demo.myownalexa;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.method.ScrollingMovementMethod;
import android.view.MenuItem;
import android.widget.TextView;


public class aboutActivity extends AppCompatActivity {
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Instructions");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        TextView textview = findViewById(R.id.textView1);
        textview.setMovementMethod(new ScrollingMovementMethod());
            String str = "Steps:\n" +
                    "1.Press Connect to communicate with Alexa built in product. Enter ip:port to get values from Alexa Built-in product and Press Connect button.\n" +
                    "2.Wait till Mobile Device get Provisioned successfully.\n" +
                    "3.Click Sign in and Enter credentials.\n" +
                    "4.Wait for Success message conformation.\n" +
                    "5.Press Sign Out to logout from Amazon account.";
            textview.setText(str);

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
}

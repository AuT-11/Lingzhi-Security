package com.shaikhutech.callrecorder;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class AuthActivity extends AppCompatActivity {

    private static final String DEMO_PHONE = "13800000000";
    private static final String DEMO_PASSWORD = "123456";

    private TextView tabLogin;
    private TextView tabRegister;
    private View loginPanel;
    private View registerPanel;
    private EditText loginPhoneInput;
    private EditText loginPasswordInput;
    private EditText registerPhoneInput;
    private EditText registerPasswordInput;
    private EditText registerConfirmInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        tabLogin = findViewById(R.id.tab_login);
        tabRegister = findViewById(R.id.tab_register);
        loginPanel = findViewById(R.id.login_panel);
        registerPanel = findViewById(R.id.register_panel);
        loginPhoneInput = findViewById(R.id.login_phone_input);
        loginPasswordInput = findViewById(R.id.login_password_input);
        registerPhoneInput = findViewById(R.id.register_phone_input);
        registerPasswordInput = findViewById(R.id.register_password_input);
        registerConfirmInput = findViewById(R.id.register_confirm_input);
        Button loginButton = findViewById(R.id.login_button);
        Button registerButton = findViewById(R.id.register_button);

        tabLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginTab();
            }
        });
        tabRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRegisterTab();
            }
        });
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });

        showLoginTab();
    }

    private void showLoginTab() {
        tabLogin.setBackgroundResource(R.drawable.bg_primary_button);
        tabRegister.setBackgroundResource(R.drawable.bg_secondary_button);
        tabLogin.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        tabRegister.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
        loginPanel.setVisibility(View.VISIBLE);
        registerPanel.setVisibility(View.GONE);
    }

    private void showRegisterTab() {
        tabLogin.setBackgroundResource(R.drawable.bg_secondary_button);
        tabRegister.setBackgroundResource(R.drawable.bg_primary_button);
        tabLogin.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
        tabRegister.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        loginPanel.setVisibility(View.GONE);
        registerPanel.setVisibility(View.VISIBLE);
    }

    private void handleLogin() {
        String phone = loginPhoneInput.getText().toString().trim();
        String password = loginPasswordInput.getText().toString().trim();
        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, getString(R.string.auth_input_required), Toast.LENGTH_SHORT).show();
            return;
        }
        if (DEMO_PHONE.equals(phone) && DEMO_PASSWORD.equals(password)) {
            Intent intent = new Intent(AuthActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, getString(R.string.auth_login_failed_demo_only), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleRegister() {
        String phone = registerPhoneInput.getText().toString().trim();
        String password = registerPasswordInput.getText().toString().trim();
        String confirm = registerConfirmInput.getText().toString().trim();
        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm)) {
            Toast.makeText(this, getString(R.string.auth_input_required), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, getString(R.string.not_matched), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!DEMO_PHONE.equals(phone) || !DEMO_PASSWORD.equals(password)) {
            Toast.makeText(this, getString(R.string.auth_register_demo_only), Toast.LENGTH_SHORT).show();
            return;
        }
        loginPhoneInput.setText(phone);
        loginPasswordInput.setText(password);
        showLoginTab();
        Toast.makeText(this, getString(R.string.auth_register_success_demo), Toast.LENGTH_SHORT).show();
    }
}

package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;
import android.text.Html;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.text.HtmlCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText username_input = findViewById(R.id.username_input);
        EditText password_input = findViewById(R.id.password_input);
        Button login_button = findViewById(R.id.login_button);
        Button cancel_button = findViewById(R.id.cancel_button);
        TextView signup_link_textview = findViewById(R.id.sign_up_link);

        String signUpText = getString(R.string.signup_link_text);
        signup_link_textview.setText(Html.fromHtml(signUpText, HtmlCompat.FROM_HTML_MODE_LEGACY));

        signup_link_textview.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegistrationPage.class);
            startActivity(intent);
        });

        login_button.setOnClickListener(v -> {
            String username = username_input.getText().toString().trim();
            String password = password_input.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
            } else if (username.equals("bryce") && password.equals("password")) {
                Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Login Failed: Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        cancel_button.setOnClickListener(v -> {
            username_input.setText("");
            password_input.setText("");
            Toast.makeText(MainActivity.this, "Login Cancelled", Toast.LENGTH_SHORT).show();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
package com.example.practise1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity2 extends AppCompatActivity {

    TextView loginTab, signupTab;
    EditText email, password, confirmPassword;
    Button loginBtn;

    AppDatabase db;
    boolean isSignupMode = false;

    // executor to run DB ops off the main thread
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        // Bind Views
        loginTab = findViewById(R.id.loginTab);
        signupTab = findViewById(R.id.signupTab);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmPassword);
        loginBtn = findViewById(R.id.loginBtn);

        // Default UI state -> LOGIN
        showLoginUI();

        // Switch tabs
        loginTab.setOnClickListener(v -> showLoginUI());
        signupTab.setOnClickListener(v -> showSignupUI());

        // Button click (login or signup depending on mode)
        loginBtn.setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString().trim();

            if (e.isEmpty() || p.isEmpty()) {
                Toast.makeText(MainActivity2.this, "Please enter email/phone and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isSignupMode) {
                // SIGNUP flow
                String cp = confirmPassword.getText().toString().trim();
                if (!p.equals(cp)) {
                    Toast.makeText(MainActivity2.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                // run DB check and insert off UI thread
                executor.execute(() -> {
                    User existing = db.userDao().getUser(e);
                    if (existing != null) {
                        runOnUiThread(() -> Toast.makeText(MainActivity2.this, "User already exists. Please login.", Toast.LENGTH_SHORT).show());
                        // switch to login mode
                        runOnUiThread(this::showLoginUI);
                        return;
                    }

                    // insert
                    User newUser = new User(e, p);
                    db.userDao().insertUser(newUser);

                    // notify UI (insert uses autoGenerate id but we didn't fetch it here)
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity2.this, "Signup successful. Please login.", Toast.LENGTH_SHORT).show();
                        showLoginUI();
                    });
                });

            } else {
                // LOGIN flow
                executor.execute(() -> {
                    User user = db.userDao().login(e, p);
                    if (user == null) {
                        runOnUiThread(() -> Toast.makeText(MainActivity2.this, "Invalid credentials", Toast.LENGTH_SHORT).show());
                    } else {
                        // success -> go to MainActivity3 with user id
                        int uid = user.getId();
                        runOnUiThread(() -> {
                            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
                            intent.putExtra("extra_user_id", uid);
                            startActivity(intent);
                            finish();
                        });
                    }
                });
            }
        });
    }

    private void showLoginUI() {
        isSignupMode = false;
        confirmPassword.setVisibility(android.view.View.GONE);
        loginBtn.setText(getString(R.string.login_button));
        loginTab.setTextColor(getColor(android.R.color.black));
        signupTab.setTextColor(getColor(android.R.color.darker_gray));
    }

    private void showSignupUI() {
        isSignupMode = true;
        confirmPassword.setVisibility(android.view.View.VISIBLE);
        loginBtn.setText(getString(R.string.signup_button));
        signupTab.setTextColor(getColor(android.R.color.black));
        loginTab.setTextColor(getColor(android.R.color.darker_gray));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}

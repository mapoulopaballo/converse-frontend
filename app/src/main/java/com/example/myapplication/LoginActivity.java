package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail , etPassword;
    private Button btnLogin;
    private TextView tvSignUpPrompt;
    private static final String BASE_URL = "http://127.0.0.1:8080/";

    @Override
    protected  void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUpPrompt = findViewById(R.id.tvSignUpPrompt);

        btnLogin.setOnClickListener(v -> validateAndLogin());

        setUpSignUpPromptSpan();
    }

    private void validateAndLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if(email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        executeLoginCall(email , password);
    }

    private void executeLoginCall(String email , String password) {
        UserLoginRequest request = new UserLoginRequest(email , password);

        Retrofit retrofit = new Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create()).build();

        UserApiService apiService = retrofit.create(UserApiService.class);
        Call<Void> call = apiService.loginUser(request);

        btnLogin.setEnabled(false);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call,@NonNull Response<Void> response) {
                if(isFinishing() || isDestroyed()) {
                    return;
                }

                    btnLogin.setEnabled(true);

                    if(response.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                        SharedPreferences preferences = getSharedPreferences("AppPrefs" , MODE_PRIVATE);
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putBoolean("isFirstRun" , false);
                        editor.apply();

                        Intent intent = new Intent(LoginActivity.this , MainActivity.class);
                        startActivity(intent);
                        finish();
                    }
                    else {
                        String errorMessage = "Invalid email or password.";
                        okhttp3.ResponseBody responseBody = response.errorBody();
                        if(responseBody != null) {
                            try(okhttp3.ResponseBody errorBody = responseBody) {
                                errorMessage = errorBody.string();
                            } catch(Exception ignored) {}
                        }
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call,@NonNull Throwable throwable) {
                if(isFinishing() || isDestroyed()) {
                    return;
                }
                btnLogin.setEnabled(true);

                Toast.makeText(LoginActivity.this, "Network Error" + throwable.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setUpSignUpPromptSpan() {
        String fullText = "Don`t have an account? Sign Up";
        SpannableString spannableString = new SpannableString(fullText);

        int startIndex = fullText.indexOf("Sign Up");
        int endIndex = startIndex + "Sign Up".length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View view) {
                Intent intent = new Intent(LoginActivity.this , OnBoardingActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void updateDrawState(@NonNull android.text.TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(androidx.core.content.ContextCompat.getColor(LoginActivity.this , android.R.color.holo_blue_dark));
                ds.setUnderlineText(true);
            }
        };

        spannableString.setSpan(clickableSpan , startIndex , endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvSignUpPrompt.setText(spannableString);
        tvSignUpPrompt.setMovementMethod(LinkMovementMethod.getInstance());
    }

}








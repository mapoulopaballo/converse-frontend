package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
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

public class OnBoardingActivity extends AppCompatActivity {
    private EditText etFirstName , etLastName , etEmail , etPasswordHash;
    private Button btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPasswordHash = findViewById(R.id.etPasswordHash);
        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> validateAndRegister());

        setupLoginPrompt();
    }

    private void validateAndRegister() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String passwordHash = etPasswordHash.getText().toString().trim();

        if(firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || passwordHash.isEmpty()) {
            Toast.makeText(this , "Please fill in all fields" , Toast.LENGTH_SHORT).show();
            return;
        }

        if(!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        executeSignUpCall(firstName , lastName , email , passwordHash);
    }

    private void executeSignUpCall(String firstName , String lastName , String email , String passwordHash) {
        UserRegistrationRequest request = new UserRegistrationRequest(firstName , lastName , email , passwordHash);

        UserApiService apiService = RetrofitClient.getClient().create(UserApiService.class);
        Call<Void> call = apiService.registerUser(request);

        btnSignUp.setEnabled(false);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call,@NonNull Response<Void> response) {
                if(isFinishing() || isDestroyed()) {
                    return;
                }

                btnSignUp.setEnabled(true);

                if(response.isSuccessful()) {
                    Toast.makeText(OnBoardingActivity.this , "Account created successfully!" , Toast.LENGTH_SHORT).show();

                    android.content.SharedPreferences preferences = getSharedPreferences("AppPrefs" , MODE_PRIVATE);
                    android.content.SharedPreferences.Editor editor = preferences.edit();
                    editor.putBoolean("isFirstRun" , false);
                    editor.apply();

                    Intent intent = new Intent(OnBoardingActivity.this , MainActivity.class);
                    startActivity(intent);
                    finish();
                }

                else {
                    String errorMessage = getString(response);
                    Toast.makeText(OnBoardingActivity.this , errorMessage , Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call,@NonNull Throwable throwable) {
                if(isFinishing() || isDestroyed()) {
                    return;
                }

                btnSignUp.setEnabled(true);

                Toast.makeText(OnBoardingActivity.this , "Network error: " + throwable.getMessage() , Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupLoginPrompt() {
        TextView tvLoginPrompt = findViewById(R.id.tvLoginPrompt);

        String fulltext = "Already have an account? Log In";
        SpannableString spannableString = new SpannableString(fulltext);

        int startIndex = fulltext.indexOf("Log In");
        int endIndex = startIndex + "Log In".length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View view) {
                Intent intent = new Intent(OnBoardingActivity.this , LoginActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void updateDrawState(@NonNull android.text.TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(androidx.core.content.ContextCompat.getColor(OnBoardingActivity.this , android.R.color.holo_blue_dark));
                ds.setUnderlineText(true);
            }
        };

        spannableString.setSpan(clickableSpan , startIndex , endIndex , Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvLoginPrompt.setText(spannableString);
        tvLoginPrompt.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @NonNull
    private static String getString(@NonNull Response<Void> response) {
        String errorMessage = "Registration failed. Please try again";
        okhttp3.ResponseBody responseBody = response.errorBody();

        if(responseBody != null) {
            try(okhttp3.ResponseBody errorBody = responseBody) {
                errorMessage = errorBody.string();
            } catch(Exception e) {
                errorMessage = "Email is already in use.";
            }
        }
        return errorMessage;
    }

}












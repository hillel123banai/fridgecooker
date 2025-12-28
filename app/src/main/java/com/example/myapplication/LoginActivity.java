package com.example.myapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {

    // Email UI
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private LinearLayout layoutEmailLogin;

    // Phone UI
    private LinearLayout layoutPhoneLogin;
    private TextInputEditText etPhone, etOtp;
    private Button btnSendCode, btnVerifyCode;
    private TextInputLayout layoutOtp;
    private String mVerificationId;

    // Toggles
    private Button btnToggleEmail, btnTogglePhone;

    // Common
    private TextView tvGoToRegister;
    private TextView tvError;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupListeners();
    }

    private void initViews() {
        // Email
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        layoutEmailLogin = findViewById(R.id.layoutEmailLogin);

        // Phone
        layoutPhoneLogin = findViewById(R.id.layoutPhoneLogin);
        etPhone = findViewById(R.id.etPhone);
        etOtp = findViewById(R.id.etOtp);
        btnSendCode = findViewById(R.id.btnSendCode);
        btnVerifyCode = findViewById(R.id.btnVerifyCode);
        layoutOtp = findViewById(R.id.layoutOtp);

        // Toggles
        btnToggleEmail = findViewById(R.id.btnToggleEmail);
        btnTogglePhone = findViewById(R.id.btnTogglePhone);

        // Common
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvError = findViewById(R.id.tvError);
    }

    private void setupListeners() {
        // Toggle logic
        btnToggleEmail.setOnClickListener(v -> showEmailLogin());
        btnTogglePhone.setOnClickListener(v -> showPhoneLogin());

        // Email Action
        btnLogin.setOnClickListener(v -> loginWithEmail());

        // Phone Action
        btnSendCode.setOnClickListener(v -> sendVerificationCode());
        btnVerifyCode.setOnClickListener(v -> verifyCode());

        // Register Link
        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    private void showEmailLogin() {
        layoutEmailLogin.setVisibility(View.VISIBLE);
        layoutPhoneLogin.setVisibility(View.GONE);
        tvError.setVisibility(View.GONE);
        btnToggleEmail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#6200EE")));
        btnTogglePhone.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#757575")));
    }

    private void showPhoneLogin() {
        layoutEmailLogin.setVisibility(View.GONE);
        layoutPhoneLogin.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
        btnTogglePhone.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#6200EE")));
        btnToggleEmail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#757575")));
    }

    private void loginWithEmail() {
        tvError.setVisibility(View.GONE);
        String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email cannot be empty");
            etEmail.requestFocus();
        } else if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password cannot be empty");
            etPassword.requestFocus();
        } else {
            mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    navigateToMain();
                } else {
                    String error = "שגיאה בהתחברות";
                    Exception e = task.getException();
                    if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                        error = "אימייל או סיסמה שגויים";
                    } else if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                        error = "משתמש לא רשום במערכת";
                    } else {
                        error = "אירעה שגיאה: " + (e != null ? e.getLocalizedMessage() : "");
                    }
                    tvError.setText(error);
                    tvError.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void sendVerificationCode() {
        String phoneNumber = etPhone.getText().toString().trim();
        if (TextUtils.isEmpty(phoneNumber)) {
            etPhone.setError("נא להזין מספר טלפון");
            return;
        }

        // טיפול בפורמט ישראלי: אם המספר מתחיל ב-0, נחליף ב-+972
        if (phoneNumber.startsWith("0")) {
            phoneNumber = "+972" + phoneNumber.substring(1);
        } else if (!phoneNumber.startsWith("+")) {
             // אם המשתמש לא הזין + ולא 0, וזה נראה כמו מספר נייד (מתחיל ב-5)
             if (phoneNumber.startsWith("5")) {
                 phoneNumber = "+972" + phoneNumber;
             }
        }

        tvError.setVisibility(View.GONE);
        
        // יצירת בקשת האימות
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(phoneNumber)       // המספר בפורמט בינלאומי (+972...)
                        .setTimeout(60L, TimeUnit.SECONDS) 
                        .setActivity(this)                 
                        .setCallbacks(mCallbacks)          
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        @Override
        public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
            // אימות אוטומטי (קורה לפעמים באנדרואיד)
            Log.d("PhoneAuth", "onVerificationCompleted:" + credential);
            signInWithPhoneAuthCredential(credential);
        }

        @Override
        public void onVerificationFailed(@NonNull FirebaseException e) {
            Log.e("PhoneAuth", "onVerificationFailed", e);
            
            String errorMsg = "שגיאה בשליחת הקוד";
            if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                errorMsg = "מספר הטלפון אינו תקין";
            } else if (e.getMessage() != null && e.getMessage().contains("quota")) {
                errorMsg = "חריגה ממכסת ה-SMS, נסה שוב מאוחר יותר";
            } else {
                errorMsg += ": " + e.getLocalizedMessage();
            }
            
            tvError.setText(errorMsg);
            tvError.setVisibility(View.VISIBLE);
        }

        @Override
        public void onCodeSent(@NonNull String verificationId,
                               @NonNull PhoneAuthProvider.ForceResendingToken token) {
            Log.d("PhoneAuth", "onCodeSent:" + verificationId);
            mVerificationId = verificationId;
            layoutOtp.setVisibility(View.VISIBLE);
            btnVerifyCode.setVisibility(View.VISIBLE);
            btnSendCode.setVisibility(View.GONE);
            Toast.makeText(LoginActivity.this, "הקוד נשלח בהצלחה", Toast.LENGTH_SHORT).show();
        }
    };

    private void verifyCode() {
        String code = etOtp.getText().toString();
        if (TextUtils.isEmpty(code)) {
            etOtp.setError("נא להזין קוד");
            return;
        }
        if (mVerificationId == null) {
            tvError.setText("שגיאה פנימית: לא התקבל מזהה אימות");
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(mVerificationId, code);
        signInWithPhoneAuthCredential(credential);
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        navigateToMain();
                    } else {
                        String error = "קוד שגוי או פג תוקף";
                         if (task.getException() instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                            error = "קוד האימות שהוזן שגוי";
                        }
                        tvError.setText(error);
                        tvError.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void navigateToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
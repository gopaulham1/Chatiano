package com.example.chatabroad;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.design.widget.TextInputLayout;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.SwitchCompat;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.mukesh.countrypicker.Country;
import com.mukesh.countrypicker.CountryPicker;
import com.mukesh.countrypicker.OnCountryPickerListener;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

public class NewPhoneLoginActivity extends AppCompatActivity implements OnCountryPickerListener  {

    private Button sig_ver_log_btn;
    private PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks;
    private String mVerificationId;
    private FirebaseAuth mAuth;
    private TextInputLayout textInputName, textInputMobile,textInputEmail, textInputVerification;
    private ProgressDialog loadingBar;
    private TextView titleTextView,loginTextView, countryTextView;
    private SwitchCompat switchCompat;
    private CountryPicker countryPicker;
    private int whatsTheTitle = 7, onBackPressedInt;
    private final HashMap<String, String> transferToSettings = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_phone_login);

        initializeStuff();
        setAllOnClickListeners();
        whatToShow();

    }

    @Override
    public void onBackPressed() {
        if (onBackPressedInt == 0) {
            titleTextView.setText("Register");
        } else {
            titleTextView.setText("Login");
        }
        whatToShow();
    }

    private boolean validateName() {
        if (textInputName.getEditText().getText().toString().trim().isEmpty()) {
            textInputName.setError("Field can't be empty");
            return true;
        } else if (textInputName.getEditText().getText().toString().trim().length() > 15) {
            textInputName.setError("Name is too long");
            return true;
        } else {
            textInputName.setError(null);
            return false;
        }
    }

    private boolean validateCountry() {
        if (countryTextView.getText().toString().equals("Choose Country")) {
            countryTextView.setTextColor(Color.RED);
            return true;
        } else {
            countryTextView.setTextColor(Color.BLACK);
            return false;
        }
    }

    private boolean validateEmail() {
        if (textInputEmail.getEditText().getText().toString().isEmpty()) {
            textInputEmail.setError("Field can't be empty");
            return true;
        } else {
            textInputEmail.setError(null);
            return false;
        }
    }

    private boolean validateNumber() {
        if (textInputMobile.getEditText().getText().toString().isEmpty()) {
            textInputMobile.setError("Field can't be empty");
            return true;
        } else if (textInputMobile.getEditText().getText().toString().trim().length() > 15) {
            textInputMobile.setError("Phone Number is too long");
            return true;
        } else if (textInputMobile.getEditText().getText().toString().trim().length() < 7) {
            textInputMobile.setError("Phone Number is too short");
            return true;
        } else if (textInputMobile.getEditText().getText().toString().trim().charAt(0) != '+') {
            textInputMobile.setError("Please add area code");
            return true;
        } else {
            textInputMobile.setError(null);
            return false;
        }
    }

    private void whatToShow() {
        if (titleTextView.getText().equals("Register")) {
            whatsTheTitle = 0;
            textInputName.setVisibility(View.VISIBLE);
            textInputMobile.setVisibility(View.VISIBLE);
            textInputEmail.setVisibility(View.VISIBLE);
            countryTextView.setVisibility(View.VISIBLE);
            textInputVerification.setVisibility(View.GONE);
            switchCompat.setVisibility(View.VISIBLE);
            loginTextView.setVisibility(View.VISIBLE);
            loginTextView.setText("Already have an account? Login");
            sig_ver_log_btn.setText("Sign Up");
        } else if (titleTextView.getText().equals("Login")) {
            whatsTheTitle = 1;
            textInputName.setVisibility(View.GONE);
            textInputMobile.setVisibility(View.VISIBLE);
            textInputEmail.setVisibility(View.GONE);
            countryTextView.setVisibility(View.VISIBLE);
            textInputVerification.setVisibility(View.GONE);
            switchCompat.setVisibility(View.GONE);
            loginTextView.setVisibility(View.VISIBLE);
            loginTextView.setText("Don't have an Account? Sign Up");
            sig_ver_log_btn.setText("Login");
        } else {
            whatsTheTitle = 2;
            textInputName.setVisibility(View.GONE);
            textInputMobile.setVisibility(View.GONE);
            textInputEmail.setVisibility(View.GONE);
            switchCompat.setVisibility(View.GONE);
            countryTextView.setVisibility(View.GONE);
            textInputVerification.setVisibility(View.VISIBLE);
            loginTextView.setVisibility(View.GONE);
            sig_ver_log_btn.setText("Verify Code");
        }
    }

    private void initializeStuff() {
        mAuth = FirebaseAuth.getInstance();
        sig_ver_log_btn = findViewById(R.id.sig_ver_log_btn);
        titleTextView = findViewById(R.id.titleTextVIew);
        loginTextView = findViewById(R.id.loginTextView);
        loadingBar = new ProgressDialog(this);
        countryPicker = new CountryPicker.Builder().with(this).listener(this).build();
        countryTextView = findViewById(R.id.countryTextView);
        textInputName = findViewById(R.id.textInputName);
        switchCompat = findViewById(R.id.switchInLogin);
        textInputMobile = findViewById(R.id.textInputMobile);
        textInputEmail = findViewById(R.id.textInputEmail);
        textInputVerification = findViewById(R.id.textInputVerification);
    }

    private void setAllOnClickListeners() {
        loginTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (whatsTheTitle == 0) {
                    titleTextView.setText("Login");
                } else if (whatsTheTitle == 1){
                    titleTextView.setText("Register");
                }
                whatToShow();
            }
        });

        countryTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                countryPicker.showDialog(getSupportFragmentManager());
            }
        });

        sig_ver_log_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (whatsTheTitle != 2) {
                    if (whatsTheTitle == 0) {
                        if (validateCountry() | validateEmail() | validateName() | validateNumber()) {
                            System.out.println("---------------------------NOT SIGNING UP NO ONE FAM---------------------------");
                        } else {
                            transferToSettings.put("country", countryTextView.getText().toString());
                            transferToSettings.put("email", textInputEmail.getEditText().getText().toString());
                            transferToSettings.put("name", textInputName.getEditText().getText().toString());
                            transferToSettings.put("phone",textInputMobile.getEditText().getText().toString());
                            signInOrLogin();
                            System.out.println("---------------------------SIGN UP SHWIGGY CALLED YAYY---------------------------");
                        }
                    } else {
                        if (!validateNumber())
                            signInOrLogin();
                        System.out.println("---------------------------LOG UP SHWIGGY CALLED YAYY---------------------------");
                    }
                } else {

                    String verificationCode = textInputVerification.getEditText().getText().toString();
                    if (TextUtils.isEmpty(verificationCode)) {
                        Toast.makeText(NewPhoneLoginActivity.this,"Please Enter Verification Code",Toast.LENGTH_SHORT).show();
                    } else {
                        loadingBar.setTitle("Code Verification");
                        loadingBar.setMessage("Please Wait While We Verify Your Code");
                        loadingBar.setCanceledOnTouchOutside(false);
                        loadingBar.show();

                        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(mVerificationId, verificationCode);
                        signInWithPhoneAuthCredential(credential);
                    }
                }
            }
        });

        callbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            @Override
            public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
                signInWithPhoneAuthCredential(phoneAuthCredential);
            }

            @Override
            public void onVerificationFailed(FirebaseException e) {
                Toast.makeText(NewPhoneLoginActivity.this,"Invalid Phone Number", Toast.LENGTH_SHORT).show();

                loadingBar.dismiss();

            }


            public void onCodeSent(String verificationId, PhoneAuthProvider.ForceResendingToken token) {
                Toast.makeText(NewPhoneLoginActivity.this,"Code has been sent", Toast.LENGTH_SHORT).show();
                mVerificationId = verificationId;
                loadingBar.dismiss();
            }

        };
    }

    private void signInOrLogin() {

        String phoneNumber = textInputMobile.getEditText().getText().toString();

        if (TextUtils.isEmpty(phoneNumber)) {
            Toast.makeText(NewPhoneLoginActivity.this,"Phone Number Is Required",Toast.LENGTH_LONG).show();
        } else {
            loadingBar.setTitle("Phone Verification");
            loadingBar.setMessage("Please Wait While We Authenticate Your Code");
            loadingBar.setCanceledOnTouchOutside(false);
            loadingBar.show();

            PhoneAuthProvider.getInstance().verifyPhoneNumber(phoneNumber, 60, TimeUnit.SECONDS, NewPhoneLoginActivity.this, callbacks);
            onBackPressedInt = whatsTheTitle;
            titleTextView.setText("Verify Number");
            whatToShow();
        }
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            loadingBar.dismiss();
                            Toast.makeText(NewPhoneLoginActivity.this,"Login Successful",Toast.LENGTH_SHORT).show();
                            sendUserToMainActivity();
                        } else {
                            String message = String.valueOf(task.getException());
                            Toast.makeText(NewPhoneLoginActivity.this,message,Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void sendUserToMainActivity() {
        if (transferToSettings.isEmpty()) {
            Intent mainIntent = new Intent(NewPhoneLoginActivity.this, SplashActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(mainIntent);
            finish();
        } else {
            Intent mainIntent = new Intent(NewPhoneLoginActivity.this, MainActivity.class);
            if (switchCompat.isChecked()) {
                mainIntent.putExtra("gender","m");
            } else {
                mainIntent.putExtra("gender","f");
            }
            mainIntent.putExtra("country",transferToSettings.get("country"));
            mainIntent.putExtra("name",transferToSettings.get("name"));
            mainIntent.putExtra("email",transferToSettings.get("email"));
            mainIntent.putExtra("signedUp",(byte) 1);
            mainIntent.putExtra("phone",transferToSettings.get("phone"));
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(mainIntent);
            finish();
        }
    }

    @Override
    public void onSelectCountry(Country country) {
        countryTextView.setText(country.getName());
        textInputMobile.setHintEnabled(false);
        textInputMobile.getEditText().setText(country.getDialCode());
    }
}
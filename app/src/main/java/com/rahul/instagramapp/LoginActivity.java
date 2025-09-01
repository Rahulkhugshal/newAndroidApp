package com.rahul.instagramapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.app.AlertDialog;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import android.support.v7.app.AppCompatActivity;

import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_GOOGLE_SIGN_IN = 9001;
    private static final String tag = "LoginActiivity";
    private GoogleSignInAccount googleClient;
    private GoogleApiClient googleApiClient;
    private CallbackManager callbackManager;
    private FirebaseAuth auth;
    private ProgressBar progressBar;
    EditText emailField, passwordField;
    Button loginButton;
    TextView goToSignUp, forgotPassword;
    LoginButton loginWithFacebook;
    SignInButton btnGoogle;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // ✅ If user is already logged in, skip LoginActivity
        if (auth.getCurrentUser() != null) {
            goToMainActivity();
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        goToSignUp = findViewById(R.id.goToSignUp);
        forgotPassword = findViewById(R.id.forgotPassword);
        loginWithFacebook = findViewById(R.id.loginWithFacebook);

        btnGoogle = findViewById(R.id.btnGoogle);
        btnGoogle.setSize(SignInButton.SIZE_WIDE);
        callbackManager = CallbackManager.Factory.create();
        progressBar = findViewById(R.id.progressBar);

//        Google Login business logic

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                    .requestIdToken(getString(R.string.default_web_client_id))
                                    .requestEmail()
                                    .build();
        googleApiClient = new GoogleApiClient.Builder(this)
                                                .enableAutoManage(this,new GoogleApiClient.OnConnectionFailedListener(){
                                           @Override public void onConnectionFailed(ConnectionResult connectionResult){
                                               Toast.makeText(LoginActivity.this,"Google play services error",Toast.LENGTH_SHORT).show();
                                           }})
                                            .addApi(Auth.GOOGLE_SIGN_IN_API,gso)
                                            .build();

        btnGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                signInWithGoogle();
            }
        });
        // Facebook login
        loginWithFacebook.setReadPermissions("email", "public_profile");
        loginWithFacebook.registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                handleFacebookAccessToken(loginResult.getAccessToken());
            }

            @Override
            public void onCancel() {
                Toast.makeText(LoginActivity.this, "Facebook login cancelled", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Toast.makeText(LoginActivity.this, "Facebook login error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Go to Sign Up
        goToSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });



        // Email/Password Login
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = emailField.getText().toString().trim();
                String password = passwordField.getText().toString().trim();

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    Toast.makeText(LoginActivity.this, "Please enter your email and password", Toast.LENGTH_SHORT).show();
                } else {
                    showLoading(true);
                    auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    showLoading(false);
                                    if (task.isSuccessful()) {
                                        goToMainActivity();
                                    } else {
                                        Toast.makeText(LoginActivity.this,
                                                "Authentication failed: " + task.getException().getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                }
            }
        });

        // Forgot Password
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final EditText resetMail = new EditText(v.getContext());
                AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(v.getContext());
                passwordResetDialog.setTitle("Reset Password?");
                passwordResetDialog.setMessage("Enter your email to receive reset link:");
                passwordResetDialog.setView(resetMail);

                passwordResetDialog.setPositiveButton("Send", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String mail = resetMail.getText().toString().trim();
                        if (TextUtils.isEmpty(mail)) {
                            Toast.makeText(LoginActivity.this, "Email is required", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        FirebaseAuth.getInstance().sendPasswordResetEmail(mail)
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            Toast.makeText(LoginActivity.this, "Reset link sent to your email", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(LoginActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                    }
                });

                passwordResetDialog.setNegativeButton("Cancel", null);
                passwordResetDialog.create().show();
            }
        });
    }

    // progress bar helper method
    private void showLoading(boolean show){
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void signInWithGoogle(){
        Intent signInIntent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
        startActivityForResult(signInIntent,RC_GOOGLE_SIGN_IN);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Facebook callback
        callbackManager.onActivityResult(requestCode, resultCode, data);

        // Google callback
        if (requestCode == RC_GOOGLE_SIGN_IN) {
            GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
            if (result.isSuccess()) {
                GoogleSignInAccount account = result.getSignInAccount();
                if (account != null) {
                    firebaseAuthWithGoogle(account.getIdToken());
                }
            } else {
                Toast.makeText(this, "Google sign-in failed", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void firebaseAuthWithGoogle(String idToken){
        showLoading(true);
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken,null);
            auth.signInWithCredential(credential)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            showLoading(false);
                            if(task.isSuccessful()){
                                FirebaseUser user = auth.getCurrentUser();
                                if(user !=null){
//                                    save user's detail to firestore
                                    saveUserToFirestore(user);
                                }else {
                                    Toast.makeText(LoginActivity.this,"No user after sign-in",Toast.LENGTH_SHORT).show();
                                }
                            }else {
                                Exception e = task.getException();
                                Log.e(tag,"Firebase auth with google failed",e);
                                Toast.makeText(LoginActivity.this,"Auth failed "+ (e !=null ? e.getMessage() :""),Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }

    private void handleFacebookAccessToken(AccessToken token) {
        showLoading(true);
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        showLoading(false);
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                // save user's detail to firestore

                                saveUserToFirestore(user);
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, "Facebook login failed: " +
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void saveUserToFirestore(final FirebaseUser user) {
        final FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (user == null || user.getEmail() == null) {
            Toast.makeText(LoginActivity.this,
                    "Invalid user or email missing",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        final String email = user.getEmail();

        // 🔹 Always use UID as unique key
        final DocumentReference userRef = db.collection("users").document(user.getUid());

        userRef.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("uid", user.getUid());
                        userData.put("name", user.getDisplayName());
                        userData.put("email", email);

                        // Keep existing profileUrl if already set
                        if (documentSnapshot.exists() && documentSnapshot.contains("profileUrl")) {
                            userData.put("profileUrl", documentSnapshot.getString("profileUrl"));
                        } else {
                            userData.put("profileUrl",
                                    user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : null);
                        }

                        userRef.set(userData, SetOptions.merge())
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        goToMainActivity();
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(LoginActivity.this,
                                                "Failed to save user: " + e.getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(LoginActivity.this,
                                "Failed to fetch user: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private void goToMainActivity(){
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // ✅ Prevent going back to Login
        startActivity(intent);
        finish();
    }


}
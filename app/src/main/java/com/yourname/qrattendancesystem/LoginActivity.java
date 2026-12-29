package com.yourname.qrattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class LoginActivity extends AppCompatActivity {
    private Button btnLogin;
    private EditText etEmail;
    private EditText etPassword;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private TextView tvRegister;
    private TextView tvTitle;
    private String userType;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.userType = getIntent().getStringExtra("userType");
        this.tvTitle = (TextView) findViewById(R.id.tvTitle);
        this.etEmail = (EditText) findViewById(R.id.etEmail);
        this.etPassword = (EditText) findViewById(R.id.etPassword);
        this.btnLogin = (Button) findViewById(R.id.btnLogin);
        this.tvRegister = (TextView) findViewById(R.id.tvRegister);
        this.tvTitle.setText(this.userType.substring(0, 1).toUpperCase() + this.userType.substring(1) + " Login");
        this.btnLogin.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.LoginActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7121lambda$onCreate$0$comyournameqrattendancesystemLoginActivity(view);
            }
        });
        this.tvRegister.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.LoginActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7122lambda$onCreate$1$comyournameqrattendancesystemLoginActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-yourname-qrattendancesystem-LoginActivity, reason: not valid java name */
    /* synthetic */ void m7121lambda$onCreate$0$comyournameqrattendancesystemLoginActivity(View v) {
        loginUser();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-yourname-qrattendancesystem-LoginActivity, reason: not valid java name */
    /* synthetic */ void m7122lambda$onCreate$1$comyournameqrattendancesystemLoginActivity(View v) {
        Intent intent = new Intent(this, (Class<?>) RegisterActivity.class);
        intent.putExtra("userType", this.userType);
        startActivity(intent);
    }

    private void loginUser() {
        String email = this.etEmail.getText().toString().trim();
        String password = this.etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter email", 0).show();
        } else if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter password", 0).show();
        } else {
            this.mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.LoginActivity$$ExternalSyntheticLambda0
                @Override // com.google.android.gms.tasks.OnCompleteListener
                public final void onComplete(Task task) {
                    this.f$0.m7120lambda$loginUser$2$comyournameqrattendancesystemLoginActivity(task);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$loginUser$2$com-yourname-qrattendancesystem-LoginActivity, reason: not valid java name */
    /* synthetic */ void m7120lambda$loginUser$2$comyournameqrattendancesystemLoginActivity(Task task) {
        if (task.isSuccessful()) {
            String userId = this.mAuth.getCurrentUser().getUid();
            verifyUserType(userId);
        } else {
            Toast.makeText(this, "Login failed: " + task.getException().getMessage(), 0).show();
        }
    }

    private void verifyUserType(String userId) {
        this.mDatabase.child("users").child(userId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.LoginActivity$$ExternalSyntheticLambda3
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7123x3304c4ed(task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$verifyUserType$3$com-yourname-qrattendancesystem-LoginActivity, reason: not valid java name */
    /* synthetic */ void m7123x3304c4ed(Task task) {
        if (task.isSuccessful() && ((DataSnapshot) task.getResult()).exists()) {
            String dbUserType = (String) ((DataSnapshot) task.getResult()).child("userType").getValue(String.class);
            if (this.userType.equals(dbUserType)) {
                navigateToDashboard();
                return;
            } else {
                this.mAuth.signOut();
                Toast.makeText(this, "Please login with correct user type", 0).show();
                return;
            }
        }
        Toast.makeText(this, "User data not found", 0).show();
    }

    private void navigateToDashboard() {
        Intent intent;
        if (this.userType.equals("student")) {
            intent = new Intent(this, (Class<?>) StudentDashboardActivity.class);
        } else {
            intent = new Intent(this, (Class<?>) TeacherDashboardActivity.class);
        }
        intent.setFlags(268468224);
        startActivity(intent);
        finish();
    }
}

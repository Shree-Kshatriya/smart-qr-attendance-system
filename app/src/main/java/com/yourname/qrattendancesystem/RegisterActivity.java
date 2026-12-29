package com.yourname.qrattendancesystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.yourname.qrattendancesystem.models.User;

/* JADX INFO: loaded from: classes3.dex */
public class RegisterActivity extends AppCompatActivity {
    private Button btnRegister;
    private EditText etEmail;
    private EditText etName;
    private EditText etPassword;
    private EditText etRollNo;
    private EditText etSubject;
    private LinearLayout layoutStudent;
    private LinearLayout layoutTeacher;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String userType;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.userType = getIntent().getStringExtra("userType");
        this.etName = (EditText) findViewById(R.id.etName);
        this.etEmail = (EditText) findViewById(R.id.etEmail);
        this.etPassword = (EditText) findViewById(R.id.etPassword);
        this.etRollNo = (EditText) findViewById(R.id.etRollNo);
        this.etSubject = (EditText) findViewById(R.id.etSubject);
        this.btnRegister = (Button) findViewById(R.id.btnRegister);
        this.layoutStudent = (LinearLayout) findViewById(R.id.layoutStudent);
        this.layoutTeacher = (LinearLayout) findViewById(R.id.layoutTeacher);
        if (this.userType.equals("student")) {
            this.layoutStudent.setVisibility(0);
            this.layoutTeacher.setVisibility(8);
        } else {
            this.layoutStudent.setVisibility(8);
            this.layoutTeacher.setVisibility(0);
        }
        this.btnRegister.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.RegisterActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7133xa3c6f1a3(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-yourname-qrattendancesystem-RegisterActivity, reason: not valid java name */
    /* synthetic */ void m7133xa3c6f1a3(View v) {
        registerUser();
    }

    private void registerUser() {
        final String name = this.etName.getText().toString().trim();
        final String email = this.etEmail.getText().toString().trim();
        String password = this.etPassword.getText().toString().trim();
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", 0).show();
            return;
        }
        String rollNo = this.userType.equals("student") ? this.etRollNo.getText().toString().trim() : "";
        final String subject = this.userType.equals("teacher") ? this.etSubject.getText().toString().trim() : "";
        if (this.userType.equals("student") && rollNo.isEmpty()) {
            Toast.makeText(this, "Please enter roll number", 0).show();
        } else if (this.userType.equals("teacher") && subject.isEmpty()) {
            Toast.makeText(this, "Please enter subject", 0).show();
        } else {
            final String rollNo2 = rollNo;
            this.mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.RegisterActivity$$ExternalSyntheticLambda2
                @Override // com.google.android.gms.tasks.OnCompleteListener
                public final void onComplete(Task task) {
                    this.f$0.m7135xfcb0142e(name, email, rollNo2, subject, task);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$registerUser$2$com-yourname-qrattendancesystem-RegisterActivity, reason: not valid java name */
    /* synthetic */ void m7135xfcb0142e(String name, String email, String rollNo, String subject, Task task) {
        if (task.isSuccessful()) {
            String userId = this.mAuth.getCurrentUser().getUid();
            User user = new User(userId, name, email, this.userType, rollNo, subject);
            this.mDatabase.child("users").child(userId).setValue(user).addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.RegisterActivity$$ExternalSyntheticLambda0
                @Override // com.google.android.gms.tasks.OnCompleteListener
                public final void onComplete(Task task2) {
                    this.f$0.m7134xb066e0f(task2);
                }
            });
            return;
        }
        Toast.makeText(this, "Registration Failed: " + task.getException().getMessage(), 0).show();
    }

    /* JADX INFO: renamed from: lambda$registerUser$1$com-yourname-qrattendancesystem-RegisterActivity, reason: not valid java name */
    /* synthetic */ void m7134xb066e0f(Task dbTask) {
        if (dbTask.isSuccessful()) {
            Toast.makeText(this, "Registration Successful", 0).show();
            finish();
        }
    }
}

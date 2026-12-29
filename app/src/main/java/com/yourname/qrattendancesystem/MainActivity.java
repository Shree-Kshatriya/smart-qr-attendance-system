package com.yourname.qrattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class MainActivity extends AppCompatActivity {
    private Button btnStudentLogin;
    private Button btnTeacherLogin;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentUser = this.mAuth.getCurrentUser();
        if (currentUser != null) {
            checkUserTypeAndNavigate(currentUser.getUid());
        } else {
            showLoginScreen();
        }
    }

    private void showLoginScreen() {
        setContentView(R.layout.activity_main);
        this.btnStudentLogin = (Button) findViewById(R.id.btnStudentLogin);
        this.btnTeacherLogin = (Button) findViewById(R.id.btnTeacherLogin);
        this.btnStudentLogin.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.MainActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7125xa961f5b6(view);
            }
        });
        this.btnTeacherLogin.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7126x62d98355(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$showLoginScreen$0$com-yourname-qrattendancesystem-MainActivity, reason: not valid java name */
    /* synthetic */ void m7125xa961f5b6(View v) {
        Intent intent = new Intent(this, (Class<?>) LoginActivity.class);
        intent.putExtra("userType", "student");
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$showLoginScreen$1$com-yourname-qrattendancesystem-MainActivity, reason: not valid java name */
    /* synthetic */ void m7126x62d98355(View v) {
        Intent intent = new Intent(this, (Class<?>) LoginActivity.class);
        intent.putExtra("userType", "teacher");
        startActivity(intent);
    }

    private void checkUserTypeAndNavigate(String userId) {
        this.mDatabase.child("users").child(userId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.MainActivity$$ExternalSyntheticLambda2
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7124x3238fcd7(task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$checkUserTypeAndNavigate$2$com-yourname-qrattendancesystem-MainActivity, reason: not valid java name */
    /* synthetic */ void m7124x3238fcd7(Task task) {
        Intent intent;
        if (task.isSuccessful() && ((DataSnapshot) task.getResult()).exists()) {
            String userType = (String) ((DataSnapshot) task.getResult()).child("userType").getValue(String.class);
            if ("student".equals(userType)) {
                intent = new Intent(this, (Class<?>) StudentDashboardActivity.class);
            } else if ("teacher".equals(userType)) {
                intent = new Intent(this, (Class<?>) TeacherDashboardActivity.class);
            } else {
                showLoginScreen();
                return;
            }
            startActivity(intent);
            finish();
            return;
        }
        showLoginScreen();
    }
}

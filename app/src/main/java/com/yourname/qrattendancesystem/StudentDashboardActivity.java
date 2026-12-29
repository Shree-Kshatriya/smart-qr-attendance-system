package com.yourname.qrattendancesystem;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.autofill.HintConstants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class StudentDashboardActivity extends AppCompatActivity {
    private Button btnLogout;
    private Button btnScanQR;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String rollNo;
    private String studentId;
    private String studentName;
    private TextView tvRollNo;
    private TextView tvStudentName;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        if (this.mAuth.getCurrentUser() != null) {
            this.studentId = this.mAuth.getCurrentUser().getUid();
            this.tvStudentName = (TextView) findViewById(R.id.tvStudentName);
            this.tvRollNo = (TextView) findViewById(R.id.tvRollNo);
            this.btnScanQR = (Button) findViewById(R.id.btnScanQR);
            this.btnLogout = (Button) findViewById(R.id.btnLogout);
            loadStudentData();
            this.btnScanQR.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.StudentDashboardActivity$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m7137xb230e699(view);
                }
            });
            this.btnLogout.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.StudentDashboardActivity$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m7138x3f1dfdb8(view);
                }
            });
            return;
        }
        startActivity(new Intent(this, (Class<?>) MainActivity.class));
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-yourname-qrattendancesystem-StudentDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7137xb230e699(View v) {
        if (this.studentName != null && this.rollNo != null) {
            Intent intent = new Intent(this, (Class<?>) QRScannerActivity.class);
            intent.putExtra("studentName", this.studentName);
            intent.putExtra("rollNo", this.rollNo);
            startActivity(intent);
            return;
        }
        Toast.makeText(this, "Loading student data, please wait...", 0).show();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-yourname-qrattendancesystem-StudentDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7138x3f1dfdb8(View v) {
        this.mAuth.signOut();
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.setFlags(268468224);
        startActivity(intent);
        finish();
    }

    private void loadStudentData() {
        this.mDatabase.child("users").child(this.studentId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.StudentDashboardActivity$$ExternalSyntheticLambda2
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7136x671fa9ad(task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadStudentData$2$com-yourname-qrattendancesystem-StudentDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7136x671fa9ad(Task task) {
        if (task.isSuccessful() && task.getResult() != null) {
            DataSnapshot snapshot = (DataSnapshot) task.getResult();
            Log.d("StudentDashboard", "Snapshot exists: " + snapshot.exists());
            Log.d("StudentDashboard", "Data: " + snapshot.getValue());
            this.studentName = (String) snapshot.child(HintConstants.AUTOFILL_HINT_NAME).getValue(String.class);
            this.rollNo = (String) snapshot.child("rollNo").getValue(String.class);
            if (this.studentName != null && this.rollNo != null) {
                this.tvStudentName.setText("Name: " + this.studentName);
                this.tvRollNo.setText("Roll No: " + this.rollNo);
                return;
            } else {
                Toast.makeText(this, "Student data not found", 0).show();
                return;
            }
        }
        Toast.makeText(this, "Failed to load data: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"), 1).show();
    }
}

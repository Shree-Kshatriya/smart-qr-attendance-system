package com.yourname.qrattendancesystem;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.autofill.HintConstants;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.core.ServerValues;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/* JADX INFO: loaded from: classes3.dex */
public class TeacherDashboardActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CODE = 100;
    private Button btnExportCSV;
    private Button btnLogout;
    private CountDownTimer countDownTimer;
    private String currentQRData;
    private ImageView ivQRCode;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String subject;
    private String teacherId;
    private String teacherName;
    private TextView tvSubject;
    private TextView tvTeacherName;
    private TextView tvTimer;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.teacherId = this.mAuth.getCurrentUser().getUid();
        this.ivQRCode = (ImageView) findViewById(R.id.ivQRCode);
        this.tvTimer = (TextView) findViewById(R.id.tvTimer);
        this.tvTeacherName = (TextView) findViewById(R.id.tvTeacherName);
        this.tvSubject = (TextView) findViewById(R.id.tvSubject);
        this.btnExportCSV = (Button) findViewById(R.id.btnExportCSV);
        this.btnLogout = (Button) findViewById(R.id.btnLogout);
        loadTeacherData();
        requestPermissions();
        this.btnExportCSV.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.TeacherDashboardActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7143xb9033fd2(view);
            }
        });
        this.btnLogout.setOnClickListener(new View.OnClickListener() { // from class: com.yourname.qrattendancesystem.TeacherDashboardActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m7144x45f056f1(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-yourname-qrattendancesystem-TeacherDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7143xb9033fd2(View v) {
        exportAttendanceToCSV();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-yourname-qrattendancesystem-TeacherDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7144x45f056f1(View v) {
        logout();
    }

    private void loadTeacherData() {
        this.mDatabase.child("users").child(this.teacherId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.TeacherDashboardActivity$$ExternalSyntheticLambda0
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7142xf4c3205f(task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadTeacherData$2$com-yourname-qrattendancesystem-TeacherDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7142xf4c3205f(Task task) {
        if (task.isSuccessful()) {
            DataSnapshot snapshot = (DataSnapshot) task.getResult();
            this.teacherName = (String) snapshot.child(HintConstants.AUTOFILL_HINT_NAME).getValue(String.class);
            this.subject = (String) snapshot.child("subject").getValue(String.class);
            this.tvTeacherName.setText("Teacher: " + this.teacherName);
            this.tvSubject.setText("Subject: " + this.subject);
            startQRGeneration();
        }
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.yourname.qrattendancesystem.TeacherDashboardActivity$1] */
    private void startQRGeneration() {
        generateNewQRCode();
        this.countDownTimer = new CountDownTimer(10000L, 1000L) { // from class: com.yourname.qrattendancesystem.TeacherDashboardActivity.1
            @Override // android.os.CountDownTimer
            public void onTick(long millisUntilFinished) {
                TeacherDashboardActivity.this.tvTimer.setText("QR refreshes in: " + (millisUntilFinished / 1000) + "s");
            }

            @Override // android.os.CountDownTimer
            public void onFinish() {
                TeacherDashboardActivity.this.generateNewQRCode();
                start();
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void generateNewQRCode() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uniqueId = UUID.randomUUID().toString();
        this.currentQRData = this.teacherId + "|" + this.subject + "|" + timestamp + "|" + uniqueId;
        this.mDatabase.child("active_qr_codes").child(this.teacherId).setValue(this.currentQRData);
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix matrix = writer.encode(this.currentQRData, BarcodeFormat.QR_CODE, 500, 500);
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.createBitmap(matrix);
            this.ivQRCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            Toast.makeText(this, "Error generating QR", 0).show();
        }
    }

    private void requestPermissions() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.READ_EXTERNAL_STORAGE"}, 100);
        }
    }

    private void exportAttendanceToCSV() {
        final String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Toast.makeText(this, "Exporting attendance...", 0).show();
        this.mDatabase.child("attendance").orderByChild("teacherId").equalTo(this.teacherId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.TeacherDashboardActivity$$ExternalSyntheticLambda3
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7141xbb111cd6(currentDate, task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$exportAttendanceToCSV$3$com-yourname-qrattendancesystem-TeacherDashboardActivity, reason: not valid java name */
    /* synthetic */ void m7141xbb111cd6(String currentDate, Task task) {
        if (task.isSuccessful()) {
            DataSnapshot result = (DataSnapshot) task.getResult();
            if (!result.exists() || result.getChildrenCount() == 0) {
                Toast.makeText(this, "No attendance data found to export", 1).show();
                Log.e("TeacherDashboard", "No attendance data");
                return;
            }
            List<String> csvLines = new ArrayList<>();
            csvLines.add("Roll No,Student Name,Subject,Date,Timestamp");
            for (DataSnapshot snapshot : result.getChildren()) {
                String rollNo = (String) snapshot.child("studentRollNo").getValue(String.class);
                String name = (String) snapshot.child("studentName").getValue(String.class);
                String subj = (String) snapshot.child("subject").getValue(String.class);
                String date = (String) snapshot.child("date").getValue(String.class);
                String time = (String) snapshot.child(ServerValues.NAME_OP_TIMESTAMP).getValue(String.class);
                csvLines.add(rollNo + "," + name + "," + subj + "," + date + "," + time);
            }
            Log.d("TeacherDashboard", "CSV Lines: " + csvLines.size());
            saveCSVFile(csvLines, currentDate);
            return;
        }
        Toast.makeText(this, "Failed to fetch data: " + task.getException().getMessage(), 1).show();
        Log.e("TeacherDashboard", "Export failed", task.getException());
    }

    private void saveCSVFile(List<String> csvLines, String date) {
        try {
            if (!Environment.getExternalStorageState().equals("mounted")) {
                Toast.makeText(this, "External storage not available", 0).show();
                return;
            }
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            String fileName = "Attendance_" + this.subject + "_" + date + ".csv";
            File file = new File(downloadsDir, fileName);
            Log.d("TeacherDashboard", "Saving to: " + file.getAbsolutePath());
            FileWriter writer = new FileWriter(file);
            for (String line : csvLines) {
                writer.append((CharSequence) line).append((CharSequence) "\n");
            }
            writer.close();
            Toast.makeText(this, "CSV exported to Downloads: " + fileName, 1).show();
            Log.d("TeacherDashboard", "CSV saved successfully");
            shareCSVFile(file);
        } catch (Exception e) {
            Toast.makeText(this, "Error exporting CSV: " + e.getMessage(), 1).show();
            Log.e("TeacherDashboard", "CSV export error", e);
            e.printStackTrace();
        }
    }

    private void shareCSVFile(File file) {
        try {
            Intent shareIntent = new Intent("android.intent.action.SEND");
            shareIntent.setType("text/csv");
            shareIntent.putExtra("android.intent.extra.SUBJECT", "Attendance Report - " + this.subject);
            shareIntent.putExtra("android.intent.extra.STREAM", FileProvider.getUriForFile(this, "com.yourname.qrattendancesystem.fileprovider", file));
            shareIntent.addFlags(1);
            startActivity(Intent.createChooser(shareIntent, "Share Attendance CSV"));
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing file: " + e.getMessage(), 0).show();
            Log.e("TeacherDashboard", "Share error", e);
        }
    }

    private void logout() {
        if (this.countDownTimer != null) {
            this.countDownTimer.cancel();
        }
        this.mAuth.signOut();
        startActivity(new Intent(this, (Class<?>) MainActivity.class));
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.countDownTimer != null) {
            this.countDownTimer.cancel();
        }
    }
}

package com.yourname.qrattendancesystem;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.yourname.qrattendancesystem.models.Attendance;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class QRScannerActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_CODE = 100;
    private DecoratedBarcodeView barcodeView;
    private DatabaseReference mDatabase;
    private String rollNo;
    private String studentName;
    private boolean isScanning = true;
    private BarcodeCallback callback = new BarcodeCallback() { // from class: com.yourname.qrattendancesystem.QRScannerActivity.1
        @Override // com.journeyapps.barcodescanner.BarcodeCallback
        public void barcodeResult(BarcodeResult result) {
            if (result != null && QRScannerActivity.this.isScanning) {
                QRScannerActivity.this.isScanning = false;
                QRScannerActivity.this.barcodeView.pause();
                String qrData = result.getText();
                QRScannerActivity.this.validateAndMarkAttendance(qrData);
            }
        }

        @Override // com.journeyapps.barcodescanner.BarcodeCallback
        public void possibleResultPoints(List<ResultPoint> resultPoints) {
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.studentName = getIntent().getStringExtra("studentName");
        this.rollNo = getIntent().getStringExtra("rollNo");
        this.barcodeView = (DecoratedBarcodeView) findViewById(R.id.barcode_scanner);
        checkCameraPermission();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.CAMERA") == 0) {
            initializeScanner();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.CAMERA"}, 100);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == 0) {
                initializeScanner();
            } else {
                Toast.makeText(this, "Camera permission denied. Cannot scan QR code.", 1).show();
                finish();
            }
        }
    }

    private void initializeScanner() {
        this.barcodeView.decodeContinuous(this.callback);
        this.barcodeView.resume();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void validateAndMarkAttendance(final String qrData) {
        try {
            String[] parts = qrData.split("\\|");
            if (parts.length != 4) {
                Toast.makeText(this, "Invalid QR Code format", 0).show();
                finish();
                return;
            }
            final String teacherId = parts[0];
            final String subject = parts[1];
            long qrTimestamp = Long.parseLong(parts[2]);
            long currentTime = System.currentTimeMillis();
            if (currentTime - qrTimestamp > 10000) {
                Toast.makeText(this, "QR Code expired. Please scan a fresh code.", 0).show();
                finish();
            } else {
                this.mDatabase.child("active_qr_codes").child(teacherId).get().addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.QRScannerActivity$$ExternalSyntheticLambda0
                    @Override // com.google.android.gms.tasks.OnCompleteListener
                    public final void onComplete(Task task) {
                        this.f$0.m7132x15d52f7d(qrData, teacherId, subject, task);
                    }
                });
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error scanning QR code: " + e.getMessage(), 0).show();
            finish();
        }
    }

    /* JADX INFO: renamed from: lambda$validateAndMarkAttendance$0$com-yourname-qrattendancesystem-QRScannerActivity, reason: not valid java name */
    /* synthetic */ void m7132x15d52f7d(String qrData, String teacherId, String subject, Task task) {
        if (task.isSuccessful() && ((DataSnapshot) task.getResult()).getValue() != null) {
            String activeQR = (String) ((DataSnapshot) task.getResult()).getValue(String.class);
            if (qrData.equals(activeQR)) {
                markAttendance(teacherId, subject);
                return;
            } else {
                Toast.makeText(this, "QR Code is no longer valid", 0).show();
                finish();
                return;
            }
        }
        Toast.makeText(this, "Unable to verify QR code", 0).show();
        finish();
    }

    private void markAttendance(String teacherId, final String subject) {
        String attendanceId = this.mDatabase.child("attendance").push().getKey();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        Attendance attendance = new Attendance(attendanceId, this.rollNo, this.studentName, teacherId, subject, currentTime, currentDate);
        this.mDatabase.child("attendance").child(attendanceId).setValue(attendance).addOnCompleteListener(new OnCompleteListener() { // from class: com.yourname.qrattendancesystem.QRScannerActivity$$ExternalSyntheticLambda1
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                this.f$0.m7131x6fe13897(subject, task);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$markAttendance$1$com-yourname-qrattendancesystem-QRScannerActivity, reason: not valid java name */
    /* synthetic */ void m7131x6fe13897(String subject, Task task) {
        if (task.isSuccessful()) {
            Toast.makeText(this, "✓ Attendance marked successfully for " + subject, 1).show();
        } else {
            Toast.makeText(this, "Failed to mark attendance. Please try again.", 0).show();
        }
        finish();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.barcodeView != null) {
            this.barcodeView.resume();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        if (this.barcodeView != null) {
            this.barcodeView.pause();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.barcodeView != null) {
            this.barcodeView.pause();
        }
    }
}

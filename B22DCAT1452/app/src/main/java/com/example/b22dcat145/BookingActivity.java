package com.example.b22dcat145;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Calendar;

public class BookingActivity extends AppCompatActivity {

    private TextView tvBookingTitle;
    private Spinner spShowtimes;
    private EditText etQuantity;
    private Button btnConfirmBooking;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String movieId, movieTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        try {
            db = FirebaseFirestore.getInstance();
            mAuth = FirebaseAuth.getInstance();

            tvBookingTitle = findViewById(R.id.tvBookingTitle);
            spShowtimes = findViewById(R.id.spShowtimes);
            etQuantity = findViewById(R.id.etQuantity);
            btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

            movieId = getIntent().getStringExtra("movie_id");
            movieTitle = getIntent().getStringExtra("movie_title");

            if (movieTitle != null) {
                tvBookingTitle.setText(movieTitle);
            }

            btnConfirmBooking.setOnClickListener(v -> saveTicket());
        } catch (Exception e) {
            Log.e("BookingActivity", "Lỗi khởi tạo: " + e.getMessage());
        }
    }

    private void saveTicket() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = etQuantity.getText().toString().trim();
        if (TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(this, "Vui lòng nhập số lượng", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);
            String userId = mAuth.getCurrentUser().getUid();
            String showtime = spShowtimes.getSelectedItem().toString();
            String ticketId = db.collection("tickets").document().getId();

            Ticket ticket = new Ticket(ticketId, userId, movieId, movieTitle, showtime, quantity);

            btnConfirmBooking.setEnabled(false);

            db.collection("tickets").document(ticketId)
                    .set(ticket)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(BookingActivity.this, "Đặt vé thành công!", Toast.LENGTH_LONG).show();
                        
                        // Push notification reminder (giả lập nhắc nhở sau 10 giây để demo)
                        scheduleMovieReminder(movieTitle, showtime);
                        
                        subscribeToMovieNotification(movieId);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnConfirmBooking.setEnabled(true);
                        Toast.makeText(BookingActivity.this, "Lỗi lưu vé: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Số lượng vé không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleMovieReminder(String title, String showtime) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, MovieReminderReceiver.class);
        intent.putExtra("movie_title", title);
        intent.putExtra("showtime", showtime);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE);

        // Demo: Nhắc nhở sau 10 giây (Trong thực tế sẽ tính toán theo giờ chiếu phim)
        long triggerTime = System.currentTimeMillis() + 10000;
        
        if (alarmManager != null) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            Log.d("Reminder", "Đã hẹn giờ nhắc nhở cho phim: " + title);
        }
    }

    private void subscribeToMovieNotification(String movieId) {
        if (movieId == null) return;
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(movieId)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d("FCM", "Đã đăng ký nhận thông báo cho phim: " + movieId);
                        }
                    });
        } catch (Exception e) {
            Log.e("FCM", "Lỗi đăng ký Topic: " + e.getMessage());
        }
    }
}

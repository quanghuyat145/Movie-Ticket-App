package com.example.b22dcat145;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMovies;
    private MovieAdapter adapter;
    private List<Movie> movieList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ImageView btnHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Hide action bar since we have a custom header
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        mAuth = FirebaseAuth.getInstance();
        
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        rvMovies = findViewById(R.id.rvMovies);
        btnHistory = findViewById(R.id.btnHistory);
        
        rvMovies.setLayoutManager(new LinearLayoutManager(this));

        movieList = new ArrayList<>();
        adapter = new MovieAdapter(movieList, movie -> {
            Intent intent = new Intent(MainActivity.this, BookingActivity.class);
            intent.putExtra("movie_id", movie.getId());
            intent.putExtra("movie_title", movie.getTitle());
            startActivity(intent);
        });
        rvMovies.setAdapter(adapter);

        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, TicketHistoryActivity.class));
        });

        loadMovies();
    }

    private void loadMovies() {
        db.collection("movies")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        movieList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Movie movie = document.toObject(Movie.class);
                            movieList.add(movie);
                        }
                        adapter.notifyDataSetChanged();
                        
                        if (movieList.isEmpty()) {
                             forceResetData();
                        }
                    }
                });
    }

    private void forceResetData() {
        db.collection("movies").get().addOnSuccessListener(queryDocumentSnapshots -> {
            WriteBatch batch = db.batch();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                batch.delete(doc.getReference());
            }
            
            Movie m1 = new Movie("1", "Vùng Đất Linh Hồn", "totoro", "Câu chuyện về cô bé Chihiro lạc vào thế giới phép thuật...");
            Movie m2 = new Movie("2", "Chú Chuột Đầu Bếp", "mouse", "Remy là một chú chuột có ước mơ trở thành đầu bếp tài ba tại Paris...");
            Movie m3 = new Movie("3", "Cuộc Chiến Rồng", "dragon", "Những chiến binh dũng cảm đối mặt với loài rồng cổ xưa...");
            Movie m4 = new Movie("4", "Công Chúa Nhỏ", "loli", "Hành trình tìm lại chính mình của một cô bé đáng yêu...");

            batch.set(db.collection("movies").document("1"), m1);
            batch.set(db.collection("movies").document("2"), m2);
            batch.set(db.collection("movies").document("3"), m3);
            batch.set(db.collection("movies").document("4"), m4);

            batch.commit().addOnSuccessListener(aVoid -> {
                loadMovies();
            });
        });
    }
}

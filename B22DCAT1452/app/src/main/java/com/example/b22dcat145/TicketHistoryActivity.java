package com.example.b22dcat145;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class TicketHistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private List<Ticket> ticketList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lịch sử đặt vé");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        ticketList = new ArrayList<>();
        adapter = new HistoryAdapter(ticketList);
        rvHistory.setAdapter(adapter);

        loadTicketHistory();
    }

    private void loadTicketHistory() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("tickets")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ticketList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Ticket ticket = document.toObject(Ticket.class);
                            ticketList.add(ticket);
                        }
                        adapter.notifyDataSetChanged();
                        if (ticketList.isEmpty()) {
                            Toast.makeText(this, "Bạn chưa có lịch sử đặt vé", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("TicketHistory", "Error getting tickets: ", task.getException());
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private List<Ticket> tickets;

        HistoryAdapter(List<Ticket> tickets) {
            this.tickets = tickets;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Ticket ticket = tickets.get(position);
            holder.tvTitle.setText(ticket.getMovieTitle());
            holder.tvShowtime.setText("Suất chiếu: " + ticket.getShowtime());
            holder.tvQuantity.setText("Số lượng: " + ticket.getQuantity());
        }

        @Override
        public int getItemCount() {
            return tickets.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvShowtime, tvQuantity;

            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvHistoryTitle);
                tvShowtime = itemView.findViewById(R.id.tvHistoryShowtime);
                tvQuantity = itemView.findViewById(R.id.tvHistoryQuantity);
            }
        }
    }
}

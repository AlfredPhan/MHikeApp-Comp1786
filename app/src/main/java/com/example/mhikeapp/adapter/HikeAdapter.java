package com.example.mhikeapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mhikeapp.R;
import com.example.mhikeapp.model.Hike;
import java.util.ArrayList;
import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private Context context;
    private List<Hike> hikeList;
    private OnHikeClickListener listener;

    public interface OnHikeClickListener {
        void onHikeClick(Hike hike);
        void onHikeLongClick(Hike hike);
    }

    public HikeAdapter(Context context) {
        this.context = context;
        this.hikeList = new ArrayList<>();
    }

    public void setOnHikeClickListener(OnHikeClickListener listener) {
        this.listener = listener;
    }

    public void setHikes(List<Hike> hikes) {
        this.hikeList = hikes;
        notifyDataSetChanged();
    }

    public List<Hike> getHikes() {
        return hikeList;
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikeList.get(position);
        holder.bind(hike);
    }

    @Override
    public int getItemCount() {
        return hikeList.size();
    }

    class HikeViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView textViewName;
        private TextView textViewLocation;
        private TextView textViewDate;
        private TextView textViewLength;
        private TextView textViewDifficulty;
        private ImageView imageViewParking;
        private View difficultyIndicator;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewHike);
            textViewName = itemView.findViewById(R.id.textViewHikeName);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewLength = itemView.findViewById(R.id.textViewLength);
            textViewDifficulty = itemView.findViewById(R.id.textViewDifficulty);
            imageViewParking = itemView.findViewById(R.id.imageViewParking);
            difficultyIndicator = itemView.findViewById(R.id.difficultyIndicator);

            // Click listeners
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (listener != null && position != RecyclerView.NO_POSITION) {
                        listener.onHikeClick(hikeList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int position = getAdapterPosition();
                    if (listener != null && position != RecyclerView.NO_POSITION) {
                        listener.onHikeLongClick(hikeList.get(position));
                        return true;
                    }
                    return false;
                }
            });
        }

        public void bind(Hike hike) {
            textViewName.setText(hike.getName());
            textViewLocation.setText(hike.getLocation());
            textViewDate.setText(hike.getDate());
            textViewLength.setText(String.format("%.1f km", hike.getLength()));
            textViewDifficulty.setText(hike.getDifficulty());

            // Parking icon visibility
            imageViewParking.setVisibility(hike.isParkingAvailable() ? View.VISIBLE : View.GONE);

            // Difficulty color indicator
            int color;
            switch (hike.getDifficulty()) {
                case "Easy":
                    color = ContextCompat.getColor(context, R.color.difficulty_easy);
                    break;
                case "Moderate":
                    color = ContextCompat.getColor(context, R.color.difficulty_moderate);
                    break;
                case "Hard":
                    color = ContextCompat.getColor(context, R.color.difficulty_hard);
                    break;
                default:
                    color = ContextCompat.getColor(context, R.color.text_secondary);
                    break;
            }
            difficultyIndicator.setBackgroundColor(color);
        }
    }
}
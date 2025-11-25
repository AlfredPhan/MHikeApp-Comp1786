package com.example.mhikeapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mhikeapp.R;
import com.example.mhikeapp.model.Observation;
import java.util.ArrayList;
import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    private Context context;
    private List<Observation> observationList;
    private OnObservationClickListener listener;

    public interface OnObservationClickListener {
        void onObservationClick(Observation observation);
        void onEditClick(Observation observation);
        void onDeleteClick(Observation observation);
    }

    public ObservationAdapter(Context context) {
        this.context = context;
        this.observationList = new ArrayList<>();
    }

    public void setOnObservationClickListener(OnObservationClickListener listener) {
        this.listener = listener;
    }

    public void setObservations(List<Observation> observations) {
        this.observationList = observations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_observation, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation observation = observationList.get(position);
        holder.bind(observation);
    }

    @Override
    public int getItemCount() {
        return observationList.size();
    }

    class ObservationViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView textViewObservation;
        private TextView textViewTime;
        private TextView textViewComment;
        private ImageButton btnEdit;
        private ImageButton btnDelete;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewObservation);
            textViewObservation = itemView.findViewById(R.id.textViewObservation);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewComment = itemView.findViewById(R.id.textViewComment);
            btnEdit = itemView.findViewById(R.id.btnEditObservation);
            btnDelete = itemView.findViewById(R.id.btnDeleteObservation);

            // Click listeners
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (listener != null && position != RecyclerView.NO_POSITION) {
                        listener.onObservationClick(observationList.get(position));
                    }
                }
            });

            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (listener != null && position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(observationList.get(position));
                    }
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (listener != null && position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(observationList.get(position));
                    }
                }
            });
        }

        public void bind(Observation observation) {
            textViewObservation.setText(observation.getObservation());
            textViewTime.setText(observation.getTime());

            // Show/hide comment
            if (observation.getComment() != null && !observation.getComment().isEmpty()) {
                textViewComment.setVisibility(View.VISIBLE);
                textViewComment.setText(observation.getComment());
            } else {
                textViewComment.setVisibility(View.GONE);
            }
        }
    }
}
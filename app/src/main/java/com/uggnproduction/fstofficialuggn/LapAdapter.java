package com.uggnproduction.fstofficialuggn;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LapAdapter extends RecyclerView.Adapter<LapAdapter.LapViewHolder> {

    private final List<Lap> laps;
    private final Context context;

    public LapAdapter(Context context, List<Lap> laps) {
        this.laps = laps;
        this.context = context;
    }

    @NonNull
    @Override
    public LapViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = new TextView(context);

        int padding = dpToPx(8); // 8dp
        tv.setPadding(padding, padding, padding, padding);

        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18); // 18sp
        tv.setTextColor(Color.WHITE);

        return new LapViewHolder(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull LapViewHolder holder, int position) {
        Lap lap = laps.get(position);
        // Нумерация: сверху вниз (0-й элемент = самый свежий)
        int number = laps.size() - position;
        holder.textView.setText(number + ". " + lap.getTime());
    }

    @Override
    public int getItemCount() {
        return laps.size();
    }

    public static class LapViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public LapViewHolder(@NonNull TextView itemView) {
            super(itemView);
            textView = itemView;
        }
    }

    // Вспомогательный метод для конвертации dp в px
    private int dpToPx(int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }
}

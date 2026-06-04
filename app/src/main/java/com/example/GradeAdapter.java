package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.model.Grade;
import java.util.List;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.ViewHolder> {

    private List<Grade> grades;

    public GradeAdapter(List<Grade> grades) {
        this.grades = grades;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Grade grade = grades.get(position);
        holder.courseName.setText("Disciplina: " + grade.getCourseId()); // Simplified
        holder.value.setText(String.valueOf(grade.getValue()));
    }

    @Override
    public int getItemCount() { return grades.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView courseName, value;
        ViewHolder(View itemView) {
            super(itemView);
            courseName = itemView.findViewById(R.id.courseNameLabel);
            value = itemView.findViewById(R.id.gradeValue);
        }
    }
}

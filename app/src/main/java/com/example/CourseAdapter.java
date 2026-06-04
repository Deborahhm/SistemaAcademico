package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.model.Course;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {

    private List<Course> courses;
    private OnEnrollClickListener listener;

    public interface OnEnrollClickListener {
        void onEnroll(String courseId);
    }

    public CourseAdapter(List<Course> courses, OnEnrollClickListener listener) {
        this.courses = courses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Course course = courses.get(position);
        holder.name.setText(course.getName());
        holder.btnEnroll.setOnClickListener(v -> listener.onEnroll(course.getId()));
    }

    @Override
    public int getItemCount() { return courses.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        Button btnEnroll;
        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.courseName);
            btnEnroll = itemView.findViewById(R.id.btnEnroll);
        }
    }
}

package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.model.Student;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    private List<Student> students;
    private OnGradeClickListener listener;

    public interface OnGradeClickListener {
        void onGradeSaved(String studentEmail, double grade);
    }

    public StudentAdapter(List<Student> students, OnGradeClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student student = students.get(position);
        holder.name.setText(student.getName());
        holder.btnSave.setOnClickListener(v -> {
            String gradeStr = holder.gradeInput.getText().toString();
            if (!gradeStr.isEmpty()) {
                double gradeValue = Double.parseDouble(gradeStr);
                // MUDANÇA: Passamos o Email em vez do ID
                listener.onGradeSaved(student.getEmail(), gradeValue);
            }
        });
    }

    @Override
    public int getItemCount() { return students.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextInputEditText gradeInput;
        Button btnSave;
        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.studentName);
            gradeInput = itemView.findViewById(R.id.gradeInput);
            btnSave = itemView.findViewById(R.id.btnSaveGrade);
        }
    }
}

package com.example.myapplication;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddTaskDialogFragment extends DialogFragment {

    public interface OnTaskCreatedListener {
        void onTaskSave(String title , String description , String date , String time);
    }

    private OnTaskCreatedListener listener;

    public void setOnTaskCreatedListener(OnTaskCreatedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater , @Nullable ViewGroup container , @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_add_task , container , false);

        if(getDialog() != null && getDialog().getWindow() != null) {
            Window window = getDialog().getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.requestFeature(Window.FEATURE_NO_TITLE);
            window.setDimAmount(0.6F);
        }

        EditText etTitle = view.findViewById(R.id.etTaskTitle);
        EditText etDescription = view.findViewById(R.id.etDescription);
        Spinner spinnerDate = view.findViewById(R.id.spinnerDate);
        Spinner spinnerHour = view.findViewById(R.id.spinnerHour);
        Spinner spinnerMinute = view.findViewById(R.id.spinnerMinute);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnSave = view.findViewById(R.id.btnSaveTask);

        List<String> dateOptions = new ArrayList<>();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("EEE MMM dd" , Locale.ENGLISH);
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        int daysRemaining;
        if(today.getDayOfWeek() == DayOfWeek.SUNDAY){
            daysRemaining = 8;
        }
        else {
            daysRemaining = 8 - today.getDayOfWeek().getValue();
        }

        for(int i = 0; i < daysRemaining; i++) {
           LocalDate currentDate = today.plusDays(i);
           String formattedDate = currentDate.format(dateTimeFormatter);

           if(currentDate.equals(today)) {
               dateOptions.add("Today (" + formattedDate + ")");
           }
           else if(currentDate.equals(tomorrow)) {
               dateOptions.add("Tomorrow (" + formattedDate + ")");
           }
           else {
               dateOptions.add(formattedDate);
           }
        }

        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(requireContext() , android.R.layout.simple_spinner_item , dateOptions);
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDate.setAdapter(dateAdapter);

        List<String> hours = new ArrayList<>();
        for(int i = 0; i < 24; i++) {
            hours.add(String.format(Locale.getDefault() , "%02d" , i));
        }

        ArrayAdapter<String> hourAdapter = new ArrayAdapter<>(requireContext() , android.R.layout.simple_spinner_item , hours);
        hourAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHour.setAdapter(hourAdapter);

        List<String> minutes = new ArrayList<>();
        for(int i = 0; i < 60; i++) {
            minutes.add(String.format(Locale.getDefault() , "%02d" , i));
        }

        ArrayAdapter<String> minutesAdapter = new ArrayAdapter<>(requireContext() , android.R.layout.simple_spinner_item , minutes);
        minutesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMinute.setAdapter(minutesAdapter);

        LocalTime now = LocalTime.now();
        spinnerHour.setSelection(now.getHour());
        spinnerMinute.setSelection(now.getMinute());

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String selectedDate = spinnerDate.getSelectedItem().toString();

            String selectedHour = spinnerHour.getSelectedItem().toString();
            String selectedMinute = spinnerMinute.getSelectedItem().toString();
            String combinedTime = selectedHour + ":" + selectedMinute;

            if(title.isEmpty()) {
                etTitle.setError("Title is required");
                return;
            }

            if(listener != null) {
                listener.onTaskSave(title , desc , selectedDate , combinedTime);
            }
            dismiss();
        });
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if(getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.95) , ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}












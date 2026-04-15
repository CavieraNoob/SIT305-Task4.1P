package com.example.personaleventplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEventFragment extends Fragment {

    private EditText etTitle, etCategory, etLocation, etDatetime;
    private Button btnSave;

    private boolean isEditMode = false;
    private int eventId = 0;

    public AddEventFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_add_event, container, false);

        etTitle = view.findViewById(R.id.et_title);
        etCategory = view.findViewById(R.id.et_category);
        etLocation = view.findViewById(R.id.et_location);
        etDatetime = view.findViewById(R.id.et_datetime);
        btnSave = view.findViewById(R.id.btn_save);

        if (getArguments() != null) {
            isEditMode = true;
            eventId = getArguments().getInt("id");
            etTitle.setText(getArguments().getString("title"));
            etCategory.setText(getArguments().getString("category"));
            etLocation.setText(getArguments().getString("location"));
            etDatetime.setText(getArguments().getString("datetime"));
            btnSave.setText("Update Event");
        }

        etDatetime.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveOrUpdateEvent());

        return view;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> showTimePicker(year, month, dayOfMonth),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Prevent past dates
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        datePickerDialog.show();
    }

    private void showTimePicker(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minute) -> {
                    String dateTime = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d %02d:%02d",
                            year,
                            month + 1,
                            dayOfMonth,
                            hourOfDay,
                            minute
                    );
                    etDatetime.setText(dateTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        timePickerDialog.show();
    }

    private void saveOrUpdateEvent() {
        String title = etTitle.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String datetime = etDatetime.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(getContext(), "Title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(datetime)) {
            Toast.makeText(getContext(), "Date/Time cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidDateTime(datetime)) {
            Toast.makeText(getContext(), "Invalid date/time", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isEditMode && isPastDateTime(datetime)) {
            Toast.makeText(getContext(), "Past date/time is not allowed", Toast.LENGTH_SHORT).show();
            return;
        }

        Event event = new Event();
        event.title = title;
        event.category = category;
        event.location = location;
        event.datetime = datetime;

        if (isEditMode) {
            event.id = eventId;
            MainActivity.db.eventDao().update(event);
            Toast.makeText(getContext(), "Event updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            MainActivity.db.eventDao().insert(event);
            Toast.makeText(getContext(), "Event saved successfully", Toast.LENGTH_SHORT).show();
        }

        etTitle.setText("");
        etCategory.setText("");
        etLocation.setText("");
        etDatetime.setText("");

        isEditMode = false;
        eventId = 0;
        btnSave.setText("Save Event");

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new EventListFragment())
                .commit();

        com.google.android.material.bottomnavigation.BottomNavigationView nav =
                requireActivity().findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_list);
    }

    private boolean isValidDateTime(String dateTimeStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        sdf.setLenient(false);
        try {
            sdf.parse(dateTimeStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private boolean isPastDateTime(String dateTimeStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date inputDate = sdf.parse(dateTimeStr);
            Date currentDate = new Date();
            return inputDate != null && inputDate.before(currentDate);
        } catch (ParseException e) {
            return true;
        }
    }
}
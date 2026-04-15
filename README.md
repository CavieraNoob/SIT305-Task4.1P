# Personal Event Planner App

This is an Android application developed for Task 4.1 – Personal Event Planner App.

The app allows users to create, view, update, and delete personal events such as appointments, meetings, or trips. All event data is stored locally using the Room database.

## Features

### Core Functionality (CRUD)
- Create: Add new events with title, category, location, and date/time
- Read: Display all upcoming events in a list sorted by date
- Update: Edit existing events by tapping on them
- Delete: Swipe left or right to delete events with confirmation

### Data Persistence
- Uses Room Database
- Data remains saved even after app restart

### Navigation
- Built using Fragments
- Bottom Navigation Bar:
    - Event List
    - Add Event

### Validation and Error Handling
- Title cannot be empty
- Date/Time cannot be empty
- Past date/time is not allowed for new events
- User feedback is provided using Toast messages

### Date and Time Picker
- Uses DatePickerDialog and TimePickerDialog
- Prevents selection of past dates

## Technologies Used
- Java
- Android Studio
- Room Persistence Library
- RecyclerView
- Fragments
- Material Components


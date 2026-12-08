package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.View;
import android.view.ViewStub;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends BaseActivity implements VoiceWakeWordListener {
    private TextView welcomeTextView;
    private View mainContentLayout;
    private ViewStub overlayStub;
    private View inflatedHudView;

    private ConstraintLayout rootLayout;
    private TextView tvTasksReminderHint;
    private TextView speakHint;
    private TextView listeningHint;
    private TextView speechFromUser;

    private boolean isUiExpanded = false;
    private boolean isHudInflated = false;
    private boolean isVoiceSuppressed = false;

    private final android.os.Handler silenceHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable silenceRunnable;
    private static final long SILENCE_TIMEOUT_MS = 10000;

    private View timerOutLayoutView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //SharedPreferences preferences = getSharedPreferences("AppPrefs" , MODE_PRIVATE);
        //boolean isFirstRun = preferences.getBoolean("isFirstRun" , true);

        //if(isFirstRun) {
            //Intent intent = new Intent(MainActivity.this , OnBoardingActivity.class);
            //startActivity(intent);
            //finish();
            //return;
        //}

        setContentView(R.layout.activity_main);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        mainContentLayout = findViewById(R.id.mainContentLayout);
        overlayStub = findViewById(R.id.overlay_stub);

       if(mainContentLayout != null) {
           android.widget.ImageButton schedulesButton = findViewById(R.id.btn_schedule);
           if(schedulesButton != null) {
               schedulesButton.setOnClickListener(view -> toScheduleLayout());
           }
       }

        userApiService = retrofit.create(UserApiService.class);

       taskApiService = retrofit.create(TaskApiService.class);

        Long currentUserId = getCurrentUserId();
        fetchAndDisplayGreeting(currentUserId);

        if(androidx.core.content.ContextCompat.checkSelfPermission(this , android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            initVoiceEngine();
        }

        else {
            androidx.core.app.ActivityCompat.requestPermissions(MainActivity.this , new String[]{android.Manifest.permission.RECORD_AUDIO} , 101);
        }
    }

    @Override
    protected TextView getWelcomeTextView() {
        return welcomeTextView;
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(androidx.core.content.ContextCompat.checkSelfPermission(this , Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            if(voskVoiceEngine != null) {
                final boolean isHudShowing = (mainContentLayout != null && mainContentLayout.getVisibility() != View.VISIBLE);

                new Thread(() -> {
                    voskVoiceEngine.stopListening();

                    if(!isVoiceSuppressed) {
                        if(voskVoiceEngine.isModeLoaded()) {
                            voskVoiceEngine.startListening(isHudShowing);
                        }
                    }
                    else {
                        voskVoiceEngine.stopListening();
                    }
                }).start();
            }
        }
    }

    @Override
    public void onPartialSpeechCaptured(String text) {

        if(text == null || text.trim().isEmpty()) {
            return;
        }

        if(text.toLowerCase().trim().equals("hey converse")) {
            return;
        }

        if(speechFromUser != null) {
            speechFromUser.setText(text);
        }

        stopSilenceTimer();

        runOnUiThread(() -> {
            if(inflatedHudView == null || speechFromUser == null) {
                return;
            }

            if(!isUiExpanded) {

                TransitionManager.beginDelayedTransition(rootLayout);

                if(tvTasksReminderHint != null) {
                    tvTasksReminderHint.setVisibility(View.GONE);
                }

                if(speakHint != null) {
                    speakHint.setVisibility(View.GONE);
                }

                if(listeningHint != null) {
                    listeningHint.setVisibility(View.GONE);
                }

                speechFromUser.setVisibility(View.VISIBLE);

                ConstraintSet constraintSet = new ConstraintSet();
                constraintSet.clone(rootLayout);

                constraintSet.clear(R.id.constraintLayout2 , ConstraintSet.TOP);

                constraintSet.connect(R.id.largeArchBar , ConstraintSet.TOP , R.id.text_voice_tasks , ConstraintSet.BOTTOM , 37);

                constraintSet.applyTo(rootLayout);

                isUiExpanded = true;
            }
        });
    }

    @Override
    public void onSpeechCaptured(String text) {

        if(text == null || text.trim().isEmpty()) {
            return;
        }

        if(text.toLowerCase().trim().equals("hey converse")) {
            return;
        }

        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }

        isVoiceSuppressed = true;

        stopSilenceTimer();
        sendTextToBackend(text);
    }

    @Override
    public void onEngineInitialized() {
        if(mainContentLayout != null && mainContentLayout.getVisibility() == View.VISIBLE) {
            voskVoiceEngine.startListening(false);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode , @NonNull String[] permissions ,  @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode , permissions , grantResults);

        if(requestCode == 101) {
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initVoiceEngine();
                if(mainContentLayout != null && mainContentLayout.getVisibility() == View.VISIBLE) {
                    voskVoiceEngine.startListening(false);
                }
            }
            else {
                android.widget.Toast.makeText(this , "Microphone permission denied. Wake word disabled." , Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onWakeWordDetected() {
        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }

        runOnUiThread(this::revealVoiceOverlay);
    }

     private void startSilenceTimer() {
        stopSilenceTimer();

        if(isHudInflated && inflatedHudView != null && inflatedHudView.getVisibility() == View.VISIBLE) {
            silenceRunnable = this::goToSleepMode;
            silenceHandler.postDelayed(silenceRunnable , SILENCE_TIMEOUT_MS);
        }
     }

     private void stopSilenceTimer() {
        if(silenceRunnable != null) {
            silenceHandler.removeCallbacks(silenceRunnable);
        }
     }

     private void goToSleepMode() {
        stopSilenceTimer();

        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }

        if(inflatedHudView != null) {
            inflatedHudView.setVisibility(View.GONE);
        }

        if(timerOutLayoutView == null) {
            android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
            android.view.ViewGroup rootContainer = findViewById(android.R.id.content);

            if(rootContainer != null) {
                timerOutLayoutView = inflater.inflate(R.layout.timer_out , rootContainer , false);
                rootContainer.addView(timerOutLayoutView);

                View sleepHudContainer = timerOutLayoutView.findViewById(R.id.btn_timeout);
                View toMainLayout = timerOutLayoutView.findViewById(R.id.btn4_chevron_left);

                if(sleepHudContainer != null) {
                    sleepHudContainer.setOnClickListener(view -> wakeUpFromSleepMode());
                }

                if(toMainLayout != null) {
                    toMainLayout.setOnClickListener(view -> dismissVoiceOverlay());
                }
            }
        }

        isVoiceSuppressed = true;

        if(timerOutLayoutView != null) {
            timerOutLayoutView.setVisibility(View.VISIBLE);
        }
     }

    private void wakeUpFromSleepMode() {
        if(timerOutLayoutView != null) {
            timerOutLayoutView.setVisibility(View.GONE);
        }

        if(inflatedHudView != null) {
            inflatedHudView.setVisibility(View.VISIBLE);
        }

        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
            voskVoiceEngine.startListening(true);
        }

        isVoiceSuppressed = false;
        startSilenceTimer();
    }

    private void initVoiceEngine() {
        voskVoiceEngine = new VoskVoiceEngine(this , this);
        voskVoiceEngine.initialize();
    }

    private void revealVoiceOverlay() {
        if(!isHudInflated) {
            if(overlayStub != null) {
                inflatedHudView = overlayStub.inflate();
                isHudInflated = true;

                rootLayout = inflatedHudView.findViewById(R.id.constraintLayout2);
                tvTasksReminderHint = inflatedHudView.findViewById(R.id.tv_tasks_reminder_hint);
                speakHint = inflatedHudView.findViewById(R.id.speak_hint);
                listeningHint = inflatedHudView.findViewById(R.id.listening_hint);
                speechFromUser = inflatedHudView.findViewById(R.id.speechFromUser);

                if(speechFromUser != null) {
                    speechFromUser.setVisibility(View.GONE);
                }

                android.widget.ImageButton chevronButton = inflatedHudView.findViewById(R.id.btn2_chevron_left);
                if(chevronButton != null) {
                    chevronButton.setOnClickListener(view -> MainActivity.this.dismissVoiceOverlay());
                }
            }
        }
        else {
            if(inflatedHudView != null) {
                inflatedHudView.setVisibility(View.VISIBLE);
            }
        }

        wakeUpFromSleepMode();
    }

    private void dismissVoiceOverlay() {
        if(inflatedHudView != null && inflatedHudView.getVisibility() == View.VISIBLE) {

            if(rootLayout != null) {
                TransitionManager.beginDelayedTransition(rootLayout);
            }

            if(tvTasksReminderHint != null) {
                tvTasksReminderHint.setVisibility(View.VISIBLE);
            }

            if(speakHint != null) {
                speakHint.setVisibility(View.VISIBLE);
            }

            if(listeningHint !=  null) {
                listeningHint.setVisibility(View.VISIBLE);
            }

            if(speechFromUser != null) {
                speechFromUser.setVisibility(View.GONE);
                speechFromUser.setText("");
            }

            TextView statusView = findViewById(R.id.statusProcessingText);
            if(statusView != null) {
                statusView.setVisibility(View.GONE);
            }

            View visualizer = findViewById(R.id.voiceVisualizerView);
            if(visualizer != null) {
                visualizer.setVisibility(View.VISIBLE);
            }

            ConstraintSet constraintSet = new ConstraintSet();
            constraintSet.clone(rootLayout);

            constraintSet.clear(R.id.largeArchBar , ConstraintSet.TOP);
            constraintSet.clear(R.id.constraintLayout2 , ConstraintSet.TOP);

            constraintSet.connect(R.id.largeArchBar , ConstraintSet.TOP , R.id.text_voice_tasks , ConstraintSet.BOTTOM , 190);
            constraintSet.connect(R.id.constraintLayout2 , ConstraintSet.TOP , ConstraintSet.PARENT_ID , ConstraintSet.TOP);

            constraintSet.applyTo(rootLayout);

            isUiExpanded = false;

            inflatedHudView.setVisibility(View.GONE);
        }

        if(scheduleLayout != null) {
            scheduleLayout.setVisibility(View.GONE);
        }

        if(timerOutLayoutView != null) {
            timerOutLayoutView.setVisibility(View.GONE);
        }

        stopSilenceTimer();

        if(mainContentLayout != null) {
            mainContentLayout.setVisibility(View.VISIBLE);
        }

        isVoiceSuppressed = false;

        if(voskVoiceEngine != null) {
              voskVoiceEngine.stopListening();
              voskVoiceEngine.startListening(false);
        }
    }

    public void toScheduleLayout() {
        stopSilenceTimer();

        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }

        if(mainContentLayout != null) {
            mainContentLayout.setVisibility(View.GONE);
        }

        if(scheduleLayout == null) {
            android.view.LayoutInflater inflater2 = android.view.LayoutInflater.from(this);
            android.view.ViewGroup rootContainer2 = findViewById(android.R.id.content);

            if(rootContainer2 != null) {
                scheduleLayout = inflater2.inflate(R.layout.schedules , rootContainer2 , false);
                rootContainer2.addView(scheduleLayout);

                LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate weekEnd = weekStart.plusDays(6);

                //fetchScheduleEvents(weekStart , weekEnd);

                List<EventResponseDto> testEvents = new ArrayList<>();

                EventResponseDto mockEvent = new EventResponseDto();
                mockEvent.setTitle("Buy my girlfriend a gift at the mall for her birthday");
                mockEvent.setParsedScheduledAt(LocalDate.now().plusDays(2));
                mockEvent.setParsedReminderTime(LocalTime.of(8 , 15));
                testEvents.add(mockEvent);

                EventResponseDto mockEvent2 = new EventResponseDto();
                mockEvent2.setTitle("Go for a cardio");
                mockEvent2.setParsedScheduledAt(LocalDate.now().plusDays(1));
                mockEvent2.setParsedReminderTime(LocalTime.of(17 , 0));
                testEvents.add(mockEvent2);

                populatedGrid(testEvents , weekStart);

                View addTaskButton = scheduleLayout.findViewById(R.id.AddTaskButton);
                if(addTaskButton != null) {
                    addTaskButton.setOnClickListener(v -> {
                        AddTaskDialogFragment dialog = new AddTaskDialogFragment();

                        dialog.setOnTaskCreatedListener((title , description , date , time) -> {
                            TaskRequestDto request = new TaskRequestDto(title ,  description , date , time);
                            taskApiService.createTask(request).enqueue(new Callback<>() {
                                @Override
                                public void onResponse(@NonNull Call<Void> call , @NonNull Response<Void> response) {
                                    if(response.isSuccessful()) {
                                        Toast.makeText(MainActivity.this ,  "Task created successfully!" , Toast.LENGTH_SHORT).show();

                                        toScheduleLayout();
                                    }
                                    else {
                                        Log.e("MainActivity" , "Failed to save task. HTTP Code: " + response.code());
                                        Toast.makeText(MainActivity.this , "Failed to save Task: " + response , Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull Call<Void> call,@NonNull Throwable throwable) {
                                    Log.e("MainActivity" , "Network error while saving task" , throwable);
                                    Toast.makeText(MainActivity.this , "Network error saving Task" , Toast.LENGTH_SHORT).show();
                                }
                            });
                        });
                        dialog.show(getSupportFragmentManager() , "AddTaskDialog");
                    });
                }

                View toMainLayout2 = scheduleLayout.findViewById(R.id.btn3_home);

                if(toMainLayout2 != null) {
                    toMainLayout2.setOnClickListener(view -> dismissVoiceOverlay());
                }
            }
        }

        isVoiceSuppressed = true;

        if(scheduleLayout != null) {
            scheduleLayout.setVisibility(View.VISIBLE);
        }
    }

}

















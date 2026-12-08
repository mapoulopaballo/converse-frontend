package com.example.myapplication;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.util.Log;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Response;

public abstract class BaseActivity extends AppCompatActivity {
    protected VoskVoiceEngine voskVoiceEngine;
    protected UserApiService userApiService;
    protected TaskApiService taskApiService;
    protected Retrofit retrofit;
    protected abstract TextView getWelcomeTextView();

    protected OkHttpClient okHttpClient;
    protected WebSocket webSocket;
    private final Gson gson = new Gson();

    private volatile boolean isConnected = false;

    protected View scheduleLayout;

    protected float scaleFactor = 1.0F;
    protected static  final float MIN_SCALE = 0.6F;
    protected static final float MAX_SCALE = 1.35F;
    protected ScaleGestureDetector scaleGestureDetector;

    protected  ScheduleAdapter headerAdapter;
    protected  ScheduleAdapter gridAdapter;
    protected  GridItemDividerDecoration headerDivider;
    protected  GridItemDividerDecoration gridDivider;

    //
    public interface OnTaskUpdateCallback {
        void onSuccess(EventResponseDto updatedEvent);
        void onError(String errorMessage);
    }
    //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        okHttpClient = new OkHttpClient.Builder().build();

        retrofit = new Retrofit.Builder().baseUrl("http://127.0.0.1:8080/").client(okHttpClient).addConverterFactory(GsonConverterFactory.create()).build();

        initWebSocket();

    }

    protected Long getCurrentUserId() {
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefers" , MODE_PRIVATE);

        return  sharedPreferences.getLong("KEY_USER_ID" , 1L);
    }

    protected  void sendTextToBackend(String capturedText) {

        if(webSocket != null && isConnected) {
            WebSocketMessageDto request = new WebSocketMessageDto("PROCESS_SPEECH" , capturedText , null);
            boolean sent = webSocket.send(gson.toJson(request));

            if(sent) {
                Log.d("NetworkSuccess" , "Sent via WebSocket");
                return;
            }
        }

        Log.d("NetworkFailure" , "Failed to send text: WebSocket disconnected or busy.");

    }

    protected void fetchAndDisplayGreeting(Long userId) {
        userApiService.getUserProfile(userId).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<UserProfileResponse> call , @NonNull Response<UserProfileResponse> response) {
                if(response.isSuccessful() && response.body() != null) {
                    String fullName = response.body().getFirstName() + " " + response.body().getLastName();

                    updateUI(fullName);
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserProfileResponse> call , @NonNull Throwable throwable) {

                Log.e("RETROFIT_ERROR" , "Cause: " + throwable.getMessage());
                updateUI("Error: " + throwable.getMessage());
            }
        });
    }

    protected void onProcessingStatusReceived(String statusText) {
        TextView speechView = findViewById(R.id.speechFromUser);
        if(speechView != null) {
            speechView.setVisibility(View.GONE);
        }

        View visualizer = findViewById(R.id.voiceVisualizerView);
        if(visualizer != null) {
            visualizer.setVisibility(View.GONE);
        }

        TextView statusView = findViewById(R.id.statusProcessingText);
        if(statusView != null && statusText != null) {
            statusView.setText(statusText);
            statusView.setVisibility(View.VISIBLE);
        }

    }
    protected void onTaskDataReceived(SmartTaskResponseDto taskData) {
        if(taskData == null) {
            return;
        }

            MaterialCardView contentsDisplayer = findViewById(R.id.contentsDisplayer);
            if(contentsDisplayer != null) {
                contentsDisplayer.setVisibility(View.VISIBLE);
            }

            TextView taskDescription = findViewById(R.id.tvHeardValue);
                    if(taskDescription != null) {
                        String description = taskData.getSmartDescription() != null ? taskData.getSmartDescription() : "";
                        taskDescription.setText(description);
                        taskDescription.setVisibility(View.VISIBLE);
                    }

            TextView taskTitle = findViewById(R.id.tvTaskValue);
                    if(taskTitle != null) {
                        String title = taskData.getSmartTitle() != null ? taskData.getSmartTitle() : "";
                        taskTitle.setText(title);
                        taskTitle.setVisibility(View.VISIBLE);
                    }

            TextView taskDate = findViewById(R.id.tvDateValue);
                    if(taskDate != null) {
                        String date = taskData.getSmartDate() != null ? taskData.getSmartDate() : "";
                        taskDate.setText(date);
                        taskDate.setVisibility(View.VISIBLE);
                    }

            TextView taskTime = findViewById(R.id.tvTimeValue);
                    if(taskTime != null) {
                        String time = taskData.getSmartTime() != null ? taskData.getSmartTime() : "";
                        taskTime.setText(time);
                        taskTime.setVisibility(View.VISIBLE);
                    }

            TextView statusView2 = findViewById(R.id.statusProcessingText);
                    if(statusView2 != null) {
                        statusView2.setVisibility(View.GONE);
                    }
    }
    protected void onTaskSavedSuccessfully(String message) {
        TextView contentsDisplayer2 = findViewById(R.id.contentsDisplayer);
        if(contentsDisplayer2 != null) {
            contentsDisplayer2.setVisibility(View.GONE);
        }

        TextView savedStatus = findViewById(R.id.statusSavedTask);
        if(savedStatus != null & message != null) {
            savedStatus.setText(message);
            savedStatus.setVisibility(View.VISIBLE);
        }
    }

    protected List<ScheduleCell> generatedHeaderData(LocalDate startOfWeek) {
        List<ScheduleCell> headers = new ArrayList<>();

        int bgDark = Color.parseColor("#000000");

        DateTimeFormatter headerFormatter = DateTimeFormatter.ofPattern("EEE dd" , Locale.ENGLISH);

        headers.add(new ScheduleCell("" , bgDark));
        for(int i = 0; i < 7; i++) {
            LocalDate date = startOfWeek.plusDays(i);
            headers.add(new ScheduleCell(date.format(headerFormatter) , bgDark));
        }
        return headers;
    }

    protected List<ScheduleCell> generatedCalendarData(LocalDate startOfWeek , List<EventResponseDto> events) {
        List<ScheduleCell> cells = new ArrayList<>();

        int bgDark = Color.parseColor("#000000");
        int bgGreen = Color.parseColor("#00FF00");
        int textMuted = Color.parseColor("#808080");
        int textWhite = Color.parseColor("#FDFDFD");

        DateTimeFormatter hourFormatter = DateTimeFormatter.ofPattern("HH:00" , Locale.ENGLISH);

        for(int hour = 0; hour < 24; hour++) {
            LocalTime time = LocalTime.of(hour , 0);
            cells.add(new ScheduleCell(time.format(hourFormatter) , bgDark , textMuted));

            for(int i = 0; i < 7; i++) {
                cells.add(new ScheduleCell("" ,  bgDark , textWhite));
            }
        }

        if(events != null) {
            Map<Integer , List<ScheduleCell>> sameHourTasksByGridIndex = new HashMap<>();

            for(EventResponseDto event : events) {
                LocalDate eventDate = event.getParsedScheduledAt();
                LocalTime eventTime = event.getParsedReminderTime();

                if(eventDate == null || eventTime == null) {
                    continue;
                }

                LocalDateTime eventDateTime = LocalDateTime.of(eventDate , eventTime);

                if(eventDateTime.isBefore(LocalDateTime.now())){
                    continue;
                }

                long dayCol = ChronoUnit.DAYS.between(startOfWeek , eventDate);
                int hourRow = eventTime.getHour();

                if(dayCol >= 0 && dayCol < 7 && hourRow >= 0 && hourRow < 24) {
                    int gridIndex = (hourRow * 8) + ((int) dayCol + 1);

                    android.content.SharedPreferences prefs = getSharedPreferences("CalendarPrefs" , MODE_PRIVATE);
                    String eventKey = event.getReminderTime() + "_" + event.getTitle();
                    int customColor = prefs.getInt(eventKey , bgGreen);

                    ScheduleCell cellForEvent = new ScheduleCell(event.getTitle() , customColor , textWhite , event.getReminderTime());

                    //
                    cellForEvent.setTaskId(event.getTaskId());
                    //
                    cells.set(gridIndex , cellForEvent);

                    sameHourTasksByGridIndex.computeIfAbsent(gridIndex , k -> new ArrayList<>()).add(cellForEvent);

                }
            }
            for(Map.Entry<Integer , List<ScheduleCell>> entry : sameHourTasksByGridIndex.entrySet()) {
                int gridIndex = entry.getKey();
                List<ScheduleCell> hourTasks = entry.getValue();

                hourTasks.sort(Comparator.comparing(ScheduleCell::getTime , Comparator.nullsLast(Comparator.naturalOrder())));

                ScheduleCell primaryCell = hourTasks.get(0);
                primaryCell.setSameHourTasks(hourTasks);
                cells.set(gridIndex , primaryCell);
            }
        }

        return cells;
    }

    protected String formatWeekRange(LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);

        DateTimeFormatter monthDayFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
        DateTimeFormatter yearFormatter = DateTimeFormatter.ofPattern("yyy" , Locale.ENGLISH);

        return weekStart.format(monthDayFormatter) + " - " + weekEnd.format(monthDayFormatter) + ", " + weekStart.format(yearFormatter);
    }

    protected void populatedGrid(List<EventResponseDto> backendEvents , LocalDate weekStart) {
        TextView tvWeekRange = scheduleLayout.findViewById(R.id.tvWeekRange);
        if(tvWeekRange != null) {
            tvWeekRange.setText(formatWeekRange(weekStart));
        }

        float strokeWidthPx = getResources().getDisplayMetrics().density;
        int gridColor = android.graphics.Color.parseColor("#333333");

        RecyclerView rvHeader = scheduleLayout.findViewById(R.id.rvHeaderGrid);
        if(rvHeader != null) {
            rvHeader.setLayoutManager(new GridLayoutManager(this , 8));
            List<ScheduleCell> headerData = generatedHeaderData(weekStart);

            headerAdapter = new ScheduleAdapter(headerData);
            rvHeader.setAdapter(headerAdapter);

            if(rvHeader.getItemDecorationCount() > 0) {
                rvHeader.removeItemDecorationAt(0);
            }

            headerDivider  = new GridItemDividerDecoration(gridColor , strokeWidthPx , 8 , true , 8.0F , this);
            rvHeader.addItemDecoration(headerDivider);

            setUpZoomGesture(rvHeader , () -> {
                headerAdapter.setScaleFactor(scaleFactor);
                headerDivider.updateScale(scaleFactor);
            });

        }

        RecyclerView rvGrid = scheduleLayout.findViewById(R.id.rvCalendarGrid);
        if(rvGrid != null) {
            rvGrid.setLayoutManager(new GridLayoutManager(this , 8));
            List<ScheduleCell> gridData = generatedCalendarData(weekStart ,  backendEvents);

            gridAdapter = new ScheduleAdapter(gridData);
            //
            gridAdapter.setOnTaskPatchRequestListener(this::patchTask);
            //
            rvGrid.setAdapter(gridAdapter);

            if(rvGrid.getItemDecorationCount() > 0) {
                rvGrid.removeItemDecorationAt(0);
            }

            gridDivider = new GridItemDividerDecoration(gridColor , strokeWidthPx , 8 , false , 0.0F , this);
            rvGrid.addItemDecoration(gridDivider);

            setUpZoomGesture(rvGrid , () -> {
                gridAdapter.setScaleFactor(scaleFactor);
                gridDivider.updateScale(scaleFactor);
            });

        }
    }

    protected void fetchScheduleEvents(LocalDate weekStart , LocalDate weekEnd) {
        DateTimeFormatter isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

        taskApiService.getScheduleEvents(weekStart.format(isoFormatter) , weekEnd.format(isoFormatter)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<EventResponseDto>> call , @NonNull Response<List<EventResponseDto>> response) {
                List<EventResponseDto> events = (response.isSuccessful() && response.body() != null) ? response.body() : new ArrayList<>();

                populatedGrid(events , weekStart);
            }

            @Override
            public void onFailure(@NonNull Call<List<EventResponseDto>> call , @NonNull Throwable throwable) {
                Log.e("MainActivity" , "Failed to fetch database tasks" , throwable);
                populatedGrid(new ArrayList<>() , weekStart);
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    protected void setUpZoomGesture(RecyclerView recyclerView , Runnable updateCallback) {
        scaleGestureDetector = new ScaleGestureDetector(this , new ScaleGestureDetector.SimpleOnScaleGestureListener() {
           @Override
           public boolean onScale(@NonNull ScaleGestureDetector detector) {
               scaleFactor *= detector.getScaleFactor();
               scaleFactor = Math.max(MIN_SCALE , Math.min(scaleFactor , MAX_SCALE));
               updateCallback.run();
               return  true;
           }
        });

        recyclerView.setOnTouchListener((v , event) -> {
            scaleGestureDetector.onTouchEvent(event);

            if(event.getAction() == android.view.MotionEvent.ACTION_UP) {
                if(scaleFactor < MIN_SCALE) {
                    animatedScaleTo(MIN_SCALE , updateCallback);
                }
                else if(scaleFactor > MAX_SCALE) {
                    animatedScaleTo(MAX_SCALE , updateCallback);
                }
                v.performClick();
            }

            return false;
        });
    }

    protected void animatedScaleTo(float targetScale , Runnable onUpdate) {
        ValueAnimator animator = ValueAnimator.ofFloat(scaleFactor , targetScale);
        animator.setDuration(150);
        animator.addUpdateListener(animation -> {
            scaleFactor = (float) animation.getAnimatedValue();
            onUpdate.run();
        });
        animator.start();
    }

    private  void initWebSocket() {
        Request request = new Request.Builder().url("ws://127.0.0.1:8080/ws").build();

        webSocket = okHttpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onMessage(@NonNull WebSocket webSocket, @NonNull String text) {
                Log.d("WebSocket" , "Received message: " + text);

                WebSocketMessageDto responseDto = gson.fromJson(text , WebSocketMessageDto.class);

                runOnUiThread(() -> {
                    if(isFinishing() || isDestroyed()) {
                        return;
                    }

                    switch(responseDto.getType()) {
                        case "PROCESSING":
                            onProcessingStatusReceived(responseDto.getText());
                            break;

                        case "PROCESSED_DATA":
                            SmartTaskResponseDto taskData = responseDto.getTaskData();
                            onTaskDataReceived(taskData);

                            scheduleTaskSave(taskData);
                            break;

                        case "SAVED_SUCCESS":
                            onTaskSavedSuccessfully(responseDto.getText());
                            break;
                    }
                });
            }

            @Override
            public void onOpen(@NonNull WebSocket webSocket, @NonNull okhttp3.Response response) {
                isConnected = true;
                Log.d("WebSocket" , "Connected to backend successfully.");
            }

            @Override
            public void onFailure(@NonNull WebSocket webSocket, @NonNull Throwable t, @Nullable okhttp3.Response response) {
                isConnected = false;
                Log.d("WebSocket" , "Connection failed: " + t.getMessage());
            }

            @Override
            public void onClosed(@NonNull WebSocket webSocket, int code, @NonNull String reason) {
                isConnected = false;
                Log.d("WebSocket" , "Connection closed: " + reason);
            }
        });
    }

    private void scheduleTaskSave(SmartTaskResponseDto taskData) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if(!isFinishing() && !isDestroyed() && webSocket != null && isConnected) {
                WebSocketMessageDto saveRequest = new WebSocketMessageDto("SAVE_TASK" , null , taskData);
                webSocket.send(gson.toJson(saveRequest));
                Log.d("WebSocket" , "Sent SAVE_TASK payload to backend after 10s timer.");
            }
        }, 5000);
    }

    private void updateUI(String name) {
        runOnUiThread(() -> {
            String mantra = MantraEngine.getContextualMantra();
            String habit = "Put first things first.";

            String htmlText = "<small><font color='#FDFDFD'>Hi " + name + "</font></small><br/>" + mantra + "<br/>" + "<b><font size='1'> " + habit + "</font></b>";

            TextView textView = getWelcomeTextView();
            if(textView != null) {
            textView.setText(android.text.Html.fromHtml(htmlText , Html.FROM_HTML_MODE_LEGACY));
            }
        });
    }


    //
    public void patchTask(Long taskId , TaskUpdateRequestDto updateBody , OnTaskUpdateCallback callback) {
        if(taskId == null) {
            if(callback != null) {
                callback.onError("Missing task ID; cannot update on server");
            }
            return;
        }

        taskApiService.updateTask(taskId , updateBody).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<EventResponseDto> call,@NonNull Response<EventResponseDto> response) {
                if(response.isSuccessful() && response.body() != null) {
                    if(callback != null) {
                        callback.onSuccess(response.body());
                    }
                }
                else if(response.isSuccessful()){
                    if(callback != null) {
                        callback.onSuccess(null);
                    }
                }
                else {
                    if(callback != null) {
                        callback.onError("Update failed(" + response.code() + ")");
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventResponseDto> call,@NonNull Throwable throwable) {
                if(callback != null) {
                    callback.onError("Network error: " + throwable.getMessage());
                }
            }
        });
    }
    //

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if(voskVoiceEngine != null) {
            voskVoiceEngine.stopListening();
        }

        if(webSocket != null) {
            webSocket.cancel();
            webSocket = null;
            isConnected = false;
        }

    }
}
















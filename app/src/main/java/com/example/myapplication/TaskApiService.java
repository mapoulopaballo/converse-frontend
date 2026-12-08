package com.example.myapplication;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TaskApiService {

    @GET("api/tasks/schedule")
    Call<List<EventResponseDto>> getScheduleEvents(@Query("startDate") String startDate , @Query("endDate") String endDate);

    @POST("/api/tasks/creation")
    Call<Void>createTask(@Body TaskRequestDto taskRequestDto);

    @PATCH("/api/tasks/{id}")
    Call<EventResponseDto>  updateTask(@Path("id") Long taskId , @Body TaskUpdateRequestDto requestDto);
}

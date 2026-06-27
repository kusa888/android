package com.example.homeworkapp.data.api

import com.example.homeworkapp.data.model.ApiResponse
import com.example.homeworkapp.data.model.Homework
import okhttp3.MultipartBody
import retrofit2.http.*

interface HomeworkApi {

    @GET("homework/list")
    suspend fun getHomeworkList(): ApiResponse<List<Homework>>

    @POST("homework")
    suspend fun submitHomework(@Body homework: Homework): ApiResponse<Homework>

    @Multipart
    @POST("homework/upload")
    suspend fun uploadImage(@Part image: MultipartBody.Part): ApiResponse<String>

    @DELETE("homework/{id}")
    suspend fun deleteHomework(@Path("id") id: Int): ApiResponse<Unit>
}

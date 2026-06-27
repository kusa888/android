package com.example.homeworkapp.data.repository

import com.example.homeworkapp.data.api.HomeworkApi
import com.example.homeworkapp.data.api.ServiceCreator
import com.example.homeworkapp.data.model.ApiResponse
import com.example.homeworkapp.data.model.Homework
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class HomeworkRepository {

    private val api: HomeworkApi = ServiceCreator.create()

    suspend fun getHomeworkList(): Result<List<Homework>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getHomeworkList()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitHomework(homework: Homework): Result<Homework> = withContext(Dispatchers.IO) {
        try {
            val response = api.submitHomework(homework)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadImage(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("image", file.name, requestBody)
            val response = api.uploadImage(part)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHomework(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteHomework(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

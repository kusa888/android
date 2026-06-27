package com.example.homeworkapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeworkapp.data.model.Homework
import com.example.homeworkapp.data.repository.MockHomeworkRepository
import kotlinx.coroutines.launch
import java.io.File

class HomeworkViewModel : ViewModel() {

    private val repository = MockHomeworkRepository()

    private val _homeworkList = MutableLiveData<List<Homework>>()
    val homeworkList: LiveData<List<Homework>> = _homeworkList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _submitSuccess = MutableLiveData<Boolean>()
    val submitSuccess: LiveData<Boolean> = _submitSuccess

    init {
        loadHomeworkList()
    }

    fun loadHomeworkList() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repository.getHomeworkList()
            result.onSuccess { list ->
                _homeworkList.value = list
            }.onFailure { e ->
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun submitHomework(title: String, content: String, imageFile: File?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            var imageUrl: String? = null
            if (imageFile != null) {
                val uploadResult = repository.uploadImage(imageFile)
                uploadResult.onSuccess { url ->
                    imageUrl = url
                }.onFailure { e ->
                    _error.value = "图片上传失败: ${e.message}"
                    _isLoading.value = false
                    return@launch
                }
            }

            val homework = Homework(
                title = title,
                content = content,
                imageUrl = imageUrl
            )

            val result = repository.submitHomework(homework)
            result.onSuccess {
                _submitSuccess.value = true
                loadHomeworkList()
            }.onFailure { e ->
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun deleteHomework(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteHomework(id)
            result.onSuccess {
                loadHomeworkList()
            }.onFailure { e ->
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSubmitSuccess() {
        _submitSuccess.value = false
    }
}

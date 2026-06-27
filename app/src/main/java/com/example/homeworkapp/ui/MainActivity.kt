package com.example.homeworkapp.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.homeworkapp.databinding.ActivityMainBinding
import com.example.homeworkapp.databinding.DialogSubmitHomeworkBinding
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HomeworkViewModel by viewModels()
    private lateinit var adapter: HomeworkAdapter

    private var selectedImageFile: File? = null

    private var selectedImageUri: Uri? = null
    private var dialogBinding: DialogSubmitHomeworkBinding? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                selectedImageFile = uriToFile(uri)
                dialogBinding?.let { binding ->
                    Glide.with(this)
                        .load(uri)
                        .centerCrop()
                        .into(binding.ivPreview)
                    binding.ivPreview.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSwipeRefresh()
        setupFab()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = HomeworkAdapter(
            onDeleteClick = { homework ->
                showDeleteConfirmation(homework.id)
            },
            onImageClick = { imageUrl ->
                // 可以放大查看图片
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadHomeworkList()
        }
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            showSubmitDialog()
        }
    }

    private fun observeViewModel() {
        viewModel.homeworkList.observe(this) { list ->
            adapter.submitList(list)
            binding.emptyView.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.submitSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, getString(R.string.success), Toast.LENGTH_SHORT).show()
                viewModel.clearSubmitSuccess()
            }
        }
    }

    private fun showSubmitDialog() {
        dialogBinding = DialogSubmitHomeworkBinding.inflate(layoutInflater)
        val currentBinding = dialogBinding ?: return

        selectedImageFile = null
        selectedImageUri = null
        currentBinding.ivPreview.visibility = android.view.View.GONE

        currentBinding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply {
                type = "image/*"
            }
            pickImageLauncher.launch(intent)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.submit_homework)
            .setView(currentBinding.root)
            .setPositiveButton(R.string.submit) { _, _ ->
                val title = currentBinding.etTitle.text.toString()
                val content = currentBinding.etContent.text.toString()
                if (title.isNotBlank() && content.isNotBlank()) {
                    viewModel.submitHomework(title, content, selectedImageFile)
                } else {
                    Toast.makeText(this, "请填写标题和内容", Toast.LENGTH_SHORT).show()
                }
                dialogBinding = null
            }
            .setNegativeButton(R.string.cancel) { _, _ ->
                dialogBinding = null
            }
            .show()
    }

    private fun showDeleteConfirmation(id: Int) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete)
            .setMessage(R.string.confirm_delete)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteHomework(id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            inputStream.close()
            file
        } catch (e: Exception) {
            null
        }
    }
}

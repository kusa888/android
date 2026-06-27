package com.example.homeworkapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.homeworkapp.data.model.Homework
import com.example.homeworkapp.databinding.ItemHomeworkBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeworkAdapter(
    private val onDeleteClick: (Homework) -> Unit,
    private val onImageClick: (String) -> Unit
) : ListAdapter<Homework, HomeworkAdapter.HomeworkViewHolder>(HomeworkDiffCallback()) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeworkViewHolder {
        val binding = ItemHomeworkBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HomeworkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HomeworkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HomeworkViewHolder(
        private val binding: ItemHomeworkBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(homework: Homework) {
            binding.tvTitle.text = homework.title
            binding.tvContent.text = homework.content
            binding.tvTime.text = dateFormat.format(Date(homework.createTime))

            if (homework.imageUrl.isNullOrEmpty()) {
                binding.ivImage.visibility = View.GONE
            } else {
                binding.ivImage.visibility = View.VISIBLE
                Glide.with(binding.root.context)
                    .load(homework.imageUrl)
                    .centerCrop()
                    .into(binding.ivImage)

                binding.ivImage.setOnClickListener {
                    onImageClick(homework.imageUrl)
                }
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(homework)
            }
        }
    }

    class HomeworkDiffCallback : DiffUtil.ItemCallback<Homework>() {
        override fun areItemsTheSame(oldItem: Homework, newItem: Homework): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Homework, newItem: Homework): Boolean {
            return oldItem == newItem
        }
    }
}

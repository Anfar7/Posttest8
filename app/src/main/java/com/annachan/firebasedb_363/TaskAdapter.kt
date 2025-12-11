package com.annachan.firebasedb_363

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.annachan.firebasedb_363.databinding.ItemTaskBinding
import com.google.android.material.card.MaterialCardView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val listener: (Task) -> Unit,
    private val deleteListener: (Task) -> Unit,
    private val completeListener: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size

    inner class TaskViewHolder(internal val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    listener(tasks[adapterPosition])
                }
            }
            binding.buttonDelete.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    deleteListener(tasks[adapterPosition])
                }
            }
            binding.checkboxCompleted.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    completeListener(tasks[adapterPosition])
                }
            }
        }

        fun bind(task: Task) {
            binding.textViewTitle.text = task.title
            binding.textViewDescription.text = task.description
            binding.textViewDeadline.text = task.deadline
            binding.checkboxCompleted.isChecked = task.completed

            val cardView = itemView as MaterialCardView
            if (task.completed) {
                binding.textViewTitle.paintFlags = binding.textViewTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                cardView.setCardBackgroundColor(Color.LTGRAY)
            } else {
                binding.textViewTitle.paintFlags = binding.textViewTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                cardView.setCardBackgroundColor(Color.WHITE)
            }
        }
    }
}

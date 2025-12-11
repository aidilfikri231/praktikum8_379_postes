package com.prak8pmob.postes_379

import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prak8pmob.postes_379.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var tasks: List<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onCheck: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    fun updateData(list: List<Task>) {
        tasks = list
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(val b: ItemTaskBinding)
        : RecyclerView.ViewHolder(b.root) {

        fun bind(task: Task) {

            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            // SET DATA
            b.tvTitle.text = task.title
            b.tvDesc.text = task.description
            b.tvDeadline.text = sdf.format(Date(task.deadline ?: 0))

            // CHECKBOX STATE
            b.checkTask.isChecked = task.isCompleted

            // CORETLIST
            if (task.isCompleted) {
                b.tvTitle.paintFlags = b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                b.tvDesc.paintFlags = b.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                b.tvTitle.paintFlags = b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                b.tvDesc.paintFlags = b.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // WARNA CARD
            b.root.setCardBackgroundColor(
                if (task.isCompleted) Color.parseColor("#E8E8E8")
                else Color.WHITE
            )

            // LISTENER CHECKBOX
            b.checkTask.setOnClickListener {
                Log.d("CHECKBOX", "Checkbox diklik untuk: ${task.title}")
                onCheck(task)
            }

            // BUTTONS
            b.btnEdit.setOnClickListener { onEdit(task) }
            b.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        return TaskViewHolder(
            ItemTaskBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size
}

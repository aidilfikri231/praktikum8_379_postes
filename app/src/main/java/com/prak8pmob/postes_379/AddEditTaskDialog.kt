package com.prak8pmob.postes_379

import android.app.DatePickerDialog
import android.content.Context
import android.service.notification.Condition.newId
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.prak8pmob.postes_379.databinding.DialogAddEditBinding
import java.nio.file.Files.delete
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val existingTask: Task? = null,
    private val onSaved: (() -> Unit)? = null
) {

    private var selectedDateMillis: Long? = null

    fun show() {
        val binding = DialogAddEditBinding.inflate(android.view.LayoutInflater.from(context))

        // setup initial values for edit
        if (existingTask != null) {
            binding.tvDialogTitle.text = "Perbarui Tugas"
            binding.edtTitle.setText(existingTask.title)
            binding.edtDesc.setText(existingTask.description)
            existingTask.deadline?.let {
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.edtDeadline.setText(sdf.format(Date(it)))
                selectedDateMillis = it
            }
        } else {
            binding.tvDialogTitle.text = "Tambah Tugas Baru"
        }

        // datepicker
        binding.edtDeadline.setOnClickListener {
            val now = Calendar.getInstance()
            val dp = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d, 0, 0, 0)
                    // prevent past date
                    if (cal.timeInMillis < Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY,0); set(Calendar.MINUTE,0) }.timeInMillis) {
                        Toast.makeText(context, "Tidak bisa memilih tanggal yang sudah lewat", Toast.LENGTH_SHORT).show()
                    } else {
                        selectedDateMillis = cal.timeInMillis
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        binding.edtDeadline.setText(sdf.format(cal.time))
                    }
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
            )
            dp.datePicker.minDate = Calendar.getInstance().timeInMillis
            dp.show()
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setCancelable(false)
            .create()

        binding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString().trim()
            val desc = binding.edtDesc.text.toString().trim()
            val deadline = selectedDateMillis

            if (title.isEmpty()) {
                Toast.makeText(context, "Judul harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (deadline == null) {
                Toast.makeText(context, "Pilih deadline", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (existingTask == null) {
                // new
                val newId = tasksRef.push().key ?: UUID.randomUUID().toString()
                val task = Task(
                    id = newId,
                    title = title,
                    description = desc,
                    deadline = deadline,
                    isCompleted = false
                )
                tasksRef.child(newId).setValue(task)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Tugas berhasil ditambah", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        onSaved?.invoke()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // update
                val updated = existingTask.copy(
                    title = title,
                    description = desc,
                    deadline = deadline
                )
                tasksRef.child(existingTask.id!!).setValue(updated)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Tugas berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        onSaved?.invoke()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }

        }

        dialog.show()
    }
}

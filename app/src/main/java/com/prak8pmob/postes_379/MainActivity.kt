package com.prak8pmob.postes_379

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*
import com.prak8pmob.postes_379.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var adapter: TaskAdapter
    private val allTasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = TaskAdapter(
            listOf(),
            onEdit = { task -> onEditTask(task) },
            onDelete = { task -> onDeleteTask(task) },
            onCheck = { task -> onCheckTask(task) }   // ⬅ WAJIB ADA
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener {
            AddEditTaskDialog(this, tasksRef).show()
        }

        fetchData()
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                allTasks.clear()

                snapshot.children.forEach { ds ->
                    val map = ds.value as? Map<String, Any?> ?: return@forEach
                    val task = Task.fromMap(map)
                    allTasks.add(task)
                }

                refreshList()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun refreshList() {
        val active = allTasks.filter { !it.isCompleted }.sortedBy { it.deadline }
        val completed = allTasks.filter { it.isCompleted }.sortedBy { it.deadline }
        adapter.updateData(active + completed)

        if (allTasks.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        }
    }

    private fun onCheckTask(task: Task) {
        val updated = task.copy(isCompleted = !task.isCompleted)

        tasksRef.child(task.id!!).setValue(updated)
            .addOnSuccessListener {
                refreshList()
            }
    }

    private fun onEditTask(task: Task) {
        AddEditTaskDialog(this, tasksRef, task).show()
    }

    private fun onDeleteTask(task: Task) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus tugas?")
            .setMessage("Yakin ingin menghapus tugas \"${task.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                task.id?.let { id ->
                    tasksRef.child(id).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(this, "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show()
                            refreshList()
                        }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

}

package com.annachan.firebasedb_363

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.annachan.firebasedb_363.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var taskAdapter: TaskAdapter
    private val tasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        setupRecyclerView()
        fetchData()
        setupAddButton()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(tasks, { task ->
            // Handle task item click
            showEditTaskDialog(task)
        }, { task ->
            // Handle delete button click
            showDeleteConfirmationDialog(task)
        }, { task ->
            // Handle complete button click
            toggleTaskCompleted(task)
        })
        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tasks.clear()
                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    task?.id = data.key
                    task?.let { tasks.add(it) }
                }
                tasks.sortBy { it.completed }
                taskAdapter.notifyDataSetChanged()
                updateEmptyView()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTask.setOnClickListener {
            val dialog = AddTaskDialog(this, tasksRef)
            dialog.show()
        }
    }

    private fun showEditTaskDialog(task: Task) {
        val dialog = AddTaskDialog(this, tasksRef, task)
        dialog.show()
    }

    private fun showDeleteConfirmationDialog(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Apakah Anda yakin ingin menghapus tugas ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteTask(task)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTask(task: Task) {
        task.id?.let {
            tasksRef.child(it).removeValue().addOnSuccessListener {
                Toast.makeText(this, "Tugas berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleTaskCompleted(task: Task) {
        val updatedTask = task.copy(completed = !task.completed)
        task.id?.let {
            tasksRef.child(it).setValue(updatedTask).addOnSuccessListener {
                Toast.makeText(this, "Tugas diperbarui!", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateEmptyView() {
        if (tasks.isEmpty()) {
            binding.emptyView.visibility = android.view.View.VISIBLE
            binding.rvTasks.visibility = android.view.View.GONE
        } else {
            binding.emptyView.visibility = android.view.View.GONE
            binding.rvTasks.visibility = android.view.View.VISIBLE
        }
    }
}

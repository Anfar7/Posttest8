package com.annachan.firebasedb_363

import android.app.DatePickerDialog
import android.content.Context
import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.widget.Toast
import com.annachan.firebasedb_363.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val task: Task? = null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        task?.let {
            dialogBinding.editTextTitleBook.setText(it.title)
            dialogBinding.editTextDescription.setText(it.description)
            dialogBinding.editTextRelease.setText(it.deadline)
        }

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis()
            datePickerDialog.show()
        }

        val title = if (task == null) "Tambah Tugas Baru" else "Edit Tugas"

        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->

                val title = dialogBinding.editTextTitleBook.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()
                val deadline = dialogBinding.editTextRelease.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    if (task == null) {
                        saveDataToFirebase(title, description, deadline)
                    } else {
                        updateDataInFirebase(task.id, title, description, deadline)
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, description: String, deadline: String) {
        val id = tasksRef.push().key
        val newTask = Task(id, title, description, deadline)

        id?.let {
            tasksRef.child(it).setValue(newTask)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateDataInFirebase(id: String?, title: String, description: String, deadline: String) {
        val updatedTask = Task(id, title, description, deadline)
        id?.let {
            tasksRef.child(it).setValue(updatedTask)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}

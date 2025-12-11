package com.annachan.firebasedb_363

import com.google.firebase.database.Exclude

data class Task(
    @get:Exclude
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var deadline: String? = null,
    var completed: Boolean = false
)

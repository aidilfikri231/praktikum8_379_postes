package com.prak8pmob.postes_379

data class Task(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var deadline: Long? = null,
    var isCompleted: Boolean = false
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "description" to description,
            "deadline" to deadline,
            "isCompleted" to isCompleted
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): Task {
            return Task(
                id = map["id"] as? String,
                title = map["title"] as? String,
                description = map["description"] as? String,
                deadline = (map["deadline"] as? Number)?.toLong(),
                isCompleted = map["isCompleted"] as? Boolean ?: false
            )
        }
    }
}

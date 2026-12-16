package ao.co.isptec.aplm.lab3p2_mvvm.data.model

import java.util.Date
import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val timestamp: Date = Date()
)

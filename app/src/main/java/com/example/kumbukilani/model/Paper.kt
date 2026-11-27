package com.example.kumbukilani.model

data class Paper(
    val id: Int,
    val code: String,
    val title: String,
    val programme: String,
    val year: String,
    val type: String,
    val fileName: String,
    val size: String,
    val description: String =
        "Past examination paper uploaded from PC or device.",
    val pdfUriString: String? = null,
    val isDeleted: Boolean = false
)

object SampleData {
    val papers = emptyList<Paper>()
}

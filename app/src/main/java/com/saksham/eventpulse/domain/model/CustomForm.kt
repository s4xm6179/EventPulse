package com.saksham.eventpulse.domain.model

enum class FormFieldType(val displayName: String) {
    SHORT_TEXT("Short Text"),
    LONG_TEXT("Long Text"),
    EMAIL("Email"),
    PHONE("Phone"),
    NUMBER("Number"),
    SINGLE_CHOICE("Single Choice"),
    MULTIPLE_CHOICE("Multiple Choice"),
    DROPDOWN("Dropdown"),
    CHECKBOX("Checkbox"),
    DATE("Date"),
    URL("URL")
}

data class FormField(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val fieldType: FormFieldType = FormFieldType.SHORT_TEXT,
    val isRequired: Boolean = true,
    val placeholder: String = "",
    val options: List<String> = emptyList(),
    val order: Int = 0
)

data class FormResponse(
    val fieldId: String = "",
    val fieldTitle: String = "",
    val value: String = ""
)

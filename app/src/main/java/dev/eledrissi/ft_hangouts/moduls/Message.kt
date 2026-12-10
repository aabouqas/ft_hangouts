package dev.eledrissi.ft_hangouts.moduls

data class Message(
    val id: Long = 0,
    val contactId: Long,
    val content: String,
    val timestamp: Long,
    val isSent: Boolean
)
package dev.eledrissi.ft_hangouts.moduls

data class Message(
    val id: Long,
    val contactId: Long,
    val content: String,
    val timestamp: Long,
    val isSent: Boolean
)
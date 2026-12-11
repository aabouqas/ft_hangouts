package dev.eledrissi.ft_hangouts.moduls

data class Contact(
    val id: Long,
    val firstName: String,
    val lastName: String? = null,
    val phone: String,
    val email: String? = null,
    val address: String? = null,
    val avatarPath: String? = null
)
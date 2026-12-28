package com.example.data.model

enum class BloodType(val label: String, val turkishAlias: String) {
    A_POS("A+", "A+"),
    A_NEG("A-", "A-"),
    B_POS("B+", "B+"),
    B_NEG("B-", "B-"),
    O_POS("O+", "0+"),
    O_NEG("O-", "0-"),
    AB_POS("AB+", "AB+"),
    AB_NEG("AB-", "AB-");

    companion object {
        fun fromLabel(value: String): BloodType {
            val normalized = value.trim().uppercase().replace('0', 'O')
            return entries.firstOrNull { it.label == normalized } ?: O_POS
        }

        val allLabels: List<String> = entries.map { it.label }
    }
}

package com.example.autoszerviznaplo

import android.content.Context

data class ServiceRecord(
    val id: Long = 0L,
    val date: String,
    val mileage: Int,
    val category: String,
    val description: String,
    val cost: Int
)

fun ServiceRecord.toDisplayString(context: Context): String {
    val keys = context.resources.getStringArray(R.array.service_category_keys)
    val labels = context.resources.getStringArray(R.array.service_category_labels)

    val index = keys.indexOf(category)
    val categoryLabel = if (index >= 0) labels[index] else category

    // %1$s..%5$d helyére sorban: dátum, kategória, leírás, km, költség.
    return context.getString(R.string.record_row, date, categoryLabel, description, mileage, cost)
}
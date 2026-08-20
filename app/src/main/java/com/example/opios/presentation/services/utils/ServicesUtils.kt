package com.example.opios.presentation.services.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun openEmail(context: Context, email: String) {
    if (email.isBlank()) {
        Toast.makeText(context, "Email не указан", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse("mailto:$email")
    }
    // Если есть приложения, показываем выбор; иначе копируем
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(Intent.createChooser(intent, "Выберите почтовое приложение"))
    } else {
        copyToClipboard(context, email, "email")
        Toast.makeText(context, "Email скопирован в буфер", Toast.LENGTH_SHORT).show()
    }
}

fun openPhone(context: Context, phone: String) {
    if (phone.isBlank()) {
        Toast.makeText(context, "Телефон не указан", Toast.LENGTH_SHORT).show()
        return
    }
    val cleanedPhone = phone.replace(Regex("[^\\d+]"), "")
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$cleanedPhone")
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(Intent.createChooser(intent, "Выберите приложение для звонков"))
    } else {
        copyToClipboard(context, phone, "phone")
        Toast.makeText(context, "Телефон скопирован в буфер", Toast.LENGTH_SHORT).show()
    }
}

private fun copyToClipboard(context: Context, text: String, label: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
}
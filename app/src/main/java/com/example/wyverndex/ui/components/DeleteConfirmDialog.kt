package com.example.wyverndex.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.wyverndex.ui.theme.WyvernCrimson
import com.example.wyverndex.ui.theme.WyvernGold

@Composable
fun DeleteConfirmDialog(
    title: String = "Konfirmasi Hapus",
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WyvernCrimson,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = WyvernGold
                )
            ) {
                Text("Batal")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

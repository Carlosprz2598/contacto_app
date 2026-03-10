package com.cursokotlin.contactos_app.ui.screens

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cursokotlin.contactos_app.ui.theme.BackgroundSoft
import com.cursokotlin.contactos_app.ui.theme.BluePrimary
import com.cursokotlin.contactos_app.ui.theme.CardWhite
import com.cursokotlin.contactos_app.ui.theme.TextPrimary
import com.cursokotlin.contactos_app.ui.theme.TextSecondary
import com.cursokotlin.contactos_app.ui.viewmodel.ContactsViewModel

@Composable
fun ContactFormScreen(
    vm: ContactsViewModel,
    id: Int?,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        photoUri = uri?.toString()
    }

    LaunchedEffect(id) {
        if (id != null) {
            vm.loadContact(id)
        }
    }

    val selected by vm.selected.collectAsState()

    LaunchedEffect(selected, id) {
        if (id != null && selected != null) {
            name = selected!!.name
            phone = selected!!.phone
            email = selected!!.email
            photoUri = selected!!.photoUri
        }
    }

    fun validate(): Boolean {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanEmail = email.trim()

        nameError = when {
            cleanName.isEmpty() -> "El nombre es obligatorio"
            cleanName.length < 3 -> "El nombre debe tener al menos 3 caracteres"
            cleanName.length > 20 -> "El nombre no puede tener más de 20 caracteres"
            else -> null
        }

        phoneError = when {
            cleanPhone.isEmpty() -> "El teléfono es obligatorio"
            cleanPhone.length != 10 -> "El teléfono debe tener exactamente 10 dígitos"
            !cleanPhone.all { it.isDigit() } -> "El teléfono solo debe contener números"
            else -> null
        }

        emailError = when {
            cleanEmail.isEmpty() -> null
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Correo inválido"
            else -> null
        }

        return nameError == null && phoneError == null && emailError == null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSoft)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(BluePrimary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = CardWhite
                        )
                    }

                    Text(
                        text = if (id == null) "Nuevo Contacto" else "Editar Contacto",
                        color = CardWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                ContactPhotoPicker(
                    name = name,
                    photoUri = photoUri,
                    onClick = { imagePickerLauncher.launch("image/*") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (name.isBlank()) "Nombre del contacto" else name,
                    color = CardWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Toca la foto para seleccionar una imagen",
                    color = CardWhite.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CustomContactField(
                value = name,
                onValueChange = {
                    if (it.length <= 20) {
                        name = it
                        nameError = null
                    }
                },
                label = "Nombre",
                icon = Icons.Default.Person,
                error = nameError
            )

            CustomContactField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                },
                label = "Correo",
                icon = Icons.Default.Email,
                error = emailError
            )

            CustomContactField(
                value = phone,
                onValueChange = {
                    val filtered = it.filter { char -> char.isDigit() }
                    if (filtered.length <= 10) {
                        phone = filtered
                        phoneError = null
                    }
                },
                label = "Móvil",
                icon = Icons.Default.Call,
                error = phoneError
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (validate()) {
                        vm.saveContact(
                            id = id,
                            name = name.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            photoUri = photoUri
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BluePrimary,
                    contentColor = CardWhite
                )
            ) {
                Text(
                    text = if (id == null) "Guardar" else "Actualizar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ContactPhotoPicker(
    name: String,
    photoUri: String?,
    onClick: () -> Unit
) {
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"

    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrEmpty()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Foto del contacto",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(CardWhite.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CustomContactField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    error: String?
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BluePrimary
                )
            },
            singleLine = true,
            isError = error != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BluePrimary,
                unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                focusedLabelColor = BluePrimary,
                unfocusedLabelColor = TextSecondary,
                cursorColor = BluePrimary,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            )
        )

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}
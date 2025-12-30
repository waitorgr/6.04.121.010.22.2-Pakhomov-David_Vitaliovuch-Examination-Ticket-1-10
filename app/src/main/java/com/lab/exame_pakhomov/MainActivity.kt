package com.lab.exame_pakhomov

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import coil.compose.rememberAsyncImagePainter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

@Serializable
data class Patient(
    var fullName: String = "",
    var phoneNumber: String = "",
    var birthDate: String = "",
    var visitDate: String = "",
    var doctorSpecialization: String = "",
    var photoUri: String = ""
)

class MainActivity : ComponentActivity() {

    private val filename = "patient.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedPatient = loadPatient(this) ?: Patient()

        setContent {
            PatientForm(
                patient = savedPatient,
                onSave = { patient ->
                    savePatient(this, patient)
                    showToast(this, getString(R.string.toast_saved))
                },
                onCall = { phone ->
                    callNumber(this, phone)
                },
                onChangeLanguage = { lang ->
                    setLocale(lang)
                }
            )
        }
    }

    private fun savePatient(context: Context, patient: Patient) {
        val jsonString = Json.encodeToString(Patient.serializer(), patient)
        val file = File(context.filesDir, filename)
        file.writeText(jsonString)
    }

    private fun loadPatient(context: Context): Patient? {
        val file = File(context.filesDir, filename)
        if (!file.exists()) return null
        val jsonString = file.readText()
        return Json.decodeFromString(Patient.serializer(), jsonString)
    }

    private fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    private fun callNumber(context: Context, phoneNumber: String) {
        if (phoneNumber.isNotBlank()) {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }
            context.startActivity(intent)
        } else {
            showToast(context, getString(R.string.toast_no_phone))
        }
    }

    private fun setLocale(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        recreate()
    }
}

@Composable
fun PatientForm(
    patient: Patient,
    onSave: (Patient) -> Unit,
    onCall: (String) -> Unit,
    onChangeLanguage: (String) -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf(patient.fullName) }
    var phoneNumber by rememberSaveable { mutableStateOf(patient.phoneNumber) }
    var birthDate by rememberSaveable { mutableStateOf(patient.birthDate) }
    var visitDate by rememberSaveable { mutableStateOf(patient.visitDate) }
    var specialization by rememberSaveable { mutableStateOf(patient.doctorSpecialization) }
    var photoUri by rememberSaveable { mutableStateOf(patient.photoUri) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { photoUri = it.toString() } }

    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Поля форми
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.label_fullname), modifier = Modifier.weight(1f))
                TextField(value = fullName, onValueChange = { fullName = it }, modifier = Modifier.weight(2f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.label_phone), modifier = Modifier.weight(1f))
                TextField(value = phoneNumber, onValueChange = { phoneNumber = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.weight(2f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.label_birthdate), modifier = Modifier.weight(1f))
                TextField(value = birthDate, onValueChange = { birthDate = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(2f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.label_visitdate), modifier = Modifier.weight(1f))
                TextField(value = visitDate, onValueChange = { visitDate = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(2f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.label_specialization), modifier = Modifier.weight(1f))
                TextField(value = specialization, onValueChange = { specialization = it }, modifier = Modifier.weight(2f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Фото пацієнта
            photoUri.takeIf { it.isNotEmpty() }?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Фото пацієнта",
                    modifier = Modifier.size(120.dp).padding(8.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            Button(onClick = { launcher.launch("image/*") }) {
                Text(stringResource(R.string.button_select_photo))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка зміни мови
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { onChangeLanguage("uk") }) { Text("Українська") }
                Button(onClick = { onChangeLanguage("it") }) { Text("Italiano") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка з коротким та довгим натисканням
            Box(
                modifier = Modifier.fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            val newPatient = Patient(
                                fullName,
                                phoneNumber,
                                birthDate,
                                visitDate,
                                specialization,
                                photoUri
                            )
                            onSave(newPatient)
                        },
                        onLongClick = { onCall(phoneNumber) }
                    )
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp)
            ) {
                Text(
                    stringResource(R.string.button_save_call),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

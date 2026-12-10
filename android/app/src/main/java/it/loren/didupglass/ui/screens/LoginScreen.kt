package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.AppState
import it.loren.didupglass.ui.AccentButton
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark

@Composable
fun LoginScreen(
    state: AppState,
    onLogin: (scuola: String, utente: String, password: String, ricorda: Boolean) -> Unit,
    onWebLogin: () -> Unit,
    onDemo: () -> Unit,
    onDismissError: () -> Unit,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current

    var scuola by rememberSaveable { mutableStateOf("") }
    var utente by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var ricorda by rememberSaveable { mutableStateOf(true) }
    var visibile by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(Modifier.height(28.dp))

        Box(
            Modifier
                .size(86.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(accent, accent.copy(alpha = 0.55f))
                    ),
                    RoundedCornerShape(28.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.School,
                null,
                tint = it.loren.didupglass.ui.coloreSopra(accent),
                modifier = Modifier.size(44.dp),
            )
        }

        Spacer(Modifier.height(22.dp))
        Text(
            "glassUP",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Il tuo registro, come piace a te",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
        )

        Spacer(Modifier.height(28.dp))

        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
            AccentButton(
                text = "Accedi sul sito Argo",
                loading = state.loading,
                onClick = onWebLogin,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Si apre la pagina ufficiale di portaleargo.it: password, SPID o CIE senza che l'app veda le credenziali.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
                )
                Text(
                    "oppure",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
                )
            }
            Spacer(Modifier.height(14.dp))

            GlassField(
                value = scuola,
                onValueChange = { scuola = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(10) },
                label = "Codice scuola",
                hint = "es. SC12345",
                icon = Icons.Rounded.School,
                keyboardType = KeyboardType.Text,
            )
            Spacer(Modifier.height(12.dp))
            GlassField(
                value = utente,
                onValueChange = { utente = it },
                label = "Utente",
                hint = "nome.cognome",
                icon = Icons.Rounded.Person,
                keyboardType = KeyboardType.Text,
            )
            Spacer(Modifier.height(12.dp))
            GlassField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                hint = "••••••••",
                icon = Icons.Rounded.Lock,
                keyboardType = KeyboardType.Password,
                password = true,
                visibile = visibile,
                onToggleVisible = { visibile = !visibile },
                imeAction = ImeAction.Done,
            )

            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Checkbox(
                    checked = ricorda,
                    onCheckedChange = { ricorda = it },
                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                        checkedColor = accent,
                        uncheckedColor = Color.White.copy(alpha = 0.35f),
                    ),
                )
                Text(
                    "Ricorda le credenziali (cifrate sul dispositivo)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                )
            }

            Spacer(Modifier.height(10.dp))
            AccentButton(
                text = "Entra",
                loading = state.loading,
                enabled = scuola.isNotBlank() && utente.isNotBlank() && password.isNotBlank(),
                onClick = { onLogin(scuola, utente, password, ricorda) },
            )

            if (state.errore != null) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        state.errore!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissError) {
                        Text("Chiudi", color = accent)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onDemo, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Esplora con dati di esempio",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "Progetto non ufficiale, non affiliato ad Argo Software.\nUsa le tue credenziali di DiDUP Famiglia: restano cifrate sul telefono.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
        )

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun GlassField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    hint: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    password: Boolean = false,
    visibile: Boolean = false,
    onToggleVisible: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    val container = Color.White.copy(alpha = if (dark) 0.055f else 0.55f)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(hint, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = {
            Icon(icon, null, tint = accent.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
        },
        trailingIcon = if (password && onToggleVisible != null) {
            {
                Icon(
                    if (visibile) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visibile) "Nascondi password" else "Mostra password",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onToggleVisible),
                )
            }
        } else null,
        visualTransformation = if (password && !visibile) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            focusedBorderColor = accent,
            unfocusedBorderColor = Color.White.copy(alpha = if (dark) 0.12f else 0.5f),
            focusedLabelColor = accent,
            unfocusedLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            cursorColor = accent,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

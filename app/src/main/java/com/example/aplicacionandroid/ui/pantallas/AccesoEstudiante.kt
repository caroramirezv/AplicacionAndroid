package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplicacionandroid.R
import com.example.aplicacionandroid.model.LONGITUD_CODIGO
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.EstudianteViewModel

@Composable
fun AccesoEstudiante(
    vm: EstudianteViewModel,
    onContinuar: () -> Unit,
    onVolverLogin: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val puedeIngresar = vm.identificador.isNotBlank() && vm.codigo.length == LONGITUD_CODIGO && !vm.cargando

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Mismo encabezado exacto que LoginScreen para transición sin saltos
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = "Logo Escuela Escritora Marcela Paz",
            modifier = Modifier.size(140.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "MPAZ PsicoEvalúa",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AzulTitulo,
            textAlign = TextAlign.Center
        )
        Text(
            "Selecciona cómo deseas ingresar",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )

        Spacer(Modifier.height(20.dp))

        // Mismo selector de pestañas en la misma posición
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
        ) {
            SegmentedButton(
                selected = false,
                onClick = onVolverLogin,
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("Psicólogo PIE", fontWeight = FontWeight.SemiBold)
            }
            SegmentedButton(
                selected = true,
                onClick = { },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("Estudiante", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Misma tarjeta y proporciones que el formulario del psicólogo
        ElevatedCard(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            shape = FormaTarjeta
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Ingreso de estudiante",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AzulTitulo
                )

                OutlinedTextField(
                    value = vm.identificador,
                    onValueChange = { nuevo ->
                        vm.identificador = nuevo.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' }
                            .take(20)
                        vm.error = null
                    },
                    label = { Text("ID de estudiante") },
                    placeholder = { Text("Ej: EST-001") },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                    singleLine = true,
                    enabled = !vm.cargando,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = vm.codigo,
                    onValueChange = { nuevo ->
                        vm.codigo = nuevo.uppercase()
                            .filter { it.isLetterOrDigit() }
                            .take(LONGITUD_CODIGO)
                        vm.error = null
                        if (vm.codigo.length == LONGITUD_CODIGO) {
                            focusManager.clearFocus()
                        }
                    },
                    label = { Text("Código temporal (${vm.codigo.length}/$LONGITUD_CODIGO)") },
                    placeholder = { Text("Pídelo a tu psicólogo") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    trailingIcon = {
                        if (vm.codigo.isEmpty()) {
                            IconButton(
                                enabled = !vm.cargando,
                                onClick = {
                                    clipboard.getText()?.text?.let { pegado ->
                                        vm.codigo = pegado.uppercase()
                                            .filter { it.isLetterOrDigit() }
                                            .take(LONGITUD_CODIGO)
                                        vm.error = null
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = "Pegar código")
                            }
                        }
                    },
                    textStyle = if (vm.codigo.isNotEmpty()) {
                        TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
                    singleLine = true,
                    enabled = !vm.cargando,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (puedeIngresar) vm.ingresar(onContinuar)
                        }
                    ),
                    isError = vm.error != null,
                    supportingText = {
                        vm.error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { vm.ingresar(onContinuar) },
                    enabled = puedeIngresar,
                    shape = FormaControl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (vm.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            "Ingresar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
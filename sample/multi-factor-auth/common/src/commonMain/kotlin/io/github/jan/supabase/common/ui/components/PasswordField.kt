package io.github.jan.supabase.common.ui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import io.github.jan.supabase.common.ui.icons.key
import io.github.jan.supabase.common.ui.icons.visibility
import io.github.jan.supabase.common.ui.icons.visibility_off

@Composable
fun PasswordField(
    password: String,
    onPasswordChanged: (String) -> Unit,
    label: String = "Password",
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions()
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        password,
        onValueChange = onPasswordChanged,
        leadingIcon = { Icon(key, "Password") },
        label = { Text(label) },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
        singleLine = true,
        trailingIcon = {
            IconButton({
                visible = !visible
            }) {
                Icon(if(visible) visibility else visibility_off, "", tint = MaterialTheme.colorScheme.onBackground)
            }
        },
        modifier = modifier
    )
}
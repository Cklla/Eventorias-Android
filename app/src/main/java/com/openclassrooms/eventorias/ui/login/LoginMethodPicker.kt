package com.openclassrooms.eventorias.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import com.firebase.ui.auth.R as FirebaseUiR

private val GoogleButtonBackground = Color.White
private val GoogleButtonContent = Color(0xFF1F1F1F)

/**
 * Écran de choix de la méthode de connexion : logo, titre et boutons Google et e-mail.
 */
@Composable
fun LoginMethodPicker(
    onGoogleClick: () -> Unit,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_eventorias_logo),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = FontFamily.Serif,
                letterSpacing = 4.sp
            ),
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(72.dp))
        Button(
            onClick = onGoogleClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoogleButtonBackground,
                contentColor = GoogleButtonContent
            )
        ) {
            Image(
                painter = painterResource(FirebaseUiR.drawable.fui_ic_googleg_color_24dp),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = stringResource(R.string.login_sign_in_google))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onEmailClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(4.dp)
        ) {
            Image(
                painter = painterResource(FirebaseUiR.drawable.fui_ic_mail_white_24dp),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = stringResource(R.string.login_sign_in_email))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF222125)
@Composable
private fun LoginMethodPickerPreview() {
    EventoriasTheme {
        LoginMethodPicker(onGoogleClick = {}, onEmailClick = {})
    }
}

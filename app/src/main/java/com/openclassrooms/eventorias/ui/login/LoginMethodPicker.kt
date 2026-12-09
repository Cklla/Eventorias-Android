package com.openclassrooms.eventorias.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import com.firebase.ui.auth.R as FirebaseUiR

private val GoogleButtonBackground = Color.White
private val GoogleButtonContent = Color(0xFF49454F)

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
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Bloc placé au tiers supérieur de l'écran plutôt qu'au centre
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_eventorias_logo),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(32.dp))
        Icon(
            painter = painterResource(R.drawable.ic_eventorias_wordmark),
            contentDescription = stringResource(R.string.app_name),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(64.dp))
        // Les deux boutons prennent la largeur du plus long libellé, 242 dp au minimum
        Column(
            modifier = Modifier.width(IntrinsicSize.Max),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            LoginButton(
                text = stringResource(R.string.login_sign_in_google),
                icon = painterResource(FirebaseUiR.drawable.fui_ic_googleg_color_24dp),
                onClick = onGoogleClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoogleButtonBackground,
                    contentColor = GoogleButtonContent
                )
            )
            LoginButton(
                text = stringResource(R.string.login_sign_in_email),
                icon = painterResource(R.drawable.ic_mail),
                onClick = onEmailClick,
                colors = ButtonDefaults.buttonColors()
            )
        }
        Spacer(modifier = Modifier.weight(3f))
    }
}

// Bouton de connexion : icône à gauche, libellé aligné à gauche après elle.
@Composable
private fun LoginButton(
    text: String,
    icon: Painter,
    onClick: () -> Unit,
    colors: ButtonColors
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(min = 242.dp)
            .height(52.dp),
        shape = RoundedCornerShape(4.dp),
        colors = colors,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                Image(painter = icon, contentDescription = null)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.32.sp
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun LoginMethodPickerPreview() {
    EventoriasTheme {
        LoginMethodPicker(onGoogleClick = {}, onEmailClick = {})
    }
}

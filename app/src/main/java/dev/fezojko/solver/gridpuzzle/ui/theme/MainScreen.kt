package dev.fezojko.solver.gridpuzzle.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.fezojko.solver.core.ui.extensions.Spacer
import dev.fezojko.solver.gridpuzzle.navigation.MainScreenItem

@Composable
fun MainScreen(
    onNavigateToMenuItem: (MainScreenItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { scaffoldPadding ->
        Column(
            modifier = modifier.padding(
                scaffoldPadding
            ).systemBarsPadding()
        ) {
            repeat(MainScreenItem.mainMenuItems.size) { index ->
                val menuItem = MainScreenItem.mainMenuItems[index]

                MainScreenCard(
                    iconResId = menuItem.iconRes,
                    text = menuItem.label,
                    onClick = {
                        onNavigateToMenuItem(menuItem)
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreenCard(
    iconResId: Int,
    text: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .semantics {
                role = Role.Button
                this.text = AnnotatedString(text)
            }
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .padding(12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(0.4f),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    modifier = Modifier.size(64.dp),
                    painter = painterResource(iconResId),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(12)
            Box(
                modifier = Modifier.weight(0.6f),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = text,
                    fontWeight = FontWeight.Medium,
                    fontSize = 22.sp
                )
            }
        }
    }
}
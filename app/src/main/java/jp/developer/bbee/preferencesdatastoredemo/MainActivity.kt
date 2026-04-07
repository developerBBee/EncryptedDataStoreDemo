package jp.developer.bbee.preferencesdatastoredemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.developer.bbee.preferencesdatastoredemo.data.UserPreferences
import jp.developer.bbee.preferencesdatastoredemo.ui.theme.PreferencesDataStoreDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            PreferencesDataStoreDemoTheme(darkTheme = uiState.darkMode) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PreferencesScreen(
                        uiState = uiState,
                        onIncrement = viewModel::incrementCounter,
                        onDecrement = viewModel::decrementCounter,
                        onSaveUsername = viewModel::setUsername,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun PreferencesScreen(
    uiState: UserPreferences,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onSaveUsername: (String) -> Unit,
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var usernameInput by remember(uiState.username) { mutableStateOf(uiState.username) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Preferences DataStore デモ",
            style = MaterialTheme.typography.headlineSmall,
        )

        // カウンター
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("カウンター", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${uiState.counter}",
                    style = MaterialTheme.typography.displayMedium,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = onDecrement) { Text("－") }
                    Button(onClick = onIncrement) { Text("＋") }
                }
            }
        }

        // ユーザー名
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ユーザー名", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("名前を入力") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSaveUsername(usernameInput) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onSaveUsername(usernameInput) },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("保存")
                }
            }
        }

        // ダークモード切替
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ダークモード", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = uiState.darkMode,
                    onCheckedChange = { onToggleDarkMode() },
                )
            }
        }
    }
}

package com.example.nalla_nudii.ui

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nalla_nudii.data.Subject
import com.example.nalla_nudii.data.TermEntity
import com.example.nalla_nudii.data.UserSettings
import com.example.nalla_nudii.di.AppContainer
import kotlinx.coroutines.launch
import java.util.Locale

private enum class Screen { HOME, SAVED, FLASHCARDS, SETTINGS, DETAIL }

@Composable
fun NallaNudiApp() {
    val context = LocalContext.current
    val container = remember { AppContainer(context) }
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNav(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.HOME.name,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.HOME.name) {
                val vm: NallaNudiViewModel = viewModel(factory = NallaNudiViewModelFactory(container.repository))
                HomeScreen(
                    vm = vm,
                    appContainer = container,
                    openSaved = { navController.navigate(Screen.SAVED.name) },
                    openDetail = { navController.navigate("${Screen.DETAIL.name}/$it") }
                )
            }
            composable(Screen.SAVED.name) {
                val vm: SavedTermsViewModel = viewModel(factory = SavedTermsViewModelFactory(container.repository))
                SavedTermsScreen(vm) { navController.navigate(Screen.FLASHCARDS.name) }
            }
            composable(Screen.FLASHCARDS.name) {
                val vm: SavedTermsViewModel = viewModel(factory = SavedTermsViewModelFactory(container.repository))
                FlashcardScreen(vm)
            }
            composable(Screen.SETTINGS.name) {
                SettingsScreen(appContainer = container)
            }
            composable("${Screen.DETAIL.name}/{termId}") { backStack ->
                val vm: TermDetailViewModel = viewModel(factory = TermDetailViewModelFactory(container.repository))
                val termId = backStack.arguments?.getString("termId")?.toIntOrNull() ?: return@composable
                TermDetailScreen(vm = vm, termId = termId)
            }
        }
    }
}

@Composable
private fun BottomNav(navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(Screen.HOME, Screen.SAVED, Screen.FLASHCARDS, Screen.SETTINGS).forEach { screen ->
            Button(onClick = { navController.navigate(screen.name) }) {
                Text(screen.name.lowercase().replaceFirstChar { it.titlecase() })
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeScreen(
    vm: NallaNudiViewModel,
    appContainer: AppContainer,
    openSaved: () -> Unit,
    openDetail: (Int) -> Unit
) {
    val ui by vm.uiState.collectAsState()
    val terms by vm.terms.collectAsState()
    val context = LocalContext.current
    val settings by appContainer.settingsStore.settingsFlow().collectAsState(initial = UserSettings())
    val scope = rememberCoroutineScope()

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) engineLanguage(engine, settings.ttsSpeed)
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }
    LaunchedEffect(settings.ttsSpeed) {
        tts?.setSpeechRate(settings.ttsSpeed)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("ನಲ್ಲ ನುಡಿ — Nalla-Nudi") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ui.wordOfTheDay?.let { term ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Word of the Day", fontWeight = FontWeight.Bold)
                        Text(term.english, style = MaterialTheme.typography.titleMedium)
                        Text(term.kannada)
                    }
                }
            }

            OutlinedTextField(
                value = ui.query,
                onValueChange = vm::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search technical term") }
            )

            Subject.entries.forEach { subject ->
                AssistChip(
                    onClick = { vm.onSubjectChange(subject) },
                    label = { Text(subject.displayName) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !ui.aiLoading
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(terms, key = { it.id }) { term ->
                    val isSaved by appContainer.repository.isSaved(term.id).collectAsState(initial = false)
                    TermCard(
                        term = term,
                        isSaved = isSaved,
                        onSpeak = { tts?.speak(term.english, TextToSpeech.QUEUE_FLUSH, null, "termSpeak") },
                        onOpen = { openDetail(term.id) },
                        onSave = {
                            scope.launch {
                                appContainer.repository.toggleSave(term.id, isSaved)
                                Toast.makeText(context, if (isSaved) "Removed from My List" else "Saved to My List", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            if (terms.isEmpty() && ui.query.isNotBlank()) {
                Button(
                    onClick = vm::generateAiForCurrentQuery,
                    enabled = !ui.aiLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (ui.aiLoading) "Generating..." else "Generate AI Explanation")
                }
                ui.aiError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            LaunchedEffect(ui.generatedTermId) {
                ui.generatedTermId?.let {
                    openDetail(it)
                    vm.clearGeneratedTerm()
                }
            }

            Button(onClick = openSaved, modifier = Modifier.fillMaxWidth()) { Text("Open My List") }
        }
    }
}

@Composable
private fun TermCard(term: TermEntity, isSaved: Boolean, onSpeak: () -> Unit, onOpen: () -> Unit, onSave: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpen() }) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(term.english, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(term.kannada, style = MaterialTheme.typography.titleMedium)
            term.phonetic?.let { Text("Phonetic: $it") }
            Text(term.explanation)
            term.example?.let { Text("Example: $it") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSpeak) { Text("Speak") }
                Button(onClick = onSave) { Text(if (isSaved) "Unsave" else "Save") }
            }
        }
    }
}

@Composable
private fun SavedTermsScreen(vm: SavedTermsViewModel, startFlashcards: () -> Unit) {
    val saved by vm.savedTerms.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("My List", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = startFlashcards, modifier = Modifier.fillMaxWidth()) { Text("Start Flashcard Mode") }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(saved, key = { it.term.id }) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(it.term.english, fontWeight = FontWeight.Bold)
                        Text(it.term.kannada)
                        Text("Status: ${it.saved.status}")
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardScreen(vm: SavedTermsViewModel) {
    val saved by vm.savedTerms.collectAsState()
    var index by remember { mutableIntStateOf(0) }
    var showBack by remember { mutableStateOf(false) }

    if (saved.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No saved terms yet")
        }
        return
    }

    val current = saved[index.coerceIn(0, saved.lastIndex)]
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Progress: ${index + 1}/${saved.size}")
        Card(
            modifier = Modifier.fillMaxWidth().clickable { showBack = !showBack },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FF))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (!showBack) current.term.english else current.term.kannada, style = MaterialTheme.typography.headlineSmall)
                if (showBack) Text(current.term.explanation)
            }
        }
        if (!showBack) {
            Button(onClick = { showBack = true }, modifier = Modifier.fillMaxWidth()) { Text("Show Answer") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    vm.updateStatus(current.term.id, known = true)
                    index = (index + 1).coerceAtMost(saved.lastIndex)
                    showBack = false
                }) { Text("Got It") }
                Button(onClick = {
                    vm.updateStatus(current.term.id, known = false)
                    index = (index + 1).coerceAtMost(saved.lastIndex)
                    showBack = false
                }) { Text("Try Again") }
            }
        }
    }
}

@Composable
private fun SettingsScreen(appContainer: AppContainer) {
    val settings by appContainer.settingsStore.settingsFlow().collectAsState(initial = UserSettings())
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("TTS speed")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.8f, 1.0f, 1.2f).forEach {
                AssistChip(onClick = { appContainer.settingsStore.updateTtsSpeed(it) }, label = { Text("${it}x") })
            }
        }
        Text("Selected speed: ${settings.ttsSpeed}x")
        Text("Font size")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.9f to "Small", 1.0f to "Medium", 1.1f to "Large").forEach { (value, label) ->
                AssistChip(onClick = { appContainer.settingsStore.updateFontScale(value) }, label = { Text(label) })
            }
        }
        Text("Selected font scale: ${settings.fontScale}")
    }
}

@Composable
private fun TermDetailScreen(vm: TermDetailViewModel, termId: Int) {
    val term by vm.term.collectAsState()
    LaunchedEffect(termId) { vm.loadTerm(termId) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (term == null) {
            Text("Loading...")
        } else {
            Text(term!!.english, style = MaterialTheme.typography.headlineMedium)
            Text(term!!.kannada, style = MaterialTheme.typography.titleLarge)
            term!!.phonetic?.let { Text("Phonetic: $it") }
            Text(term!!.explanation)
            term!!.example?.let { Text("Example: $it") }
            if (term!!.isAiGen == 1) Text("Generated via Claude API", color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun engineLanguage(engine: TextToSpeech, speed: Float) {
    engine.language = Locale.US
    engine.setSpeechRate(speed)
}

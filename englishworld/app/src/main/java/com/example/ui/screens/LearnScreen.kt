package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.models.AppLanguage
import com.example.domain.models.DestinationItem
import com.example.domain.models.GrammarItem
import com.example.domain.models.VocabItem
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.iconForKey

private enum class LearnSection(val label: String) {
    MAP("Map"),
    ALPHABET("ABC"),
    VOCAB("Words"),
    SENTENCES("Sentences"),
    GRAMMAR("Grammar")
}

@Composable
fun LearnScreen(
    state: AppUiState,
    initialTab: Int = 0,
    onSpeak: (String, Boolean) -> Unit,
    onVocabStudied: (String) -> Unit,
    onToggleSaveWord: (String) -> Unit,
    onGrammarAnswer: (GrammarItem, String, Boolean) -> Unit,
    onCompleteDestination: (String) -> Unit,
    onOpenRevision: () -> Unit
) {
    var selectedSection by remember(initialTab) {
        mutableStateOf(LearnSection.entries.getOrElse(initialTab) { LearnSection.MAP })
    }
    var listModeForMap by remember { mutableStateOf(state.prefs.simpleMode) }
    var selectedDestination by remember { mutableStateOf<DestinationItem?>(null) }
    val lang = state.prefs.language

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "Learn English",
            subtitle = "Offline curriculum • A1 to C1",
            trailing = {
                IconButton(onClick = onOpenRevision, modifier = Modifier.testTag("learn_revision_button")) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = "Open Revision Hub")
                }
            }
        )

        // Section chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(LearnSection.entries) { section ->
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { selectedSection = section },
                    label = { Text(section.label) },
                    modifier = Modifier.testTag("learn_tab_${section.name.lowercase()}")
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        when (selectedSection) {
            LearnSection.MAP -> AdventureMapContent(
                destinations = state.curriculum.destinations,
                totalXp = state.totalXp,
                completedIds = state.lessons.filter { it.completed }.map { it.destinationId }.toSet(),
                lang = lang,
                listMode = listModeForMap,
                onToggleListMode = { listModeForMap = !listModeForMap },
                onSelectDestination = { selectedDestination = it }
            )
            LearnSection.ALPHABET -> AlphabetBrowser(
                items = state.curriculum.alphabet,
                lang = lang,
                onSpeak = onSpeak
            )
            LearnSection.VOCAB -> VocabularyBrowser(
                items = state.curriculum.vocabulary,
                savedIds = state.vocabProgress.filter { it.isSaved }.map { it.wordId }.toSet(),
                studiedIds = state.vocabProgress.map { it.wordId }.toSet(),
                lang = lang,
                onSpeak = onSpeak,
                onStudied = onVocabStudied,
                onToggleSave = onToggleSaveWord
            )
            LearnSection.SENTENCES -> SentencesBrowser(
                entries = state.curriculum.translations,
                lang = lang,
                onSpeak = onSpeak
            )
            LearnSection.GRAMMAR -> GrammarBrowser(
                items = state.curriculum.grammar,
                lang = lang,
                onSpeak = { onSpeak(it, false) },
                onAnswer = onGrammarAnswer
            )
        }
    }

    selectedDestination?.let { dest ->
        val unlocked = state.totalXp >= dest.requiredXp
        val completed = state.lessons.any { it.destinationId == dest.id && it.completed }
        AlertDialog(
            onDismissRequest = { selectedDestination = null },
            icon = {
                Box(
                    Modifier.size(52.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconForKey(dest.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            title = { Text("${dest.order}. ${dest.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${dest.subtitle} (${dest.cefr})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(dest.desc(lang), style = MaterialTheme.typography.bodyMedium)
                    if (!unlocked) {
                        Text(
                            "Earn ${dest.requiredXp - state.totalXp} more XP to unlock this destination.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (completed) {
                        Text("Completed! You earned your stars here.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (unlocked) {
                            onCompleteDestination(dest.id)
                            selectedSection = when (dest.category) {
                                "Alphabet" -> LearnSection.ALPHABET
                                "Grammar" -> LearnSection.GRAMMAR
                                "Greetings", "Objects", "Shopping", "Food", "Travel", "Feelings" -> LearnSection.VOCAB
                                else -> LearnSection.SENTENCES
                            }
                        }
                        selectedDestination = null
                    },
                    enabled = unlocked
                ) {
                    Text(if (unlocked) "Enter Lesson (+30 XP)" else "Locked")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDestination = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AdventureMapContent(
    destinations: List<DestinationItem>,
    totalXp: Int,
    completedIds: Set<String>,
    lang: AppLanguage,
    listMode: Boolean,
    onToggleListMode: () -> Unit,
    onSelectDestination: (DestinationItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "12 Learning Destinations",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = onToggleListMode, modifier = Modifier.testTag("toggle_map_list")) {
                Icon(
                    if (listMode) Icons.Rounded.Map else Icons.Rounded.ViewList,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(if (listMode) "Map View" else "List View")
            }
        }

        if (listMode) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(destinations, key = { it.id }) { dest ->
                    val unlocked = totalXp >= dest.requiredXp
                    val done = completedIds.contains(dest.id)
                    Surface(
                        onClick = { onSelectDestination(dest) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        when {
                                            done -> MaterialTheme.colorScheme.primary
                                            unlocked -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (done) Icons.Rounded.Check else if (unlocked) iconForKey(dest.icon) else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (done) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${dest.order}. ${dest.title}", style = MaterialTheme.typography.titleMedium)
                                Text(dest.desc(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (unlocked) dest.cefr else "${dest.requiredXp} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(28.dp))
                    ) {
                        val mapW = maxWidth
                        val mapH = maxHeight
                        Image(
                            painter = painterResource(R.drawable.img_adventure_map),
                            contentDescription = "Interactive EnglishWorld Adventure Map",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        destinations.forEach { dest ->
                            val unlocked = totalXp >= dest.requiredXp
                            val done = completedIds.contains(dest.id)
                            Box(
                                modifier = Modifier
                                    .offset(
                                        x = (mapW * dest.mapX) - 24.dp,
                                        y = (mapH * dest.mapY) - 24.dp
                                    )
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            done -> Color(0xFF16A34A)
                                            unlocked -> Color(0xFFF59E0B)
                                            else -> Color(0xFF475569).copy(alpha = 0.88f)
                                        }
                                    )
                                    .border(2.5.dp, Color.White, CircleShape)
                                    .clickable { onSelectDestination(dest) }
                                    .testTag("map_node_${dest.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        done -> Icons.Rounded.Star
                                        unlocked -> iconForKey(dest.icon)
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = "${dest.title}, ${if (unlocked) "unlocked" else "locked"}",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Tap any glowing island pin to start its lesson & earn XP. Switch to List View anytime for easy reading.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AlphabetBrowser(
    items: List<com.example.domain.models.AlphabetItem>,
    lang: AppLanguage,
    onSpeak: (String, Boolean) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.letter }) { item ->
            Surface(
                onClick = { onSpeak("${item.letter}. ${item.word}. ${item.sample}", false) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${item.letter} ${item.lower}",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen to ${item.letter}", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(item.sound, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(item.word, style = MaterialTheme.typography.titleMedium)
                    Text(item.meaning(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(item.pron(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(item.sample, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun VocabularyBrowser(
    items: List<VocabItem>,
    savedIds: Set<String>,
    studiedIds: Set<String>,
    lang: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStudied: (String) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    val categories = remember(items) { listOf("All") + items.map { it.category }.distinct() }
    val filtered = remember(items, selectedCategory, search) {
        items.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                (search.isBlank() || it.word.contains(search, true) || it.meaning(lang).contains(search, true))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search English or ${lang.englishName} word...") },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                AssistChip(
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selectedCategory == cat) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { word ->
                val isSaved = savedIds.contains(word.id)
                val isStudied = studiedIds.contains(word.id)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(iconForKey(word.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(word.word, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${word.meaning(lang)} • ${word.pron(lang)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            ListenButton(
                                onPlay = { onSpeak(word.word, false) },
                                onSlowPlay = { onSpeak(word.word, true) }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(word.example, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(word.usage(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isStudied,
                                onClick = { onStudied(word.id) },
                                label = { Text(if (isStudied) "Practised" else "Mark Learned (+5 XP)") },
                                leadingIcon = {
                                    Icon(
                                        if (isStudied) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            IconButton(onClick = { onToggleSave(word.id) }) {
                                Icon(
                                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove bookmark" else "Save word",
                                    tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SentencesBrowser(
    entries: List<com.example.domain.models.TranslationEntry>,
    lang: AppLanguage,
    onSpeak: (String, Boolean) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(entries, key = { it.id }) { e ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.category.uppercase() + " • " + e.level, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            Text(e.english, style = MaterialTheme.typography.titleLarge)
                        }
                        ListenButton(onPlay = { onSpeak(e.english, false) }, onSlowPlay = { onSpeak(e.english, true) })
                    }
                    Text(e.regionalSentence(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Pronunciation: ${e.pron(lang)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(e.grammar(lang), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun GrammarBrowser(
    items: List<GrammarItem>,
    lang: AppLanguage,
    onSpeak: (String) -> Unit,
    onAnswer: (GrammarItem, String, Boolean) -> Unit
) {
    var answeredMap by remember { mutableStateOf(mapOf<String, String>()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { item ->
            val selected = answeredMap[item.id]
            val isCorrect = selected == item.correct
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${item.topic} • ${item.level}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Fix this sentence:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
                        Text(item.wrong, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    item.options.forEach { opt ->
                        val picked = selected == opt
                        val showRight = selected != null && opt == item.correct
                        OutlinedButton(
                            onClick = {
                                if (selected == null) {
                                    answeredMap = answeredMap + (item.id to opt)
                                    onAnswer(item, opt, opt == item.correct)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = when {
                                    showRight -> MaterialTheme.colorScheme.primaryContainer
                                    picked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                    else -> Color.Transparent
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(opt, modifier = Modifier.weight(1f))
                        }
                    }
                    if (selected != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.explanation(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            ListenButton(onPlay = { onSpeak(item.correct) })
                        }
                    }
                }
            }
        }
    }
}

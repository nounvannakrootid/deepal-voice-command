package kh.com.deepal.cambodia.vannak.voicecommands

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.compose.foundation.verticalScroll
import kh.com.deepal.cambodia.vannak.voicecommands.data.CommandRepository
import kh.com.deepal.cambodia.vannak.voicecommands.data.VoiceCommand
import kotlinx.coroutines.launch
import java.util.Locale

enum class VoiceGender { MALE, FEMALE }

// ---- Liquid-glass palette --------------------------------------------------
private val GlassAccentGreen = Color(0xFF00E676)
private val GlassAccentBlue = Color(0xFF29B6F6)
private val GlassAccentAmber = Color(0xFFFFD54F)
private val GlassAccentRed = Color(0xFFFF5C5C)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var isTtsReady by mutableStateOf(false)
    private var splashDone by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tts = TextToSpeech(this, this)

        // Keep the splash on screen until TTS init has finished (success or
        // failure) so a broken engine can never hang the splash forever.
        splashScreen.setKeepOnScreenCondition { !splashDone }

        val repository = CommandRepository(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                DeepalVoiceApp(
                    repository = repository,
                    onSpeak = { text, gender -> speakText(text, gender) }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.CHINESE)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
            }
        }
        splashDone = true
    }

    private fun speakText(text: String, gender: VoiceGender) {
        if (!isTtsReady) return
        when (gender) {
            VoiceGender.MALE -> {
                tts.setPitch(0.85f)
                tts.setSpeechRate(0.95f)
            }
            VoiceGender.FEMALE -> {
                tts.setPitch(1.20f)
                tts.setSpeechRate(1.05f)
            }
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "DEEPAL_TTS")
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

// -----------------------------------------------------------------------------
// Liquid-glass building block: a translucent panel with a soft gradient fill,
// a light-catching edge, and a gentle shadow, sitting above the colorful
// blurred backdrop so it reads as frosted glass.
// -----------------------------------------------------------------------------
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.White,
    fillAlpha: Float = 0.14f,
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(elevation = elevation, shape = shape, ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.35f))
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = fillAlpha + 0.06f),
                tint.copy(alpha = fillAlpha * 0.4f)
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.20f)
            )
        ),
        shape = shape
    )

/** Opaque-ish glass panel for surfaces (like dialogs) that don't sit over the colorful backdrop. */
fun Modifier.dialogGlass(shape: Shape): Modifier = this
    .shadow(elevation = 20.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.5f), spotColor = Color.Black.copy(alpha = 0.5f))
    .clip(shape)
    .background(Color(0xFF17162A).copy(alpha = 0.97f))
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.4f), Color.White.copy(alpha = 0.08f))
        ),
        shape = shape
    )

/** Full-bleed backdrop: dark gradient wash plus a few blurred color orbs to give the glass panels something colorful to refract. */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF120E29), Color(0xFF0E1F33), Color(0xFF0A2A28))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopStart)
                .offset(x = (-80).dp, y = (-60).dp)
                .clip(CircleShape)
                .background(GlassAccentGreen.copy(alpha = 0.35f))
                .blur(90.dp)
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 90.dp, y = 80.dp)
                .clip(CircleShape)
                .background(GlassAccentBlue.copy(alpha = 0.35f))
                .blur(100.dp)
        )
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 60.dp)
                .clip(CircleShape)
                .background(GlassAccentAmber.copy(alpha = 0.25f))
                .blur(80.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepalVoiceApp(
    repository: CommandRepository,
    onSpeak: (String, VoiceGender) -> Unit
) {
    val scope = rememberCoroutineScope()

    // Seed the database from the original strings.xml reference set the
    // very first time the app runs (no-op on every later launch).
    LaunchedEffect(repository) {
        repository.seedIfEmpty()
    }

    val commands by repository.allCommands.collectAsState(initial = emptyList())

    var selectedGender by remember { mutableStateOf(VoiceGender.FEMALE) }
    var searchQuery by remember { mutableStateOf("") }

    // editorOpen=true + editingCommand=null -> creating a new command.
    // editorOpen=true + editingCommand!=null -> editing/deleting that command.
    var editorOpen by remember { mutableStateOf(false) }
    var editingCommand by remember { mutableStateOf<VoiceCommand?>(null) }

    // Group by category, preserving first-appearance order (which follows id order).
    val groupedCommands: List<Pair<String, List<VoiceCommand>>> = remember(commands) {
        val map = LinkedHashMap<String, MutableList<VoiceCommand>>()
        commands.forEach { cmd -> map.getOrPut(cmd.category) { mutableListOf() }.add(cmd) }
        map.map { it.key to it.value }
    }

    val filteredGroups = remember(searchQuery, groupedCommands) {
        if (searchQuery.isBlank()) {
            groupedCommands
        } else {
            groupedCommands.mapNotNull { (title, items) ->
                val matches = items.filter {
                    it.chinese.contains(searchQuery, true) ||
                    it.pinyin.contains(searchQuery, true) ||
                    it.khmer.contains(searchQuery, true) ||
                    it.english.contains(searchQuery, true)
                }
                if (matches.isEmpty()) null else title to matches
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(shape = RoundedCornerShape(0.dp), fillAlpha = 0.10f, elevation = 0.dp)
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                stringResource(R.string.app_title),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        actions = {
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(36.dp)
                                    .liquidGlass(shape = CircleShape, tint = GlassAccentGreen, fillAlpha = 0.35f, elevation = 4.dp)
                                    .clickable {
                                        editingCommand = null
                                        editorOpen = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add command",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White
                        )
                    )
                }
            },
            floatingActionButton = {
                val wakeupCategory = stringResource(R.string.grp_wakeup)
                // Prefer the actual "Wake up assistant" command from the data
                // (in case someone renamed/edited it), falling back to the
                // known phrase if it's ever missing or deleted.
                val wakeCommand = remember(commands) {
                    commands.firstOrNull { it.chinese == "你好深蓝" }
                        ?: commands.firstOrNull { it.category == wakeupCategory }
                }
                val wakePhrase = wakeCommand?.chinese ?: "你好深蓝"

                Box(
                    modifier = Modifier
                        .liquidGlass(shape = RoundedCornerShape(50), tint = GlassAccentGreen, fillAlpha = 0.42f, elevation = 10.dp)
                        .clickable { onSpeak(wakePhrase, selectedGender) }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Speak wake-up command",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wake Up", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                GenderSelector(selectedGender) { selectedGender = it }

                Spacer(modifier = Modifier.height(16.dp))

                GlassSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it }
                )

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    filteredGroups.forEach { (title, groupItems) ->
                        // Header spans both grid columns.
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            GroupHeader(title)
                        }
                        items(groupItems, key = { it.id }) { cmd ->
                            GridCommandCard(
                                command = cmd,
                                selectedGender = selectedGender,
                                onPlayClick = { onSpeak(cmd.chinese, selectedGender) },
                                onEditClick = {
                                    editingCommand = cmd
                                    editorOpen = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (editorOpen) {
        CommandEditorDialog(
            initial = editingCommand,
            existingCategories = groupedCommands.map { it.first },
            onDismiss = { editorOpen = false },
            onSave = { updated ->
                scope.launch {
                    if (editingCommand == null) repository.add(updated) else repository.update(updated)
                }
                editorOpen = false
            },
            onDelete = editingCommand?.let { target ->
                {
                    scope.launch { repository.delete(target) }
                    editorOpen = false
                }
            }
        )
    }
}

@Composable
fun GroupHeader(title: String) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 2.dp)
            .liquidGlass(shape = RoundedCornerShape(50), tint = GlassAccentGreen, fillAlpha = 0.16f, elevation = 4.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassSearchField(value: String, onValueChange: (String) -> Unit) {
    val pillShape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = pillShape, fillAlpha = 0.12f, elevation = 6.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(stringResource(R.string.search_hint), color = Color.White.copy(alpha = 0.55f))
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.75f))
            },
            singleLine = true,
            shape = pillShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@Composable
fun GenderSelector(selectedGender: VoiceGender, onGenderSelected: (VoiceGender) -> Unit) {
    val pillShape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = pillShape, fillAlpha = 0.10f, elevation = 6.dp)
    ) {
        Row(modifier = Modifier.padding(6.dp)) {
            val femaleSel = selectedGender == VoiceGender.FEMALE

            GlassSegment(
                label = stringResource(R.string.voice_female),
                selected = femaleSel,
                tint = GlassAccentGreen,
                modifier = Modifier.weight(1f)
            ) { onGenderSelected(VoiceGender.FEMALE) }

            GlassSegment(
                label = stringResource(R.string.voice_male),
                selected = !femaleSel,
                tint = GlassAccentBlue,
                modifier = Modifier.weight(1f)
            ) { onGenderSelected(VoiceGender.MALE) }
        }
    }
}

@Composable
fun GlassSegment(
    label: String,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .then(
                if (selected) {
                    Modifier.liquidGlass(shape = shape, tint = tint, fillAlpha = 0.34f, elevation = 4.dp)
                } else {
                    Modifier.clip(shape)
                }
            )
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

/**
 * Compact liquid-glass card sized for a 2-column grid cell. Every card is a
 * fixed height so the grid stays perfectly aligned regardless of how long
 * any individual command's text is. Khmer is the lead/title language, with
 * Chinese/Pinyin/English as supporting detail. A small edit icon opens the
 * update/delete dialog; the play button always renders above every other
 * view in the card via an explicit zIndex.
 */
private val GRID_CARD_HEIGHT = 168.dp

@Composable
fun GridCommandCard(
    command: VoiceCommand,
    selectedGender: VoiceGender,
    onPlayClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val accent = if (selectedGender == VoiceGender.FEMALE) GlassAccentGreen else GlassAccentBlue

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(GRID_CARD_HEIGHT)
            .liquidGlass(shape = RoundedCornerShape(20.dp), fillAlpha = 0.13f, elevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { onEditClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit command",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = command.khmer.ifBlank { command.chinese },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GlassAccentAmber,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = command.chinese,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = command.pinyin,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = command.english,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Placed as a direct sibling of the text column (not nested inside
        // it) and given an explicit zIndex so it always draws above every
        // other view in this card, regardless of composition order or
        // whether a sibling's bounds would otherwise overlap it.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .zIndex(10f)
                .size(32.dp)
                .liquidGlass(shape = CircleShape, tint = accent, fillAlpha = 0.45f, elevation = 4.dp)
                .clickable { onPlayClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = stringResource(R.string.play_audio),
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Combo-box style category picker: a real dropdown of every existing
 * category (tap to select on insert/edit) that's still a plain editable
 * text field, so typing a brand-new category name works too.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdownField(
    category: String,
    onCategoryChange: (String) -> Unit,
    existingCategories: List<String>,
    colors: TextFieldColors
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = category,
            onValueChange = onCategoryChange,
            label = { Text("Category") },
            placeholder = { Text("Select or type a new category", color = Color.White.copy(alpha = 0.4f)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true,
            colors = colors
        )
        if (existingCategories.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.dialogGlass(shape = RoundedCornerShape(12.dp))
            ) {
                existingCategories.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = Color.White) },
                        onClick = {
                            onCategoryChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * Create/update/delete dialog for a single command. `initial == null` means
 * "creating a new command"; otherwise it's editing (and deletion is offered).
 */
@Composable
fun CommandEditorDialog(
    initial: VoiceCommand?,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (VoiceCommand) -> Unit,
    onDelete: (() -> Unit)?
) {
    var category by remember { mutableStateOf(initial?.category ?: existingCategories.firstOrNull().orEmpty()) }
    var khmer by remember { mutableStateOf(initial?.khmer ?: "") }
    var chinese by remember { mutableStateOf(initial?.chinese ?: "") }
    var pinyin by remember { mutableStateOf(initial?.pinyin ?: "") }
    var english by remember { mutableStateOf(initial?.english ?: "") }

    val isValid = category.isNotBlank() && (khmer.isNotBlank() || chinese.isNotBlank())

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedBorderColor = GlassAccentGreen.copy(alpha = 0.7f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
        cursorColor = Color.White,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = GlassAccentGreen,
        unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .dialogGlass(shape = RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (initial == null) "Add Command" else "Edit Command",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                CategoryDropdownField(
                    category = category,
                    onCategoryChange = { category = it },
                    existingCategories = existingCategories,
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = khmer,
                    onValueChange = { khmer = it },
                    label = { Text("Khmer") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = chinese,
                    onValueChange = { chinese = it },
                    label = { Text("Chinese") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pinyin,
                    onValueChange = { pinyin = it },
                    label = { Text("Pinyin") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("English") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(shape = RoundedCornerShape(50), tint = GlassAccentRed, fillAlpha = 0.28f, elevation = 0.dp)
                                .clickable { onDelete() }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onDismiss() }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .liquidGlass(
                                shape = RoundedCornerShape(50),
                                tint = GlassAccentGreen,
                                fillAlpha = if (isValid) 0.40f else 0.12f,
                                elevation = 0.dp
                            )
                            .clickable(enabled = isValid) {
                                onSave(
                                    VoiceCommand(
                                        id = initial?.id ?: 0,
                                        category = category.trim(),
                                        chinese = chinese.trim(),
                                        pinyin = pinyin.trim(),
                                        khmer = khmer.trim(),
                                        english = english.trim()
                                    )
                                )
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            "Save",
                            color = if (isValid) Color.White else Color.White.copy(alpha = 0.4f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

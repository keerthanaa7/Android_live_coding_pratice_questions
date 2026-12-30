package com.example.practice1

import android.os.Bundle
import android.util.Log
import android.content.Context
import android.content.Intent
import PostItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.practice1.ui.theme.Practice1Theme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    companion object {
        const val TAG = "MainActivity"
    }

    private val postRepository: PostRepository by lazy {
        PostRepository()
    }

    private val postviewmodel: PostsViewModel by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModel(postRepository)
            }
        }
    }

    private val postsViewModelNav: PostsViewModelNav by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModelNav(postRepository)
            }
        }
    }

    private val postTimerRepository: PostTimerRepository by lazy {
        PostTimerRepository()
    }

    private val postsViewModelTimer: PostsViewModelTimer by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModelTimer(postTimerRepository)
            }
        }
    }

    private val formViewmodel: FormViewModel by viewModels {
        viewModelFactory {
            initializer {
                FormViewModel()
            }
        }
    }

    private val postsViewModelPullToRefresh: PostsViewModelPullToRefresh by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModelPullToRefresh(postRepository)
            }
        }
    }

    private val postsViewModelSearch: PostsViewModelSearch by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModelSearch(postRepository)
            }
        }
    }

    private val postsViewModelPagination: PostsViewModelPagination by viewModels {
        viewModelFactory {
            initializer {
                PostsViewModelPagination(postRepository)
            }
        }
    }

    private val normalPostViewModel: NormalPostViewModel by viewModels {
        viewModelFactory {
            initializer {
                NormalPostViewModel(postRepository)
            }
        }
    }

    private val roomDemoViewModel: RoomDemoViewModel by viewModels()
    private val flowPatternsViewModel: FlowPatternsViewModel by viewModels()
    private val trafficCrosswalkViewModel: TrafficCrosswalkViewModel by viewModels()

    private val stateRepository: StateRepository by lazy {
        StateRepository(applicationContext)
    }

    private val stateRestorationViewModel: StateRestorationViewModel by viewModels {
        viewModelFactory {
            initializer {
                StateRestorationViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = stateRepository
                )
            }
        }
    }
    private val listItemActionsViewModel: ListItemActionsViewModel by viewModels {
        viewModelFactory {
            initializer {
                ListItemActionsViewModel(postRepository)
            }
        }
    }

    private val reactivePipelineViewModel: ReactivePipelineViewModel by viewModels()
    private val bufferPipelineViewModel: BufferPipelineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // StateHoistingDemoScreen() - done
            // StateRestorationScreen(stateRestorationViewModel) - done
            // FlowPatternsDemoScreen(flowPatternsViewModel) - done
            //BufferDemoScreen(bufferPipelineViewModel)
             ConflateDemoScreen(reactivePipelineViewModel)
            // CoroutineScopeConcepts() -
            // ScopeFunctions() -
            // SimplePostScreen() -
            // SearchDebounce(postsViewModelSearch) -
            // Navigation(postsViewModelNav) -
            // AutoScrolling(postsViewModelNav) -
            // ListItemActionsScreen(listItemActionsViewModel)
            // SimpleShowcaseScreen() -
            // DataStructures() -
            // Timer(postsViewModelTimer) -
            // ValidateForm(formViewmodel) -
            // PullToRefresh(postsViewModelPullToRefresh)
            // inMemoryPagination(postsViewModelPagination)
            // RoomDemoScreen(roomDemoViewModel)
            // WorkManagerDemoScreen(normalPostViewModel)
            // CoreComponentsDemoScreen()
           // TrafficCrosswalkScreen(trafficCrosswalkViewModel)
        }
    }
}

private val Context.stateDemoDataStore by preferencesDataStore(name = "state_demo")
private val DATASTORE_TEXT_KEY = stringPreferencesKey("datastore_text")

private fun Context.dataStoreTextFlow() =
    stateDemoDataStore.data.map { preferences -> preferences[DATASTORE_TEXT_KEY] ?: "" }

private suspend fun Context.saveDataStoreText(value: String) {
    stateDemoDataStore.edit { preferences -> preferences[DATASTORE_TEXT_KEY] = value }
}

@Composable
fun StateHoistingDemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("State Hoisting Demo", style = MaterialTheme.typography.titleLarge)
        Text("1 stateless child component driven by 3 different stateful parents with distinct inputs & logic:")

        // Parent 1: Increments by 1
        CounterParentA()

        // Parent 2: Increments by 10 starting at 50
        CounterParentB()

        // Parent 3: Decrements by 1 starting at 100
        CounterParentC()
    }
}

@Composable
fun CoreComponentsDemoScreen() {
    val context = LocalContext.current
    var providerResult by remember { mutableStateOf("No query executed yet") }
    var serviceStatus by remember { mutableStateOf("Service idle") }
    var broadcastStatus by remember { mutableStateOf("No broadcast sent yet") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Core Android Components Demo", style = MaterialTheme.typography.titleLarge)
        Text("Test Service, BroadcastReceiver, and ContentProvider directly from UI:")

        // 1. Service Demo Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1) Started Service", style = MaterialTheme.typography.titleMedium)
                Text("Status: $serviceStatus")
                Button(onClick = {
                    val intent = Intent(context, SampleBackgroundService::class.java)
                    context.startService(intent)
                    serviceStatus = "Service started (check Logcat)"
                }) {
                    Text("Start Background Service")
                }
            }
        }

        // 2. BroadcastReceiver Demo Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2) BroadcastReceiver", style = MaterialTheme.typography.titleMedium)
                Text("Status: $broadcastStatus")
                Button(onClick = {
                    val intent = Intent(SystemEventReceiver.CUSTOM_ACTION).apply {
                        putExtra("message", "Hello from UI button click!")
                    }
                    context.sendBroadcast(intent)
                    broadcastStatus = "Broadcast sent (check Logcat)"
                }) {
                    Text("Send Custom Broadcast")
                }
            }
        }

        // 3. ContentProvider Demo Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3) ContentProvider", style = MaterialTheme.typography.titleMedium)
                Text("Query Result:\n$providerResult")
                Button(onClick = {
                    try {
                        val cursor = context.contentResolver.query(
                            SampleContentProvider.CONTENT_URI,
                            null, null, null, null
                        )
                        val results = mutableListOf<String>()
                        cursor?.use {
                            val titleIndex = it.getColumnIndexOrThrow("title")
                            while (it.moveToNext()) {
                                results.add(it.getString(titleIndex))
                            }
                        }
                        providerResult = if (results.isNotEmpty()) {
                            results.joinToString("\n")
                        } else {
                            "Empty result set"
                        }
                    } catch (e: Exception) {
                        providerResult = "Error querying provider: ${e.localizedMessage}"
                    }
                }) {
                    Text("Query ContentProvider")
                }
            }
        }
    }
}

// Stateful Parent 1
@Composable
fun CounterParentA() {
    var count by remember { mutableStateOf(0) }

    StatelessCounterChild(
        title = "Parent A (Increment +1)",
        count = count,
        buttonColor = MaterialTheme.colorScheme.primary,
        onAction = { count += 1 },
        onReset = { count = 0 }
    )
}

// Stateful Parent 2
@Composable
fun CounterParentB() {
    var count by remember { mutableStateOf(50) }

    StatelessCounterChild(
        title = "Parent B (Increment +10)",
        count = count,
        buttonColor = MaterialTheme.colorScheme.secondary,
        onAction = { count += 10 },
        onReset = { count = 50 }
    )
}

// Stateful Parent 3
@Composable
fun CounterParentC() {
    var count by remember { mutableStateOf(100) }

    StatelessCounterChild(
        title = "Parent C (Decrement -1)",
        count = count,
        buttonColor = MaterialTheme.colorScheme.tertiary,
        onAction = { count -= 1 },
        onReset = { count = 100 }
    )
}

// THE SINGLE STATELESS CHILD COMPOSABLE
@Composable
fun StatelessCounterChild(
    title: String,
    count: Int,
    buttonColor: Color,
    onAction: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = "Current Value: $count", style = MaterialTheme.typography.bodyLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAction,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = buttonColor)
                ) {
                    Text("Action")
                }
                Button(onClick = onReset) {
                    Text("Reset")
                }
            }
        }
    }
}

@Composable
fun StateRestorationScreen(viewModel: StateRestorationViewModel) {
    // 1. remember (transient)
    var input1 by remember { mutableStateOf("") }
    var saved1 by remember { mutableStateOf("") }

    // 2. rememberSaveable (bundle)
    var input2 by rememberSaveable { mutableStateOf("") }
    var saved2 by rememberSaveable { mutableStateOf("") }

    // 3. SavedStateHandle (ViewModel)
    var input3 by remember { mutableStateOf("") }
    val saved3 by viewModel.savedStateText.collectAsStateWithLifecycle()

    // 4. DataStore
    var input4 by remember { mutableStateOf("") }
    val saved4 by viewModel.persistentText.collectAsStateWithLifecycle()

    // 5. SharedPreferences
    var input5 by remember { mutableStateOf("") }
    val saved5 by viewModel.sharedPrefsText.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("State Restoration Demo", style = MaterialTheme.typography.titleLarge)

        StateRow(
            title = "1) remember (Lost on rotation)",
            input = input1,
            onInputChange = { input1 = it },
            savedValue = saved1,
            onSaveClick = { saved1 = input1 }
        )

        StateRow(
            title = "2) rememberSaveable (Survives rotation)",
            input = input2,
            onInputChange = { input2 = it },
            savedValue = saved2,
            onSaveClick = { saved2 = input2 }
        )

        StateRow(
            title = "3) SavedStateHandle (Survives process death)",
            input = input3,
            onInputChange = { input3 = it },
            savedValue = saved3,
            onSaveClick = { viewModel.onSavedStateTextChanged(input3) }
        )

        StateRow(
            title = "4) DataStore (Persists on disk)",
            input = input4,
            onInputChange = { input4 = it },
            savedValue = saved4,
            onSaveClick = { viewModel.savePersistentText(input4) }
        )

        StateRow(
            title = "5) SharedPreferences (Legacy disk)",
            input = input5,
            onInputChange = { input5 = it },
            savedValue = saved5,
            onSaveClick = { viewModel.saveSharedPrefsText(input5) }
        )
    }
}

@Composable
fun StateRow(
    title: String,
    input: String,
    onInputChange: (String) -> Unit,
    savedValue: String,
    onSaveClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Type value to save...") }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onSaveClick) {
                    Text("Save")
                }
                Text("Saved: '$savedValue'", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun FlowPatternsDemoScreen(viewModel: FlowPatternsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is FlowPatternsEvent.ShowToast -> {
                    snackbarHostState.showSnackbar("Toast: ${event.message}")
                }
                is FlowPatternsEvent.NavigateToDetail -> {
                    snackbarHostState.showSnackbar("Navigating to: ${event.postId}")
                }
                is FlowPatternsEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.text)
                }
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Flow Patterns Demo")
            Text(text = "Count: ${uiState.count}")
            Text(text = "Last action: ${uiState.lastAction}")

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { viewModel.incrementWithUpdate() }) {
                        Text(".update")
                    }
                    Button(onClick = { viewModel.incrementWithValue() }) {
                        Text(".value")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { viewModel.triggerToastEvent("Hello Toast!") }) {
                        Text("Toast")
                    }
                    Button(onClick = { viewModel.triggerNavigationEvent("post_123") }) {
                        Text("Navigate")
                    }
                    Button(onClick = { viewModel.triggerSnackbarEvent("Hello Snackbar!") }) {
                        Text("Snackbar")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { viewModel.simulateBufferOverflow() }) {
                        Text("Overflow")
                    }
                    Button(onClick = { viewModel.simulateConsumedEvents() }) {
                        Text("Consumed")
                    }
                }
            }
        }
    }
}

@Composable
fun ListItemActionsScreen(viewModel: ListItemActionsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is ListItemActionsUiState.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is ListItemActionsUiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Error: ${state.message}")
                Button(onClick = viewModel::fetchPosts) {
                    Text("Retry")
                }
            }
        }

        is ListItemActionsUiState.Success -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.items, key = { it.id }) { item ->
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${if (item.isSelected) "[Selected] " else ""}${if (item.isFavorite) "[Fav] " else ""}${item.title}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = item.body, style = MaterialTheme.typography.bodyMedium)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = { viewModel.toggleFavorite(item.id) }) {
                                Text(if (item.isFavorite) "Unfavorite" else "Favorite")
                            }
                            Button(onClick = { viewModel.toggleSelect(item.id) }) {
                                Text(if (item.isSelected) "Unselect" else "Select")
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = { viewModel.updateTitle(item.id) }) {
                                Text("Update")
                            }
                            Button(onClick = { viewModel.deleteItem(item.id) }) {
                                Text("Delete")
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun DataStructures() {

    // 1. mutableListOf(), mutableMapOf(), and mutableSetOf()
    val items = mutableListOf("a", "b")
    items.add("c")
    Log.d("DataStructures", "items: $items, first: ${items.first()}")

    val scores = mutableMapOf("alice" to 90, "bob" to 85)
    scores["carol"] = 95
    val bobScore = scores["bob"]
    Log.d("DataStructures", "scores: $scores, bobScore: $bobScore")

    val seenIds = mutableSetOf(101, 102)
    val addedDuplicate = seenIds.add(102) // false: duplicate ignored
    val has102 = 102 in seenIds // true: membership check
    Log.d("DataStructures", "seenIds: $seenIds, addedDuplicate: $addedDuplicate, has102: $has102")

    // 2. ArrayDeque: Stack (LIFO) and Queue / BFS (FIFO)
    // Stack behavior: add + remove from the SAME end -> addLast() + removeLastOrNull() = LIFO (last in, first out).
    val stack = ArrayDeque<String>()
    stack.addLast("first")
    stack.addLast("second")
    val popped = stack.removeLastOrNull()
    Log.d("DataStructures", "popped: $popped, remaining stack: $stack")

    // Queue behavior: add + remove from OPPOSITE ends -> addLast() + removeFirstOrNull() = FIFO (first in, first out).
    val queue = ArrayDeque<Int>()
    queue.addLast(1)
    queue.addLast(2)
    val nextNode = queue.removeFirstOrNull()
    Log.d("DataStructures", "nextNode: $nextNode, remaining queue: $queue")

    // 3. map, mapNotNull, and flatMap
    val words = listOf("1", "two", "3")
    val upper = words.map { it.uppercase() }
    Log.d("DataStructures", "upper: $upper")

    // map example 2: Int -> Int (square each number)
    val nums1to5 = listOf(1, 2, 3, 4, 5)
    val squares = nums1to5.map { it * it }
    Log.d("DataStructures", "squares: $squares")

    // map example 3: Int -> Boolean (check even/odd)
    val isEvenList = nums1to5.map { it % 2 == 0 }
    Log.d("DataStructures", "isEvenList: $isEvenList")

    val numbers = words.mapNotNull { it.toIntOrNull() }
    Log.d("DataStructures", "numbers: $numbers")

    val nestedLists: List<List<Int>> = listOf(
        listOf(1, 2),
        listOf(3, 4),
        listOf(5)
    )
    val flattened: List<Int> = nestedLists.flatMap { it }
    Log.d("DataStructures", "flattened: $flattened")

    val lazyFlattened: Sequence<Int> = nestedLists.asSequence().flatMap { it }
    Log.d("DataStructures", "lazyFlattened: ${lazyFlattened.toList()}")

    // 4. filter and partition
    val nums = listOf(1, 2, 3, 4, 5)
    val evens = nums.filter { it % 2 == 0 }
    Log.d("DataStructures", "evens: $evens")

    val (matching, rest) = nums.partition { it > 3 }
    Log.d("DataStructures", "matching: $matching, rest: $rest")

    // 5. associateBy and groupBy
    val tasks = listOf(
        Task("t1", "high"),
        Task("t2", "low"),
        Task("t1", "low")
    )

    val byId = tasks.associateBy { it.id }
    Log.d("DataStructures", "--- byId entries ---")
    for ((id, task) in byId) {
        Log.d("DataStructures", "key=$id -> value=$task")
    }

    val byPriority = tasks.groupBy { it.priority }
    Log.d("DataStructures", "--- byPriority entries ---")
    byPriority.forEach { (priority, taskList) ->
        Log.d("DataStructures", "key=$priority -> values=$taskList")
    }

    // 6. Collection Analysis & Aggregation: all, any, none, count, fold, groupingBy
    val numbersList = listOf(2, 4, 6, 8)
    val allEven = numbersList.all { it % 2 == 0 }
    val hasGreaterThan5 = numbersList.any { it > 5 }
    val noneNegative = numbersList.none { it < 0 }
    val countEvens = numbersList.count { it % 2 == 0 }
    val sumTotal = numbersList.fold(0) { acc, num -> acc + num }
    val wordList = listOf("apple", "banana", "apple", "cherry", "banana", "apple")
    val frequencyMap = wordList.groupingBy { it }.eachCount()
    Log.d("DataStructures", "allEven: $allEven, any > 5: $hasGreaterThan5, none < 0: $noneNegative, count: $countEvens, sum: $sumTotal, frequency: $frequencyMap")

    // 7. Sequences & Sliding Windows: zipWithNext, windowed
    val sequenceNums = listOf(1, 2, 4, 7, 11)
    val adjacentPairs = sequenceNums.zipWithNext { a, b -> b - a }
    val slidingWindows = sequenceNums.windowed(size = 3, step = 1)
    Log.d("DataStructures", "adjacentPairs: $adjacentPairs, slidingWindows: $slidingWindows")
}

@Composable
fun ScopeFunctions() {
    val tag = "UserProfileDemo"

    // apply: receiver is `this`. Used to configure/initialize an object.
    // RETURNS -> the object itself (receiver), not the lambda result.
    val user = UserProfile(name = "Alex").apply {
        email = "alex@example.com"
        isActive = true
    }

    // also: receiver is `it`. Used for side-effects (logging, validation) without changing the object.
    // RETURNS -> the object itself (receiver), not the lambda result.
    val verifiedUser = user.also {
        Log.d(tag, "Created profile for ${it.name}")
    }

    // let: receiver is `it`. Commonly used for null-checks (?.let) and transforming a value.
    // RETURNS -> the lambda's last expression not the receiver.
    val emailDomain = verifiedUser.email?.let { emailAddress ->
        Log.d(tag, "Checking email: $emailAddress")
        emailAddress.substringAfter("@")
    }
    Log.d(tag, "Extracted domain: $emailDomain")

    // run: receiver is `this`. Used to execute a block and compute a result using the object's members directly.
    // RETURNS -> the lambda's last expression , not the receiver.
    val statusMessage = verifiedUser.run {
        if (isActive) "$name is ready to receive notifications." else "$name is inactive."
    }
    Log.d(tag, statusMessage)

    // with: NOT an extension function (not called via `.`), receiver is `this`. Used to group multiple calls on an object.
    // RETURNS -> the lambda's last expression  not the receiver.
    val summary = with(verifiedUser) {
        "Summary -> Name: $name | Email: $email | Active: $isActive"
    }
    Log.d(tag, summary)

    // Quick reference:
    // Returns the RECEIVER OBJECT  -> apply, also
    // Returns the LAMBDA RESULT    -> let, run, with
}

/**
 *  `coroutineScope` vs `supervisorScope` vs `withContext`.
 * All are suspend functions, run in the caller's coroutine context, and
 * should be called from a coroutine (`LaunchedEffect` / `viewModelScope.launch`).
 */
@Composable
fun CoroutineScopeConcepts() {
    val tag = "CoroutineConcepts"

    // Fake network/IO calls used by the examples below.
    suspend fun fetchA(): String {
        delay(500)
        return "Result A"
    }

    suspend fun fetchB(): String {
        delay(300)
        return "Result B"
    }

    suspend fun fetchFailing(): String {
        delay(200)
        throw IllegalStateException("fetchFailing boom!")
    }

    // 1) coroutineScope { ... }
    // - Runs child coroutines in parallel and waits for all to finish.
    // - Enforces structured concurrency with a child Job.
    // - If one child fails, siblings are cancelled and the error is rethrown.
    suspend fun demoCoroutineScope() = coroutineScope {
        Log.d(tag, "demoCoroutineScope")
        val a = async {
            val result = fetchA()
            Log.d(tag, "fetchA finished -> $result") // logs as soon as A completes
            result
        }
        val b = async {
            val result = fetchB()
            Log.d(tag, "fetchB finished -> $result") // logs as soon as B completes (likely first, since delay is shorter)
            result
        }

        // async starts both tasks; awaitAll waits until both finish (or one fails)
        val results = awaitAll(a, b)
        Log.d(tag, "coroutineScope -> results=$results")
    }

    // Extra: in coroutineScope, one child failure cancels siblings.
    suspend fun demoCoroutineScopeCancellation() {
        Log.d(tag, "demoCoroutineScopeCancellation")
        try {
            coroutineScope {
                val taskA = async {
                    delay(150)
                    throw IllegalStateException("Task A failed")
                }

                val taskB = async {
                    try {
                        repeat(10) { delay(100) }
                        "Task B done"
                    } finally {
                        Log.d(tag, "Task B cancelled because Task A failed")
                    }
                }

                awaitAll(taskA, taskB)
            }
        } catch (e: IllegalStateException) {
            Log.d(tag, "coroutineScope cancellation demo -> ${e.message}")
        }
    }

    // 2) supervisorScope { ... }
    // - Like coroutineScope, but uses SupervisorJob.
    // - One child failure does NOT cancel sibling coroutines.
    // - Best for independent parallel tasks where partial success is acceptable.
    // - Handle errors per child (try/catch or runCatching).
    suspend fun demoSupervisorScope(): String = supervisorScope {
        Log.d(tag, "demoSupervisorScope")
        val resultA = async {
            runCatching { fetchA() }
        }
        val resultFailing = async {
            runCatching { fetchFailing() }
        }
        val resultB = async {
            runCatching { fetchB() }
        }

        val a = resultA.await()
        val failing = resultFailing.await()
        val b = resultB.await()

        Log.d(tag, "supervisorScope -> a=$a, failing=$failing, b=$b")
        // Notice: even though fetchFailing() threw, fetchA/fetchB still completed fine
        // because the failure didn't cancel its siblings.
        "a=${a.getOrNull()}, b=${b.getOrNull()}"
    }


    // - Temporarily switches the CURRENT coroutine from default Main (UI caller) to IO.
    // - Use for one sequential block (file/db/network work), then it resumes on Main.
    suspend fun demoWithContext(): String = withContext(Dispatchers.IO) {
        Log.d(tag, "demoWithContext")
        // pretend this is a blocking file/disk read
        Thread.sleep(50)
        "file contents"
    }

    LaunchedEffect(Unit) {
        demoCoroutineScope()
        demoCoroutineScopeCancellation()

        val supervisorSummary = demoSupervisorScope()
        Log.d(tag, "supervisorScope summary -> $supervisorSummary")

        val fileContents = demoWithContext()
        Log.d(tag, "withContext -> $fileContents")  // runs on Main
    }
}

@Composable
fun inMemoryPagination(postsViewModelPagination: PostsViewModelPagination) {
    val uistate by postsViewModelPagination.uistate.collectAsStateWithLifecycle()
    val liststate = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val layoutinfo = liststate.layoutInfo
            val totalitems = layoutinfo.totalItemsCount
            val lastvisibleIndex = layoutinfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            totalitems > 0 && lastvisibleIndex >= (totalitems - 3)
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            val successState = uistate as? PostUIStatePagination.Success
            if (successState != null && !successState.isPaging && successState.hasmorepage) {
                postsViewModelPagination.loadNextPage()
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        when (val state = uistate) {
            is PostUIStatePagination.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.Center
                )
            )

            is PostUIStatePagination.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize(), state = liststate) {
                    items(state.posts, key = { it.id }) { post ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "post title ${post.title}")
                        }
                    }
                    if (state.isPaging) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }

                    }
                }

            }

            is PostUIStatePagination.Error -> Text(
                "error ${state.message}",
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}


// Pull-to-Refresh UI Pattern:
// 1. PullToRefreshBox wraps LazyColumn, binding isRefreshing state to show/hide the spinner.
// 2. onRefresh triggers viewModel.refresh(), which fetches fresh API data while keeping the existing list visible.
// 3. Resets isRefreshing = false upon completion or error so the spinner never gets stuck.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullToRefresh(postsViewModelPullToRefresh: PostsViewModelPullToRefresh) {
    val uistate by postsViewModelPullToRefresh.uistate.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        when (val state = uistate) {
            is PostUIStatePullToRefresh.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.Center
                )
            )

            is PostUIStatePullToRefresh.Success ->
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { postsViewModelPullToRefresh.refresh() }) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.posts) { post ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "post title ${post.title}")
                            }
                        }
                    }
                }

            is PostUIStatePullToRefresh.Error -> Text(
                "error ${state.message}",
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun ValidateForm(formViewModel: FormViewModel) {
    val uistate by formViewModel.uistate.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text("user registration")
        TextField(
            value = uistate.email,
            onValueChange = { formViewModel.onEmailChanged(it) },
            label = { Text("enter email") },
            isError = uistate.emailError != null
        )
        uistate.emailError?.let { emailerror ->
            Text(text = emailerror, color = Color.Red)
        }

        TextField(
            value = uistate.password,
            onValueChange = { formViewModel.onPasswordUpdated(it) },
            label = { Text("enter password") },
            isError = uistate.passworderror != null
        )
        uistate.passworderror?.let { passworderror ->
            Text(text = passworderror, color = Color.Red)
        }

        Button(onClick = { formViewModel.submitForm() }) {
            Text("submit form")
        }
        if (uistate.isSubmitted) {
            Text("form submitted successfully")
        }
    }
}

@Composable
fun AutoScrolling(postsViewModelNav: PostsViewModelNav) {
    val uistate by postsViewModelNav.UIstate.collectAsStateWithLifecycle()
    val liststate = rememberLazyListState()
    var isPlaying by remember { mutableStateOf(true) }

    val posts = (uistate as? PostUIStateNav.Success)?.posts
    LaunchedEffect(isPlaying, posts) {
        if (isPlaying && !posts.isNullOrEmpty()) {
            while (true) {
                delay(2000L)
                val nextindex = (liststate.firstVisibleItemIndex + 1) % posts.size
                liststate.animateScrollToItem(nextindex)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uistate) {
            is PostUIStateNav.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.Center
                )
            )

            is PostUIStateNav.Error -> Text(
                text = "${state.message}",
                modifier = Modifier.align(Alignment.Center)
            )

            is PostUIStateNav.Success ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = liststate
                ) {
                    items(items = state.posts, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text("post id: ${item.id}")
                            Text("post title: ${item.title}")
                        }
                    }
                }
        }

        FloatingActionButton(
            onClick = { isPlaying = !isPlaying },
            containerColor = if (isPlaying) Color.Red else Color.Green,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "paused" else "playing"
            )
        }
    }
}

@Composable
fun Timer(postsViewModelTimer: PostsViewModelTimer) {
    val uistate by postsViewModelTimer.uistate.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uistate) {
            is PostUIStateTimer.Loading -> CircularProgressIndicator()
            is PostUIStateTimer.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = state.posts, key = { it.id }) { post ->
                    DisplayEachRow(post)
                }
            }

            is PostUIStateTimer.Error -> Text("error is ${state.message}")
        }
    }

}

@Composable
fun DisplayEachRow(post: PostItemTimer) {
    // 1. Initial State: Calculates remaining time for this post.
    // Keys (post.id, post.timeStamp): If this row is recycled for a new post or if timeStamp changes for the current post,
    // remember discards the old post and recalculates fresh remaining time for the new post.
    var remainingMs by remember(post.id, post.timeStamp) {
        mutableStateOf(post.timeStamp - System.currentTimeMillis())
    }

    // 2. Countdown Loop: Runs a 1-second coroutine loop tied to this row's lifecycle.
    // Keys (post.id, post.timeStamp): If post.id changes (row recycled), LaunchedEffect cancels
    // the old countdown coroutine for the old post and restarts a new countdown loop for the new post.

    // Calculate every time for a new post
    LaunchedEffect(post.id, post.timeStamp) {
        while (remainingMs > 0) {
            delay(1000)
            remainingMs = post.timeStamp - System.currentTimeMillis()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("post title: ${post.title}")
        Text("post id: ${post.id}")
        val secondsLeft = (remainingMs / 1000).coerceAtLeast(0)
        val timerText = if (secondsLeft > 0) {
            "Time left: ${secondsLeft}s"
        } else {
            "Timer expired"
        }

        Text(timerText)
    }
}

@Composable
fun Navigation(postsViewModelNav: PostsViewModelNav) {
    val navcontroller = rememberNavController()
    NavHost(navController = navcontroller, startDestination = "post home screen") {
        composable(route = "post home screen") {
            PostHomeScreen(postsViewModelNav) { post ->
                navcontroller.navigate("postdetailscreen/${post}")
            }
        }

        composable(route = "postdetailscreen/{post}", arguments = listOf(navArgument("post") {
            type =
                NavType.StringType
        })) { backstackentry ->
            val post = backstackentry.arguments?.get("post")
            PostDetaiilScreen(post as String)
        }
    }

}

@Composable
fun PostHomeScreen(postsViewModelNav: PostsViewModelNav, onPostClick: (String) -> Unit) {
    // Navigation list source screen.
    // Observes list loading/success/error states, renders the list and row UI inline,
    // and delegates row clicks upward. Clicked item data is passed to detail route by parent NavHost.
    val uistate by postsViewModelNav.UIstate.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uistate) {
            is PostUIStateNav.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            is PostUIStateNav.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.posts, key = { it.id }) { post ->
                        Row(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.fillMaxSize().clickable { onPostClick(post.title) }) {
                                Text(text = "post ${post.title}")
                                Text(text = "post ${post.body}")
                            }
                        }
                        HorizontalDivider(thickness = 1.dp)
                    }
                }
            }
            is PostUIStateNav.Error -> Text(text = "error ${state.message}", modifier = Modifier.align(Alignment.Center))
        }

    }
}

@Composable
fun PostDetaiilScreen(posttitle: String?) {
    // Detail destination for list->detail navigation.
    // Receives selected item data from route arguments.
    // Renders a minimal detail view for verification during interviews.
    Box(modifier = Modifier.fillMaxSize()) {
        Text("post title is ${posttitle}")
    }

}

@Composable
fun SimplePostScreen(
    viewModel: SimplePostViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is SimplePostUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is SimplePostUiState.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.posts, key = { it.id }) { post ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(text = post.title, style = MaterialTheme.typography.titleMedium)
                            Text(text = post.body, style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider()
                    }
                }
            }

            is SimplePostUiState.Error -> {
                Text(
                    text = "Error: ${state.message}",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SearchDebounce(postsViewModelSearch: PostsViewModelSearch) {
    val search by postsViewModelSearch.searchQuery.collectAsStateWithLifecycle()
    val uistate by postsViewModelSearch.uistate.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        TextField(
            value = search, onValueChange = { postsViewModelSearch.onQueryChanged(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val state = uistate) {
                is PostUIStateSearch.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(
                        Alignment.Center
                    )
                )

                is PostUIStateSearch.Success ->
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.posts) { post ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "post title ${post.title}")
                            }
                        }
                    }

                is PostUIStateSearch.Error -> Text(
                    "error ${state.message}",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleShowcaseScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Simple Compose Showcase") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Floating Action Button clicked!")
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeaderBox()
            TagRow()
            InputRow()
            ToggleRow()
            ProgressSection()
            GridColumnsSection()
            GridRowsSection()
            TaskFeed(modifier = Modifier.height(240.dp))
        }
    }
}

@Composable
private fun HeaderBox() {
    // Box stacks its children on top of each other in the order they're declared.
    // Each child is independently positioned using Modifier.align(...).
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
    ) {
        // 1) Big background image filling the whole Box.
        AsyncImage(
            model = "https://picsum.photos/seed/dashboard/600/300",
            contentDescription = "Dashboard banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize() // matches the Box's size (requires BoxScope)
        )

        // 2) Top-start / top-end badges, overlapping the image directly.
        Text(
            "Dashboard",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )
        Text(
            "Live",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(Color.Red, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )

        // 3) A bottom-aligned title, overlapping the bottom of the image.
        Text(
            "Weekly Summary",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        )

        // 4) Centered badge showing Box can stack any number of overlapping children.
        Text(
            "4 Updates",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .background(Color(0x99000000), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TagRow() {
    val tags = listOf("All", "Work", "Home", "Health")
    var selectedTag by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Selected Tag: $selectedTag")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tags, key = { it }) { tag ->
                Button(onClick = { selectedTag = tag }) {
                    Text(tag)
                }
            }
        }
    }
}

@Composable
private fun InputRow() {
    var text by remember { mutableStateOf("") }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type here") }
        )
        Button(onClick = { text = "" }) {
            Text("Clear")
        }
    }
}

@Composable
private fun ToggleRow() {
    var switchChecked by remember { mutableStateOf(true) }
    var selectedRadioOption by remember { mutableStateOf("A") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(checked = switchChecked, onCheckedChange = { switchChecked = it })
            VerticalDivider(modifier = Modifier.height(24.dp))
            listOf("A", "B").forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedRadioOption == option,
                        onClick = { selectedRadioOption = option }
                    )
                    Text(option)
                }
            }
        }

        // Simple result based on current switch + radio selection.
        Text(
            if (switchChecked) {
                "Switch ON, Option $selectedRadioOption selected"
            } else {
                "Switch OFF, Option $selectedRadioOption selected"
            }
        )
    }
}

@Composable
private fun ProgressSection() {
    var loading by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { loading = !loading }) {
                Text(if (loading) "Hide" else "Show")
            }
            if (loading) {
                LinearProgressIndicator(modifier = Modifier.weight(1f))
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun GridColumnsSection() {
    val cells = listOf("C1", "C2", "C3", "C4")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.height(130.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("Fixed 2-Column Grid")
            }
            items(cells, key = { it }) { label ->
                Button(onClick = {}) {
                    Text(label)
                }
            }
        }
    }
}

@Composable
private fun GridRowsSection() {
    val cells = listOf("R1", "R2", "R3", "R4")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            modifier = Modifier.height(130.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cells, key = { it }) { label ->
                Button(
                    onClick = {},
                    modifier = Modifier.width(96.dp)
                ) {
                    Text(label)
                }
            }
        }
    }
}

@Composable
private fun TaskFeed(modifier: Modifier = Modifier) {
    val items = remember {
        listOf(
            "Task 1" to "https://picsum.photos/id/1/120/120",
            "Task 2" to "https://picsum.photos/id/2/120/120",
            "Task 3" to "https://picsum.photos/id/3/120/120"
        )
    }

    Box(
        modifier = modifier
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items, key = { it.first }) { (title, url) ->
                var checked by remember { mutableStateOf(false) }
                Card(
                    onClick = { checked = !checked },
                    shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(title, modifier = Modifier.weight(1f))
                        Checkbox(checked = checked, onCheckedChange = { checked = it })
                    }
                }
            }
        }
    }
}

@Composable
fun WorkManagerDemoScreen(viewModel: NormalPostViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                WorkManagerScheduler.scheduleSync(context)
                scope.launch {
                    snackbarHostState.showSnackbar("WorkManager Sync Enqueued!")
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Trigger Sync")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NormalPostScreen(viewModel)
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Composable
fun TrafficCrosswalkScreen(viewModel: TrafficCrosswalkViewModel) {
    val state by viewModel.intersectionState.collectAsStateWithLifecycle()
    val isWalkRequested by viewModel.pedestrianQueue.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Smart Intersection & Crosswalk Demo", style = MaterialTheme.typography.titleLarge)
        Text(text = state.statusMessage, style = MaterialTheme.typography.bodyLarge)

        // Vehicle Traffic Light Box
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vehicle Traffic Light", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LightBulb(color = Color.Red, active = state.vehicleLight == VehicleLight.RED)
                    LightBulb(color = Color.Yellow, active = state.vehicleLight == VehicleLight.YELLOW || state.vehicleLight == VehicleLight.RED_YELLOW)
                    LightBulb(color = Color.Green, active = state.vehicleLight == VehicleLight.GREEN)
                }
            }
        }

        // Pedestrian Signal Box
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pedestrian Crosswalk Signal", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Signal: ${state.pedestrianSignal}",
                    color = if (state.pedestrianSignal == PedestrianSignal.WALK) Color.Green else Color.Red,
                    style = MaterialTheme.typography.titleLarge
                )
                Text("Walk Button Requested: $isWalkRequested")
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = viewModel::advanceTrafficCycle,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cycle Traffic Light")
            }
            Button(
                onClick = viewModel::pressPedestrianButton,
                modifier = Modifier.weight(1f)
            ) {
                Text("Press Walk Button")
            }
        }
    }
}

@Composable
fun LightBulb(color: Color, active: Boolean) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(if (active) color else color.copy(alpha = 0.2f), shape = RoundedCornerShape(32.dp))
            .border(2.dp, Color.DarkGray, shape = RoundedCornerShape(32.dp))
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Practice1Theme {
        Greeting("Android")
    }
}

/**
 * Demonstrates conflate() backpressure where intermediate fast emissions are dropped
 * while the slow consumer is busy, keeping only the latest produced value.
 */
@Composable
fun ConflateDemoScreen(viewModel: ReactivePipelineViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Production-Grade Conflate Pipeline", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Latest Consumed (Intermediate Dropped): #${state.lastConsumed}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )
        if (state.errorMessage != null) {
            Text(text = "Error: ${state.errorMessage}", color = MaterialTheme.colorScheme.error)
        }
    }
}

/**
 * Demonstrates buffer() backpressure where fast emissions are queued up in a buffer
 * so that no intermediate items are dropped while the slow consumer processes them.
 */
@Composable
fun BufferDemoScreen(viewModel: BufferPipelineViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Production-Grade Buffer Pipeline", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Successfully Processed (Buffered): #${state.lastConsumed}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )
        if (state.errorMessage != null) {
            Text(text = "Error: ${state.errorMessage}", color = MaterialTheme.colorScheme.error)
        }
    }
}
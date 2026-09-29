package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.engine.CalculationEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MealPill
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onOpenAddMealDialog: (MealEntry?) -> Unit,
    modifier: Modifier = Modifier
) {
    val members by viewModel.members.collectAsState()
    val allMeals by viewModel.meals.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily Matrix", "Meal Calendar", "History")

    // Selected Date for Daily Matrix
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    var selectedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    val selectedDateStr = remember(selectedCalendar) { dateFormat.format(selectedCalendar.time) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meal Counter") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenAddMealDialog(null) },
                        modifier = Modifier.testTag("meals_add_action")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Meal")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenAddMealDialog(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("meals_fab_add")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Meal")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> DailyMatrixView(
                    dateStr = selectedDateStr,
                    members = members,
                    existingMeals = allMeals.filter { it.dateStr == selectedDateStr },
                    onPrevDay = {
                        val newCal = Calendar.getInstance().apply {
                            time = selectedCalendar.time
                            add(Calendar.DAY_OF_YEAR, -1)
                        }
                        selectedCalendar = newCal
                    },
                    onNextDay = {
                        val newCal = Calendar.getInstance().apply {
                            time = selectedCalendar.time
                            add(Calendar.DAY_OF_YEAR, 1)
                        }
                        selectedCalendar = newCal
                    },
                    onSaveBatch = { updatedList ->
                        viewModel.saveBatchMeals(updatedList)
                    }
                )
                1 -> MealCalendarView(
                    allMeals = allMeals,
                    onSelectDate = { date ->
                        try {
                            val parsed = dateFormat.parse(date)
                            if (parsed != null) {
                                val cal = Calendar.getInstance().apply { time = parsed }
                                selectedCalendar = cal
                                selectedTabIndex = 0
                            }
                        } catch (_: Exception) {}
                    }
                )
                2 -> MealHistoryView(
                    allMeals = allMeals,
                    onEditMeal = onOpenAddMealDialog
                )
            }
        }
    }
}

@Composable
fun DailyMatrixView(
    dateStr: String,
    members: List<Member>,
    existingMeals: List<MealEntry>,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onSaveBatch: (List<MealEntry>) -> Unit
) {
    // Map memberId to MealEntry state
    val mealMap = remember(dateStr, existingMeals, members) {
        val map = mutableStateMapOf<String, MealEntry>()
        members.forEach { mem ->
            val existing = existingMeals.firstOrNull { it.memberId == mem.id }
            map[mem.id] = existing ?: MealEntry(
                id = "",
                messId = mem.messId,
                memberId = mem.id,
                memberName = mem.name,
                dateStr = dateStr,
                breakfast = 0.5,
                lunch = 1.0,
                dinner = 1.0,
                total = 2.5
            )
        }
        map
    }

    val totalMealsSum = mealMap.values.sumOf { it.breakfast + it.lunch + it.dinner }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Date Navigator Row
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevDay) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Previous Day")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Total Day Meals: ${CalculationEngine.formatMeals(totalMealsSum)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onNextDay) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Next Day")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Matrix Header
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Member",
                    modifier = Modifier.weight(1.2f),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "B",
                    modifier = Modifier.weight(0.7f),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "L",
                    modifier = Modifier.weight(0.7f),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "D",
                    modifier = Modifier.weight(0.7f),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Total",
                    modifier = Modifier.weight(0.8f),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Members Quick Matrix Rows
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(members) { mem ->
                val entry = mealMap[mem.id] ?: MealEntry(memberId = mem.id, memberName = mem.name)
                MatrixMemberRow(
                    meal = entry,
                    onUpdateBreakfast = {
                        val updated = entry.copy(breakfast = it, total = it + entry.lunch + entry.dinner)
                        mealMap[mem.id] = updated
                    },
                    onUpdateLunch = {
                        val updated = entry.copy(lunch = it, total = entry.breakfast + it + entry.dinner)
                        mealMap[mem.id] = updated
                    },
                    onUpdateDinner = {
                        val updated = entry.copy(dinner = it, total = entry.breakfast + entry.lunch + it)
                        mealMap[mem.id] = updated
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Save Batch Meals Button
        Button(
            onClick = {
                onSaveBatch(mealMap.values.toList())
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_daily_matrix_button")
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Save All Meals for $dateStr",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun MatrixMemberRow(
    meal: MealEntry,
    onUpdateBreakfast: (Double) -> Unit,
    onUpdateLunch: (Double) -> Unit,
    onUpdateDinner: (Double) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = meal.memberName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1.2f),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Breakfast Selector Tap
            CompactMealChip(
                value = meal.breakfast,
                modifier = Modifier.weight(0.7f),
                onCycle = {
                    val next = when (meal.breakfast) {
                        0.0 -> 0.5
                        0.5 -> 1.0
                        1.0 -> 1.5
                        1.5 -> 2.0
                        else -> 0.0
                    }
                    onUpdateBreakfast(next)
                }
            )

            // Lunch Selector Tap
            CompactMealChip(
                value = meal.lunch,
                modifier = Modifier.weight(0.7f),
                onCycle = {
                    val next = when (meal.lunch) {
                        0.0 -> 0.5
                        0.5 -> 1.0
                        1.0 -> 1.5
                        1.5 -> 2.0
                        else -> 0.0
                    }
                    onUpdateLunch(next)
                }
            )

            // Dinner Selector Tap
            CompactMealChip(
                value = meal.dinner,
                modifier = Modifier.weight(0.7f),
                onCycle = {
                    val next = when (meal.dinner) {
                        0.0 -> 0.5
                        0.5 -> 1.0
                        1.0 -> 1.5
                        1.5 -> 2.0
                        else -> 0.0
                    }
                    onUpdateDinner(next)
                }
            )

            // Total
            Text(
                text = CalculationEngine.formatMeals(meal.breakfast + meal.lunch + meal.dinner),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(0.8f)
            )
        }
    }
}

@Composable
fun CompactMealChip(
    value: Double,
    onCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCycle,
        shape = RoundedCornerShape(8.dp),
        color = if (value > 0.0) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = modifier.padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = CalculationEngine.formatMeals(value),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (value > 0.0) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (value > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MealCalendarView(
    allMeals: List<MealEntry>,
    onSelectDate: (String) -> Unit
) {
    // Group meals by date
    val dateMealsMap = remember(allMeals) {
        allMeals.groupBy { it.dateStr }
            .mapValues { entry -> entry.value.sumOf { it.total } }
            .toSortedMap(compareByDescending { it })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "September 2026 Meal Calendar",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap any date to open and edit its member meal matrix",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (dateMealsMap.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.CalendarMonth,
                    title = "No Calendar Entries",
                    description = "Meals logged across days will appear in this timeline."
                )
            }
        } else {
            items(dateMealsMap.entries.toList()) { entry ->
                Card(
                    onClick = { onSelectDate(entry.key) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.key.takeLast(2),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = entry.key,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Full mess day record",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${CalculationEngine.formatMeals(entry.value)} Meals",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
fun MealHistoryView(
    allMeals: List<MealEntry>,
    onEditMeal: (MealEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (allMeals.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Restaurant,
                    title = "No Meal History",
                    description = "Logged meals will appear here in chronological order."
                )
            }
        } else {
            items(allMeals) { meal ->
                Card(
                    onClick = { onEditMeal(meal) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = meal.memberName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = meal.dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MealPill("B", meal.breakfast)
                                MealPill("L", meal.lunch)
                                MealPill("D", meal.dinner)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${CalculationEngine.formatMeals(meal.total)} Meals",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

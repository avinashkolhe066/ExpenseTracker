package com.example.expensetracker.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.db.entities.ExpenseEntity
import java.text.SimpleDateFormat
import java.util.*

// iOS-like colors
val IOSBackground = Color(0xFFF2F2F7)
val IOSCardBackground = Color.White
val IOSPrimaryBlack = Color(0xFF1C1C1E)
val IOSSecondaryGray = Color(0xFF8E8E93)
val IOSAccentGreen = Color(0xFF34C759)
val IOSAccentBlue = Color(0xFF007AFF)

// Category colors (iOS style - softer)
val CoffeeColor = Color(0xFFF5E6FF)
val GiftColor = Color(0xFFFFEDE6)
val SubscriptionColor = Color(0xFFFFF9E6)
val FoodColor = Color(0xFFE6F9F0)
val ShoppingColor = Color(0xFFE6F0FF)
val OtherColor = Color(0xFFF5F5F5)

// Category icon colors
val CoffeeIconColor = Color(0xFF9C27B0)
val GiftIconColor = Color(0xFFFF5722)
val SubscriptionIconColor = Color(0xFFFF9500)
val FoodIconColor = Color(0xFF34C759)
val ShoppingIconColor = Color(0xFF007AFF)
val OtherIconColor = Color(0xFF8E8E93)

// Sort Type - What to sort by (nullable - null means default/latest first)
enum class SortType(val displayName: String, val icon: String) {
    DATE("Date", "📅"),
    DEBIT("Debit", "↓"),
    CREDIT("Credit", "↑"),
    MERCHANT("Merchant", "🏪")
}

// Sort Order - Ascending or Descending
enum class SortOrder(val displayName: String) {
    HIGH_TO_LOW("High to Low"),
    LOW_TO_HIGH("Low to High")
}

@Composable
fun HomeScreen(
    expenses: List<ExpenseEntity>,
    onAddExpenseClick: () -> Unit,
    onProfileClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    var selectedBottomTab by remember { mutableStateOf(0) }
    // Nullable - null means no filter, show all with latest first (default from DB)
    var selectedSortType by remember { mutableStateOf<SortType?>(null) }
    var selectedSortOrder by remember { mutableStateOf(SortOrder.HIGH_TO_LOW) }
    var showSortSheet by remember { mutableStateOf(false) }

    val tabs = listOf("All", "Labeled", "Unlabeled")

    // Filter expenses based on selected tab
    val tabFilteredExpenses = remember(selectedTab, expenses) {
        when (selectedTab) {
            1 -> expenses.filter { it.label.isNotBlank() }
            2 -> expenses.filter { it.label.isBlank() }
            else -> expenses
        }
    }

    // Apply type filter and sorting based on SortType and SortOrder
    val filteredExpenses = remember(tabFilteredExpenses, selectedSortType, selectedSortOrder) {
        val isDescending = selectedSortOrder == SortOrder.HIGH_TO_LOW

        // If no sort type selected (null), return default order from DB (latest first)
        if (selectedSortType == null) {
            return@remember tabFilteredExpenses.sortedByDescending { it.timestamp }
        }

        // First filter by transaction type if Debit or Credit is selected
        val typeFiltered = when (selectedSortType) {
            SortType.DEBIT -> tabFilteredExpenses.filter { !it.isCredit }
            SortType.CREDIT -> tabFilteredExpenses.filter { it.isCredit }
            else -> tabFilteredExpenses
        }

        // Then apply sorting
        when (selectedSortType) {
            SortType.DATE -> {
                if (isDescending) typeFiltered.sortedByDescending { it.timestamp }
                else typeFiltered.sortedBy { it.timestamp }
            }
            SortType.DEBIT, SortType.CREDIT -> {
                if (isDescending) typeFiltered.sortedByDescending { it.amount }
                else typeFiltered.sortedBy { it.amount }
            }
            SortType.MERCHANT -> {
                if (isDescending) typeFiltered.sortedByDescending { it.merchant.lowercase() }
                else typeFiltered.sortedBy { it.merchant.lowercase() }
            }
            null -> typeFiltered // Already handled above
        }
    }

    // Calculate amounts dynamically based on filtered expenses
    val displayedIncomeAmount = remember(filteredExpenses, selectedSortType) {
        when (selectedSortType) {
            SortType.CREDIT -> filteredExpenses.sumOf { it.amount }
            SortType.DEBIT -> 0.0
            else -> filteredExpenses.filter { it.isCredit }.sumOf { it.amount }
        }
    }

    val displayedExpenseAmount = remember(filteredExpenses, selectedSortType) {
        when (selectedSortType) {
            SortType.DEBIT -> filteredExpenses.sumOf { it.amount }
            SortType.CREDIT -> 0.0
            else -> filteredExpenses.filter { !it.isCredit }.sumOf { it.amount }
        }
    }

    // Total balance based on displayed amounts
    val displayedBalance = remember(displayedIncomeAmount, displayedExpenseAmount) {
        displayedIncomeAmount - displayedExpenseAmount
    }

    // Group expenses by date
    val groupedExpenses = remember(filteredExpenses) {
        filteredExpenses.groupBy { expense ->
            getDateLabel(expense.timestamp)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IOSBackground)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) {
                // Close sort sheet when clicking outside
                if (showSortSheet) {
                    showSortSheet = false
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Main Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 60.dp,
                    bottom = 100.dp
                )
            ) {
                // Header
                item {
                    IOSHeader()
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Balance Card
                item {
                    IOSBalanceCard(
                        totalBalance = displayedBalance,
                        income = displayedIncomeAmount,
                        expenses = displayedExpenseAmount
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                }

                // Transactions Header with Sort
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transactions",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = IOSPrimaryBlack
                        )

                        // Sort Button
                        SortButton(
                            sortType = selectedSortType,
                            sortOrder = selectedSortOrder,
                            onClick = { showSortSheet = true }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Sort Options Panel (shown when showSortSheet is true)
                if (showSortSheet) {
                    item {
                        SortOptionsPanel(
                            selectedSortType = selectedSortType,
                            selectedSortOrder = selectedSortOrder,
                            onSortTypeSelected = { selectedSortType = it },
                            onSortOrderSelected = { selectedSortOrder = it },
                            onClose = { showSortSheet = false }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Filter Tabs
                item {
                    IOSFilterTabs(
                        tabs = tabs,
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Expense list grouped by date
                if (filteredExpenses.isEmpty()) {
                    item {
                        IOSEmptyState()
                    }
                } else {
                    groupedExpenses.forEach { (dateLabel, expensesForDate) ->
                        item {
                            Text(
                                text = dateLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = IOSSecondaryGray,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                        items(expensesForDate, key = { it.id }) { expense ->
                            IOSExpenseItem(expense)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            // Bottom Navigation Bar
            IOSBottomNavBar(
                selectedTab = selectedBottomTab,
                onTabSelected = { selectedBottomTab = it },
                onAddClick = onAddExpenseClick,
                onProfileClick = onProfileClick
            )
        }
    }
}

@Composable
private fun IOSHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good Morning",
                fontSize = 14.sp,
                color = IOSSecondaryGray
            )
            Text(
                text = "My Wallet",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = IOSPrimaryBlack
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Notification Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(IOSCardBackground)
                    .shadow(4.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = IOSPrimaryBlack,
                    modifier = Modifier.size(22.dp)
                )
            }
            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "A",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun IOSBalanceCard(totalBalance: Double, income: Double, expenses: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1C1C1E),
                            Color(0xFF2C2C2E),
                            Color(0xFF1C1C1E)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Balance",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${formatAmount(totalBalance)}",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totalBalance >= 0) Color.White else Color(0xFFFF3B30)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Income
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(IOSAccentGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("↑", color = IOSAccentGreen, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Income",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "₹${formatAmount(income)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    // Expenses
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF3B30).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("↓", color = Color(0xFFFF3B30), fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Expenses",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "₹${formatAmount(expenses)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IOSFilterTabs(
    tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // Purple accent color for selected tab
    val selectedColor = Color(0xFF6366F1)

    // Animate the indicator position
    val animatedSelectedTab by animateFloatAsState(
        targetValue = selectedTab.toFloat(),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "tab_indicator"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF2F2F7))
    ) {
        // Animated sliding indicator
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val tabWidth = maxWidth / tabs.size

            Box(
                modifier = Modifier
                    .offset(x = tabWidth * animatedSelectedTab)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(selectedColor)
            )
        }

        // Tab labels
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedTab == index) Color.White else IOSSecondaryGray
                    )
                }
            }
        }
    }
}

@Composable
private fun IOSExpenseItem(expense: ExpenseEntity) {
    val (backgroundColor, iconColor, icon) = getCategoryStyle(expense.label, expense.merchant)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Title and subtitle
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.merchant,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IOSPrimaryBlack
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (expense.label.isNotBlank()) expense.label else "Uncategorized",
                    fontSize = 13.sp,
                    color = IOSSecondaryGray
                )
            }

            // Amount
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (expense.isCredit) "+₹${formatAmount(expense.amount)}" else "-₹${formatAmount(expense.amount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (expense.isCredit) Color(0xFF34C759) else Color(0xFFFF3B30)
                )
                Text(
                    text = getTimeLabel(expense.timestamp),
                    fontSize = 12.sp,
                    color = IOSSecondaryGray
                )
            }
        }
    }
}

@Composable
private fun IOSBottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 16.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            BottomNavItem(
                icon = Icons.Rounded.Home,
                label = "Home",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            // Center Add Button
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = IOSPrimaryBlack,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(28.dp)
                )
            }

            // Profile Tab
            BottomNavItem(
                icon = Icons.Rounded.Person,
                label = "Profile",
                isSelected = selectedTab == 1,
                onClick = { onProfileClick() }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) IOSAccentBlue else IOSSecondaryGray,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) IOSAccentBlue else IOSSecondaryGray
        )
    }
}

@Composable
private fun IOSEmptyState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "💸",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No transactions yet",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IOSPrimaryBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap + to add your first expense",
                    fontSize = 14.sp,
                    color = IOSSecondaryGray
                )
            }
        }
    }
}

@Composable
private fun SortButton(
    sortType: SortType?,
    sortOrder: SortOrder,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (sortType != null) Color(0xFF6366F1).copy(alpha = 0.15f) else Color(0xFFF2F2F7))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (sortType != null) {
            Text(
                text = sortType.icon,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = sortType.displayName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6366F1)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (sortOrder == SortOrder.HIGH_TO_LOW) "▼" else "▲",
                fontSize = 10.sp,
                color = Color(0xFF6366F1)
            )
        } else {
            Text(
                text = "↕",
                fontSize = 14.sp,
                color = IOSSecondaryGray
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Sort",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = IOSSecondaryGray
            )
        }
    }
}

@Composable
private fun SortOptionsPanel(
    selectedSortType: SortType?,
    selectedSortOrder: SortOrder,
    onSortTypeSelected: (SortType?) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onClose: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with Reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort By",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IOSPrimaryBlack
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset button - only show if a sort type is selected
                    if (selectedSortType != null) {
                        Text(
                            text = "Reset",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFF3B30),
                            modifier = Modifier
                                .clickable { onSortTypeSelected(null) }
                                .padding(end = 12.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF2F2F7))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            fontSize = 12.sp,
                            color = IOSSecondaryGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sort Type Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SortType.values().forEach { sortType ->
                    SortTypeChip(
                        sortType = sortType,
                        isSelected = selectedSortType == sortType,
                        onClick = {
                            // Toggle: if already selected, deselect (set to null)
                            if (selectedSortType == sortType) {
                                onSortTypeSelected(null)
                            } else {
                                onSortTypeSelected(sortType)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sort Order Toggle - only show when a sort type is selected
            if (selectedSortType != null) {
                Text(
                    text = "Order",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = IOSSecondaryGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF2F2F7))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SortOrder.values().forEach { order ->
                        val isSelected = selectedSortOrder == order
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Color(0xFF6366F1) else Color.Transparent
                                )
                                .clickable { onSortOrderSelected(order) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (order == SortOrder.HIGH_TO_LOW) "▼" else "▲",
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else IOSSecondaryGray
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = order.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color.White else IOSSecondaryGray
                                )
                            }
                        }
                    }
                }
            } else {
                // Show hint when no sort type is selected
                Text(
                    text = "Select a sort type to filter transactions",
                    fontSize = 13.sp,
                    color = IOSSecondaryGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SortTypeChip(
    sortType: SortType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) Color(0xFF6366F1) else Color(0xFFF2F2F7)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = sortType.icon,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sortType.displayName,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) Color.White else IOSSecondaryGray
            )
        }
    }
}

private fun getCategoryStyle(label: String, merchant: String): Triple<Color, Color, ImageVector> {
    val lowerLabel = label.lowercase()
    val lowerMerchant = merchant.lowercase()

    return when {
        lowerLabel.contains("coffee") || lowerMerchant.contains("coffee") ||
        lowerMerchant.contains("cafe") || lowerMerchant.contains("starbucks") ->
            Triple(CoffeeColor, CoffeeIconColor, Icons.Outlined.LocalCafe)

        lowerLabel.contains("gift") || lowerMerchant.contains("gift") ->
            Triple(GiftColor, GiftIconColor, Icons.Outlined.CardGiftcard)

        lowerLabel.contains("subscription") || lowerMerchant.contains("netflix") ||
        lowerMerchant.contains("spotify") || lowerMerchant.contains("youtube") ->
            Triple(SubscriptionColor, SubscriptionIconColor, Icons.Outlined.Subscriptions)

        lowerLabel.contains("food") || lowerLabel.contains("snack") ||
        lowerMerchant.contains("restaurant") || lowerMerchant.contains("food") ->
            Triple(FoodColor, FoodIconColor, Icons.Outlined.Restaurant)

        lowerLabel.contains("shopping") || lowerMerchant.contains("amazon") ||
        lowerMerchant.contains("store") || lowerMerchant.contains("mall") ->
            Triple(ShoppingColor, ShoppingIconColor, Icons.Outlined.ShoppingCart)

        else -> Triple(OtherColor, OtherIconColor, Icons.Outlined.ShoppingCart)
    }
}

private fun getDateLabel(timestamp: Long): String {
    val expenseDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

    return when {
        isSameDay(expenseDate, today) -> "Today"
        isSameDay(expenseDate, yesterday) -> "Yesterday"
        else -> {
            val formatter = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
            formatter.format(Date(timestamp))
        }
    }
}

private fun getTimeLabel(timestamp: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun formatAmount(amount: Double): String {
    return if (amount == amount.toLong().toDouble()) {
        String.format("%,d", amount.toLong())
    } else {
        String.format("%,.2f", amount)
    }
}

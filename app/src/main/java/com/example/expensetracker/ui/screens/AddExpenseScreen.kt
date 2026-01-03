package com.example.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Category options
data class CategoryOption(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val bgColor: Color
)

private val categories = listOf(
    CategoryOption("Coffee", Icons.Outlined.LocalCafe, Color(0xFF9C27B0), Color(0xFFF5E6FF)),
    CategoryOption("Food", Icons.Outlined.Restaurant, Color(0xFF34C759), Color(0xFFE6F9F0)),
    CategoryOption("Shopping", Icons.Outlined.ShoppingCart, Color(0xFF007AFF), Color(0xFFE6F0FF)),
    CategoryOption("Gift", Icons.Outlined.CardGiftcard, Color(0xFFFF5722), Color(0xFFFFEDE6)),
    CategoryOption("Subscription", Icons.Outlined.Subscriptions, Color(0xFFFF9500), Color(0xFFFFF9E6)),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onSave: (amount: Double, merchant: String, label: String, isCredit: Boolean) -> Unit,
    onCancel: () -> Unit = {}
) {
    var amount by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var customLabel by remember { mutableStateOf("") }
    var isCredit by remember { mutableStateOf(false) }  // false = Debit, true = Credit

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IOSBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 60.dp, bottom = 100.dp)
        ) {
            // Header with close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E5EA))
                        .clickable { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = IOSPrimaryBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "New Expense",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IOSPrimaryBlack
                )

                Spacer(modifier = Modifier.width(40.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Amount Input Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Enter Amount",
                        fontSize = 14.sp,
                        color = IOSSecondaryGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "₹",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = IOSPrimaryBlack
                        )

                        OutlinedTextField(
                            value = amount,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                                    amount = newValue
                                }
                            },
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = IOSPrimaryBlack,
                                textAlign = TextAlign.Start
                            ),
                            placeholder = {
                                Text(
                                    text = "0",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.LightGray
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = IOSAccentBlue
                            ),
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Debit/Credit Toggle
            Text(
                text = "Transaction Type",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = IOSSecondaryGray,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            TransactionTypeToggle(
                isCredit = isCredit,
                onToggle = { isCredit = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Merchant Input
            Text(
                text = "Merchant",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = IOSSecondaryGray,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    placeholder = {
                        Text(
                            text = "e.g., Starbucks, Amazon",
                            color = Color.LightGray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Store,
                            contentDescription = null,
                            tint = IOSSecondaryGray
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = IOSAccentBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category Selection
            Text(
                text = "Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = IOSSecondaryGray,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                categories.forEach { category ->
                    CategoryChip(
                        category = category,
                        isSelected = selectedCategory == category.name,
                        onClick = {
                            selectedCategory = if (selectedCategory == category.name) null else category.name
                            if (selectedCategory != null) {
                                customLabel = category.name
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Custom Label Input
            Text(
                text = "Label (Optional)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = IOSSecondaryGray,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IOSCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                OutlinedTextField(
                    value = customLabel,
                    onValueChange = { customLabel = it },
                    placeholder = {
                        Text(
                            text = "Add a custom label",
                            color = Color.LightGray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Label,
                            contentDescription = null,
                            tint = IOSSecondaryGray
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = IOSAccentBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Save Button
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull() ?: 0.0
                    if (amountValue > 0 && merchant.isNotBlank()) {
                        onSave(amountValue, merchant, customLabel, isCredit)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IOSPrimaryBlack,
                    contentColor = Color.White
                ),
                enabled = amount.isNotEmpty() && merchant.isNotBlank()
            ) {
                Text(
                    text = "Save Expense",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cancel Button
            TextButton(
                onClick = { onCancel() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 17.sp,
                    color = IOSAccentBlue,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TransactionTypeToggle(
    isCredit: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val debitColor = Color(0xFFFF3B30)  // Red
    val creditColor = Color(0xFF34C759)  // Green

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF2F2F7))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Debit Option
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (!isCredit) debitColor else Color.Transparent
                )
                .clickable { onToggle(false) }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "↓",
                    fontSize = 16.sp,
                    color = if (!isCredit) Color.White else IOSSecondaryGray
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Debit",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!isCredit) Color.White else IOSSecondaryGray
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Credit Option
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isCredit) creditColor else Color.Transparent
                )
                .clickable { onToggle(true) }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "↑",
                    fontSize = 16.sp,
                    color = if (isCredit) Color.White else IOSSecondaryGray
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Credit",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCredit) Color.White else IOSSecondaryGray
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: CategoryOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isSelected) category.color.copy(alpha = 0.2f)
                    else category.bgColor
                )
                .then(
                    if (isSelected) Modifier
                        .background(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.name,
                tint = category.color,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) category.color else IOSSecondaryGray
        )
    }
}

// Overload for backward compatibility
@Composable
fun AddExpenseScreen(
    onSave: (amount: Double, merchant: String, label: String, isCredit: Boolean) -> Unit
) {
    AddExpenseScreen(onSave = onSave, onCancel = {})
}

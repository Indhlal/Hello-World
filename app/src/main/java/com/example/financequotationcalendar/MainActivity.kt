package com.example.financequotationcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FinanceQuotationCalendarScreen()
            }
        }
    }
}

data class Quotation(
    val id: Int,
    val customer: String,
    val amount: String,
    val note: String,
    val date: LocalDate
)

@Composable
fun FinanceQuotationCalendarScreen() {
    val currentMonth = remember { YearMonth.now() }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    val quotationsByDate = remember {
        mutableStateMapOf<LocalDate, MutableList<Quotation>>().apply {
            this[LocalDate.now()] = mutableStateListOf(
                Quotation(1, "ABC Industries", "₹120,000", "Pending approval", LocalDate.now()),
                Quotation(2, "Delta Stores", "₹58,500", "Follow-up this week", LocalDate.now())
            )
        }
    }

    var customerName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val monthDates = remember(currentMonth) {
        (1..currentMonth.lengthOfMonth()).map { day ->
            currentMonth.atDay(day)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Text(
                    text = "Finance Quotation Calendar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Text(
                    text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                CalendarGrid(
                    dates = monthDates,
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it },
                    hasQuotation = { date -> quotationsByDate[date]?.isNotEmpty() == true }
                )
            }

            item {
                Text(
                    text = "Selected Date: ${selectedDate.format(DateTimeFormatter.ISO_DATE)}",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            item {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Customer Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Quotation Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Button(
                    onClick = {
                        if (customerName.isNotBlank() && amount.isNotBlank()) {
                            val list = quotationsByDate.getOrPut(selectedDate) { mutableStateListOf() }
                            list.add(
                                Quotation(
                                    id = (list.maxOfOrNull { it.id } ?: 0) + 1,
                                    customer = customerName,
                                    amount = amount,
                                    note = note.ifBlank { "-" },
                                    date = selectedDate
                                )
                            )
                            customerName = ""
                            amount = ""
                            note = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Quotation")
                }
            }

            item {
                Text(
                    text = "Quotations for ${selectedDate.format(DateTimeFormatter.ISO_DATE)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val dailyQuotations = quotationsByDate[selectedDate].orEmpty()
            if (dailyQuotations.isEmpty()) {
                item {
                    Text("No quotations for this date.")
                }
            } else {
                items(dailyQuotations) { quotation ->
                    QuotationCard(quotation)
                }
            }
        }
    }
}

@Composable
private fun CalendarGrid(
    dates: List<LocalDate>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    hasQuotation: (LocalDate) -> Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        dates.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                week.forEach { date ->
                    val isSelected = date == selectedDate
                    val hasData = hasQuotation(date)
                    val bgColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        hasData -> MaterialTheme.colorScheme.secondaryContainer
                        else -> Color(0xFFF1F3F6)
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onDateSelected(date) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bgColor),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (hasData) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                if (week.size < 7) {
                    repeat(7 - week.size) {
                        Column(modifier = Modifier.weight(1f)) {}
                    }
                }
            }
        }
    }
}

@Composable
private fun QuotationCard(quotation: Quotation) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(quotation.customer, fontWeight = FontWeight.Bold)
            Text("Amount: ${quotation.amount}")
            Text("Note: ${quotation.note}")
        }
    }
}

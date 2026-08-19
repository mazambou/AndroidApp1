package com.example.androidapp1.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.androidapp1.model.CoffeeOrder

@Composable
fun HomeScreen() {

    val context = LocalContext.current

    // Input fields
    var name by remember { mutableStateOf("") }
    var drink by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("") }

    // Load saved orders when the screen starts.
    var savedOrders by remember {
        mutableStateOf(loadOrders(context))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(
            text = "Tim Hortons Coffee Orders",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = drink,
            onValueChange = { drink = it },
            label = { Text("Drink") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Controls the size dropdown menu.
        var sizeMenuExpanded by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = { sizeMenuExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (size.isEmpty()) {
                        "Select Size"
                    } else {
                        size
                    }
                )
            }

            DropdownMenu(
                expanded = sizeMenuExpanded,
                onDismissRequest = {
                    sizeMenuExpanded = false
                }
            ) {

                listOf(
                    "Small",
                    "Medium",
                    "Large",
                    "Extra Large"
                ).forEach { option ->

                    DropdownMenuItem(
                        text = {
                            Text(option)
                        },
                        onClick = {
                            size = option
                            sizeMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                if (
                    name.isNotBlank() &&
                    drink.isNotBlank() &&
                    size.isNotBlank()
                ) {

                    // Create a new coffee order.
                    val newOrder = CoffeeOrder(
                        name = name,
                        drink = drink,
                        size = size
                    )

                    // Add the new order to the list.
                    savedOrders = savedOrders + newOrder

                    // Save the updated list permanently.
                    saveOrders(context, savedOrders)

                    // Clear the form.
                    name = ""
                    drink = ""
                    size = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Order")
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Saved Orders",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        savedOrders.forEach { order ->

            Text(
                text = "${order.name} - ${order.size} ${order.drink}"
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}


// Saves all orders using SharedPreferences.
fun saveOrders(
    context: Context,
    orders: List<CoffeeOrder>
) {

    val preferences = context.getSharedPreferences(
        "coffee_orders",
        Context.MODE_PRIVATE
    )

    val data = orders.joinToString(";") { order ->
        "${order.name}|${order.drink}|${order.size}"
    }

    preferences.edit()
        .putString("orders", data)
        .apply()
}


// Loads saved orders when the application starts.
fun loadOrders(
    context: Context
): List<CoffeeOrder> {

    val preferences = context.getSharedPreferences(
        "coffee_orders",
        Context.MODE_PRIVATE
    )

    val data = preferences.getString(
        "orders",
        ""
    ) ?: ""

    if (data.isBlank()) {
        return emptyList()
    }

    return data.split(";").mapNotNull { item ->

        val parts = item.split("|")

        if (parts.size == 3) {
            CoffeeOrder(
                name = parts[0],
                drink = parts[1],
                size = parts[2]
            )
        } else {
            null
        }
    }
}
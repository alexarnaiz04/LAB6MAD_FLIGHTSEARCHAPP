package com.example.flightsearchapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Airport(
    val code: String,
    val name: String,
    val city: String
)

data class FlightRoute(
    val departure: Airport,
    val destination: Airport,
    val duration: String,
    val price: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FlightSearchScreen()
                }
            }
        }
    }
}

@Composable
fun FlightSearchScreen() {
    val airports = listOf(
        Airport("MAD", "Adolfo Suárez Madrid-Barajas", "Madrid"),
        Airport("BCN", "Josep Tarradellas Barcelona-El Prat", "Barcelona"),
        Airport("CDG", "Charles de Gaulle Airport", "Paris"),
        Airport("LHR", "Heathrow Airport", "London"),
        Airport("FCO", "Leonardo da Vinci Airport", "Rome"),
        Airport("BER", "Berlin Brandenburg Airport", "Berlin"),
        Airport("AMS", "Amsterdam Schiphol", "Amsterdam"),
        Airport("LIS", "Humberto Delgado Airport", "Lisbon"),
        Airport("WAW", "Warsaw Chopin Airport", "Warsaw"),
        Airport("CPH", "Copenhagen Airport", "Copenhagen")
    )

    var searchText by remember { mutableStateOf("") }
    var selectedAirport by remember { mutableStateOf<Airport?>(null) }
    var favouriteRoutes by remember { mutableStateOf(listOf<FlightRoute>()) }

    val filteredAirports = airports.filter {
        it.code.contains(searchText, ignoreCase = true) ||
                it.name.contains(searchText, ignoreCase = true) ||
                it.city.contains(searchText, ignoreCase = true)
    }

    val availableRoutes = selectedAirport?.let { departure ->
        airports
            .filter { it.code != departure.code }
            .take(6)
            .mapIndexed { index, destination ->
                FlightRoute(
                    departure = departure,
                    destination = destination,
                    duration = listOf("1h 45m", "2h 20m", "2h 55m", "3h 10m", "3h 40m", "4h 05m")[index],
                    price = listOf("€59", "€82", "€105", "€129", "€148", "€176")[index]
                )
            }
    } ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        HeaderSection()

        Spacer(modifier = Modifier.height(16.dp))

        SearchSection(
            searchText = searchText,
            onSearchChange = { searchText = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        selectedAirport?.let {
            SelectedAirportCard(
                airport = it,
                onClear = {
                    selectedAirport = null
                    searchText = ""
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        if (selectedAirport == null) {
            Text(
                text = "Airports",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(filteredAirports) { airport ->
                    AirportCard(
                        airport = airport,
                        onClick = {
                            selectedAirport = airport
                            searchText = airport.code
                        }
                    )
                }
            }
        } else {
            Text(
                text = "Available flights",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(availableRoutes) { route ->
                    val isFavourite = favouriteRoutes.any {
                        it.departure.code == route.departure.code &&
                                it.destination.code == route.destination.code
                    }

                    FlightRouteCard(
                        route = route,
                        isFavourite = isFavourite,
                        onFavouriteClick = {
                            favouriteRoutes =
                                if (isFavourite) {
                                    favouriteRoutes.filterNot {
                                        it.departure.code == route.departure.code &&
                                                it.destination.code == route.destination.code
                                    }
                                } else {
                                    favouriteRoutes + route
                                }
                        }
                    )
                }
            }
        }

        if (favouriteRoutes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Favourite routes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.height(130.dp)
            ) {
                items(favouriteRoutes) { route ->
                    FavouriteRouteCard(route = route)
                }
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Flight,
            contentDescription = null,
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "Flight Search App",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Find routes and save your favourites.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SearchSection(
    searchText: String,
    onSearchChange: (String) -> Unit
) {
    OutlinedTextField(
        value = searchText,
        onValueChange = onSearchChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Search airport or city") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null
            )
        },
        singleLine = true
    )
}

@Composable
fun AirportCard(
    airport: Airport,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = airport.code,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = airport.city,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = airport.name,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "Select",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SelectedAirportCard(
    airport: Airport,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Departure airport selected",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "${airport.code} - ${airport.city}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onClear) {
                Text("Change airport")
            }
        }
    }
}

@Composable
fun FlightRouteCard(
    route: FlightRoute,
    isFavourite: Boolean,
    onFavouriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${route.departure.code} → ${route.destination.code}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = route.destination.city,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Duration: ${route.duration} · Price: ${route.price}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(onClick = onFavouriteClick) {
                Icon(
                    imageVector = if (isFavourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun FavouriteRouteCard(
    route: FlightRoute
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = "${route.departure.code} → ${route.destination.code} | ${route.price}",
            modifier = Modifier.padding(12.dp),
            fontWeight = FontWeight.Bold
        )
    }
}
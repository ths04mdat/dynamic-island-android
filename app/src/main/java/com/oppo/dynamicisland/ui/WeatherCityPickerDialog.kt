package com.oppo.dynamicisland.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.providers.tools.WeatherCityCandidate
import com.oppo.dynamicisland.providers.tools.WeatherProvider
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val QuickPresetCities = listOf(
    WeatherCityCandidate("Ho Chi Minh City", "Vietnam", 10.8231f, 106.6297f),
    WeatherCityCandidate("Hanoi", "Vietnam", 21.0285f, 105.8542f),
    WeatherCityCandidate("Da Nang", "Vietnam", 16.0544f, 108.2022f),
    WeatherCityCandidate("Berlin", "Germany", 52.5200f, 13.4050f),
    WeatherCityCandidate("Munich", "Germany", 48.1351f, 11.5820f),
    WeatherCityCandidate("Singapore", "Singapore", 1.3521f, 103.8198f)
)

@Composable
fun WeatherCityPickerDialog(
    currentCityName: String,
    useDeviceLocation: Boolean,
    hasLocationPermission: Boolean,
    weatherProvider: WeatherProvider,
    onToggleUseLocation: (Boolean) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onSelectCity: (name: String, lat: Float, lon: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<WeatherCityCandidate>>(QuickPresetCities) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(540.dp),
            shape = RoundedCornerShape(22.dp),
            color = OppoSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.weatherDialogTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OppoTextPrimary
                        )
                        Text(
                            text = s.weatherDialogDesc,
                            fontSize = 11.sp,
                            color = OppoTextSecondary
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(s.done, color = OppoEmerald, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Optional Passive Device Location Toggle (zero GPS hardware wakeups!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(OppoBg)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.weatherUseLocTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                        Text(
                            text = if (hasLocationPermission) s.weatherUseLocGranted else s.weatherUseLocNeedPerm,
                            fontSize = 10.5.sp,
                            color = OppoTextSecondary
                        )
                    }
                    Switch(
                        checked = useDeviceLocation,
                        onCheckedChange = { enable ->
                            onToggleUseLocation(enable)
                            if (enable && !hasLocationPermission) {
                                onRequestLocationPermission()
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OppoOnPrimary,
                            checkedTrackColor = OppoEmerald
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(s.weatherSearchHint, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val q = query.trim()
                            if (q.length >= 2) {
                                searching = true
                                scope.launch {
                                    val found = withContext(Dispatchers.IO) {
                                        weatherProvider.searchCities(q)
                                    }
                                    results = if (found.isNotEmpty()) found else QuickPresetCities
                                    searching = false
                                }
                            } else {
                                results = QuickPresetCities
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OppoEmerald)
                    ) {
                        Text(
                            text = if (searching) "..." else s.weatherSearchBtn,
                            color = OppoOnPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = s.weatherCurrentCityLabel(currentCityName),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OppoEmerald
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(results) { city ->
                        val isCurrent = city.displayName.equals(currentCityName, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectCity(city.displayName, city.lat, city.lon)
                                    onDismiss()
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (isCurrent) OppoEmerald else OppoTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.displayName,
                                    color = if (isCurrent) OppoEmerald else OppoTextPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (city.subtitle.isNotBlank()) {
                                    Text(
                                        text = city.subtitle,
                                        color = OppoTextSecondary,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

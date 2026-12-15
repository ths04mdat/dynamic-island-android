package com.oppo.dynamicisland.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.oppo.dynamicisland.ui.theme.LiquidGlassActionButton
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LiquidGlassSearchField
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.ZoneWeather
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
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
    val palette = LocalIslandZoneColors.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<WeatherCityCandidate>>(QuickPresetCities) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassDialogSurface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(560.dp),
            zoneAccent = ZoneWeather
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.WbSunny,
                            tint = ZoneWeather,
                            size = 36.dp,
                            iconSize = 19.dp
                        )
                        Column {
                            Text(
                                text = s.weatherDialogTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = s.weatherDialogDesc,
                                fontSize = 11.sp,
                                color = OppoTextSecondary
                            )
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text(s.done, color = ZoneWeather, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Optional Passive Device Location Toggle (zero GPS hardware wakeups!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(liquidGlassTileFill(palette, ZoneWeather, selected = useDeviceLocation))
                        .border(0.8.dp, ZoneWeather.copy(alpha = if (useDeviceLocation) 0.45f else 0.22f), RoundedCornerShape(15.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = ZoneWeather, modifier = Modifier.size(18.dp))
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
                            checkedTrackColor = ZoneWeather
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassSearchField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = s.weatherSearchHint,
                        accent = ZoneWeather,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassActionButton(
                        label = if (searching) "..." else s.weatherSearchBtn,
                        accent = ZoneWeather,
                        filled = true
                    ) {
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
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = s.weatherCurrentCityLabel(currentCityName),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ZoneWeather
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(results) { city ->
                        val isCurrent = city.displayName.equals(currentCityName, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isCurrent) ZoneWeather.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable {
                                    onSelectCity(city.displayName, city.lat, city.lon)
                                    onDismiss()
                                }
                                .padding(vertical = 9.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (isCurrent) ZoneWeather else OppoTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.displayName,
                                    color = if (isCurrent) ZoneWeather else OppoTextPrimary,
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
                        HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.40f))
                    }
                }
            }
        }
    }
}

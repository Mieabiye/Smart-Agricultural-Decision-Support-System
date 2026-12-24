package com.mieabiye.georgesmartagriculturaldss

import android.app.Activity
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

import com.mieabiye.georgesmartagriculturaldss.ui.screen.FarmRecordScreen
import com.mieabiye.georgesmartagriculturaldss.ui.screen.CropCalendarScreen

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val language = LocaleHelper.getSavedLanguage(newBase)
        val localizedContext = LocaleHelper.applyLocale(newBase, language)

        super.attachBaseContext(localizedContext)
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AgriculturalApp()
            }
        }
    }
}

data class DashboardModule(
    val id: String,
    val title: String,
    val description: String
)

@Composable
fun AgriculturalApp() {

    var currentScreen by remember { mutableStateOf("dashboard") }

    BackHandler(enabled = currentScreen != "dashboard") {
        currentScreen = "dashboard"
    }

    when (currentScreen) {

        "farm_records" -> FarmRecordScreen()

        "crop_calendar" -> CropCalendarScreen()

        else -> AgriculturalDashboard(
            onModuleClick = { module ->

                when (module.id) {

                    "farm_records" ->
                        currentScreen = "farm_records"

                    "crop_calendar" ->
                        currentScreen = "crop_calendar"
                }
            }
        )
    }
}

@Composable
fun AgriculturalDashboard(
    onModuleClick: (DashboardModule) -> Unit
) {

    val modules = listOf(
        DashboardModule(
            id = "crop_calendar",
            title = stringResource(R.string.smart_crop_calendar),
            description = stringResource(R.string.crop_calendar_description)
        ),
        DashboardModule(
            id = "farm_records",
            title = stringResource(R.string.farm_record_keeper),
            description = stringResource(R.string.farm_record_description)
        ),
        DashboardModule(
            id = "price_engine",
            title = stringResource(R.string.automated_price_engine),
            description = stringResource(R.string.price_engine_description)
        ),
        DashboardModule(
            id = "marketplace",
            title = stringResource(R.string.farmers_marketplace),
            description = stringResource(R.string.marketplace_description)
        )
    )

    val context = LocalContext.current

    var expanded by remember { mutableStateOf(false) }
    var selectedLanguage by remember {
        mutableStateOf(LocaleHelper.getSavedLanguage(context))
    }

    val languages = listOf(
        "en" to "English",
        "ru" to "Русский",
        "de" to "Deutsch",
        "fr" to "Français",
        "es" to "Español",
        "pt" to "Português",
        "zh-CN" to "简体中文"
    )

    val selectedLanguageName = languages.first {
        it.first == selectedLanguage
    }.second

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF4F7F2)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                text = stringResource(R.string.dashboard_title),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF245C36)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.dashboard_description),
                fontSize = 15.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.application_language),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF245C36)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.choose_language),
                fontSize = 13.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    expanded = true
                }
            ) {
                Text(text = selectedLanguageName)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                languages.forEach { language ->

                    DropdownMenuItem(
                        text = {
                            Text(text = language.second)
                        },
                        onClick = {

                            expanded = false

                            selectedLanguage = language.first

                            LocaleHelper.saveLanguage(
                                context,
                                language.first
                            )

                            (context as? Activity)?.recreate()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.agricultural_modules),
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF245C36)
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(modules) { module ->

                    ModuleCard(
                        module = module,
                        onClick = {
                            onModuleClick(module)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ModuleCard(
    module: DashboardModule,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(165.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = module.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF245C36)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = module.description,
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}
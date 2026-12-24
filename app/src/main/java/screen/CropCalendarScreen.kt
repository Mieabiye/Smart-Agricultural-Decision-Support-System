package com.mieabiye.georgesmartagriculturaldss.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import com.mieabiye.georgesmartagriculturaldss.R
import com.mieabiye.georgesmartagriculturaldss.data.database.DatabaseProvider
import com.mieabiye.georgesmartagriculturaldss.data.entity.Crop
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivity
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropPlan
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivityTemplate
import com.mieabiye.georgesmartagriculturaldss.data.CropInitializer
import com.mieabiye.georgesmartagriculturaldss.data.CropScheduleInitializer
import com.mieabiye.georgesmartagriculturaldss.notifications.CropNotificationHelper
import com.mieabiye.georgesmartagriculturaldss.worker.CropReminderScheduler

import kotlinx.coroutines.launch

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class ActivityDraft(
    val name: String,
    val days: Int
)

@Composable
fun CropCalendarScreen() {

    val context = LocalContext.current

    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    val scope = rememberCoroutineScope()

    var crops by remember {
        mutableStateOf<List<Crop>>(emptyList())
    }

    var selectedCrop by remember {
        mutableStateOf<Crop?>(null)
    }

    var scheduledActivities by remember {
        mutableStateOf<List<CropActivity>>(emptyList())
    }

    var savedPlans by remember {
        mutableStateOf<List<CropPlan>>(emptyList())
    }

    var selectedPlanId by remember {
        mutableStateOf<Int?>(null)
    }

    var planToDelete by remember {
        mutableStateOf<CropPlan?>(null)
    }

    var scheduleMessage by remember {
        mutableStateOf("")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var selectedPlantingDate by remember {
        mutableStateOf(LocalDate.now())
    }

    var plantCount by remember {
        mutableStateOf("")
    }

    var expectedYieldPerPlant by remember {
        mutableStateOf("")
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    // Custom crop form state
    var showAddCropDialog by remember {
        mutableStateOf(false)
    }

    var customCropName by remember {
        mutableStateOf("")
    }

    var customCropType by remember {
        mutableStateOf("")
    }

    var activityName by remember {
        mutableStateOf("")
    }

    var activityDays by remember {
        mutableStateOf("")
    }

    val activityDrafts = remember {
        mutableStateListOf<ActivityDraft>()
    }

    var cropFormMessage by remember {
        mutableStateOf("")
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.now()
            .toEpochDay() * 86_400_000L
    )

    // Notification permission request
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (!granted) {
                scheduleMessage = context.getString(
                    R.string.notification_permission_denied
                )
            }
        }

    // Load crops and saved schedules
    LaunchedEffect(Unit) {

        CropNotificationHelper.createNotificationChannel(context)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        CropInitializer.initialize(database)
        CropScheduleInitializer.initialize(database)

        crops = database.cropDao().getAllCrops()
        savedPlans = database.cropPlanDao().getAllPlans()

        val latestPlan = savedPlans.firstOrNull()

        // Restore the latest saved plan
        if (latestPlan != null) {

            selectedPlanId = latestPlan.planId

            selectedCrop = crops.firstOrNull {
                it.cropId == latestPlan.cropId
            }

            scheduledActivities =
                database.cropActivityDao()
                    .getActivitiesForPlan(latestPlan.planId)

            selectedPlantingDate =
                Instant.ofEpochMilli(latestPlan.plantingDate)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

            scheduleMessage = context.getString(
                R.string.previous_schedule_loaded
            )
        }

        // Schedule reminders for previously saved plans
        savedPlans.forEach { plan ->

            val cropName = crops.firstOrNull {
                it.cropId == plan.cropId
            }?.cropName ?: context.getString(R.string.unknown_crop)

            val activities =
                database.cropActivityDao()
                    .getActivitiesForPlan(plan.planId)

            activities
                .filter { !it.isCompleted }
                .forEach { activity ->

                    CropReminderScheduler.scheduleReminder(
                        context = context,
                        activityId = activity.activityId,
                        cropName = cropName,
                        activityName = activity.activityName,
                        scheduledDate = activity.scheduledDate
                    )
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = stringResource(R.string.crop_calendar_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(stringResource(R.string.crop_calendar_description))

        // Saved schedules
        Text(
            text = stringResource(R.string.saved_crop_schedules),
            style = MaterialTheme.typography.titleLarge
        )

        if (savedPlans.isEmpty()) {

            Text(stringResource(R.string.no_saved_schedules))

        } else {

            savedPlans.forEach { plan ->

                val cropName = crops.firstOrNull {
                    it.cropId == plan.cropId
                }?.cropName ?: stringResource(R.string.unknown_crop)

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = cropName,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = stringResource(
                                R.string.planting_date_label,
                                formatActivityDate(plan.plantingDate)
                            )
                        )
                        Text(
                            text = stringResource(
                                R.string.number_of_plants_label,
                                plan.plantCount
                            )
                        )

                        Text(
                            text = stringResource(
                                R.string.expected_yield_per_plant_label,
                                plan.expectedYieldPerPlantKg
                            )
                        )

                        Text(
                            text = stringResource(
                                R.string.expected_total_harvest,
                                plan.plantCount * plan.expectedYieldPerPlantKg
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            TextButton(
                                onClick = {
                                    scope.launch {

                                        selectedPlanId = plan.planId

                                        selectedCrop = crops.firstOrNull {
                                            it.cropId == plan.cropId
                                        }

                                        selectedPlantingDate =
                                            Instant.ofEpochMilli(plan.plantingDate)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDate()

                                        scheduledActivities =
                                            database.cropActivityDao()
                                                .getActivitiesForPlan(plan.planId)

                                        scheduleMessage = context.getString(
                                            R.string.selected_schedule_loaded,
                                            cropName
                                        )
                                    }
                                }
                            ) {
                                Text(stringResource(R.string.view))
                            }

                            TextButton(
                                onClick = {
                                    planToDelete = plan
                                }
                            ) {
                                Text(
                                    stringResource(R.string.delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Crop selection
        Text(
            text = stringResource(R.string.select_crop),
            style = MaterialTheme.typography.titleMedium
        )

        Box {

            OutlinedButton(
                onClick = {
                    expanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    selectedCrop?.cropName
                        ?: stringResource(R.string.choose_crop)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                crops.forEach { crop ->

                    DropdownMenuItem(
                        text = {
                            Text(crop.cropName)
                        },
                        onClick = {
                            selectedCrop = crop
                            scheduledActivities = emptyList()
                            selectedPlanId = null
                            scheduleMessage = ""
                            expanded = false
                        }
                    )
                }
            }
        }

        // Add custom crop
        OutlinedButton(
            onClick = {
                customCropName = ""
                customCropType = ""
                activityName = ""
                activityDays = ""
                activityDrafts.clear()
                cropFormMessage = ""
                showAddCropDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_custom_crop))
        }

        // Planting date
        Text(
            text = stringResource(R.string.select_planting_date),
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedButton(
            onClick = {
                datePickerState.selectedDateMillis =
                    selectedPlantingDate.toEpochDay() * 86_400_000L

                showDatePicker = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(
                    R.string.planting_date_button,
                    formatLocalDate(selectedPlantingDate)
                )
            )
        }

        if (crops.isEmpty()) {
            Text(stringResource(R.string.no_crops_available))
        }

        // Generate schedule
        if (selectedCrop != null) {

            Text(
                text = stringResource(
                    R.string.selected_crop,
                    selectedCrop!!.cropName
                ),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = plantCount,
                onValueChange = { input ->
                    plantCount = input.filter { it.isDigit() }
                },
                label = {
                    Text(stringResource(R.string.number_of_plants_seedlings))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = expectedYieldPerPlant,
                onValueChange = { input ->
                    expectedYieldPerPlant = input
                },
                label = {
                    Text(stringResource(R.string.expected_yield_per_plant_kg))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            val expectedHarvest =
                (plantCount.toIntOrNull() ?: 0) *
                        (expectedYieldPerPlant.toDoubleOrNull() ?: 0.0)

            Text(
                text = stringResource(
                    R.string.expected_total_harvest,
                    expectedHarvest
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = {

                    scope.launch {

                        val crop = selectedCrop!!
                        val enteredPlantCount = plantCount.toIntOrNull()
                        val enteredExpectedYield =
                            expectedYieldPerPlant.toDoubleOrNull()

                        if (
                            enteredPlantCount == null ||
                            enteredPlantCount <= 0
                        ) {
                            scheduleMessage = context.getString(
                                R.string.valid_number_of_plants
                            )
                            return@launch
                        }
                        if (
                            enteredExpectedYield == null ||
                            !enteredExpectedYield.isFinite() ||
                            enteredExpectedYield <= 0.0
                        ) {
                            scheduleMessage = context.getString(
                                R.string.valid_expected_yield
                            )
                            return@launch
                        }

                        val templates =
                            database.cropActivityTemplateDao()
                                .getTemplatesForCrop(crop.cropId)

                        if (templates.isEmpty()) {

                            scheduleMessage = context.getString(
                                R.string.no_activity_templates
                            )

                        } else {

                            val plantingDateMillis =
                                selectedPlantingDate
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli()

                            val planId =
                                database.cropPlanDao().insertPlan(
                                    CropPlan(
                                        cropId = crop.cropId,
                                        plantingDate = plantingDateMillis,
                                        planName = "${crop.cropName} planting plan",
                                        plantCount = enteredPlantCount,
                                        expectedYieldPerPlantKg =
                                            enteredExpectedYield
                                    )
                                ).toInt()

                            val activities = templates.map { template ->

                                val activityDate =
                                    selectedPlantingDate
                                        .plusDays(
                                            template.intervalDays.toLong()
                                        )
                                        .atStartOfDay(ZoneId.systemDefault())
                                        .toInstant()
                                        .toEpochMilli()

                                CropActivity(
                                    planId = planId,
                                    activityName = template.activityName,
                                    intervalDays = template.intervalDays,
                                    scheduledDate = activityDate
                                )
                            }

                            database.cropActivityDao()
                                .insertActivities(activities)

                            scheduledActivities =
                                database.cropActivityDao()
                                    .getActivitiesForPlan(planId)

                            // Schedule reminders
                            scheduledActivities.forEach { activity ->

                                CropReminderScheduler.scheduleReminder(
                                    context = context,
                                    activityId = activity.activityId,
                                    cropName = crop.cropName,
                                    activityName = activity.activityName,
                                    scheduledDate = activity.scheduledDate
                                )
                            }

                            selectedPlanId = planId

                            savedPlans =
                                database.cropPlanDao().getAllPlans()

                            scheduleMessage = context.getString(
                                R.string.schedule_generated_success
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.generate_crop_schedule))
            }
        }

        if (scheduleMessage.isNotEmpty()) {

            Text(
                text = scheduleMessage,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Generated activities
        if (scheduledActivities.isNotEmpty()) {

            Text(
                text = stringResource(R.string.generated_crop_activities),
                style = MaterialTheme.typography.titleLarge
            )

            scheduledActivities.forEach { activity ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = activity.activityName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                stringResource(
                                    R.string.scheduled_activity_date,
                                    formatActivityDate(activity.scheduledDate)
                                )
                            )

                            Text(
                                stringResource(
                                    R.string.days_after_planting,
                                    activity.intervalDays
                                )
                            )

                            Text(
                                if (activity.isCompleted) {
                                    stringResource(R.string.completed)
                                } else {
                                    stringResource(R.string.pending)
                                }
                            )
                        }

                        Checkbox(
                            checked = activity.isCompleted,
                            onCheckedChange = { checked ->

                                scope.launch {

                                    if (checked) {

                                        val incompleteEarlierActivities =
                                            database.cropActivityDao()
                                                .getIncompleteEarlierActivities(
                                                    planId = activity.planId,
                                                    intervalDays = activity.intervalDays,
                                                    activityId = activity.activityId
                                                )

                                        if (
                                            incompleteEarlierActivities.isNotEmpty()
                                        ) {

                                            scheduleMessage = context.getString(
                                                R.string.complete_earlier_activity,
                                                incompleteEarlierActivities
                                                    .first().activityName
                                            )

                                        } else {
                                            database.cropActivityDao()
                                                .updateCompletionStatus(
                                                    activity.activityId,
                                                    true
                                                )

                                            scheduleMessage = context.getString(
                                                R.string.activity_marked_completed,
                                                activity.activityName
                                            )
                                        }

                                    } else {

                                        database.cropActivityDao()
                                            .updateCompletionStatus(
                                                activity.activityId,
                                                false
                                            )

                                        scheduleMessage = context.getString(
                                            R.string.activity_marked_incomplete,
                                            activity.activityName
                                        )
                                    }

                                    scheduledActivities =
                                        database.cropActivityDao()
                                            .getActivitiesForPlan(activity.planId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Custom crop dialog
    if (showAddCropDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddCropDialog = false
            },
            title = {
                Text(stringResource(R.string.add_custom_crop))
            },
            text = {

                Column(
                    modifier = Modifier
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedTextField(
                        value = customCropName,
                        onValueChange = {
                            customCropName = it
                        },
                        label = {
                            Text(stringResource(R.string.crop_name))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = customCropType,
                        onValueChange = {
                            customCropType = it
                        },
                        label = {
                            Text(stringResource(R.string.crop_type))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider()

                    Text(
                        stringResource(R.string.crop_activities),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        stringResource(R.string.activity_instructions)
                    )

                    OutlinedTextField(
                        value = activityName,
                        onValueChange = {
                            activityName = it
                        },
                        label = {
                            Text(stringResource(R.string.activity_name))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = activityDays,
                        onValueChange = {
                            activityDays = it
                        },
                        label = {
                            Text(stringResource(R.string.days_after_planting_label))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {

                            val days = activityDays.toIntOrNull()

                            if (activityName.isBlank()) {

                                cropFormMessage = context.getString(
                                    R.string.enter_activity_name
                                )

                            } else if (days == null || days < 0) {

                                cropFormMessage = context.getString(
                                    R.string.valid_days_after_planting
                                )

                            } else {

                                activityDrafts.add(
                                    ActivityDraft(
                                        name = activityName.trim(),
                                        days = days
                                    )
                                )

                                activityName = ""
                                activityDays = ""
                                cropFormMessage = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.add_activity_to_list))
                    }

                    activityDrafts.forEachIndexed { index, activity ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(10.dp)
                            ) {

                                Text(
                                    "${activity.name} — ${
                                        stringResource(
                                            R.string.days_after_planting,
                                            activity.days
                                        )
                                    }"
                                )

                                TextButton(
                                    onClick = {
                                        activityDrafts.removeAt(index)
                                    }
                                ) {
                                    Text(stringResource(R.string.remove))
                                }
                            }
                        }
                    }

                    if (cropFormMessage.isNotEmpty()) {

                        Text(
                            text = cropFormMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        val finalActivities =
                            activityDrafts.toList().toMutableList()

                        var validationError = ""

                        if (customCropName.isBlank()) {

                            validationError = context.getString(
                                R.string.enter_crop_name
                            )

                        } else if (customCropType.isBlank()) {

                            validationError = context.getString(
                                R.string.enter_crop_type
                            )

                        } else if (activityName.isNotBlank()) {

                            val days = activityDays.toIntOrNull()
                            if (days == null || days < 0) {

                                validationError = context.getString(
                                    R.string.valid_activity_days
                                )

                            } else {

                                finalActivities.add(
                                    ActivityDraft(
                                        name = activityName.trim(),
                                        days = days
                                    )
                                )
                            }

                        } else if (activityDays.isNotBlank()) {

                            validationError = context.getString(
                                R.string.activity_name_or_clear_days
                            )
                        }

                        if (validationError.isNotEmpty()) {

                            cropFormMessage = validationError

                        } else if (finalActivities.isEmpty()) {

                            cropFormMessage = context.getString(
                                R.string.add_at_least_one_activity
                            )

                        } else {

                            scope.launch {

                                val existingCrop =
                                    database.cropDao()
                                        .getAllCrops()
                                        .any {
                                            it.cropName.equals(
                                                customCropName.trim(),
                                                ignoreCase = true
                                            )
                                        }

                                if (existingCrop) {

                                    cropFormMessage = context.getString(
                                        R.string.crop_already_exists
                                    )

                                } else {

                                    val newCrop = Crop(
                                        cropName = customCropName.trim(),
                                        cropType = customCropType.trim(),
                                        isCustom = true
                                    )

                                    val newCropId =
                                        database.cropDao()
                                            .insertCrop(newCrop)
                                            .toInt()

                                    finalActivities.forEach { activity ->

                                        database.cropActivityTemplateDao()
                                            .insertTemplate(
                                                CropActivityTemplate(
                                                    cropId = newCropId,
                                                    activityName = activity.name,
                                                    intervalDays = activity.days,
                                                    templateType = "CUSTOM"
                                                )
                                            )
                                    }

                                    crops = database.cropDao().getAllCrops()

                                    selectedCrop = crops.firstOrNull {
                                        it.cropId == newCropId
                                    }

                                    scheduledActivities = emptyList()
                                    selectedPlanId = null

                                    scheduleMessage = context.getString(
                                        R.string.custom_crop_added
                                    )
                                    showAddCropDialog = false
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.save_crop))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddCropDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Delete schedule confirmation
    if (planToDelete != null) {

        AlertDialog(
            onDismissRequest = {
                planToDelete = null
            },
            title = {
                Text(stringResource(R.string.delete_crop_schedule_title))
            },
            text = {
                Text(
                    stringResource(R.string.delete_schedule_confirmation)
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        val plan = planToDelete

                        if (plan != null) {

                            scope.launch {

                                // Cancel reminders for associated activities
                                val activitiesToDelete =
                                    database.cropActivityDao()
                                        .getActivitiesForPlan(plan.planId)

                                activitiesToDelete.forEach { activity ->

                                    CropReminderScheduler.cancelReminder(
                                        context = context,
                                        activityId = activity.activityId
                                    )
                                }

                                // Delete the plan and its activities
                                database.cropPlanDao()
                                    .deletePlan(plan)

                                savedPlans =
                                    database.cropPlanDao().getAllPlans()

                                if (selectedPlanId == plan.planId) {

                                    selectedPlanId = null
                                    scheduledActivities = emptyList()

                                    scheduleMessage = context.getString(
                                        R.string.schedule_deleted
                                    )
                                }

                                planToDelete = null
                            }
                        }
                    }
                ) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        planToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Planting date picker
    if (showDatePicker) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedPlantingDate =
                                Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.of("UTC"))
                                    .toLocalDate()
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatActivityDate(timestamp: Long): String {
    val date = Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    return date.format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
    )
}

private fun formatLocalDate(date: LocalDate): String {
    return date.format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
    )
}

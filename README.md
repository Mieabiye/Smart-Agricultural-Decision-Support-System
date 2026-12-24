Smart Agricultural Decision Support System (SADSS)

An Android-based Smart Agricultural Decision Support System developed as part of an MSc research project at Southern Federal University, Russia.

The application is designed to support farm management through crop activity scheduling, agricultural record keeping and locally stored farm data.

Project Overview

Agricultural activities require effective planning, monitoring and financial record keeping. This project explores how a mobile application can help farmers organise routine farm operations and maintain basic financial records in one place.

The system is developed as a local-first Android application using Kotlin, Jetpack Compose, Room and SQLite.

The current implementation focuses on two functional modules: Smart Crop Calendar and Farm Record Keeper. Two additional modules, Automated Price Engine and Farmers Marketplace, are currently under development and are intended to complete the four-module application.

Research Project

Research title: Design and Implementation of a Smart Agricultural Decision Support System for Farm Management and Food Processing in Russia.

Institution: Southern Federal University (SFU), Rostov-on-Don, Russia.

Programme: MSc Applied Mathematics and Computer Science (Modern Software Development).


Implemented Features

1. Smart Crop Calendar

The Smart Crop Calendar helps users plan and monitor crop-related activities.

Current functionality includes:

- Predefined crops: maize, wheat and potatoes.
- Creation of custom crops and custom activity templates.
- Planting date selection.
- Crop activity schedule generation based on days after planting.
- Plant count and expected yield per plant inputs.
- Automatic expected harvest calculation.
- Saving and retrieving crop plans.
- Viewing and deleting saved plans.
- Marking activities as completed or pending.
- Enforcing the completion order of scheduled activities.
- Background reminders using Android WorkManager.
- Notifications for upcoming crop activities.

The application uses predefined activity intervals as scheduling templates. These are not presented as scientifically validated or location-specific agronomic recommendations.

2. Farm Record Keeper

The Farm Record Keeper provides basic agricultural income and expense management.

Current functionality includes:

- Recording farm income and expenses.
- Transaction descriptions and additional details.
- Quantity and unit-of-measurement inputs.
- Rate-per-unit entry.
- Automatic transaction total calculation.
- Transaction date selection.
- Total income calculation.
- Total expenses calculation.
- Net profit or loss calculation.
- Transaction detail viewing and deletion.
- Support for six currencies: RUB, USD, EUR, GBP, CAD and NGN.
- Currency-specific financial summaries.
- Persistent currency selection.
- Local transaction storage.

Financial summaries are calculated separately for each currency. The application does not currently perform foreign exchange conversion.

Modules Under Development

The following modules are currently under development and are intended to complete the four-module application as part of the dissertation project.

3. Automated Price Engine

The Automated Price Engine is designed to help farmers record, organize, and compare agricultural product prices to support informed farm pricing decisions.

The module will allow users to maintain local records of product prices from different suppliers, markets, or sources. It will compare prices for the same products using consistent units and currencies, helping farmers identify more favourable purchasing or selling options.

Price comparisons will be based on locally stored information entered by users, without depending on live market feeds or continuous internet connectivity.

4. Farmers Marketplace

The Farmers Marketplace is designed as a local product catalog that allows farmers to organize and manage information about their available agricultural products and raw materials.

Product information will be stored locally on the device and can be exported in formats such as PDF, CSV, or shareable text files. Farmers will be able to share these product details manually with potential buyers, food-processing enterprises, and agricultural cooperatives through email, messaging applications, or in-person demonstrations.

The module will follow a local-first approach, allowing product information to be managed without depending on a centralized online marketplace or continuous internet connectivity.


Technology Stack

Technology| Purpose
Kotlin| Application development
Jetpack Compose| Declarative user interface
Material 3| UI components and styling
Room| Local database abstraction
SQLite| Local relational data storage
Android WorkManager| Background reminder scheduling
Kotlin Symbol Processing (KSP)| Room code generation
SharedPreferences| Persistent application preferences
AndroidX| Android application and testing support
Gradle| Build automation and dependency management


Application Architecture

The application is organised around a separation of user interface, data access, database entities, localisation and background processing.

app/
├── build.gradle.kts
└── src/
    ├── main/
    │   ├── kotlin/
    │   │   └── com/mieabiye/georgesmartagriculturaldss/
    │   │       ├── data/
    │   │       │   ├── dao/
    │   │       │   ├── database/
    │   │       │   └── entity/
    │   │       ├── notifications/
    │   │       ├── worker/
    │   │       ├── ui/
    │   │       ├── MainActivity.kt
    │   │       └── LocaleHelper.kt
    │   └── res/
    │       ├── values/
    │       ├── values-de/
    │       ├── values-es/
    │       ├── values-fr/
    │       ├── values-pt/
    │       ├── values-ru/
    │       └── values-zh-rCN/
    ├── test/
    │   └── java/
    └── androidTest/
        └── java/

The "data" package contains database entities, DAOs and database configuration. The user interface is implemented using Jetpack Compose. Background crop reminders are managed using Android WorkManager, while localisation is handled through Android string resources and "LocaleHelper".


Database

Room provides the persistence layer over SQLite, enabling structured local data storage and database access through Data Access Objects (DAOs).

The database currently contains seven entities:

- "Crop" – stores crop information.
- "CropActivityTemplate" – stores predefined and custom crop activity templates.
- "CropPlan" – stores individual crop planting plans.
- "CropActivity" – stores scheduled crop activities and their completion status.
- "FarmRecord" – stores farm income and expense records.
- "PriceEntry" – provides the data foundation for agricultural price recording and comparison.
- "ProductListing" – provides the data foundation for the local farmers' product catalog.

The database uses a singleton database provider and explicit migration definitions to manage database initialisation and schema changes.

The "PriceEntry" and "ProductListing" entities support the planned development of the Automated Price Engine and Farmers Marketplace. Their presence does not indicate that these user-facing modules are complete.


Crop Scheduling and Financial Calculations

The application uses mathematical calculations to support crop scheduling, expected yield estimation and farm financial record keeping.

Scheduled Activity Date

$$D_a = D_p + I_a$$

Where:

- (D_a) represents the scheduled activity date.
- (D_p) represents the planting date.
- (I_a) represents the activity interval in days.

Expected Harvest

$$Y_e = N_p \times Y_p$$

Where:

- (Y_e) represents the expected total yield in kilograms.
- (N_p) represents the number of plants.
- (Y_p) represents the expected yield per plant in kilograms.

Transaction Total

$$A = Q \times R$$

Where:

- (A) represents the calculated transaction amount.
- (Q) represents the recorded quantity.
- (R) represents the rate per unit.

Net Profit or Loss

$$P = I - E$$

Where:

- (P) represents net profit or loss.
- (I) represents total income.
- (E) represents total expenses.

Financial summaries are calculated separately for each selected currency. The application does not perform automatic currency conversion.


Application Languages

The application currently provides seven language options:

- English
- Russian
- German
- French
- Spanish
- Portuguese
- Simplified Chinese

English is the default language. The selected language is applied through Android locale configuration and saved for subsequent application launches.


## Screenshots

### Home Dashboard
![Dashboard](docs/images/dashboard.png)

### Smart Crop Calendar
![Crop Calendar](docs/images/crop-calendar.png)

### Generated Crop Schedule
![Crop Schedule](docs/images/crop-schedule.png)

### Farm Record Keeper
![Farm Records](docs/images/farm-records.png)

### Add Transaction
![Add Transaction](docs/images/add-transaction.png)

### Transaction Details
![Transaction Details](docs/images/transaction-details.png)

### Available Currencies
![Available Currencies](docs/images/available-currencies.png)

### Available Languages
![Available Languages](docs/images/available-languages.png)


Testing

The project currently includes the following tests:

Database Instrumentation Tests

- Room in-memory database test for crop insertion and retrieval.
- Room in-memory database test for farm record insertion and retrieval.

Basic Generated Tests

- A generated JUnit unit test example.
- A generated Android application context test.

Future Testing Improvements

The current test suite provides initial verification of database operations and basic application configuration. Further testing is recommended to strengthen the application's reliability, including:

- Crop scheduling and expected harvest calculations.
- Farm income, expense and profit/loss calculations.
- Currency-specific financial summaries and currency handling.
- User-interface interactions and input validation.
- Background crop reminder scheduling and notification behaviour.


Getting Started

Requirements

- Android Studio
- Android SDK 37
- JDK 17 or newer
- Gradle Wrapper (included in the repository)
- Android device or emulator

Setup

1. Clone the repository:
   git clone https://github.com/Mieabiye/Smart-Agricultural-Decision-Support-System.git

2. Open the cloned project in Android Studio.

3. Allow Android Studio to synchronise the Gradle project and download the required dependencies.

4. Ensure that Android SDK 37 is installed.

5. Connect an Android device or configure an Android emulator.

6. Build and run the application from Android Studio.

Building from the Command Line

From the project root, run:

Linux/macOS:

./gradlew assembleDebug

Windows:

gradlew.bat assembleDebug


Development Roadmap

- [x] Smart Crop Calendar
- [x] Farm Record Keeper
- [x] Local Room/SQLite persistence
- [x] Background crop activity reminders
- [x] Seven application languages
- [ ] Automated Price Engine user interface and functionality
- [ ] Farmers Marketplace user interface and functionality
- [ ] Expanded automated and UI test coverage
- [ ] Further evaluation and refinement


Project Status

The application is under active development. Two of its four planned functional modules have been implemented, while the remaining two are under development.


Author

Mieabiye David George

MSc Applied Mathematics and Computer Science (Modern Software Development)
Southern Federal University
Rostov-on-Don, Russia

GitHub: "@Mieabiye" (https://github.com/Mieabiye)

Academic Context

This application is being developed as part of an MSc research project examining the design and implementation of a mobile-based agricultural decision support system for farm management and food processing in Russia.
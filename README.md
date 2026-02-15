# CheckDash - Shop Management App

CheckDash is an Android application designed to streamline shop management tasks. It helps staff and managers track shifts, manage scratch card sales, record temperature checks, and generate professional PDF reports.

## Features

-   **Staff Management**: 
    -   Track staff shift start and end times.
    -   Calculate total shift duration automatically.
    -   Manage staff list (Add/Remove members).
-   **Scratch Card Tracking**:
    -   Monitor scratch card sales by tracking opening and closing numbers.
    -   Handle complex scenarios like Pack Finished, Restocks, and New Pack openings.
    -   Automated price calculation based on card type.
-   **Temperature Logging**:
    -   Record temperatures for Freezers, Chillers, and Fridges.
    -   Three daily logs: AM, Noon, and Evening.
-   **PDF Reporting**:
    -   Generate a detailed PDF report of the daily shift data.
    -   Share the report easily via email or other apps.
-   **History**:
    -   View logs of previous shifts.
-   **Security**:
    -   Admin passcode protection for critical settings.

## Tech Stack

-   **Language**: Kotlin
-   **UI Framework**: Jetpack Compose
-   **Architecture**: MVVM (Model-View-ViewModel)
-   **Build System**: Gradle
-   **Platform**: Android

## Getting Started

### Prerequisites

-   Android Studio Koala or newer.
-   JDK 17 or higher.

### Installation

1.  Clone the repository:
    ```bash
    git clone https://github.com/sgharshan/CheckDash.git
    ```
2.  Open the project in Android Studio.
3.  Sync Gradle files to download dependencies.
4.  Run the app on an emulator or physical device.

## Usage

1.  **Staff Tab**: Enter the staff names and their shift timings.
2.  **Scratch Cards Tab**: Input the opening and closing numbers for each scratch card. Mark if a pack is finished or restocked.
3.  **Temperatures Tab**: Log the temperature readings for all units.
4.  **End Shift**: Click "End Shift & Save to History" to save the data and reset for the next shift.
5.  **Generate Report**: Click "Generate PDF" to create and share a report of the current data.

## License

[License Name] - see the LICENSE file for details.

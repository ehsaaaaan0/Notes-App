# Notes App 📝

A feature-rich and aesthetically pleasing Android Notes application designed for productivity and ease of use.

## ✨ Key Features

*   **Beautiful UI/UX**: A clean, modern interface featuring Material Design 3 principles, custom fonts (Inter), and interactive Lottie animations.
*   **Efficient Note Management**: Quickly add, view, and manage your notes with a seamless user experience.
*   **Staggered Grid Layout**: Organizes notes in a dynamic and visually appealing staggered grid, making it easy to browse through content.
*   **User Profiles & Authentication**: Secure local login system with a dedicated profile section to track your note count.
*   **Robust Offline Storage**: Built with Room Database to ensure your notes are always available, even without an internet connection.
*   **Responsive Design**: Optimized for various screen sizes and densities using scalable units (SDP/SSP).
*   **Collapsing Toolbar**: An interactive header that gracefully hides/reveals profile information as you scroll.

## 🛠 Tech Stack & Libraries

*   **Language**: Java
*   **Architecture**: Local Persistence with Room
*   **UI Components**: 
    *   `CoordinatorLayout` & `CollapsingToolbarLayout`
    *   `RecyclerView` with `StaggeredGridLayoutManager`
    *   `Material Design Components`
    *   `View Binding`
*   **Animations**: `Lottie` for high-quality, lightweight animations.
*   **Responsiveness**: `SDP` (Scalable DP) and `SSP` (Scalable SP).
*   **Data Handling**: `GSON` for JSON parsing and `SharedPreferences` for session management.

## 🚀 Getting Started

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/your-username/notes-app.git
    ```
2.  **Open in Android Studio**:
    Open the project folder and let Gradle sync.
3.  **Run the App**:
    Connect your device or start an emulator and click the "Run" button.

## 📂 Project Structure

*   `activities/`: Contains the main screens of the application (Login, MainActivity, AddNote).
*   `roomDatabase/`: Handles local data persistence logic.
*   `adapter/`: Manages how notes are displayed in the list.
*   `models/`: Defines data structures for Notes, Users, and Contacts.

---
Designed and developed with a focus on clean code and user experience.

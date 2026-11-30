# Android Project Rules

## Stack

* Kotlin
* Jetpack Compose
* Material 3
* Navigation Compose
* MVVM Architecture
* StateFlow for UI state

## UI Rules

* No XML layouts
* Use reusable composables
* Avoid giant composable files
* Extract repeated UI into components
* Use MaterialTheme for typography/colors
* Support dark mode
* Prefer adaptive/responsive layouts

## Folder Structure

ui/

* auth/

    * components/
    * login/
    * register/
    * forgot/

* home/

* task/

* profile/

viewmodel/

## Architecture Rules

* UI state must use data classes
* ViewModels should contain business logic only
* Screens should remain lightweight
* Navigation logic should not be deeply coupled to UI

## Component Rules

Reusable auth components belong in:
ui/auth/components/

Examples:

* AuthTextField
* PasswordField
* AuthHeader
* PrimaryButton

## Code Style

* Prefer clean modular composables
* Avoid duplicated modifiers
* Avoid hardcoded spacing/colors
* Use meaningful naming
* Split large files when needed

## Generation Expectations

When generating screens from Figma:

* Reuse existing components if possible
* Maintain design consistency
* Preserve spacing and typography hierarchy
* Keep architecture scalable

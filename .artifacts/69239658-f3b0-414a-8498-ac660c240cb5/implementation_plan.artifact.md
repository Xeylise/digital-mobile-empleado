# Implementation Plan - Digital Verify Mobile Navigation Flow

Update the application to follow the new 10-step navigation flow, focusing on the bottom navigation (Home, Cases, Reports, More) and removing the side menu.

## User Review Required

> [!IMPORTANT]
> The side menu (hamburger) will be completely removed. Navigation will rely exclusively on the bottom bar.
> Logout will now be part of the "More" section with a confirmation step.

## Proposed Changes

### [Navigation Framework]

#### [MODIFY] [MainActivity.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/MainActivity.kt)
- Update `MainContent` to handle a "Logged Out" state, allowing the user to return to the `LoginFlow`.

#### [NEW] [MainScaffold.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/MainScaffold.kt)
- Create a central `Scaffold` that hosts the `BottomNavigationBar`.
- Use a `NavHost` or a state-based switcher for the following sections:
    - **Home (Overview)**
    - **Cases (All Cases)**
    - **Reports**
    - **More (Logout)**
- Implement sub-navigation for **Case Detail** and **Review Verification** within the "Cases" flow.

### [UI Screens]

#### [MODIFY] [DashboardScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/DashboardScreen.kt)
- Rename or refactor to `HomeOverviewScreen`.
- **Remove Hamburger Menu** from the `TopAppBar`.
- Update the layout to match the "Verification Overview" style.

#### [NEW] [CasesListScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/CasesListScreen.kt)
- Implement a searchable list of cases with status filters (All, Pending, In Review, Fraud).

#### [NEW] [CaseDetailScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/CaseDetailScreen.kt)
- Display case information (Account Number, Country, Status, Priority).
- List documents (ID Card Front, ID Card Back, Proof of Address).
- Button to "Review Verification".

#### [NEW] [ReviewVerificationScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/ReviewVerificationScreen.kt)
- Tabs for Overview, Documents, Activity.
- Decision options (Approve, Reject, Request Documents).
- "Submit Decision" button.

#### [NEW] [DecisionSubmittedScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/DecisionSubmittedScreen.kt)
- Success screen with "Return to Cases" button.

#### [NEW] [MoreOptionsScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/MoreOptionsScreen.kt)
- User profile summary.
- Links to Profile, Settings, Help, About.
- **Logout Button** with a confirmation dialog.

### [Auth Flow]

#### [NEW] [LoggedOutScreen.kt](file:///C:/Users/crist/AndroidStudioProjects/homework1/app/src/main/java/com/example/homework1/ui/LoggedOutScreen.kt)
- Simple screen confirming logout with a "Back to Login" button.

## Verification Plan

### Manual Verification
1.  **Bottom Navigation**: Switch between Home, Cases, Reports, and More.
2.  **Cases Flow**:
    - Open "Cases".
    - Click a case to see "Detail".
    - Click "Review" to see options.
    - Click "Submit" to see success screen.
    - Click "Return" to go back to the list.
3.  **Logout Flow**:
    - Go to "More".
    - Click "Logout".
    - Confirm in the dialog.
    - Verify "Logged Out" screen appears.
    - Click "Back to Login" and verify it returns to the start of the app.

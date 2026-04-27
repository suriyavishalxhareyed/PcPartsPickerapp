# Test Plan: PcPartsPickerapp

This document outlines the test cases for the `PcPartsPickerapp` project, designed to be integrated into Azure DevOps Test Plans.

---

## 1. Understand Core Features of the Application
The `PcPartsPickerapp` is an Android application that allows users to build custom PCs by selecting compatible components, tracking real-time pricing via Amazon APIs, and utilizing AI-driven assistance for component recommendations.

### Core Modules:
- **User Authentication**: Secure Login/Signup using Firebase (`activity_login.xml`, `activity_register.xml`).
- **Component Catalog**: Browsing CPUs, GPUs, RAM, etc. (`activity_parts_menu.xml`, `cpucategories.xml`).
- **Cart/Build Management**: Adding parts to a personalized list (`activity_cart.xml`, `cartrow.xml`).
- **Real-time Pricing**: Dynamic price fetching from RapidAPI (Amazon) (`activity_choose_source.xml`).
- **AI Build Assistant**: Gemini-integrated component suggestions (`activity_ai_assistant.xml`).

---

## 2. Test Cases for Five User Stories

### User Story 1: User Authentication (Signup & Login)
*As a user, I want to create an account and log in so that I can save my PC builds.*

| ID | Title | Scenario | Priority | Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC01** | Successful Login | **Happy Path** | High | 1. Open app.<br>2. Navigate to Login (`activity_login`).<br>3. Enter valid email/password.<br>4. Click 'Login'. | User is redirected to Dashboard (`activity_dashboard`); "Welcome [User]" message is displayed. |
| **TC02** | Login Fails with Invalid Credentials | **Error Path** | High | 1. Open app.<br>2. Navigate to Login.<br>3. Enter unregistered email.<br>4. Click 'Login'. | Error message "Invalid email or password" is displayed; User remains on Login screen. |

---

### User Story 2: Component Browsing & Search
*As a user, I want to search for PC parts so that I can find specific components for my build.*

| ID | Title | Scenario | Priority | Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC03** | Search for Specific Component | **Happy Path** | Medium | 1. Go to Browse section (`activity_parts_menu`).<br>2. Type "RTX 4090" in search bar.<br>3. Press search. | List of RTX 4090 GPUs is displayed in `activity_product_list` with basic specs. |
| **TC04** | Search with No Results | **Error Path** | Medium | 1. Go to Browse section.<br>2. Type "XYZ-invalid-part" in search bar.<br>3. Press search. | Message "No parts found matching your search" is displayed. |

---

### User Story 3: Cart & Build Management
*As a user, I want to manage items in my cart so that I can finalize my PC build list.*

| ID | Title | Scenario | Priority | Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC05** | Add Item to Cart | **Happy Path** | High | 1. View part details.<br>2. Click 'Add to Cart'.<br>3. Open Cart screen (`activity_cart`). | The selected part is visible in `cartrecycleractivity` with the correct name and price. |
| **TC06** | Add Duplicate Item Handling | **Error Path** | Low | 1. Add "i9 CPU" to cart.<br>2. Click 'Add to Cart' again on same part. | App displays "Item already in cart" or increments quantity instead of duplicate entry. |

---

### User Story 4: Real-time Price Tracking (Amazon API)
*As a user, I want to see live prices from Amazon so that I can get the most accurate cost estimates.*

| ID | Title | Scenario | Priority | Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC07** | Fetch Live Price Successfully | **Happy Path** | High | 1. Open component detail page.<br>2. Select "Amazon" as source (`activity_choose_source`).<br>3. Wait for price to load. | Live price from Amazon is displayed with a "Last Updated" timestamp. |
| **TC08** | API Timeout/Failure Handling | **Error Path** | Medium | 1. Disable network connectivity.<br>2. Open component detail page. | App displays "Price unavailable - check connection" instead of crashing or showing empty. |

---

### User Story 5: AI Build Assistance (Gemini AI)
*As a user, I want AI to suggest compatible parts so that I don't have to worry about compatibility issues.*

| ID | Title | Scenario | Priority | Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC09** | Generate Build Suggestion | **Happy Path** | Medium | 1. Open AI Assistant (`activity_ai_assistant`).<br>2. Input "High-end gaming build $2000".<br>3. Click 'Generate'. | AI returns a list of compatible parts matching the budget in the chat interface. |
| **TC10** | Handle Invalid AI Prompt | **Error Path** | Low | 1. Open AI Assistant.<br>2. Input random gibberish text.<br>3. Click 'Generate'. | AI Assistant displays "I couldn't understand that. Please specify a budget or use case." |

---

## 3. Test Case Design Procedure Summary
1. **Understand Core Features**: Identified Auth, Browse, Cart, Pricing, and AI as the pillars of PcPartsPickerapp.
2. **Define User Interactions**: Each test case simulates a specific path a user would take (Login, Searching, Budgeting).
3. **Happy Path vs Error Path**: Every user story is tested for both its intended success and its resilience to failure (invalid data, no network).
4. **Naming & IDs**: Used TC01-TC10 for easy tracking in Azure DevOps.
5. **Prioritization**: Marked Auth and Pricing as High Priority as they are critical to the app's value proposition.

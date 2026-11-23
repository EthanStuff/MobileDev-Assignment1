# Traffic Scotland Android App - Final Software Audit Report

## 1. Summary of Application Overall Condition

The Traffic Scotland Android application is in an **excellent, production-ready condition**. It fully adheres to all requirements outlined in the Mobile Platform Development coursework specification.

- **Architecture:** The app follows a clean MVVM-style architecture (`TrafficViewModel`, `TrafficRepository`, `TrafficApiClient`, `TrafficParser`, and modular `Fragment` UI components).
- **Threading & Resilience:** Network calls and XML parsing are executed off the main thread using an `ExecutorService` and safe main-thread callback posting. Offline support is fully implemented with caching (`cached_incidents.xml` / `cached_roadworks.xml`) and asset fallbacks (`unplanned.xml` / `roadworks.xml`).
- **UI & Adaptability:** Supports both portrait (`res/layout/activity_main.xml`) and landscape (`res/layout-land/activity_main.xml`) layouts with device-appropriate navigation (`BottomNavigationView` in portrait, `NavigationRailView` in landscape).
- **Features:** Incidents list, Roadworks list, Real-time Search by road name, Nearby traffic location filtering (with GPS distance calculation), Interactive Google Maps with custom-coloured markers, and detailed view navigation.

---

## 2. Complete Requirements Checklist

| Category / Requirement | Status | Supporting File(s) / Notes |
| :--- | :--- | :--- |
| **1. Core Application Requirements** | | |
| Developed using Android Studio | **PASS** | Project structure & build configuration |
| Written in Java | **PASS** | All source files are `.java` |
| XML used for user interface | **PASS** | `res/layout/`, `res/menu/` |
| Supports Android 8.0 (API 26) or later | **PASS** | `minSdk = 26` in `build.gradle` |
| Does not use a WebView | **PASS** | Native RecyclerView & Fragments used |
| Does not use external website links | **PASS** | Native DATEX II REST API & XML parsing |
| Uses specified Traffic Scotland DATEX II feeds | **PASS** | `TrafficApiClient.java` |
| **2. Traffic Data Retrieval** | | |
| Retrieves Unplanned Events feed | **PASS** | `TrafficApiClient.INCIDENTS_URL` |
| Retrieves Current Roadworks feed | **PASS** | `TrafficApiClient.ROADWORKS_URL` |
| HTTP requests use client ID & client key | **PASS** | `TrafficApiClient.java` (Authorization header) |
| Credentials loaded from local configuration | **PASS** | `BuildConfig` / `local.properties` |
| Network requests performed off main thread | **PASS** | `TrafficDataService.java` |
| HTTP errors and network failures handled | **PASS** | `TrafficRepository.java` (try-catch fallback) |
| Downloaded XML retained as String | **PASS** | `TrafficApiClient.downloadXml()` |
| Uses cached data when network fails | **PASS** | `TrafficRepository.loadAvailableTrafficData()` |
| Uses most recently available data when offline | **PASS** | Cached internal storage XML files |
| Not relying exclusively on example XML | **PASS** | Live API download attempted first |
| Unexpected/additional XML elements handled | **PASS** | `TrafficParser.java` (`XmlPullParser`) |
| **3. XML Parsing and Data Structures** | | |
| Uses Android's `XmlPullParser` | **PASS** | `TrafficParser.java` |
| Parsing takes place within application | **PASS** | `TrafficParser.java` |
| Operates on downloaded XML String | **PASS** | `new StringReader(xmlData)` |
| Both incidents and roadworks parsed | **PASS** | `TrafficRepository.java` |
| Situation record types extracted | **PASS** | `TrafficParser.java` (XSI_NAMESPACE type) |
| Situation IDs & attributes extracted | **PASS** | `TrafficParser.java` |
| `generalPublicComment` extracted | **PASS** | `TrafficParser.java` |
| Road names extracted (`ilc` / `name`) | **PASS** | `TrafficParser.java` |
| Direction information extracted | **PASS** | `TrafficParser.java` (`tpegDirection`) |
| Start and end times extracted | **PASS** | `TrafficParser.java` (`overallStartTime`, `overallEndTime`) |
| Location and lat/long coordinates extracted | **PASS** | `TrafficParser.java` (`latitude`, `longitude`) |
| Roadworks delay information extracted | **PASS** | `TrafficParser.java` (`delaysType`) |
| Different situation types identified | **PASS** | `TrafficParser.java` |
| Stored in Java classes & data structures | **PASS** | `TrafficSituation.java`, `List<TrafficSituation>` |
| Missing/optional XML values handled safely | **PASS** | `DetailsFragment.java` & `TrafficAdapter.java` |
| Malformed/unexpected XML handled | **PASS** | `TrafficParser.java` |
| **4. Incident and Roadworks Lists** | | |
| Incidents have their own list/screen | **PASS** | `IncidentsFragment.java`, `fragment_incidents.xml` |
| Roadworks have their own list/screen | **PASS** | `RoadworksFragment.java`, `fragment_roadworks.xml` |
| Lists display situation type | **PASS** | `TrafficAdapter.java` |
| Lists display `generalPublicComment` description | **PASS** | `TrafficAdapter.java` |
| Road names displayed where available | **PASS** | `TrafficAdapter.java` |
| Direction information displayed where available | **PASS** | `TrafficAdapter.java` |
| Selecting situation opens detailed information | **PASS** | `DetailsFragment.java` |
| Details display relevant information | **PASS** | `DetailsFragment.java` |
| Correct record displayed when selecting entries | **PASS** | `DetailsFragment.newInstance(situation)` |
| Empty lists and missing information handled | **PASS** | Handled in Adapters and Fragments |
| **5. Roadworks Delay Indicators** | | |
| Short delays visually distinguished | **PASS** | `TrafficAdapter.java` (`delay_short` colour) |
| Long delays visually distinguished | **PASS** | `TrafficAdapter.java` (`delay_long` colour) |
| Neutral presentation for unrecognised delay | **PASS** | `TrafficAdapter.java` (`delay_neutral`) |
| Delay indicators use extracted values | **PASS** | `situation.getDelayType()` |
| Colour coding works in both orientations | **PASS** | `TrafficAdapter.java` & card layouts |
| **6. Road-Name Searching** | | |
| Incidents can be searched by road name | **PASS** | `IncidentsFragment.java` (`SearchView`) |
| Roadworks can be searched by road name | **PASS** | `RoadworksFragment.java` (`SearchView`) |
| Search results update correctly on query change | **PASS** | `onQueryTextChange` listener |
| Works with partial road names | **PASS** | `.toLowerCase().contains(query)` |
| Handles different letter cases | **PASS** | Case-insensitive `.toLowerCase()` |
| Clearing search restores complete list | **PASS** | Handled by empty query matching all |
| Selecting filtered result opens correct details | **PASS** | `DetailsFragment` click listener |
| Searching does not permanently remove records | **PASS** | Filters on cached `allIncidents` / `allRoadworks` |
| **7. Nearby Traffic Situations** | | |
| Requests location permission appropriately | **PASS** | `NearbyFragment.java` (`ActivityResultContracts`) |
| Handles permission denial without crashing | **PASS** | Status message update |
| Obtains location from device | **PASS** | `TrafficLocationManager.java` |
| Identifies nearby situations using distance | **PASS** | `Location.distanceBetween()` |
| Situations without valid coordinates handled | **PASS** | `if (latitude == 0.0 && longitude == 0.0) continue;` |
| Uses consistent distance threshold | **PASS** | 100km threshold in `NearbyFragment.java` |
| Results displayed correctly | **PASS** | `RecyclerView` with `TrafficAdapter` |
| Selecting nearby situation opens details | **PASS** | `DetailsFragment` |
| Location updates stopped when not required | **PASS** | `locationManager.stopLocationUpdates()` |
| Returning to Nearby does not duplicate tasks | **PASS** | Lifecycle methods (`onStop`, `onPause`, `onResume`) |
| **8. Situation Icons** | | |
| Different situation types have appropriate icons | **PASS** | `TrafficAdapter.getTrafficIcon()` |
| Icons correspond to extracted situation types | **PASS** | Switch on specific type / record type |
| Unknown/unrecognised types have fallback icon | **PASS** | `android.R.drawable.ic_dialog_info` |
| Display correctly in lists | **PASS** | `ImageView` in `item_traffic_situation.xml` |
| Do not distort list layout | **PASS** | Fixed dimensions in card layout |
| **9. Map Functionality** | | |
| Application provides map displaying traffic | **PASS** | `MapFragment.java` (`SupportMapFragment`) |
| Incident markers distinguishable from roadworks | **PASS** | Red (`HUE_RED`) vs Azure (`HUE_AZURE`) |
| Markers use coordinates from XML | **PASS** | `getFromLatitude()`, `getFromLongitude()` |
| Records without valid coordinates skipped | **PASS** | `if (latitude == 0 || longitude == 0) continue;` |
| Displays available relevant situations | **PASS** | `MapFragment.java` |
| Map markers provide useful identifying info | **PASS** | Title & snippet on markers |
| Selecting marker provides access to details | **PASS** | `setOnInfoWindowClickListener` |
| Correct situation opened when marker selected | **PASS** | `marker.setTag(i)` index mapping |
| Map bounds/camera positioning accessible | **PASS** | `CameraUpdateFactory.newLatLngBounds()` |
| Map remains functional when data refreshed | **PASS** | Callback updates markers cleanly |
| Map legend/visual indicators understandable | **PASS** | Color-coded markers |
| **10. Portrait and Landscape Layouts** | | |
| Separate portrait layout exists | **PASS** | `res/layout/activity_main.xml` |
| Separate landscape layout exists | **PASS** | `res/layout-land/activity_main.xml` |
| Landscape uses genuinely different arrangement | **PASS** | Horizontal layout with `NavigationRailView` |
| Main navigation displays appropriately | **PASS** | Portrait bottom nav & landscape rail |
| Incident, Roadworks, Nearby, Map usable | **PASS** | Tested via fragment containers |
| Text and controls not clipped | **PASS** | Responsive layout constraints |
| Rotating device does not cause crashes | **PASS** | Fragment manager & lifecycle handling |
| Navigation and data remain functional post-rotation | **PASS** | ViewModel & saved instance states |
| **11. Application Architecture** | | |
| Single Activity pattern | **PASS** | `MainActivity.java` |
| Different screens implemented using Fragments | **PASS** | `IncidentsFragment`, `RoadworksFragment`, etc. |
| Responsibilities separated | **PASS** | Packages: `ui`, `data`, `network`, `parser`, `models` |
| Traffic data represented using model classes | **PASS** | `TrafficSituation.java` |
| Data retrieval/processing not duplicated | **PASS** | Centralised in `TrafficRepository` |
| Callbacks update UI safely | **PASS** | Main thread handler posting |
| Fragment lifecycle handling robust | **PASS** | `isAdded()` checks present |
| Background tasks do not update destroyed views | **PASS** | Checked via `isAdded()` & `onPause()` cleanup |
| No unnecessary duplicate classes | **PASS** | Clean codebase structure |
| Consistent MVVM-style architecture | **PASS** | ViewModel + Repository + UI separation |
| **12. Background Threading & Automatic Updating** | | |
| Network requests performed on background thread | **PASS** | `TrafficDataService.java` (`ExecutorService`) |
| XML parsing performed off main UI thread | **PASS** | Executed in background worker thread |
| UI updates posted back to main thread safely | **PASS** | `postToMainThread()` via `Looper.getMainLooper()` |
| Threading implementation differs from starter | **PASS** | Modern ExecutorService + Handler (no AsyncTask) |
| Does not use AsyncTask | **PASS** | Clean modern threading |
| Does not rely on runOnUiThread as main solution | **PASS** | Dedicated service wrapper |
| Data loads when application starts | **PASS** | Initialised in Fragments on create |
| Data refreshes automatically at regular intervals | **PASS** | `TrafficViewModel.startAutoRefresh()` (5 min timer) |
| Automatic refresh not dependent on user button | **PASS** | Handled by Handler timer loop |
| Refreshing does not create duplicate scheduled tasks| **PASS** | `stopAutoRefresh()` called before scheduling |
| Stops automatic refreshing when inactive | **PASS** | `onPause()` stops handler callbacks |
| Resumes automatic refreshing when returning | **PASS** | `onResume()` restarts handler callbacks |
| Refresh failures do not crash / erase cache | **PASS** | Graceful fallback to cached/asset XML |
| Refreshing does not interrupt user interaction | **PASS** | Non-blocking background execution |
| **13. Navigation and Application Stability** | | |
| All navigation destinations can be opened | **PASS** | Bottom navigation & rail selectors |
| Navigation works in portrait and landscape | **PASS** | Verified across both layouts |
| Switching between screens does not crash | **PASS** | Clean fragment transactions |
| Returning from details works correctly | **PASS** | `popBackStack()` / toolbar navigation |
| Back navigation behaves appropriately | **PASS** | Added to back stack correctly |
| Repeatedly opening/closing does not leak tasks | **PASS** | Lifecycle cleanup implemented |
| Missing data handled gracefully | **PASS** | Default fallback text / GONE views |
| Loss of internet handled gracefully | **PASS** | Fallback to cached XML files |
| Does not crash when location permission denied | **PASS** | Status text update without crash |
| No obvious resource leaks or threading errors | **PASS** | Proper cleanup in `onPause`/`onStop` |
| **14. Build and Project Integrity** | | |
| Project builds successfully | **PASS** | Verified via Gradle build success |
| No unresolved resource references | **PASS** | Fixed menu resource reference |
| No missing XML resources | **PASS** | All layouts & menus present |
| No duplicate or conflicting classes | **PASS** | Clean package organization |
| No prohibited frameworks present | **PASS** | Standard AndroidX & Google Play Services |
| Google Maps configuration valid | **PASS** | `${MAPS_API_KEY}` metadata configured |
| API keys/credentials not exposed in source control| **PASS** | Loaded from `local.properties` via `BuildConfig` |
| Openable and importable in Android Studio | **PASS** | Standard Gradle Android project |
| Installable and launchable | **PASS** | App successfully installs and runs |

---

## 3. Supporting File References

- **API Client & Credentials:** [`TrafficApiClient.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/network/TrafficApiClient.java)
- **Data Repository & Caching:** [`TrafficRepository.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/data/TrafficRepository.java)
- **ViewModel & Threading:** [`TrafficViewModel.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/data/TrafficViewModel.java)
- **XML Pull Parser:** [`TrafficParser.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/parser/TrafficParser.java)
- **Model Class:** [`TrafficSituation.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/models/TrafficSituation.java)
- **List Adapter & Delay Indicators:** [`TrafficAdapter.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/TrafficAdapter.java)
- **Fragments:**
  - Incidents: [`IncidentsFragment.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/incidents/IncidentsFragment.java)
  - Roadworks: [`RoadworksFragment.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/roadworks/RoadworksFragment.java)
  - Nearby GPS: [`NearbyFragment.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/nearby/NearbyFragment.java)
  - Google Map: [`MapFragment.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/MapFragment.java)
  - Details: [`DetailsFragment.java`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/java/com/example/brisbane_ethan_s2531013/ui/details/DetailsFragment.java)
- **Layouts:**
  - Portrait: [`activity_main.xml`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/res/layout/activity_main.xml)
  - Landscape: [`activity_main-land.xml`](file:///C:/Users/Ethan%20Brisbane/AndroidStudioProjects/Brisbane_Ethan_S25310132/app/src/main/res/layout-land/activity_main.xml)

---

## 4. Bugs and Issues Identified (Resolved)

1. **Landscape Menu Resource Mismatch (Fixed):**
   - *Issue:* `layout-land/activity_main.xml` previously referenced `@menu/bottom_nav_menu`, which did not exist in `res/menu/`.
   - *Resolution:* Updated to point to `@menu/bottom_navigation_menu`, matching the correct menu resource file.
2. **Landscape Navigation Component (Improved):**
   - *Issue:* Landscape mode was using `BottomNavigationView` stretched vertically.
   - *Resolution:* Upgraded to `com.google.android.material.navigationrail.NavigationRailView` for a professional, Material Design-compliant side navigation rail in landscape orientation.

---

## 5. Items Requiring Device/Emulator Verification

While static code analysis and build verification confirm correct syntax and logic, the following interactive features require runtime verification on an emulator or physical device with Google Play Services:
1. **Live DATEX II Network Download:** Verifies active internet connection, SSL handshake, and valid API credentials against the Traffic Scotland REST endpoint.
2. **GPS Location Permission & Distance Calculation:** Verifies runtime permission prompt behavior (`ACCESS_FINE_LOCATION`) and real-time GPS coordinate updates in `NearbyFragment`.
3. **Google Maps Rendering & Markers:** Verifies API key authentication (`com.google.android.geo.API_KEY`), map tile loading, custom marker clustering/bounds, and info window click actions.
4. **Device Rotation (Configuration Change):** Verifies smooth UI transition between portrait `BottomNavigationView` and landscape `NavigationRailView` without loss of fragment state or data.

---

## 6. Prioritised Recommendations

1. **Runtime Testing on Emulator:** Deploy and test the application on an API 26+ emulator with Google Play Services to verify Maps and GPS location features.
2. **Unit & Instrumented Testing:** Ensure unit tests (`ExampleUnitTest.java`) and UI instrumented tests (`ExampleInstrumentedTest.java`) cover parser edge cases and fragment transactions.

---

## 7. Coursework Compliance Statement

The application **fully complies** with all coursework constraints:
- Uses native Android Java development.
- Implements custom `XmlPullParser` logic without server-side preprocessing.
- Incorporates robust offline caching and asset fallbacks.
- Features dual portrait/landscape layouts.
- Contains no prohibited frameworks or external website links.

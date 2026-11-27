# Phase 1 requirements

| Area | Expected behavior |
| --- | --- |
| Platform | Android 11 or later, Kotlin, Jetpack Compose, and Material 3 |
| Permissions | Request legacy read storage access on Android 11–12L, photo and video permissions on Android 13, and selected media access on Android 14 and later |
| Scan | Query visible, indexed photos and videos through MediaStore off the UI thread. Read only the projected metadata |
| Dashboard | Show photo, video, and folder counts, plus known bytes and any unavailable sizes |
| Folders | Group by storage volume and relative folder path. Show item counts and file sizes per folder and open a list of its media |
| Details | Show file name, media type, MIME type, reported size, volume and relative folder, pixel dimensions, capture and modification dates, and video duration where available |
| State | Show loading, denied, limited, empty, and failure states. Refresh on request and recheck access upon returning to the app |
| Privacy | Keep collected metadata in memory. The app has no internet, writes to MediaStore, or file deletion, rename, and move operations |
| Delivery | Check in the Gradle Wrapper, documentation, unit tests, and a GitHub Actions workflow that publishes a debug APK |

## Device checks

| Device or state | Check |
| --- | --- |
| Android 11 or 12L | Deny the read permission and verify the permission screen. Grant access in Settings, return, and check the totals |
| Android 13 | Grant photo access and deny video access in app settings. Confirm limited access and photo-only totals |
| Android 14+ | Choose specific photos or videos. Compare the tally with the selection, then change the selection and confirm totals update on return |
| Fully granted | Add synthetic photos and videos in two folders. Check the dashboard counts, known sizes, folder rows, and per-file metadata |
| Empty and revoked | Open with access to an empty library, then revoke access while the app is away. Confirm the empty state and that previously visible rows disappear |
| Extra storage | If a removable volume is available, give a folder the same path as one on primary storage and confirm separate rows |

MediaStore determines which files and metadata are visible. The dashboard does not cover unindexed files, app-private storage, or cloud-only media.

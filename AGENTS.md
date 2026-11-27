# Repository instructions

- Build with the checked-in Gradle Wrapper, JDK 17, Android SDK Platform 35, and Build Tools 35.0.0. Keep support for Android 11 (API 30) and later.
- Keep Phase 1 media access read-only. Query MediaStore using a projection for the metadata the UI uses. Do not add storage write APIs, all-files access, background jobs, or a media database in Phase 1.
- Keep runtime processing on the device. Do not add the INTERNET permission, analytics, login, cloud services, or logs containing media metadata.
- Preserve behavior for denied, limited, and full access. Recheck permission scope on resume and use only data visible to the current grant.
- Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` and `./scripts/verify-apk-permissions.sh` for app changes.
- Use synthetic media on test devices and emulators. Do not commit photos, videos, APKs, SDK paths, or signing keys.

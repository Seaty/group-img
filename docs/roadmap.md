# Roadmap

## Phase 1 · Foundation

Build an Android 11+ app with a read-only media inventory, permission handling, and a dashboard. Deliver a Gradle Wrapper, unit tests, and a CI debug APK workflow.

## Phase 2 · Offline classification

Classify photos using file names and available EXIF metadata. Evaluate an on-device model, support user-defined categories, and allow review and correction before any file operation. Evaluate Room and WorkManager for the local catalog and resumable processing.

## Phase 3 · Duplicate review

Identify exact duplicates by content hash and evaluate perceptual matching for near-duplicates. Show candidates for review. Preserve every source file during detection and review.

## Phase 4 · Safe move and undo

Use Android's storage consent flows for explicitly confirmed moves. Plan conflict handling, verify copies before removing a source, and keep a durable local history for undo and interrupted operations. Do not overwrite destination files or delete duplicate candidates automatically.

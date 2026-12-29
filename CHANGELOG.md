# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Battery notifications now slide in and out
- Java 25 is now required
- Fabric Language Kotlin is now required
- Raised the minimum Fabric Loader version to 0.19.5

### Fixed

- A broken or unreadable `dynamic_fps.json` no longer crashes the game: a broken file is moved to `dynamic_fps.json.broken`, and invalid values in an otherwise working file are ignored
- Saving options while the window is in the background no longer saves the lowered volumes and graphics settings
- The `uncap_menu_frame_rate` option now works with the default idle condition
- Moving the mouse in a menu now ends the idle state
- Music, records, and looping sounds no longer stop for good when the game is minimized
- The hovered, idle, and battery states no longer raise the frame rate limit above the one that applies while focused
- Sounds that ended right before the game was paused no longer play again when it continues
- Frame rate targets below 15 FPS are no longer raised to 15, and a target of 0 stops drawing. With Argentum's direct rendering, this needs Argentum 1.1.0 or newer

## [1.0.0] - 2026-09-04

### Added

- Support for Ornithe 1.8.9

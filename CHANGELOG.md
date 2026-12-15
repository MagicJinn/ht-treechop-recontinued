# Changelog

This page documents the changes and fixes made in HT's TreeChop Recontinued, in reverse chronological order.

## 1.0.4

- Fixed chopping indicator (and other client settings toggles) resetting after restart

## 1.0.3

- Actually fix chop indicator not inverting colors (forgot to commit this)

## 1.0.2

- Fixed crash on startup when Polymer is not installed (LibJF could still load Polymer-only classes)
- Fixed outdated mod display name (now "HT's TreeChop Recontinued" in launchers, Mod Menu, Jade/Waila, and in-game)
- Fixed settings screen labels rendering invisible
- Fixed toggles staying locked when opened from Mod Menu outside a world
- Fixed chop indicator not inverting colors against dark backgrounds (same as the vanilla crosshair)

## 1.0.1

- Fixed Jade not showing chop progress and log counts when looking at chopped logs
- Fixed vanilla clients on Polymer servers getting stuck after a chop until they release and click again (MC-255057 + Polymer mining fatigue), especially noticeable with latency

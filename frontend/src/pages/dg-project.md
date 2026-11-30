---
layout: ../layouts/Layout.astro
title: "Disc Golf Watch Scorekeeper"
description: "Record disc golf scores on a Wear OS watch and review rounds in the web dashboard."
---

# Disc Golf Watch Scorekeeper

The Wear OS app looks up nearby courses, lets you select a layout, and tracks scores for up to four players. If lookup is unavailable, you can play an 18-hole round with unknown par.

The watch sends the first player's scorecard to the Go API, which saves it in PostgreSQL. The [dashboard](/dashboard/) lists saved rounds by player and accepts scorecard CSV uploads.

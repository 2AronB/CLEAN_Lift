# CLEAN Lift Play listing (draft)

Status: **draft, 2026-12-12**. Text for Play Console > Grow > Store presence > Main store listing. Character limits are Play's (title 30, short description 80, full description 4000). Privacy policy draft: [PRIVACY.md](PRIVACY.md).

Wording rules used here: short and plain, matching the app's quiet screens; no claims the app cannot back (no "medical", "clinical", "official", "guaranteed results"); no other organisation's trademarks or logos in the title, short description or graphics.

## App name (30 max)

```
CLEAN Lift
```

## Short description (80 max)

```
Offline workout log. No ads, no accounts, no tracking. Data stays on your phone.
```

(80 characters, exactly at the limit.) Shorter alternative: `A simple offline lifting log. No ads, no accounts, no tracking.` (63).

## Full description (4000 max)

```
CLEAN Lift is a workout logger that does one job well: record your training and show your progress. It works fully offline. There are no ads, no accounts, no subscriptions and no tracking. The app does not even have Internet permission.

LOG
• Start an empty workout or start from a plan
• Save sets as you go; see what you did last time
• A rest countdown after each set
• Unfinished workouts resume where you left off

PLAN
• Build and reorder your own plans
• A built-in exercise library, plus your own custom exercises
• Generate a draft plan from the equipment you have

PROGRESS
• Full workout history, with careful corrections
• Strength progress per exercise
• Body measurements by day
• Health and fitness estimates that keep the method and inputs they were calculated with

TOOLS
• Plate, pace and split calculators
• Countdown, stopwatch, interval, EMOM, AMRAP and tempo timers
• Shuttle-run practice using a recording you already have
• Fitness-test practice modes and personal benchmarks

YOUR DATA, ON YOUR DEVICE
• Everything is stored only on your phone
• Save a backup file wherever you choose, and restore it on a new phone
• Exact values and units are kept as you entered them; editing a plan never rewrites your history

QUIET BY DESIGN
• Light and dark themes with a choice of colour palettes
• No pop-ups, streaks, badges or nagging

Estimates are for personal tracking, not medical advice.
```

Before publishing, check each bullet against the release build the owner tests (manual checklist in [CONTINUE.md](CONTINUE.md)); drop any feature that is not working on the phone.

## Other listing fields

| Field | Suggested value |
|---|---|
| App category | Health & Fitness |
| Tags | Workout tracker, Fitness, Strength training (pick from Play's list) |
| Contact email | _[owner; required by Play and shown publicly]_ |
| Website | Optional: `https://github.com/2AronB/CLEAN_Lift` |
| Privacy policy URL | _[public URL of PRIVACY.md once hosted]_ |
| Contains ads | No |
| In-app purchases | None |
| Price | Free |

## Graphics checklist (owner)

- App icon: 512 × 512 PNG (waits on review item L3, launcher art).
- Feature graphic: 1024 × 500, optional for phones but shown at the top of the listing.
- Phone screenshots: 2–8, between 320 and 3840 px, 16:9 or 9:16. Suggested set: Workout with a set saved and the rest countdown, a plan, Progress history, a strength trend, Tools, Settings showing the palettes. Use made-up sample data, not your real name or measurements.

## Points to decide (owner)

1. **Assessment naming.** The Tools tab includes an Air Force practice assessment, Navy/USMC-based benchmarks and PACER/HAMR shuttle tests. The listing above describes them generically on purpose: naming a military branch or a test brand in a store listing can read as an endorsement and may need permission. Keep them generic unless you decide otherwise.
2. **Contact address.** Play shows the contact email publicly. A separate project address avoids exposing a personal one.
3. **Version.** The listing assumes 1.0; the build is still `0.1` ([RELEASE.md](RELEASE.md)).

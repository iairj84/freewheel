# Improvements

Opportunities found by reading OpenPelo's issue tracker, Reddit, Grupetto's issues, the
TrainerRoad forum and the sideloading write-ups, then checked against PeloBreak's own code
so nothing here is already done. Order is the order worth taking them in, not a promise.

## Done

### The bike updates its own apps — PeloBreak Home 1.1

The launcher checks on boot and at most every twelve hours, asks each app's maker for its
newest release, and offers a card above the tiles: *"Grupetto 0.0.65 is ready — Install"*.
Install downloads to the bike, checks the downloaded file's package name and signing
certificate against the catalogue's pin, and hands it to Android's installer; the rider taps
once to confirm. Phone side, PeloBreak grants the home screen `REQUEST_INSTALL_PACKAGES`
over adb when it sends the launcher, because the bike has no settings page for it.

The catalogue moved into a `:catalog` module compiled into both the phone app and the
launcher, so names, packages, repositories, file patterns and certificate pins are written
once. Verified on the bike: the installer resolves, the permission is granted, and the
check's GitHub requests show up in the launcher's network counters.

### Updates reach the pinned apps too — Home 1.2

DuckDuckGo and Aurora Store were pinned to the build PeloBreak shipped with, and would never
have moved off it. F-Droid publishes every version it hosts, with the version code in the
file name, so both the phone's resolver and the launcher's card now read that metadata and
fetch the current build (`Fdroid.latest`, shared). Checked against the real files: the newest
Aurora (4.8.4) and DuckDuckGo (5.304.0) builds carry exactly the certificates the catalogue
pins.

### The sensor bridge is named as out of bounds

`com.onepeloton.affernetservice` is what carries cadence, resistance and power. PeloBreak
never switches it off, but nothing said so, and the Restore screen lists Peloton packages by
name. The health check now has a line for it ("On, and it stays on… PeloBreak never switches
this one off"), and the Undo description says the sensor bridge is never touched.

### An old bike is told the truth

The one-tap setup already filtered by `minSdk`, so it never force-installed OpenRide on a
bike that could not run it — the earlier note here was wrong. What it did do was dead-end
with "Choose at least one compatible app". Now a bike below Android 8 is told on the apps
screen that every app PeloBreak installs needs Android 8 or newer, and the install path says
the same thing and that nothing on the bike was changed.

### A Peloton update is announced

Connecting compares the bike's build string with the one this phone saw last time, and when
it differs says so in the banner: *"on a new build (…) — run Check my bike before riding"*,
because that is when Peloton's app and update services can come back.

### Grupetto's Bluetooth name, said once

The result page now explains that the bridge advertises as `PLTN-RB1VQ`, not "Grupetto", and
that the bike cannot pair with the bridge running on itself — pair from the phone, Zwift, a
Garmin or a Wahoo.

## Open

### Streaming, offered honestly

`com.onepeloton.systempluginui` is enabled on bikes that are not signed in and is what kills
Netflix and Prime there; disabling it is the documented fix. PeloBreak already has the
machinery — disable, journal it, Restore puts it back — so this is a rider-readable toggle
rather than a new mechanism. The trade-off is real on a Tread (the speed and incline bar and
the Tread Lock indicator go with it), which is why it should be a choice and not a default,
and why it has not been built yet.

### Be the phone half

Pair the phone to Grupetto and record or export rides, with Switchback as a cheap catalogue
add. The only item here that is a new product rather than a fix: the bike's data currently
ends at the bike.

## Considered and rejected

- Telling the phone when the bike's launcher is old, so it can offer to send it again. Built,
  then removed: there is no installed base to rescue. Every release has 0–3 downloads (0.8.12
  has none), the repo has no stars, forks or watchers, and the only bike with PeloBreak on it
  runs the current launcher. The apps screen's existing send button already replaces it on
  demand, so the extra check on every connect and a banner nobody would see earned its removal.
  Worth revisiting only if PeloBreak is ever handed to someone else.
- Casting the bike's screen (latency and resolution make it worse than standing at it).
- Chasing DRM for the stock streaming apps instead of disabling the plugin that kills them.
- Per-rider launcher profiles (a bike in a home has one rider at a time).
- Installing updates silently, without the rider's tap.

## Known gaps

- The update card has never been seen on the bike: every app there is current, so nothing has
  triggered it, and no download → confirm → install has run end to end.
- None of the four text additions above has been read on a screen; they compile.
- Nothing has been released since Home 1.1 shipped to the test bike, so the launcher reaches
  a bike only when this phone sends it: setup, or the button on the apps screen.

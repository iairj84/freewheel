# PeloBreak

Setup for a Peloton bike from an Android phone — no Windows or Mac in the middle.

PeloBreak talks to the bike's tablet over ADB on your own Wi-Fi, installs the
community apps you pick, and keeps a way back. Nothing is rooted, and every
change it makes can be undone from the last screen.

It is an independent tool. It is not made by or endorsed by Peloton.

![A Peloton bike's app drawer after setup: OpenRide, Grupetto, NewPipe, DuckDuckGo, SimpMusic, F-Droid, Aurora Store, Brave, Camera and the home screen](docs/bike-launcher.png)

The bike's own app drawer once the setup is done — 25 apps on this one, captured from the bike itself. Two
of those tiles are home screens: the launcher this bike was set up with, and
PeloBreak Home, which answers Home now. The older one sits there unused until it
is removed, and **Check my bike** offers to take it away.

## What it does

- **Opens the door on older bikes.** The original Bike and Bike+ have no
  pairing-code screen. Plug a USB-C to micro-USB *data* cable from the phone into
  the bike — the one thing you have to buy, see Requirements — and PeloBreak
  switches Wi-Fi debugging on by itself, signing with the same key it later uses
  over Wi-Fi, so the bike approves this phone once. Wi-Fi
  mode is a setting Android drops when the bike reboots; after the first working
  Wi-Fi connection PeloBreak asks the bike to keep its plain port and the Connect
  screen says whether it agreed. If it refused, repeat the cable step after a
  restart. A computer running `adb tcpip 5555` is the fallback, and the app shows
  those commands on the same screen.
- **One tap does the setup.** **Set up my bike** installs OpenRide and Grupetto,
  pauses Peloton's update services, and turns Peloton's app off when the bike
  already starts into another launcher — and leaves it on, with one sentence
  saying why, when it doesn't. Every change is undoable from the last screen.
- **Finds the bike by itself.** Opening the connect screen starts the scan, a
  lone bike connects without a tap, and a bike set up before is tried straight
  away. Only Peloton tablets are listed, and no port or code is typed unless the
  bike asks for one. The plain debugging port (5555) is
  checked and tried before anything else on every attempt, whatever was tapped:
  that route asks for one Allow tap on the bike and never for a code. The six
  digits appear only when that port is off, which is Android 11's
  wireless-debugging default, and its pairing port is discovered for you — the
  pairing panel points at the cable step for riders who would rather switch 5555
  on once than type a code.
- **Installs apps.** Downloads each release to the phone and hands it to the
  bike, verifying with `pm path` that it actually landed. Before a batch it turns
  the bike's “Verify apps over USB” check off and reads the setting back, because
  on some bikes that verifier refuses every sideload; a build refused because an
  older copy is signed with another key is offered as remove-and-reinstall, and a
  single app that fails no longer stops the rest of the batch. Catalog: OpenRide,
  Grupetto, SimpMusic, DuckDuckGo, F-Droid, NewPipe, Aurora Store.
- **Turns Peloton's app off, safely.** The stock member app holds the sensor
  stream, so OpenRide and Grupetto read zero while it runs. PeloBreak refuses to
  disable it until something other than Peloton's app answers Home, and can hand
  Home to its own home screen from inside the app: a clock and one tile per app,
  with its own background, so a bike never starts on an empty page.
- **Pauses updates.** Optionally disables Peloton's updater/OTA packages so a
  firmware push can't undo the setup.
- **Checks itself.** **Check my bike**, on the Connect screen, reads the bike and
  says what a finished setup still has in place: whether the connection survives a
  restart, OpenRide and Grupetto and their versions, the paused update services,
  Peloton's app, and which launcher answers Home. **Fix what's broken** changes
  only the lines it marked — the check itself only reads, and a bike that is fine
  is left alone.
- **Restores.** Re-enables everything it disabled and uninstalls everything it
  installed, from a journal kept on the phone.

## Requirements

- An Android 8.0+ phone.
- A bike tablet with developer options reachable. A newer bike — the kind that
  shows a pairing code (Android 11 and later) — needs nothing else, and skips the
  cable entirely.
- For an older bike, one with no pairing screen, a USB-C to micro-USB **data**
  cable. Nearly nobody already owns one, and a charge-only cable will not work:
  the phone has to be able to act as the USB host. Buy one before you start, not
  halfway through. The cable this was tested with is
  [here](https://a.co/d/0bVgPLP3). A computer running platform tools is an
  acceptable substitute for the cable step.
- Phone and bike on the same network, bike awake.

## Install

Download `PeloBreak.apk` from the [latest release](../../releases/latest) and
open it on the phone. Android will ask you to allow installs from that source;
that warning is expected for a sideloaded build.

After that, updates arrive in the app: on launch PeloBreak asks GitHub for the
newest release, and if it is newer it offers **Update** — download, then
**Install** — and Android's installer takes over. The phone needs to allow
installs from PeloBreak once.

If you installed a preview build from before v0.4.4, uninstall it first — those
were signed with a different key, and Android will not update across keys.

## Build

Requires JDK 21, Android SDK platform 37.2 and build-tools 37.0.0.

```sh
./gradlew :app:assembleRelease
zipalign -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk
apksigner sign --ks keystore/pelobreak-sideload.jks --ks-key-alias pelobreak \
  --ks-pass env:PELOBREAK_KEYSTORE_PASS --key-pass env:PELOBREAK_KEYSTORE_PASS \
  --out dist/PeloBreak-<version>.apk aligned.apk

# The repository keeps one copy of the APK: the one the download site serves.
cp dist/PeloBreak-<version>.apk site/public/PeloBreak.apk
```

`dist/` is build output and is not tracked; `site/public/PeloBreak.apk` is the
only APK in version control, and the GitHub release uploads that same file.

The signing key is not in the repository on purpose: with it, anyone could sign
an APK that Android accepts as an update to an installed PeloBreak. See
`keystore/README.txt`.

## How it works

`kadb` speaks ADB over TCP directly from the app; no external binaries. Discovery
combines mDNS (`_adb-tls-connect`, `_adb-tls-pairing`) with a bounded sweep for
port 5555. Everything the app changes is recorded in `SharedPreferences` so
Restore has a list to reverse.

Android 11 and later wraps its wireless-debugging port in TLS, and it forgets a
debugging authorisation after a week without a connection
(`adb_allowed_connection_time`). A bike that worked last month therefore answers
with a certificate alert. PeloBreak keeps its mDNS listener running while the
Connect screen is open, so a refusal does not dead-end: it starts watching for the
pairing service at that moment, fills the pairing address in by itself as soon as
the dialog opens on the bike, and asks only for the six digits. Once paired it
reconnects on whichever port the bike advertises, because wireless debugging picks
a new one each time it is switched on.

Before any of that, every attempt tries the plain network-debugging port. It is
the only route that never wants a code — Android just shows its "Allow debugging?"
box on the bike — so a bike that still answers on 5555 gets back in with one tap
even when its encrypted port has forgotten this phone.

Once a session works, PeloBreak asks the bike to keep that port: `setprop
persist.adb.tcp.port 5555`, then read back with `getprop`, because a refused
`setprop` can still exit quietly. The Connect screen reports the read-back —
accepted, or the bike's own refusal — instead of assuming it worked. A bike that
takes it answers on 5555 after every reboot, so the code and the cable stay away.

For the cable step, kadb's USB transport is internal, so `data/usb/` carries a
small standalone client: the 24-byte ADB header, CNXN, AUTH (RSA PKCS#1 v1.5 over
the bike's token, signed with kadb's own key from `KadbCert`), and a single
`OPEN tcpip:5555`. It opens nothing else over the cable — no shell, no push, no
install — and treats the link dropping after `OKAY` as success, because adbd
restarts when it switches to TCP mode.

## Credits

Built on the work of [OpenPelo](https://github.com/doudar/Openpelo),
[OpenRide](https://github.com/digitalducktape/OpenRide),
[Grupetto](https://github.com/doudar/grupetto) and the apps it installs. Those
projects did the reverse engineering; PeloBreak is the phone-only delivery route.

Freewheel sideload key
======================

File:      freewheel-sideload.jks
Alias:     freewheel
Password:  freewheel-sideload (store and key)

This is a self-signed identity used only to sign sideloadable Freewheel builds.
It is deliberately NOT committed: with this file, anyone could sign an APK that
Android accepts as an update to an installed Freewheel. It lives on the build
machine only, so back it up somewhere private (password manager, encrypted
volume). Android refuses to update an app whose signature changed, so losing it
means every user has to uninstall and reinstall — that happened once already
with the 0.x preview builds.

It is not a distribution key. If Freewheel ever ships through a store or a
self-update channel, generate a separate release key, keep it out of the
repository, and rotate deliberately with an announced reinstall.

Build with:
  zipalign -f -p 4 app-release-unsigned.apk aligned.apk
  apksigner sign --ks keystore/freewheel-sideload.jks --ks-key-alias freewheel \
    --ks-pass pass:freewheel-sideload --key-pass pass:freewheel-sideload \
    --out Freewheel.apk aligned.apk

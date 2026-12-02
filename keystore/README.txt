PeloBreak sideload key
======================

File:      pelobreak-sideload.jks
Alias:     pelobreak
Password:  not in this repository. Treat the value these notes used to carry as
           public and change it with keytool -storepasswd / -keypasswd before
           relying on it again.

This is a self-signed identity used only to sign sideloadable PeloBreak builds.
It is deliberately NOT committed: with this file, anyone could sign an APK that
Android accepts as an update to an installed PeloBreak. It lives on the build
machine only, so back it up somewhere private (password manager, encrypted
volume). Android refuses to update an app whose signature changed, so losing it
means every user has to uninstall and reinstall — that happened once already
with the 0.x preview builds.

The key and its certificate were carried across the rename from the old file
name and alias untouched, so builds still update the copies already installed;
only the file, the alias and the environment variable were renamed. The
certificate's own subject text still says the old name, and changing that would
mean a new key and a reinstall for everyone, so it stays.

It is not a distribution key. If PeloBreak ever ships through a store or a
self-update channel, generate a separate release key, keep it out of the
repository, and rotate deliberately with an announced reinstall.

Build with:
  zipalign -f -p 4 app-release-unsigned.apk aligned.apk
  apksigner sign --ks keystore/pelobreak-sideload.jks --ks-key-alias pelobreak \
    --ks-pass env:PELOBREAK_KEYSTORE_PASS --key-pass env:PELOBREAK_KEYSTORE_PASS \
    --out PeloBreak.apk aligned.apk

package app.pelobreak.data

import android.content.Context

class Prefs(context: Context) {

    private val prefs = context.getSharedPreferences("pelobreak", Context.MODE_PRIVATE)

    var savedBike: SavedBike?
        get() {
            val host = prefs.getString("host", null) ?: return null
            return SavedBike(
                host = host,
                port = prefs.getInt("port", 5555),
                model = prefs.getString("model", "Peloton") ?: "Peloton",
                build = prefs.getString("build", "") ?: "",
                lastConnected = prefs.getLong("lastConnected", 0L)
            )
        }
        set(value) {
            prefs.edit().apply {
                if (value == null) {
                    remove("host")
                    remove("port")
                    remove("model")
                    remove("build")
                    remove("lastConnected")
                } else {
                    putString("host", value.host)
                    putInt("port", value.port)
                    putString("model", value.model)
                    putString("build", value.build)
                    putLong("lastConnected", value.lastConnected)
                }
            }.apply()
        }

    fun rememberInstalled(packageId: String, name: String) {
        val current = prefs.getStringSet("installed", emptySet()).orEmpty().toMutableSet()
        current.removeAll { it.substringBefore('|') == packageId }
        current.add("$packageId|$name")
        prefs.edit().putStringSet("installed", current).apply()
    }

    fun installed(): List<Pair<String, String>> =
        prefs.getStringSet("installed", emptySet()).orEmpty().mapNotNull { entry ->
            val packageId = entry.substringBefore('|', "")
            val name = entry.substringAfter('|', packageId)
            if (packageId.isBlank()) null else packageId to name
        }

    fun rememberDisabled(packageIds: Collection<String>) {
        val current = prefs.getStringSet("disabled", emptySet()).orEmpty().toMutableSet()
        current.addAll(packageIds)
        prefs.edit().putStringSet("disabled", current).apply()
    }

    fun disabled(): Set<String> = prefs.getStringSet("disabled", emptySet()).orEmpty()

    /**
     * The bike's “Verify apps over USB” value before PeloBreak turned it off; null when
     * this phone has never touched it, which is also what a finished Restore leaves.
     */
    var verifierBefore: String?
        get() = prefs.getString("verifierBefore", null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove("verifierBefore") else putString("verifierBefore", value)
            }.apply()
        }

    /**
     * Who answered Home before PeloBreak handed it to a launcher. Restore puts the bike
     * back there before the launcher is removed, because a bike whose only Home is being
     * uninstalled has nothing to start into.
     */
    var homeBefore: String?
        get() = prefs.getString("homeBefore", null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove("homeBefore") else putString("homeBefore", value)
            }.apply()
        }

    fun clearJournal() {
        prefs.edit().remove("installed").remove("disabled").apply()
    }

    /**
     * Undo switches Peloton's packages back on but leaves the apps where they are, so the
     * record of what this phone installed has to outlive it: that list is what Undo offers
     * to remove later.
     */
    fun forgetDisabled() {
        prefs.edit().remove("disabled").apply()
    }

    fun hasJournal(): Boolean = installed().isNotEmpty() || disabled().isNotEmpty()

    /**
     * When the bike was last switched into Wi-Fi mode over the cable. `adb tcpip` does
     * not survive a reboot, so this only says "this bike has needed the cable before".
     */
    var tcpipAt: Long
        get() = prefs.getLong("tcpipAt", 0L)
        set(value) {
            prefs.edit().putLong("tcpipAt", value).apply()
        }
}

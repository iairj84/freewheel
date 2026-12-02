package app.pelobreak.data

/**
 * What a health check found about one piece of a setup.
 *
 * `FIX` is the only state PeloBreak acts on by itself: it means the bike is in a state
 * this app knows how to put right, with a shell call it already makes elsewhere. `INFO`
 * is a fact worth reading that has no safe automatic answer — a bike that starts into
 * Peloton's own app, for instance, is not broken.
 */
enum class HealthState { OK, FIX, INFO }

data class HealthItem(
    val id: String,
    val title: String,
    val detail: String,
    val state: HealthState,
    // Catalogue ids, for the one item whose repair is a download rather than a shell
    // call: the install screen needs to know which apps it was asked about.
    val apps: List<String> = emptyList()
)

data class HealthReport(
    val model: String,
    val items: List<HealthItem>
) {
    val toFix: List<HealthItem> get() = items.filter { it.state == HealthState.FIX }
    val allWell: Boolean get() = toFix.isEmpty()
    val checked: Int get() = items.count { it.state != HealthState.INFO }
    val fine: Int get() = items.count { it.state == HealthState.OK }
}

package com.usmanini.briojot.domain.model

/**
 * Filter chips displayed on the Home screen.
 */
enum class HomeFilter(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    CHECKLISTS("Checklists"),
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas")
}

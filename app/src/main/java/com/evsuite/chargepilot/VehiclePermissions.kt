package com.evsuite.chargepilot

/**
 * The declared car permissions that a manifest entry alone does not grant.
 *
 * The Car service classifies `CAR_SPEED` (permission group `LOCATION`), `CAR_ENERGY`
 * (group `CAR_MONITORING`), and `CAR_ENGINE_DETAILED` (group `CAR_MONITORING`) as `dangerous`
 * or runtime-checked on the target head unit, so `CarPropertyManager` refuses those reads until
 * granted. On DBI68/SWI68, vendor TPMS properties `0x21401553..0x21401556` require
 * `CAR_ENGINE_DETAILED`. The refusal is invisible from the seat: EVHardware turns an unreadable
 * property into null, and a null speed is exactly what an unsupported firmware produces — the
 * trip controls stay disabled, the automatic monitor suspends itself and the USB diagnostic
 * export refuses, all reporting "speed unreadable" for a permission the driver was never asked for.
 *
 * The other three car permissions this app declares — `CAR_EXTERIOR_ENVIRONMENT` (`normal`),
 * `CAR_VENDOR_EXTENSION` and `CONTROL_CAR_CLIMATE` (both `signature|privileged`, held through
 * the platform signature) — are granted at install time and must not be requested here.
 *
 * The set is named rather than read back from the manifest: a permission added to the manifest
 * must not silently become one this app puts in front of the driver.
 */
object VehiclePermissions {

    const val CAR_SPEED = "android.car.permission.CAR_SPEED"
    const val CAR_ENERGY = "android.car.permission.CAR_ENERGY"
    const val CAR_ENGINE_DETAILED = "android.car.permission.CAR_ENGINE_DETAILED"

    /**
     * The car permissions this object asks for, and only those.
     *
     * `ACCESS_FINE_LOCATION` is not in this list and must never be: CP-043 declared it for route
     * planning, and it is requested from the screen that uses it. It shares the `LOCATION` group
     * with `CAR_SPEED`, so on API 28 a driver who granted speed may receive it without a prompt —
     * which is a reason to keep the two requests apart rather than a reason to merge them.
     */
    val RUNTIME = listOf(CAR_SPEED, CAR_ENERGY, CAR_ENGINE_DETAILED)

    /** The ones still to ask for, empty once the vehicle signals are reachable. */
    fun missing(isGranted: (String) -> Boolean): Array<String> =
        RUNTIME.filterNot(isGranted).toTypedArray()
}

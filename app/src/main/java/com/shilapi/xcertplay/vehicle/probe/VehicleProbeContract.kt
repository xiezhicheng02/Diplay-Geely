package com.shilapi.xcertplay.vehicle.probe

/**
 * Action that opens the vehicle scan page from library code.
 *
 * The probe service lives in this library while the page lives in the app module, so the
 * service launches it by action instead of referencing the app class directly.
 */
const val ACTION_VEHICLE_PROBE = "com.shilapi.xcertplay.action.VEHICLE_PROBE"

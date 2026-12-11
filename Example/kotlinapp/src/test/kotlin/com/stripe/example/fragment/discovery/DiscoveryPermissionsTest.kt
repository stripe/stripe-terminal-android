package com.stripe.example.fragment.discovery

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Test

class DiscoveryPermissionsTest {
    @Test
    fun bluetoothRequiresFineLocationThroughAndroid11() {
        for (sdkInt in listOf(26, 29, 30)) {
            assertEquals(
                listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
                DiscoveryFragment.requiredPermissions(DiscoveryMethod.BLUETOOTH_SCAN, sdkInt)
            )
        }
    }

    @Test
    fun bluetoothAllowsApproximateLocationFromAndroid12() {
        for (sdkInt in listOf(31, 35)) {
            assertEquals(
                listOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                ),
                DiscoveryFragment.requiredPermissions(DiscoveryMethod.BLUETOOTH_SCAN, sdkInt)
            )
        }
    }

    @Test
    fun otherDiscoveryMethodsOnlyRequireCoarseLocation() {
        for (method in DiscoveryMethod.entries.filterNot { it == DiscoveryMethod.BLUETOOTH_SCAN }) {
            for (sdkInt in listOf(26, 29, 30, 31, 35)) {
                assertEquals(
                    listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
                    DiscoveryFragment.requiredPermissions(method, sdkInt)
                )
            }
        }
    }
}

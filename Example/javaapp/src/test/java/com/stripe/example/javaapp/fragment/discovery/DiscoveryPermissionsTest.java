package com.stripe.example.javaapp.fragment.discovery;

import android.Manifest;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class DiscoveryPermissionsTest {
    @Test
    public void bluetoothRequiresFineLocationThroughAndroid11() {
        for (int sdkInt : new int[]{26, 29, 30}) {
            assertEquals(
                    Arrays.asList(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
                    DiscoveryFragment.requiredPermissions(DiscoveryMethod.BLUETOOTH_SCAN, sdkInt)
            );
        }
    }

    @Test
    public void bluetoothAllowsApproximateLocationFromAndroid12() {
        for (int sdkInt : new int[]{31, 35}) {
            assertEquals(
                    Arrays.asList(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT
                    ),
                    DiscoveryFragment.requiredPermissions(DiscoveryMethod.BLUETOOTH_SCAN, sdkInt)
            );
        }
    }

    @Test
    public void otherDiscoveryMethodsOnlyRequireCoarseLocation() {
        for (DiscoveryMethod method : DiscoveryMethod.values()) {
            if (method == DiscoveryMethod.BLUETOOTH_SCAN) {
                continue;
            }
            for (int sdkInt : new int[]{26, 29, 30, 31, 35}) {
                assertEquals(
                        Collections.singletonList(Manifest.permission.ACCESS_COARSE_LOCATION),
                        DiscoveryFragment.requiredPermissions(method, sdkInt)
                );
            }
        }
    }
}

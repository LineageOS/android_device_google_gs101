/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

class NowPlayingDisabler {
    private static final String TAG = "GoogleParts";
    private static final String NOW_PLAYING_PACKAGE =
            "com.google.android.apps.pixel.nowplaying";
    private static final String[] NOW_PLAYING_DEPENDENCIES = new String[]{
        "com.google.android.googlequicksearchbox",
        "com.google.android.gms",
        "com.android.vending"
    };

    private static boolean isInstalledAndEnabled(PackageManager pm, String pkgName) {
        try {
            PackageInfo info = pm.getPackageInfo(pkgName, 0);
            Log.d(TAG, "package " + pkgName + " installed, " +
                       "enabled = " + info.applicationInfo.enabled);
            return info.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d(TAG, "package " + pkgName + " is not installed");
            return false;
        }
    }

    private static boolean shouldDisable(PackageManager pm) {
        for (String dep : NOW_PLAYING_DEPENDENCIES) {
            if (!isInstalledAndEnabled(pm, dep)) {
                // Disable if any of the dependencies are missing or disabled
                return true;
            }
        }
        return false;
    }

    public static void enableOrDisableNowPlaying(Context context) {
        PackageManager pm = context.getPackageManager();
        try {
            int state = pm.getApplicationEnabledSetting(NOW_PLAYING_PACKAGE);
            if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER) {
                Log.d(TAG, "package " + NOW_PLAYING_PACKAGE + " is disabled by the user");
                return;
            }
            int flag = shouldDisable(pm)
                ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            pm.setApplicationEnabledSetting(NOW_PLAYING_PACKAGE, flag, 0);
        } catch (IllegalArgumentException e) {
            Log.d(TAG, "package " + NOW_PLAYING_PACKAGE + " is not present");
        }
    }
}

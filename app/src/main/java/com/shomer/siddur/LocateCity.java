package com.shomer.siddur;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/**
 * One-shot coarse location: snap to the nearest city in {@link Cities#ALL}.
 * The chosen city is stored like any other city pick and is not requested again at launch.
 */
final class LocateCity {
    static final int NO_PERMISSION_REQUEST = -1;
    static final long TIMEOUT_MS = 8000L;
    private static final long MAX_CACHED_AGE_NS = 5L * 60L * 1000000000L;

    interface Callback {
        void found(Cities.City city);
        void failed(String key);
    }

    private final Activity activity;
    private final Callback callback;
    private final int permissionRequestCode;
    private boolean waitingForPermission;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private LocationManager lm;
    private LocationListener listener;
    private boolean finished;

    LocateCity(Activity activity, int permissionRequestCode, Callback callback) {
        this.activity = activity;
        this.callback = callback;
        this.permissionRequestCode = permissionRequestCode;
    }

    static boolean granted(Activity a) {
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        return a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Starts the lookup, or requests the permission first. */
    void start() {
        if (Build.VERSION.SDK_INT >= 23 && !granted(this.activity)) {
            if (this.permissionRequestCode == NO_PERMISSION_REQUEST) {
                doneFail("placeDenied");
                return;
            }
            this.waitingForPermission = true;
            this.activity.requestPermissions(new String[] {Manifest.permission.ACCESS_COARSE_LOCATION}, this.permissionRequestCode);
            return;
        }
        look();
    }

    void onPermission(int requestCode, int[] grantResults) {
        if (this.finished || !this.waitingForPermission || requestCode != this.permissionRequestCode) {
            return;
        }
        this.waitingForPermission = false;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            look();
        } else {
            doneFail("placeDenied");
        }
    }

    void cancel() {
        stop();
        this.finished = true;
    }

    private void look() {
        if (this.finished) {
            return;
        }
        try {
            this.lm = (LocationManager) this.activity.getSystemService(Activity.LOCATION_SERVICE);
            Location last = lastKnown();
            if (last != null) {
                doneFound(last);
                return;
            }
            if (this.lm == null) {
                doneFail("noPlace");
                return;
            }
            this.listener = new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    if (hasUsableCoordinates(location)) {
                        doneFound(location);
                    }
                }

                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {
                }

                @Override
                public void onProviderEnabled(String provider) {
                }

                @Override
                public void onProviderDisabled(String provider) {
                }
            };
            boolean asked = false;
            for (String p : new String[] {LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
                try {
                    if (this.lm.isProviderEnabled(p)) {
                        this.lm.requestSingleUpdate(p, this.listener, Looper.getMainLooper());
                        asked = true;
                    }
                } catch (SecurityException | IllegalArgumentException ignored) {
                }
            }
            if (!asked) {
                doneFail("noPlace");
                return;
            }
            this.handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    doneFail("noPlace");
                }
            }, TIMEOUT_MS);
        } catch (SecurityException e) {
            doneFail("placeDenied");
        } catch (RuntimeException e) {
            doneFail("noPlace");
        }
    }

    private Location lastKnown() {
        if (this.lm == null) {
            return null;
        }
        Location best = null;
        long now = SystemClock.elapsedRealtimeNanos();
        for (String p : new String[] {LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location loc = this.lm.getLastKnownLocation(p);
                if (!hasUsableCoordinates(loc)) {
                    continue;
                }
                long fixTime = loc.getElapsedRealtimeNanos();
                if (fixTime > 0 && fixTime <= now && now - fixTime <= MAX_CACHED_AGE_NS
                        && (best == null || fixTime > best.getElapsedRealtimeNanos())) {
                    best = loc;
                }
            } catch (SecurityException | IllegalArgumentException ignored) {
                }
        }
        return best;
    }

    // Bounds reject NaN and infinities too, while allowing real zero coordinates.
    private static boolean hasUsableCoordinates(Location loc) {
        return loc != null && loc.getLatitude() >= -90 && loc.getLatitude() <= 90
                && loc.getLongitude() >= -180 && loc.getLongitude() <= 180;
    }

    private void doneFound(Location loc) {
        if (this.finished) {
            return;
        }
        stop();
        this.finished = true;
        this.callback.found(Cities.nearest(loc.getLatitude(), loc.getLongitude()));
    }

    private void doneFail(String key) {
        if (this.finished) {
            return;
        }
        stop();
        this.finished = true;
        this.callback.failed(key);
    }

    private void stop() {
        this.handler.removeCallbacksAndMessages(null);
        if (this.lm != null && this.listener != null) {
            try {
                this.lm.removeUpdates(this.listener);
            } catch (RuntimeException ignored) {
            }
        }
        this.listener = null;
    }
}

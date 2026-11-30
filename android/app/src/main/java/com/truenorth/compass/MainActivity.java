package com.truenorth.compass;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.GnssStatus;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

/**
 * TRUE/NORTH — native shell.
 * Reads the rotation-vector / magnetometer / barometer sensors and GNSS
 * (location + per-satellite status), and streams them to the UI in assets/index.html.
 */
public class MainActivity extends Activity implements SensorEventListener, LocationListener {

    private static final int REQ_LOC = 42;

    private WebView web;
    private SensorManager sm;
    private LocationManager lm;
    private final Handler ui = new Handler(Looper.getMainLooper());

    private Sensor rotSensor, accSensor, magSensor, presSensor;
    private final float[] grav = new float[3];
    private final float[] geo = new float[3];
    private boolean haveGrav, haveGeo;
    private final float[] R = new float[9];
    private final float[] Rr = new float[9];
    private final float[] ori = new float[3];
    private final float[] rv = new float[4];

    private boolean pageReady = false;
    private boolean upright = false;
    private int magAccuracy = -1;
    private float fieldUT = 0f;
    private long lastHeadingPush = 0, lastPressurePush = 0, lastGpsFix = 0;
    private boolean locationStarted = false;

    private GnssStatus.Callback gnssCb;

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private AudioManager am;
    private AudioFocusRequest focusReq;
    private static final AudioAttributes NAV_AUDIO = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = getWindow();
        w.setStatusBarColor(Color.rgb(7, 9, 11));
        w.setNavigationBarColor(Color.rgb(7, 9, 11));

        sm = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        accSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        presSensor = sm.getDefaultSensor(Sensor.TYPE_PRESSURE);

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(7, 9, 11));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setDatabaseEnabled(true);
        s.setTextZoom(100);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                pageReady = true;
                pushPermission();
                pushSensors();
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 24) {
            gnssCb = new GnssStatus.Callback() {
                @Override
                public void onSatelliteStatusChanged(GnssStatus st) { pushSats(st); }
            };
        }
        if (!hasLocPerm()) askLocPerm();
        initTts();
    }

    // ---------- voice guidance ----------
    private void initTts() {
        am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) return;
            int r = tts.setLanguage(Locale.getDefault());
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale.US);
            tts.setAudioAttributes(NAV_AUDIO);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { }
                @Override public void onDone(String id) { releaseFocus(); }
                @Override public void onError(String id) { releaseFocus(); }
            });
            ttsReady = true;
        });
    }

    private void speakNow(String text) {
        if (!ttsReady || text == null || text.isEmpty()) return;
        // Duck music/podcasts while speaking.
        if (Build.VERSION.SDK_INT >= 26) {
            focusReq = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(NAV_AUDIO).build();
            am.requestAudioFocus(focusReq);
        } else {
            am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
        }
        Bundle p = new Bundle();
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, p, "tn" + System.nanoTime());
    }

    private void releaseFocus() {
        if (am == null) return;
        if (Build.VERSION.SDK_INT >= 26) { if (focusReq != null) am.abandonAudioFocusRequest(focusReq); }
        else am.abandonAudioFocus(null);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    // ---------- lifecycle ----------
    @Override
    protected void onResume() {
        super.onResume();
        if (rotSensor != null) sm.registerListener(this, rotSensor, SensorManager.SENSOR_DELAY_GAME);
        else if (accSensor != null) sm.registerListener(this, accSensor, SensorManager.SENSOR_DELAY_GAME);
        if (magSensor != null) sm.registerListener(this, magSensor, SensorManager.SENSOR_DELAY_GAME);
        if (presSensor != null) sm.registerListener(this, presSensor, SensorManager.SENSOR_DELAY_NORMAL);
        startLocation();
        js("window.N&&N.resume&&N.resume()");
    }

    @Override
    protected void onPause() {
        super.onPause();
        sm.unregisterListener(this);
        stopLocation();
    }

    @Override
    public void onBackPressed() {
        if (!pageReady) { super.onBackPressed(); return; }
        web.evaluateJavascript("window.N&&N.back?N.back():false", v -> {
            if (!"true".equals(v)) finish();
        });
    }

    // ---------- permissions ----------
    private boolean hasLocPerm() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void askLocPerm() {
        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOC);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (code == REQ_LOC) { startLocation(); pushPermission(); }
    }

    private void pushPermission() {
        boolean fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean enabled = lm != null && lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        js("window.N&&N.perm(" + hasLocPerm() + "," + fine + "," + enabled + ")");
    }

    private void pushSensors() {
        js("window.N&&N.sensors({rot:" + (rotSensor != null) + ",mag:" + (magSensor != null)
                + ",baro:" + (presSensor != null) + ",gnss:" + (Build.VERSION.SDK_INT >= 24) + "})");
    }

    // ---------- location ----------
    private void startLocation() {
        if (locationStarted || !hasLocPerm() || lm == null) return;
        try {
            if (lm.getAllProviders().contains(LocationManager.GPS_PROVIDER))
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this, Looper.getMainLooper());
            if (lm.getAllProviders().contains(LocationManager.NETWORK_PROVIDER))
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000, 0, this, Looper.getMainLooper());
            if (gnssCb != null) lm.registerGnssStatusCallback(gnssCb, ui);
            Location best = null;
            for (String pr : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(pr);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
            if (best != null) pushLocation(best, true);
            locationStarted = true;
        } catch (SecurityException ignored) { }
    }

    private void stopLocation() {
        if (!locationStarted) return;
        try {
            lm.removeUpdates(this);
            if (gnssCb != null) lm.unregisterGnssStatusCallback(gnssCb);
        } catch (Exception ignored) { }
        locationStarted = false;
    }

    @Override
    public void onLocationChanged(Location l) {
        boolean gps = LocationManager.GPS_PROVIDER.equals(l.getProvider());
        if (gps) lastGpsFix = System.currentTimeMillis();
        else if (System.currentTimeMillis() - lastGpsFix < 15000) return; // prefer GPS when fresh
        pushLocation(l, false);
    }

    private void pushLocation(Location l, boolean stale) {
        float decl = new GeomagneticField((float) l.getLatitude(), (float) l.getLongitude(),
                (float) (l.hasAltitude() ? l.getAltitude() : 0), System.currentTimeMillis()).getDeclination();
        StringBuilder sb = new StringBuilder("{");
        sb.append("lat:").append(l.getLatitude()).append(",lon:").append(l.getLongitude());
        sb.append(",acc:").append(l.hasAccuracy() ? l.getAccuracy() : -1);
        sb.append(",alt:").append(l.hasAltitude() ? String.valueOf(l.getAltitude()) : "null");
        sb.append(",spd:").append(l.hasSpeed() ? String.valueOf(l.getSpeed()) : "null");
        sb.append(",crs:").append(l.hasBearing() ? String.valueOf(l.getBearing()) : "null");
        if (Build.VERSION.SDK_INT >= 26 && l.hasVerticalAccuracy())
            sb.append(",vacc:").append(l.getVerticalAccuracyMeters());
        sb.append(",t:").append(l.getTime());
        sb.append(",src:'").append(l.getProvider()).append("'");
        sb.append(",stale:").append(stale);
        sb.append(",decl:").append(decl).append("}");
        js("window.N&&N.loc(" + sb + ")");
    }

    @Override public void onStatusChanged(String p, int s, Bundle e) { }
    @Override public void onProviderEnabled(String p) { pushPermission(); }
    @Override public void onProviderDisabled(String p) { pushPermission(); }

    private void pushSats(GnssStatus st) {
        if (Build.VERSION.SDK_INT < 24) return;
        StringBuilder sb = new StringBuilder("[");
        int n = st.getSatelliteCount();
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(',');
            sb.append('[').append(st.getConstellationType(i)).append(',')
              .append(st.getSvid(i)).append(',')
              .append(String.format(Locale.US, "%.1f", st.getCn0DbHz(i))).append(',')
              .append(String.format(Locale.US, "%.1f", st.getAzimuthDegrees(i))).append(',')
              .append(String.format(Locale.US, "%.1f", st.getElevationDegrees(i))).append(',')
              .append(st.usedInFix(i) ? 1 : 0).append(']');
        }
        sb.append(']');
        js("window.N&&N.sats(" + sb + ")");
    }

    // ---------- sensors ----------
    @Override
    public void onSensorChanged(SensorEvent e) {
        int t = e.sensor.getType();
        if (t == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(e.values, 0, geo, 0, 3);
            haveGeo = true;
            fieldUT = (float) Math.sqrt(geo[0] * geo[0] + geo[1] * geo[1] + geo[2] * geo[2]);
            magAccuracy = e.accuracy;
            if (rotSensor != null) return;
        } else if (t == Sensor.TYPE_ACCELEROMETER) {
            for (int i = 0; i < 3; i++) grav[i] = 0.85f * grav[i] + 0.15f * e.values[i];
            haveGrav = true;
        } else if (t == Sensor.TYPE_PRESSURE) {
            long now = System.currentTimeMillis();
            if (now - lastPressurePush > 1000) {
                lastPressurePush = now;
                js("window.N&&N.pres(" + e.values[0] + ")");
            }
            return;
        }

        if (t == Sensor.TYPE_ROTATION_VECTOR) {
            System.arraycopy(e.values, 0, rv, 0, Math.min(4, e.values.length));
            SensorManager.getRotationMatrixFromVector(R, rv);
        } else {
            if (!haveGrav || !haveGeo) return;
            if (!SensorManager.getRotationMatrix(R, null, grav, geo)) return;
        }

        long now = System.currentTimeMillis();
        if (now - lastHeadingPush < 33) return; // ~30 Hz
        lastHeadingPush = now;

        SensorManager.getOrientation(R, ori);
        // Tilt in W3C DeviceOrientation convention: pitch > 0 = top edge up, roll > 0 = right edge down.
        double pitch = Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, R[7]))));
        double roll = Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, -R[6]))));
        // Hysteresis: switch to "upright" (camera-style) heading when the phone is held vertically.
        double tilt = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, R[8]))));
        if (!upright && tilt > 60) upright = true;
        else if (upright && tilt < 45) upright = false;
        double az;
        if (upright) {
            SensorManager.remapCoordinateSystem(R, SensorManager.AXIS_X, SensorManager.AXIS_Z, Rr);
            float[] o2 = new float[3];
            SensorManager.getOrientation(Rr, o2);
            az = Math.toDegrees(o2[0]);
        } else {
            az = Math.toDegrees(ori[0]);
        }
        az = (az + 360) % 360;
        js(String.format(Locale.US, "window.N&&N.h(%.2f,%.1f,%.1f,%d,%.1f,%b)",
                az, pitch, roll, magAccuracy, fieldUT, upright));
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) {
        if (s.getType() == Sensor.TYPE_MAGNETIC_FIELD) magAccuracy = a;
    }

    // ---------- bridge ----------
    private void js(final String code) {
        if (!pageReady) return;
        ui.post(() -> web.evaluateJavascript(code, null));
    }

    class Bridge {
        @JavascriptInterface public boolean isNative() { return true; }

        @JavascriptInterface public boolean canSpeak() { return ttsReady; }

        @JavascriptInterface public String appVersion() {
            try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
            catch (Exception e) { return ""; }
        }

        @JavascriptInterface public void openUrl(final String url) {
            ui.post(() -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void speak(final String text) { ui.post(() -> speakNow(text)); }

        @JavascriptInterface public void stopSpeaking() { ui.post(() -> { if (tts != null) tts.stop(); releaseFocus(); }); }

        @JavascriptInterface public void requestPermission() {
            ui.post(() -> { if (hasLocPerm()) pushPermission(); else askLocPerm(); });
        }

        @JavascriptInterface public void openLocationSettings() {
            ui.post(() -> startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)));
        }

        @JavascriptInterface public void share(final String text) {
            ui.post(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(i, "Share location"));
            });
        }

        @JavascriptInterface public void openMap(final double lat, final double lon, final String label) {
            ui.post(() -> {
                String q = lat + "," + lon + "(" + Uri.encode(label == null ? "Point" : label) + ")";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + lat + "," + lon + "?q=" + q));
                try { startActivity(i); } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void copy(final String text) {
            ui.post(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("location", text));
            });
        }

        @JavascriptInterface public void keepScreenOn(final boolean on) {
            ui.post(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }

        @SuppressWarnings("deprecation")
        @JavascriptInterface public void vibrate(final int ms) {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) v.vibrate(ms);
        }
    }
}

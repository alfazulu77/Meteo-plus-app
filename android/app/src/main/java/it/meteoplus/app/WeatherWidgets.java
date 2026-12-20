package it.meteoplus.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.SystemClock;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Motore dei widget di Meteo+.
 * I dati arrivano dall'app (WidgetBridge) oppure vengono scaricati da Open-Meteo
 * quando sono più vecchi di 25 minuti (aggiornamento automatico ogni 30 minuti).
 */
public final class WeatherWidgets {

    static final int SMALL = 0, MEDIUM = 1, LARGE = 2, TINY = 3;
    private static final String PREFS = "meteo_widget";
    private static final long STALE_MS = 25 * 60 * 1000L;

    private static final int[] HT = {R.id.h0_t, R.id.h1_t, R.id.h2_t, R.id.h3_t, R.id.h4_t};
    private static final int[] HI = {R.id.h0_i, R.id.h1_i, R.id.h2_i, R.id.h3_i, R.id.h4_i};
    private static final int[] HV = {R.id.h0_v, R.id.h1_v, R.id.h2_v, R.id.h3_v, R.id.h4_v};
    private static final int[] DN = {R.id.d0_n, R.id.d1_n, R.id.d2_n, R.id.d3_n};
    private static final int[] DI = {R.id.d0_i, R.id.d1_i, R.id.d2_i, R.id.d3_i};
    private static final int[] DL = {R.id.d0_lo, R.id.d1_lo, R.id.d2_lo, R.id.d3_lo};
    private static final int[] DH = {R.id.d0_hi, R.id.d1_hi, R.id.d2_hi, R.id.d3_hi};

    private static final int[] FR = {R.id.fr0, R.id.fr1, R.id.fr2, R.id.fr3, R.id.fr4, R.id.fr5,
            R.id.fr6, R.id.fr7, R.id.fr8, R.id.fr9, R.id.fr10, R.id.fr11};

    private WeatherWidgets() {}

    /* ------------------------------------------------------------------ */
    /*  Animazione                                                         */
    /* ------------------------------------------------------------------ */

    /** Avvia l'animazione per la durata scelta nelle impostazioni (0 = sempre). */
    static void startAnim(Context ctx) {
        Context c = ctx.getApplicationContext();
        SharedPreferences sp = prefs(c);
        if (!sp.getBoolean("wfx", true)) return;
        int dur = sp.getInt("wfxDur", 10);
        long until = dur <= 0 ? Long.MAX_VALUE : System.currentTimeMillis() + dur * 1000L;
        sp.edit().putLong("animUntil", until).commit();

        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(c, 77, new Intent(c, WidgetAnimStop.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        if (am == null) return;
        am.cancel(pi);
        if (dur <= 0) return;
        long at = SystemClock.elapsedRealtime() + dur * 1000L + 300;
        try {
            boolean exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms();
            if (exact) am.setExact(AlarmManager.ELAPSED_REALTIME, at, pi);
            else am.set(AlarmManager.ELAPSED_REALTIME, at, pi);
        } catch (SecurityException se) {
            am.set(AlarmManager.ELAPSED_REALTIME, at, pi);
        }
    }

    private static boolean animActive(SharedPreferences sp) {
        return sp.getBoolean("wfx", true) && System.currentTimeMillis() < sp.getLong("animUntil", 0L);
    }

    /** Tipo di animazione in base al codice meteo. */
    static String fxType(int code, boolean day) {
        if (code <= 1) return day ? "sun" : "stars";
        if (code == 2) return day ? "clouds" : "stars";
        if (code == 3) return "clouds";
        if (code <= 48) return "fog";
        if (code <= 57) return "drizzle";
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return "snow";
        if (code >= 95) return "storm";
        return "rain";
    }

    private static int fxInterval(String t) {
        switch (t) {
            case "rain": return 80;
            case "storm": return 85;
            case "drizzle": return 110;
            case "sun": return 160;
            case "snow": return 200;
            default: return 220;
        }
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Chiamato dai widget: disegna subito con i dati salvati, poi aggiorna da internet se servono. */
    static void onUpdate(AppWidgetProvider provider, Context ctx, AppWidgetManager m, int[] ids, int kind) {
        final Context c = ctx.getApplicationContext();
        startAnim(c);
        render(c, m, ids, kind);
        final BroadcastReceiver.PendingResult pr = provider.goAsync();
        new Thread(() -> {
            try {
                if (fetchIfStale(c)) renderAll(c);
            } catch (Throwable ignored) {
            } finally {
                pr.finish();
            }
        }).start();
    }

    /** Ridisegna tutti i widget presenti sulla home. */
    static void renderAll(Context ctx) {
        Context c = ctx.getApplicationContext();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        render(c, m, m.getAppWidgetIds(new ComponentName(c, WidgetSmall.class)), SMALL);
        render(c, m, m.getAppWidgetIds(new ComponentName(c, WidgetMedium.class)), MEDIUM);
        render(c, m, m.getAppWidgetIds(new ComponentName(c, WidgetLarge.class)), LARGE);
        render(c, m, m.getAppWidgetIds(new ComponentName(c, WidgetTiny.class)), TINY);
    }

    /* ------------------------------------------------------------------ */
    /*  Download                                                           */
    /* ------------------------------------------------------------------ */

    static synchronized boolean fetchIfStale(Context c) {
        SharedPreferences sp = prefs(c);
        if (!sp.contains("lat")) return false;
        if (System.currentTimeMillis() - sp.getLong("ts", 0L) < STALE_MS) return false;

        double lat = parse(sp.getString("lat", "0"));
        double lon = parse(sp.getString("lon", "0"));
        String name = sp.getString("name", "");
        SharedPreferences.Editor e = sp.edit();

        // Se nell'app è scelta "La mia posizione", prova l'ultima posizione nota del telefono
        if (sp.getBoolean("gps", false)) {
            Location l = lastLocation(c);
            if (l != null) {
                float[] dist = new float[1];
                Location.distanceBetween(lat, lon, l.getLatitude(), l.getLongitude(), dist);
                double nLat = round4(l.getLatitude()), nLon = round4(l.getLongitude());
                if (dist[0] > 3000) {
                    String n = placeName(c, nLat, nLon);
                    if (n != null) name = n;
                }
                lat = nLat;
                lon = nLon;
                e.putString("lat", String.valueOf(lat));
                e.putString("lon", String.valueOf(lon));
                e.putString("name", name);
            }
        }

        String model = sp.getString("model", "best_match");
        try {
            String json;
            try {
                json = normalize(httpGet(forecastUrl(lat, lon, model)), model);
                if (Double.isNaN(new JSONObject(json).getJSONObject("current").optDouble("temperature_2m"))) throw new Exception("dati incompleti");
            } catch (Exception first) {
                if ("best_match".equals(model)) throw first;
                json = httpGet(forecastUrl(lat, lon, "best_match")); // fornitore non disponibile: uso Automatico
            }
            new JSONObject(json).getJSONObject("current"); // controllo validità
            e.putString("data", json);
            e.putLong("ts", System.currentTimeMillis());
            e.apply();
            return true;
        } catch (Exception ex) {
            e.apply();
            return false;
        }
    }

    /** Toglie l'eventuale suffisso del modello dai nomi dei campi (es. temperature_2m_ecmwf_ifs025). */
    private static String normalize(String json, String model) throws Exception {
        if (model == null || "best_match".equals(model)) return json;
        JSONObject w = new JSONObject(json);
        String suf = "_" + model;
        for (String sec : new String[]{"current", "hourly", "daily"}) {
            JSONObject o = w.optJSONObject(sec);
            if (o == null) continue;
            java.util.List<String> keys = new java.util.ArrayList<>();
            java.util.Iterator<String> it = o.keys();
            while (it.hasNext()) keys.add(it.next());
            for (String k : keys) {
                if (k.endsWith(suf)) {
                    String b = k.substring(0, k.length() - suf.length());
                    if (!o.has(b)) o.put(b, o.get(k));
                }
            }
        }
        return w.toString();
    }

    private static String forecastUrl(double lat, double lon, String model) {
        String m = model == null || "best_match".equals(model) ? "" : "&models=" + model;
        return String.format(Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                        + "&current=temperature_2m,apparent_temperature,is_day,weather_code"
                        + "&hourly=temperature_2m,weather_code,is_day"
                        + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                        + "&timezone=auto&forecast_days=6", lat, lon) + m;
    }

    private static String httpGet(String u) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(u).openConnection();
        con.setConnectTimeout(7000);
        con.setReadTimeout(7000);
        con.setRequestProperty("User-Agent", "MeteoPlus-Android");
        try {
            if (con.getResponseCode() != 200) throw new Exception("HTTP " + con.getResponseCode());
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            return sb.toString();
        } finally {
            con.disconnect();
        }
    }

    private static Location lastLocation(Context c) {
        boolean ok = c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!ok) return null;
        try {
            LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return null;
            Location best = null;
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
            if (best != null && System.currentTimeMillis() - best.getTime() > 6 * 3600 * 1000L) return null;
            return best;
        } catch (SecurityException se) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static String placeName(Context c, double lat, double lon) {
        try {
            if (!Geocoder.isPresent()) return null;
            List<Address> a = new Geocoder(c, Locale.ITALIAN).getFromLocation(lat, lon, 1);
            if (a == null || a.isEmpty()) return null;
            Address ad = a.get(0);
            if (ad.getLocality() != null) return ad.getLocality();
            if (ad.getSubAdminArea() != null) return ad.getSubAdminArea();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Disegno                                                            */
    /* ------------------------------------------------------------------ */

    static void render(Context c, AppWidgetManager m, int[] ids, int kind) {
        if (ids == null || ids.length == 0) return;
        SharedPreferences sp = prefs(c);
        boolean anim = animActive(sp) && sp.getString("data", null) != null;
        int layout;
        if (kind == TINY) layout = anim ? R.layout.widget_tiny_anim : R.layout.widget_tiny;
        else if (kind == SMALL) layout = anim ? R.layout.widget_small_anim : R.layout.widget_small;
        else if (kind == MEDIUM) layout = anim ? R.layout.widget_medium_anim : R.layout.widget_medium;
        else layout = anim ? R.layout.widget_large_anim : R.layout.widget_large;
        RemoteViews v = new RemoteViews(c.getPackageName(), layout);

        Intent open = new Intent(c, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 100 + kind, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));

        boolean f = "f".equals(sp.getString("t", "c"));
        boolean dyn = sp.getBoolean("dyn", true);
        String wbg = sp.getString("wbg", "meteo");

        try {
            String data = sp.getString("data", null);
            if (data == null) throw new Exception("nessun dato");
            JSONObject w = new JSONObject(data);
            JSONObject cur = w.getJSONObject("current");
            JSONObject daily = w.getJSONObject("daily");
            int code = cur.getInt("weather_code");
            boolean day = cur.optInt("is_day", 1) == 1;
            double t = cur.getDouble("temperature_2m"); // senza temperatura attuale non disegno

            String name = sp.getString("name", "");
            if (name.isEmpty()) name = "La mia posizione";
            if (sp.getBoolean("gps", false)) name = "📍 " + name;

            v.setInt(R.id.w_root, "setBackgroundResource", background(code, day, dyn, wbg));
            if (anim) {
                String type = fxType(code, day);
                v.setInt(R.id.w_anim, "setFlipInterval", fxInterval(type));
                for (int k = 0; k < FR.length; k++) {
                    int res = c.getResources().getIdentifier("wfx_" + type + "_" + k, "drawable", c.getPackageName());
                    if (res != 0) v.setImageViewResource(FR[k], res);
                }
            }
            if (kind != TINY) v.setTextViewText(R.id.w_city, name);
            v.setTextViewText(R.id.w_icon, icon(code, day));
            v.setTextViewText(R.id.w_temp, temp(t, f));

            if (kind == MEDIUM || kind == LARGE) {
                v.setTextViewText(R.id.w_desc, desc(code));
                v.setTextViewText(R.id.w_hl, "Max " + temp(daily.getJSONArray("temperature_2m_max").optDouble(0), f)
                        + "  Min " + temp(daily.getJSONArray("temperature_2m_min").optDouble(0), f));

                JSONObject h = w.getJSONObject("hourly");
                JSONArray hTime = h.getJSONArray("time");
                JSONArray hTemp = h.getJSONArray("temperature_2m");
                JSONArray hCode = h.getJSONArray("weather_code");
                JSONArray hDay = h.optJSONArray("is_day");
                String nowH = cur.getString("time").substring(0, 13) + ":00";
                int idx = 0;
                for (int k = 0; k < hTime.length(); k++) {
                    if (nowH.equals(hTime.getString(k))) { idx = k; break; }
                }
                for (int k = 0; k < HT.length; k++) {
                    int j = Math.min(idx + k, hTime.length() - 1);
                    boolean d = hDay == null || hDay.optInt(j, 1) == 1;
                    v.setTextViewText(HT[k], k == 0 ? "Ora" : hTime.getString(j).substring(11, 13));
                    v.setTextViewText(HI[k], icon(hCode.optInt(j, -1), d));
                    v.setTextViewText(HV[k], temp(k == 0 ? t : hTemp.optDouble(j), f));
                }
            }

            if (kind == LARGE) {
                JSONArray dTime = daily.getJSONArray("time");
                JSONArray dCode = daily.getJSONArray("weather_code");
                JSONArray dMax = daily.getJSONArray("temperature_2m_max");
                JSONArray dMin = daily.getJSONArray("temperature_2m_min");
                SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                SimpleDateFormat out = new SimpleDateFormat("EEEE", Locale.ITALIAN);
                for (int k = 0; k < DN.length; k++) {
                    int j = Math.min(k, dTime.length() - 1);
                    String dn = "Oggi";
                    if (k > 0) {
                        Date dt = in.parse(dTime.getString(j));
                        dn = dt == null ? "" : cap(out.format(dt));
                    }
                    v.setTextViewText(DN[k], dn);
                    boolean has = !Double.isNaN(dMax.optDouble(j));
                    v.setTextViewText(DI[k], has ? icon(dCode.optInt(j, -1), true) : "");
                    v.setTextViewText(DL[k], has ? temp(dMin.optDouble(j), f) : "");
                    v.setTextViewText(DH[k], has ? temp(dMax.optDouble(j), f) : "–");
                }
            }
        } catch (Exception e) {
            v.setInt(R.id.w_root, "setBackgroundResource", "trasparente".equals(wbg) ? R.drawable.wbg_transparent
                    : "semi".equals(wbg) ? R.drawable.wbg_semi : dyn ? R.drawable.wbg_clear_day : R.drawable.wbg_dark);
            if (kind != TINY) v.setTextViewText(R.id.w_city, "Meteo+");
            v.setTextViewText(R.id.w_icon, "🌤️");
            v.setTextViewText(R.id.w_temp, "--°");
            if (kind == MEDIUM || kind == LARGE) {
                v.setTextViewText(R.id.w_desc, "Apri l'app per caricare il meteo");
                v.setTextViewText(R.id.w_hl, "");
            }
        }
        m.updateAppWidget(ids, v);
    }

    /* ------------------------------------------------------------------ */
    /*  Utilità                                                            */
    /* ------------------------------------------------------------------ */

    private static String temp(double c, boolean f) {
        if (Double.isNaN(c)) return "--°";
        return Math.round(f ? c * 9.0 / 5.0 + 32.0 : c) + "°";
    }

    private static String cap(String s) {
        return s == null || s.isEmpty() ? "" : s.substring(0, 1).toUpperCase(Locale.ITALIAN) + s.substring(1);
    }

    private static double parse(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
    }

    private static double round4(double d) {
        return Math.round(d * 10000.0) / 10000.0;
    }

    static int background(int code, boolean day, boolean dyn, String wbg) {
        if ("trasparente".equals(wbg)) return R.drawable.wbg_transparent;
        if ("semi".equals(wbg)) return R.drawable.wbg_semi;
        if (!dyn) return R.drawable.wbg_dark;
        if (code <= 1) return day ? R.drawable.wbg_clear_day : R.drawable.wbg_clear_night;
        if (code <= 3) return day ? R.drawable.wbg_cloud_day : R.drawable.wbg_cloud_night;
        if (code <= 48) return R.drawable.wbg_fog;
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return R.drawable.wbg_snow;
        if (code >= 95) return R.drawable.wbg_storm;
        return R.drawable.wbg_rain;
    }

    static String icon(int c, boolean day) {
        switch (c) {
            case 0: return day ? "☀️" : "🌙";
            case 1: return day ? "🌤️" : "🌙";
            case 2: return day ? "⛅" : "☁️";
            case 3: return "☁️";
            case 45: case 48: return "🌫️";
            case 51: case 53: case 61: case 80: return day ? "🌦️" : "🌧️";
            case 55: case 56: case 57: case 63: case 65: case 66: case 67: case 81: return "🌧️";
            case 71: case 73: case 77: case 85: return "🌨️";
            case 75: case 86: return "❄️";
            case 82: case 95: case 96: case 99: return "⛈️";
            default: return "🌡️";
        }
    }

    static String desc(int c) {
        switch (c) {
            case 0: return "Sereno";
            case 1: return "Poco nuvoloso";
            case 2: return "Parzialmente nuvoloso";
            case 3: return "Coperto";
            case 45: return "Nebbia";
            case 48: return "Nebbia con brina";
            case 51: return "Pioviggine leggera";
            case 53: return "Pioviggine";
            case 55: return "Pioviggine intensa";
            case 56: case 57: return "Pioviggine gelata";
            case 61: return "Pioggia debole";
            case 63: return "Pioggia";
            case 65: return "Pioggia forte";
            case 66: case 67: return "Pioggia gelata";
            case 71: return "Neve debole";
            case 73: return "Neve";
            case 75: return "Neve forte";
            case 77: return "Granelli di neve";
            case 80: return "Rovesci deboli";
            case 81: return "Rovesci";
            case 82: return "Rovesci violenti";
            case 85: return "Rovesci di neve";
            case 86: return "Forti rovesci di neve";
            case 95: return "Temporale";
            case 96: case 99: return "Temporale con grandine";
            default: return "—";
        }
    }
}

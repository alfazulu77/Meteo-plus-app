package it.meteoplus.app;

import android.content.SharedPreferences;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Ponte tra l'app (index.html) e i widget:
 * l'app comunica località, unità e ultimi dati meteo, i widget si ridisegnano subito.
 */
@CapacitorPlugin(name = "WidgetBridge")
public class WidgetBridge extends Plugin {

    @PluginMethod
    public void sync(PluginCall call) {
        Double lat = call.getDouble("lat");
        Double lon = call.getDouble("lon");
        if (lat == null || lon == null) {
            call.reject("Coordinate mancanti");
            return;
        }
        SharedPreferences.Editor e = WeatherWidgets.prefs(getContext()).edit();
        e.putString("lat", String.valueOf(lat));
        e.putString("lon", String.valueOf(lon));
        e.putString("name", call.getString("name", ""));
        e.putBoolean("gps", Boolean.TRUE.equals(call.getBoolean("gps", false)));
        e.putString("t", call.getString("t", "c"));
        e.putString("w", call.getString("w", "kmh"));
        e.putBoolean("dyn", Boolean.TRUE.equals(call.getBoolean("dyn", true)));
        e.putString("model", call.getString("model", "best_match"));
        e.putString("wbg", call.getString("wbg", "meteo"));
        e.putBoolean("wfx", Boolean.TRUE.equals(call.getBoolean("wfx", true)));
        Integer dur = call.getInt("wfxDur", 10);
        e.putInt("wfxDur", dur == null ? 10 : dur);

        String data = call.getString("data", "");
        if (data != null && !data.isEmpty()) {
            Double ts = call.getDouble("ts");
            e.putString("data", data);
            e.putLong("ts", ts != null && ts > 0 ? ts.longValue() : System.currentTimeMillis());
        }
        e.commit();

        WeatherWidgets.renderAll(getContext());
        call.resolve();
    }
}

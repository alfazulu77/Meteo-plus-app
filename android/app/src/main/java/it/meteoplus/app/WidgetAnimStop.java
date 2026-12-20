package it.meteoplus.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Ferma l'animazione dei widget allo scadere della durata scelta. */
public class WidgetAnimStop extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        WeatherWidgets.renderAll(context);
    }
}

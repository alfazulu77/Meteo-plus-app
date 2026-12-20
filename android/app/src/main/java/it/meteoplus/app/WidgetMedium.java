package it.meteoplus.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Bundle;

/** Widget Meteo+ (Medium). */
public class WidgetMedium extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        WeatherWidgets.onUpdate(this, context, manager, ids, WeatherWidgets.MEDIUM);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        WeatherWidgets.render(context.getApplicationContext(), manager, new int[]{id}, WeatherWidgets.MEDIUM);
    }
}

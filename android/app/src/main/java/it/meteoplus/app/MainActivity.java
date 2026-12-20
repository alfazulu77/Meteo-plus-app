package it.meteoplus.app;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Plugin locale che collega l'app ai widget della schermata home
        registerPlugin(WidgetBridge.class);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        // Quando torni alla schermata home, i widget fanno partire l'animazione meteo
        WeatherWidgets.startAnim(this);
        WeatherWidgets.renderAll(this);
    }
}

package com.marco97pa.puntiburraco.utils;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Helper per lo stato dei radio richiesti da Nearby Connections.
 * Da fine 2026 l'API Nearby non abilita piu' automaticamente Wi-Fi/Bluetooth:
 * l'app deve verificare che i radio siano accesi prima di avviare discovery o advertising,
 * altrimenti le chiamata falliscono con ApiException INTERNAL_ERROR (codice 8).
 */
public final class NearbyRadios {

    public static final int RESULT_OK = 0;
    /** Nessun hardware Bluetooth disponibile (tipico degli emulatori): Nearby non puo' funzionare. */
    public static final int RESULT_NO_BLUETOOTH_HW = 1;
    public static final int RESULT_WIFI_OFF = 2;
    public static final int RESULT_BLUETOOTH_OFF = 3;

    private NearbyRadios() {
    }

    public static BluetoothAdapter getAdapter(Context context) {
        BluetoothManager manager = (BluetoothManager) context.getApplicationContext()
                .getSystemService(Context.BLUETOOTH_SERVICE);
        return manager != null ? manager.getAdapter() : null;
    }

    @SuppressWarnings("deprecation")
    public static int check(Context context) {
        BluetoothAdapter adapter = getAdapter(context);
        if (adapter == null) {
            return RESULT_NO_BLUETOOTH_HW;
        }
        WifiManager wifi = (WifiManager) context.getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (wifi == null || !wifi.isWifiEnabled()) {
            return RESULT_WIFI_OFF;
        }
        if (!adapter.isEnabled()) {
            return RESULT_BLUETOOTH_OFF;
        }
        return RESULT_OK;
    }

    /**
     * Mostra il dialog appropriato in base allo stato dei radio.
     * Il bottone positivo apre le impostazioni/system dialog per riattivarli.
     */
    public static void showRadioDialog(Context context, int status) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(
                context, com.marco97pa.puntiburraco.R.style.AppTheme_Dialog);
        if (status == RESULT_NO_BLUETOOTH_HW) {
            builder.setTitle(context.getString(com.marco97pa.puntiburraco.R.string.nearby_error))
                    .setMessage(context.getString(com.marco97pa.puntiburraco.R.string.nearby_no_bluetooth_hw))
                    .setCancelable(false)
                    .setPositiveButton(com.marco97pa.puntiburraco.R.string.ok, null);
        } else {
            builder.setTitle(com.marco97pa.puntiburraco.R.string.nearby_radio_off_title)
                    .setMessage(com.marco97pa.puntiburraco.R.string.nearby_radio_off_msg)
                    .setPositiveButton(com.marco97pa.puntiburraco.R.string.open_settings, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int id) {
                            openRadioSettings(context, status);
                        }
                    })
                    .setNegativeButton(com.marco97pa.puntiburraco.R.string.ko, null);
        }
        builder.create().show();
    }

    private static void openRadioSettings(Context context, int status) {
        Intent intent;
        if (status == RESULT_BLUETOOTH_OFF) {
            // System dialog per attivare il Bluetooth
            intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Pannello Wi-Fi (da API 29 non e' piu' possibile accendere il Wi-Fi programmaticamente)
            intent = new Intent(Settings.Panel.ACTION_WIFI);
        } else {
            intent = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}

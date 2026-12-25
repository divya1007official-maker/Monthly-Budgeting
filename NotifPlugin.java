package com.divya.passbook;

import android.content.Intent;
import android.provider.Settings;
import androidx.core.app.NotificationManagerCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;

@CapacitorPlugin(name = "Notif")
public class NotifPlugin extends Plugin {
    @PluginMethod
    public void list(PluginCall call) {
        synchronized (NotifService.LOCK) {
            JSObject out = new JSObject();
            out.put("on", NotificationManagerCompat.getEnabledListenerPackages(getContext()).contains(getContext().getPackageName()));
            out.put("items", NotifService.store(getContext()).getString("q", "[]"));
            call.resolve(out);
        }
    }

    @PluginMethod
    public void remove(PluginCall call) {
        synchronized (NotifService.LOCK) {
            try {
                JSONArray q = new JSONArray(NotifService.store(getContext()).getString("q", "[]"));
                for (int i = call.getInt("n", 0); i > 0 && q.length() > 0; i--) q.remove(0);
                NotifService.store(getContext()).edit().putString("q", q.toString()).apply();
                call.resolve();
            } catch (Exception e) { call.reject(e.getMessage()); }
        }
    }

    @PluginMethod
    public void openSettings(PluginCall call) {
        getActivity().startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        call.resolve();
    }
}

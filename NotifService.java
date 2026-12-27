package com.divya.passbook;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class NotifService extends NotificationListenerService {
    static final Object LOCK = new Object();
    private static final Pattern BANK = Pattern.compile(
        "(?is)(?=.*(INR|Rs\\.?|₹)\\s*\\d)(?=.*(a/c|acct|account|card))(?=.*(credited|debited|sent|spent|withdrawn|received|paid|deposited|deducted|charged|purchase|withdrawal|refunded|transferred|txn|transaction|\\bdr\\b|\\bcr\\b))");

    static SharedPreferences store(Context c) {
        return c.getSharedPreferences("notif", Context.MODE_PRIVATE);
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        Bundle x = sbn.getNotification().extras;
        CharSequence body = x.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (body == null) body = x.getCharSequence(Notification.EXTRA_TEXT);
        Parcelable[] msgs = x.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (msgs != null && msgs.length > 0) body = ((Bundle) msgs[msgs.length - 1]).getCharSequence("text");
        if (body == null || !BANK.matcher(body).find()) return;
        synchronized (LOCK) {
            try {
                JSONArray q = new JSONArray(store(this).getString("q", "[]"));
                String text = body.toString();
                for (int i = 0; i < q.length(); i++) if (q.getJSONObject(i).getString("text").equals(text)) return;
                q.put(new JSONObject().put("text", text).put("time", sbn.getPostTime()));
                store(this).edit().putString("q", q.toString()).apply();
            } catch (Exception ignored) { }
        }
    }
}

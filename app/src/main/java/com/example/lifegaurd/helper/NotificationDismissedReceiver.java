package com.example.lifegaurd.helper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class NotificationDismissedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Log or handle the ignore action
        Log.d("NotificationDismissed", "Notification ignored");
        // You can also do other actions here if needed
    }
}
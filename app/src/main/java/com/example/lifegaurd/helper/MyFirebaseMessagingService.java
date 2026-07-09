package com.example.lifegaurd.helper;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.lifegaurd.MainActivity;
import com.example.lifegaurd.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String CHANNEL_ID = "101"; // Constant for the notification channel ID

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // Extract title and body from the notification data
        String title = remoteMessage.getData().get("title");
        String message = remoteMessage.getData().get("body");

        if (title != null && message != null) {
            sendNotification(title, message);
        }
    }

    private void sendNotification(String title, String message) {
        // Intent to open MainActivity when "Open" is clicked
        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clears the activity stack
        PendingIntent openPendingIntent = PendingIntent.getActivity(
                this,
                0,
                openIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Intent for the "Ignore" action (handled by a BroadcastReceiver)
        Intent ignoreIntent = new Intent(this, NotificationDismissedReceiver.class);
        PendingIntent ignorePendingIntent = PendingIntent.getBroadcast(
                this,
                1,
                ignoreIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Create the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo) // Your app icon
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true) // Notification will be dismissed when clicked
                .addAction(R.drawable.baseline_lock_open_24, "Open", openPendingIntent) // Open action
                .addAction(R.drawable.baseline_lock_24, "Ignore", ignorePendingIntent) // Ignore action
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message)); // Allows expandable text

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        // Check if the app has permission to post notifications (Android 13 and above)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // Log or handle missing permissions (if needed)
            return;
        }

        // Create the notification channel if necessary (Android 8.0 and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "FCMLifeGuard",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("FCMLifeGuard Application Notifications");
            notificationManager.createNotificationChannel(channel);
        }

        // Show the notification
        notificationManager.notify(1, builder.build());
    }
}

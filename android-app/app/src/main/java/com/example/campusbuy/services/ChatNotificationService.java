package com.example.campusbuy.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.example.campusbuy.MainActivity;
import com.example.campusbuy.data.ChatMessage;
import com.example.campusbuy.data.FirebaseManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.ListenerRegistration;

public class ChatNotificationService extends Service {

    private static final String TAG = "ChatNotificationService";
    private ListenerRegistration listenerRegistration = null;
    private FirebaseAuth.AuthStateListener authStateListener = null;
    private final long serviceStartTimestamp = System.currentTimeMillis();
    private static final String CHANNEL_ID = "campusbuy_chat_channel";

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        attachAuthListener();
        startListening();
        return START_STICKY;
    }

    private void attachAuthListener() {
        if (authStateListener != null || FirebaseManager.auth == null) return;
        authStateListener = firebaseAuth -> startListening();
        FirebaseManager.auth.addAuthStateListener(authStateListener);
    }

    private void startListening() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }

        if (FirebaseManager.auth == null || FirebaseManager.firestore == null || FirebaseManager.auth.getCurrentUser() == null) return;
        String currentUid = FirebaseManager.auth.getCurrentUser().getUid();

        listenerRegistration = FirebaseManager.firestore.collection("chat_messages")
            .whereEqualTo("receiver.id", currentUid)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    Log.w(TAG, "Chat notification listener error", e);
                    return;
                }
                if (snapshots != null) {
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            ChatMessage msg = dc.getDocument().toObject(ChatMessage.class);
                            if (msg != null) {
                                long msgTime = 0L;
                                try {
                                    msgTime = Long.parseLong(msg.getTimestamp());
                                } catch (Exception ignored) {}
                                if (msgTime > serviceStartTimestamp && !msg.getSender().getId().equals(currentUid)) {
                                    showNotification(msg);
                                }
                            }
                        }
                    }
                }
            });
    }

    private void showNotification(ChatMessage message) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) return;

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, intent, pendingFlags
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("New message from " + message.getSender().getName())
            .setContentText(message.getContent())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);

        notificationManager.notify(message.getId().hashCode(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Chat Messages";
            String descriptionText = "Notifications for incoming chat messages";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(descriptionText);
            
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (authStateListener != null && FirebaseManager.auth != null) {
            FirebaseManager.auth.removeAuthStateListener(authStateListener);
            authStateListener = null;
        }
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
        super.onDestroy();
    }
}

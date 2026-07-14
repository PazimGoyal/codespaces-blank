package com.pazim.smsforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;
import android.util.Log;

import java.util.ArrayList;
import java.util.Locale;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;

        AppSettings settings = new AppSettings(context);
        if (!settings.isEnabled()) return;

        String destination = settings.getDestination().trim();
        if (destination.isEmpty()) return;

        try {
            SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
            if (messages == null || messages.length == 0) return;

            String sender = messages[0].getOriginatingAddress();
            if (sender == null) sender = "Unknown";

            // Prevent a simple forwarding loop when the sender is the destination number.
            if (samePhoneNumber(sender, destination)) return;
            if (!senderAllowed(sender, settings.getSenderFilters())) return;

            StringBuilder body = new StringBuilder();
            for (SmsMessage message : messages) {
                if (message != null && message.getMessageBody() != null) {
                    body.append(message.getMessageBody());
                }
            }
            if (body.length() == 0) return;

            String forwarded = "SMS on Mom's phone\nFrom: " + sender + "\n\n" + body;
            SmsManager manager = SmsManager.getDefault();
            ArrayList<String> parts = manager.divideMessage(forwarded);
            manager.sendMultipartTextMessage(destination, null, parts, null, null);
        } catch (Exception exception) {
            Log.e(TAG, "SMS forwarding failed", exception);
        }
    }

    private boolean senderAllowed(String sender, String rawFilters) {
        if (rawFilters == null || rawFilters.trim().isEmpty()) return true;

        String normalizedSender = sender.toLowerCase(Locale.ROOT);
        for (String filter : rawFilters.split(",")) {
            String candidate = filter.trim().toLowerCase(Locale.ROOT);
            if (!candidate.isEmpty() && normalizedSender.contains(candidate)) return true;
        }
        return false;
    }

    private boolean samePhoneNumber(String first, String second) {
        String a = digitsOnly(first);
        String b = digitsOnly(second);
        if (a.length() >= 10) a = a.substring(a.length() - 10);
        if (b.length() >= 10) b = b.substring(b.length() - 10);
        return !a.isEmpty() && a.equals(b);
    }

    private String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }
}

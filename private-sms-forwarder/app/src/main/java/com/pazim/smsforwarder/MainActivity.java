package com.pazim.smsforwarder;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int SMS_PERMISSION_REQUEST = 1001;

    private EditText destinationInput;
    private EditText senderFilterInput;
    private CheckBox enabledCheckBox;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createUi());
        loadSettings();
        updatePermissionStatus();
    }

    private View createUi() {
        int padding = dp(20);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("Private SMS Forwarder");
        title.setTextSize(26);
        title.setPadding(0, 0, 0, dp(12));
        content.addView(title);

        TextView disclosure = new TextView(this);
        disclosure.setText(
                "This app can read incoming SMS and send them from this phone's SIM. " +
                "Use it only with the phone owner's clear permission. Forwarded SMS may incur carrier charges."
        );
        disclosure.setTextSize(16);
        disclosure.setPadding(0, 0, 0, dp(18));
        content.addView(disclosure);

        destinationInput = new EditText(this);
        destinationInput.setHint("Destination number, e.g. +14389793788");
        destinationInput.setInputType(InputType.TYPE_CLASS_PHONE);
        content.addView(destinationInput, matchWrap());

        senderFilterInput = new EditText(this);
        senderFilterInput.setHint("Optional allowed senders, comma-separated\nExample: SBI,HDFCBK,+919876543210");
        senderFilterInput.setMinLines(2);
        senderFilterInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        content.addView(senderFilterInput, matchWrap());

        TextView filterHelp = new TextView(this);
        filterHelp.setText("Leave the sender list empty to forward every incoming SMS. Matching is case-insensitive and partial.");
        filterHelp.setPadding(0, dp(4), 0, dp(12));
        content.addView(filterHelp);

        enabledCheckBox = new CheckBox(this);
        enabledCheckBox.setText("Enable automatic forwarding");
        enabledCheckBox.setTextSize(17);
        content.addView(enabledCheckBox);

        Button grantButton = new Button(this);
        grantButton.setText("Grant SMS permissions");
        grantButton.setOnClickListener(v -> requestSmsPermissions());
        content.addView(grantButton, matchWrap());

        Button saveButton = new Button(this);
        saveButton.setText("Save settings");
        saveButton.setOnClickListener(v -> saveSettings());
        content.addView(saveButton, matchWrap());

        Button testButton = new Button(this);
        testButton.setText("Send test SMS");
        testButton.setOnClickListener(v -> sendTestSms());
        content.addView(testButton, matchWrap());

        statusText = new TextView(this);
        statusText.setTextSize(15);
        statusText.setPadding(0, dp(16), 0, 0);
        content.addView(statusText);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        return scroll;
    }

    private void loadSettings() {
        AppSettings settings = new AppSettings(this);
        destinationInput.setText(settings.getDestination());
        senderFilterInput.setText(settings.getSenderFilters());
        enabledCheckBox.setChecked(settings.isEnabled());
    }

    private void saveSettings() {
        String destination = destinationInput.getText().toString().trim();
        if (enabledCheckBox.isChecked() && destination.isEmpty()) {
            Toast.makeText(this, "Enter a destination phone number first.", Toast.LENGTH_LONG).show();
            return;
        }

        AppSettings settings = new AppSettings(this);
        settings.save(
                destination,
                senderFilterInput.getText().toString().trim(),
                enabledCheckBox.isChecked()
        );
        Toast.makeText(this, "Settings saved.", Toast.LENGTH_SHORT).show();
        updatePermissionStatus();
    }

    private void requestSmsPermissions() {
        requestPermissions(
                new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS},
                SMS_PERMISSION_REQUEST
        );
    }

    private void sendTestSms() {
        saveSettings();
        String destination = destinationInput.getText().toString().trim();
        if (destination.isEmpty()) return;

        if (!hasSmsPermissions()) {
            requestSmsPermissions();
            return;
        }

        try {
            String text = "Private SMS Forwarder test: setup is working.";
            SmsManager manager = SmsManager.getDefault();
            ArrayList<String> parts = manager.divideMessage(text);
            manager.sendMultipartTextMessage(destination, null, parts, null, null);
            Toast.makeText(this, "Test SMS requested.", Toast.LENGTH_LONG).show();
        } catch (Exception exception) {
            Toast.makeText(this, "Could not send: " + exception.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean hasSmsPermissions() {
        return checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void updatePermissionStatus() {
        AppSettings settings = new AppSettings(this);
        String permissionState = hasSmsPermissions() ? "granted" : "not granted";
        String forwardingState = settings.isEnabled() ? "enabled" : "disabled";
        statusText.setText("SMS permissions: " + permissionState + "\nForwarding: " + forwardingState);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        updatePermissionStatus();
        if (requestCode == SMS_PERMISSION_REQUEST && !hasSmsPermissions()) {
            Toast.makeText(this, "Both SMS permissions are required for forwarding.", Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

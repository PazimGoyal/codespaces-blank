# Private SMS Forwarder

A small private Android app that forwards incoming SMS messages from one Android phone to a chosen mobile number using the phone's own SIM.

## Important privacy notice

Use this app only with the phone owner's informed permission. It can receive incoming SMS and send outgoing SMS, including sensitive bank alerts and verification codes. Outgoing or international SMS charges may apply.

## Features

- Destination number entered on the phone; it is not hard-coded.
- Explicit on/off switch.
- Optional sender allowlist.
- No internet permission, analytics, ads, cloud server, or message database.
- Test SMS button.
- Simple forwarding-loop protection.

## Build in GitHub Actions

1. Upload this project to a **private GitHub repository**.
2. Commit and push it to the `main` branch.
3. Open **Actions** → **Build Android APK**.
4. Open the completed run.
5. Download the `private-sms-forwarder-debug` artifact.
6. Unzip it to get `app-debug.apk`.

## Install on the Samsung phone

1. Transfer `app-debug.apk` to the phone.
2. Open it and allow installation from the browser or file manager when Android asks.
3. Open **Private SMS Forwarder**.
4. Enter the destination number with country code, such as `+1...`.
5. Optionally enter allowed sender names/numbers separated by commas.
6. Grant both SMS permissions.
7. Enable forwarding and save.
8. Press **Send test SMS**.

For Samsung battery settings, set the app to **Unrestricted** and add it to **Never sleeping apps** if needed.

## Codespaces commands

From the root of this project:

```bash
git add .
git commit -m "Add private SMS forwarder"
git push origin main
```

## Limitations

- Every forwarded message is an outgoing carrier SMS and may cost money.
- Long messages may be sent as multiple SMS parts.
- On dual-SIM phones, Android may use the current/default SMS subscription.
- This project is intended for private sideloading, not Google Play distribution.

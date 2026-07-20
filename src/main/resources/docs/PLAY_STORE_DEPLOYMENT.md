# AXO-G Contractor App — Google Play Store Deployment Guide

## Prerequisites Checklist

- [ ] Flutter SDK 3.x installed
- [ ] Android Studio with Android SDK 33+
- [ ] Google Play Console account (one-time $25 fee)
- [ ] Firebase project with Android app registered
- [ ] AXO-G CRM backend deployed on production server
- [ ] SSL certificate on API domain (HTTPS required)

---

## Step 1 — Configure Flutter App

### 1.1 Set Production API URL

In `lib/config/app_config.dart`:
```dart
class AppConfig {
  static const String baseUrl = 'https://api.axog.in'; // production URL
  static const String appName = 'AXO-G Contractor';
}
```

### 1.2 Add Firebase to Flutter

1. Download `google-services.json` from Firebase Console
2. Place in `android/app/google-services.json`
3. In `android/build.gradle`:
```gradle
dependencies {
    classpath 'com.google.gms:google-services:4.3.15'
}
```
4. In `android/app/build.gradle`:
```gradle
apply plugin: 'com.google.gms.google-services'

dependencies {
    implementation 'com.google.firebase:firebase-messaging:23.1.0'
}
```

### 1.3 FCM Integration in Flutter

In `lib/services/notification_service.dart`:
```dart
import 'package:firebase_messaging/firebase_messaging.dart';

class NotificationService {
  final _fcm = FirebaseMessaging.instance;

  Future<void> init() async {
    await _fcm.requestPermission();
    
    String? token = await _fcm.getToken();
    if (token != null) {
      await registerTokenWithServer(token);
    }

    // Token refresh
    _fcm.onTokenRefresh.listen(registerTokenWithServer);

    // Foreground messages
    FirebaseMessaging.onMessage.listen((msg) {
      showLocalNotification(msg.notification?.title, msg.notification?.body);
    });
  }

  Future<void> registerTokenWithServer(String token) async {
    final prefs = await SharedPreferences.getInstance();
    final jwtToken = prefs.getString('jwt_token');
    
    await http.post(
      Uri.parse('${AppConfig.baseUrl}/api/contractor/fcm-token'),
      headers: {
        'Authorization': 'Bearer $jwtToken',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'token': token,
        'deviceId': await DeviceInfo.getDeviceId(),
        'deviceModel': await DeviceInfo.getModel(),
      }),
    );
  }
}
```

### 1.4 Notification Channel (Android)

In `android/app/src/main/AndroidManifest.xml`:
```xml
<application ...>
    <!-- FCM default channel -->
    <meta-data
        android:name="com.google.firebase.messaging.default_notification_channel_id"
        android:value="axog_leads" />
    
    <!-- App name and icon -->
    <meta-data
        android:name="com.google.firebase.messaging.default_notification_icon"
        android:resource="@drawable/ic_notification" />
</application>
```

In `android/app/src/main/res/values/strings.xml`:
```xml
<resources>
    <string name="app_name">AXO-G Contractor</string>
    <string name="default_notification_channel_id">axog_leads</string>
    <string name="default_notification_channel_name">AXO-G Leads</string>
</resources>
```

---

## Step 2 — App Signing

### 2.1 Generate Keystore (do this ONCE, keep safe forever)

```bash
keytool -genkey -v \
  -keystore axog-release-key.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias axog-key
```

Fill in:
- Password: [strong password]
- First and Last Name: AXO-G House Maker Service
- Organization: AXO-G
- City: Nagpur
- State: Maharashtra
- Country Code: IN

### 2.2 Store keystore credentials

Create `android/key.properties` (DO NOT commit to Git):
```properties
storePassword=YOUR_STORE_PASSWORD
keyPassword=YOUR_KEY_PASSWORD
keyAlias=axog-key
storeFile=../axog-release-key.jks
```

Add to `.gitignore`:
# Daily Notification Reminder Feature 🔔

This document explains the daily reminder notification system added to the NoSugar30 app.

---

## Overview

The app now sends a **daily notification at 7:00 PM** asking:
> "Did you stay sugar-free today? 🍭❌"

Tapping the notification opens the app so you can log your status.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      MainActivity                            │
│  • Requests notification permission (Android 13+)           │
│  • Calls ReminderScheduler on app launch                    │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    ReminderScheduler                         │
│  • Schedules an alarm for 7:00 PM using AlarmManager        │
│  • If 7 PM passed today, schedules for tomorrow             │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼ (at 7:00 PM)
┌─────────────────────────────────────────────────────────────┐
│                    ReminderReceiver                          │
│  • BroadcastReceiver triggered by AlarmManager              │
│  • Calls ReminderNotification to show the notification      │
│  • Re-schedules next day's reminder                         │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                  ReminderNotification                        │
│  • Creates notification channel (required for Android 8+)   │
│  • Builds and displays the notification                     │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                     BootReceiver                             │
│  • Triggered when device reboots                            │
│  • Re-schedules the daily reminder (alarms are lost on      │
│    reboot)                                                  │
└─────────────────────────────────────────────────────────────┘
```

---

## Files Created

### 1. `notification/ReminderScheduler.kt`

**Purpose:** Schedules and cancels the daily alarm.

**Key Points:**
- Uses `AlarmManager` to schedule exact alarms
- Sets alarm for **19:00 (7:00 PM)**
- Uses `setExactAndAllowWhileIdle()` so it works even in Doze mode
- Handles Android 12+ which requires checking `canScheduleExactAlarms()`

```kotlin
// How the alarm time is calculated
val calendar = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 19)  // 7 PM
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    
    // If 7 PM already passed today, schedule for tomorrow
    if (timeInMillis <= System.currentTimeMillis()) {
        add(Calendar.DAY_OF_YEAR, 1)
    }
}
```

**Public Functions:**
| Function | Description |
|----------|-------------|
| `scheduleDailyReminder(context)` | Schedules the next 7 PM alarm |
| `cancelReminder(context)` | Cancels the scheduled alarm |

---

### 2. `notification/ReminderReceiver.kt`

**Purpose:** BroadcastReceiver that gets triggered when the alarm fires.

**What it does:**
1. Shows the notification via `ReminderNotification`
2. Schedules the next day's reminder

```kotlin
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderNotification.showNotification(context)
        ReminderScheduler.scheduleDailyReminder(context)  // Schedule next day
    }
}
```

**Why re-schedule?** 
`AlarmManager` with `setExact()` is a one-time alarm. After it fires, we need to schedule the next one.

---

### 3. `notification/ReminderNotification.kt`

**Purpose:** Creates and displays the notification.

**What it does:**
1. Creates a notification channel (required for Android 8+)
2. Builds the notification with title, message, and icon
3. Sets up a `PendingIntent` so tapping opens the app

**Notification Details:**
| Property | Value |
|----------|-------|
| Channel ID | `sugar_free_reminder` |
| Title | "NoSugar30 Check-in" |
| Message | "Did you stay sugar-free today? 🍭❌" |
| Priority | HIGH (shows as heads-up notification) |
| Auto Cancel | Yes (disappears when tapped) |

---

### 4. `notification/BootReceiver.kt`

**Purpose:** Re-schedules the reminder after device reboot.

**Why needed?**
Alarms scheduled with `AlarmManager` are **cleared when the device restarts**. This receiver listens for `BOOT_COMPLETED` and re-schedules our reminder.

```kotlin
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleDailyReminder(context)
        }
    }
}
```

---

## Files Modified

### `AndroidManifest.xml`

**Permissions Added:**
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

| Permission | Why Needed |
|------------|------------|
| `POST_NOTIFICATIONS` | Required on Android 13+ to show notifications |
| `SCHEDULE_EXACT_ALARM` | Required on Android 12+ for exact-time alarms |
| `RECEIVE_BOOT_COMPLETED` | Allows app to receive boot broadcast |

**Receivers Registered:**
```xml
<receiver android:name=".notification.ReminderReceiver" android:exported="false" />
<receiver android:name=".notification.BootReceiver" android:exported="false">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
    </intent-filter>
</receiver>
```

---

### `MainActivity.kt`

**Changes:**
1. Added permission request launcher for `POST_NOTIFICATIONS`
2. Added `setupDailyReminder()` function called in `onCreate()`

**Flow:**
```
onCreate()
    │
    ▼
setupDailyReminder()
    │
    ├─► Android 13+: Check permission
    │       │
    │       ├─► Granted → Schedule reminder
    │       └─► Not granted → Request permission
    │                              │
    │                              └─► If user allows → Schedule reminder
    │
    └─► Android 12 and below: Schedule reminder directly
```

---

## How to Change Reminder Time

To change the reminder time from 7 PM to something else, edit `ReminderScheduler.kt`:

```kotlin
private const val REMINDER_HOUR = 19  // Change this (0-23)
private const val REMINDER_MINUTE = 0  // Change this (0-59)
```

**Examples:**
- 8:00 AM → `REMINDER_HOUR = 8`
- 9:30 PM → `REMINDER_HOUR = 21`, `REMINDER_MINUTE = 30`

---

## Future Improvements

Potential enhancements you could add:

1. **Settings Screen** - Let users choose their preferred reminder time
2. **Toggle On/Off** - Allow users to enable/disable reminders
3. **Custom Message** - Let users customize the notification text
4. **Multiple Reminders** - Morning and evening check-ins
5. **Smart Reminders** - Skip notification if user already logged today

---

## Troubleshooting

### Notification not showing?

1. **Check permissions** - Go to Settings → Apps → NoSugar30 → Notifications → Enable
2. **Battery optimization** - Some phones kill background processes. Add app to "Don't optimize" list
3. **Android 12+** - Check Settings → Apps → Special access → Alarms & reminders → Allow for NoSugar30

### Notification shows but alarm doesn't repeat?

The alarm is scheduled each time:
- App opens
- Previous alarm fires
- Device reboots

If you force-stop the app, the alarm won't re-schedule until you open it again.


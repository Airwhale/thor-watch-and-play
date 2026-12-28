# Thor Screen Volume

A helper with no screen of its own: it lets [Thor Watch and Play](../README.md) set the **AYN Thor**'s bottom-screen volume.

AYN's firmware plays apps on the bottom screen at a level kept in the system setting `secondary_screen_volume_level`. Android only lets apps built for API 22 or lower write such a setting, so this small app does it.

Install it with `adb install ScreenVolume.apk`, then run this once from a PC. Android otherwise waits for a permission review before starting an app built for an old version:

```
adb shell pm revoke local.thor.screenvolume android.permission.POST_NOTIFICATIONS
adb shell pm clear-permission-flags local.thor.screenvolume android.permission.POST_NOTIFICATIONS review-required
```

Test: `adb shell content call --uri content://local.thor.screenvolume --method set --arg 7`

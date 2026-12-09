# Keep AccessibilityService, NotificationListenerService, KeepAliveService & BroadcastReceiver entry points
-keep class com.oppo.dynamicisland.DynamicIslandApp { *; }
-keep class com.oppo.dynamicisland.service.** { *; }
-keep class com.oppo.dynamicisland.providers.system.SystemEventReceiver { *; }
-keep class com.oppo.dynamicisland.ui.MainActivity { *; }

# Keep reflected BluetoothDevice.getBatteryLevel() call cleanly
-dontwarn android.bluetooth.BluetoothDevice

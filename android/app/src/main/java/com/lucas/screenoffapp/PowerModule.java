package com.lucas.screenoffapp;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import com.facebook.react.bridge.Callback;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

public class PowerModule extends ReactContextBaseJavaModule {

    public PowerModule(ReactApplicationContext context) {
        super(context);
    }

    @Override
    public String getName() {
        return "PowerModule";
    }

    @ReactMethod
    public void isAdminActive(final Callback callback) {
        final ReactApplicationContext context = getReactApplicationContext();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
                    if (dpm == null) {
                        safeCallback(callback, "DevicePolicyManager introuvable", null);
                        return;
                    }

                    ComponentName adminName = new ComponentName(context, ScreenLockReceiver.class);
                    safeCallback(callback, null, dpm.isAdminActive(adminName));
                } catch (Throwable t) {
                    safeCallback(callback, t.getMessage(), null);
                }
            }
        });
    }

    @ReactMethod
    public void lockScreen(final Callback callback) {
        final ReactApplicationContext context = getReactApplicationContext();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
                    if (dpm == null) {
                        safeCallback(callback, "DevicePolicyManager introuvable", null);
                        return;
                    }

                    ComponentName adminName = new ComponentName(context, ScreenLockReceiver.class);
                    if (!dpm.isAdminActive(adminName)) {
                        safeCallback(callback, "Permissions d'administration absentes", null);
                        return;
                    }

                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                dpm.lockNow();
                                Activity currentActivity = getCurrentActivity();
                                if (currentActivity != null) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                        currentActivity.finishAndRemoveTask();
                                    } else {
                                        currentActivity.finishAffinity();
                                    }
                                }
                            } catch (Throwable ignored) {
                                // lockNow may not return control if the screen locks immediately.
                            }
                        }
                    }, 250);
                    safeCallback(callback, null, "Écran verrouillé et application fermée");
                } catch (Throwable t) {
                    safeCallback(callback, t.getMessage(), null);
                }
            }
        });
    }

    @ReactMethod
    public void requestAdminPermission(final Callback callback) {
        final ReactApplicationContext context = getReactApplicationContext();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    ComponentName adminName = new ComponentName(context, ScreenLockReceiver.class);

                    Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                    intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminName);
                    intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Veuillez activer l'administration pour cette application");

                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Activity currentActivity = getCurrentActivity();
                                if (currentActivity != null) {
                                    if (intent.resolveActivity(currentActivity.getPackageManager()) != null) {
                                        currentActivity.startActivity(intent);
                                    } else {
                                        // Intent not resolvable
                                    }
                                } else {
                                    if (intent.resolveActivity(context.getPackageManager()) != null) {
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        context.startActivity(intent);
                                    } else {
                                        // Intent not resolvable
                                    }
                                }
                            } catch (Throwable t) {
                                // ignore
                            }
                        }
                    }, 500);
                } catch (Throwable t) {
                    safeCallback(callback, t.getMessage(), null);
                }
            }
        });
    }

    private void safeCallback(Callback callback, String error, Object result) {
        if (callback == null) {
            return;
        }
        try {
            if (error != null) {
                callback.invoke(error, null);
            } else {
                callback.invoke(null, result);
            }
        } catch (Throwable t) {
            // ignore callback failure
        }
    }
}

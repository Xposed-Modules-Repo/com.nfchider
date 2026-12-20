package com.nfchider;

import android.content.ContextWrapper;
import android.content.pm.FeatureInfo;
import android.nfc.NfcAdapter;
import android.nfc.NfcManager;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import io.github.libxposed.api.XposedInterface.ExceptionMode;
import io.github.libxposed.api.XposedModule;

/**
 * NFC Hider — self-contained, always-on.
 *
 * Cuts every Java-layer entry point that can reveal NFC capability or obtain
 * an adapter in the hooked app:
 *   1. ContextImpl.getSystemService("nfc")       -> null
 *   2. NfcAdapter static factories               -> null
 *   3. NfcManager.getDefaultAdapter()            -> null
 *   4. PackageManager.hasSystemFeature(*nfc*)    -> false
 *   5. PackageManager.getSystemAvailableFeatures -> NFC features removed
 */
public class NfcHook extends XposedModule {

    private static final String TAG = "NfcHider";

    @Override
    public void onPackageLoaded(PackageLoadedParam param) {
        String pkg = param.getPackageName();
        Log.i(TAG, "Hooking NFC for: " + pkg);

        hookGetSystemService(param);
        hookNfcAdapter();
        hookNfcManager();
        hookPackageManager(param);

        Log.i(TAG, "Hooks installed for: " + pkg);
    }

    private void hookGetSystemService(PackageLoadedParam param) {
        try {
            Class<?> cls = param.getDefaultClassLoader().loadClass("android.app.ContextImpl");
            for (Method m : cls.getDeclaredMethods()) {
                if (!m.getName().equals("getSystemService")) continue;
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length != 1 || ps[0] != String.class) continue;
                hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Object arg = chain.getArg(0);
                    if (arg instanceof String && "nfc".equalsIgnoreCase((String) arg)) {
                        Log.i(TAG, "Blocked getSystemService(nfc)");
                        return null;
                    }
                    return chain.proceed();
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "hookGetSystemService failed: " + t);
        }
    }

    private void hookNfcAdapter() {
        try {
            for (Method m : NfcAdapter.class.getDeclaredMethods()) {
                if (!m.getReturnType().equals(NfcAdapter.class)) continue;
                if (!Modifier.isStatic(m.getModifiers())) continue;
                hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Log.i(TAG, "Blocked NfcAdapter." + chain.getExecutable().getName());
                    return null;
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "hookNfcAdapter failed: " + t);
        }
    }

    private void hookNfcManager() {
        try {
            for (Method m : NfcManager.class.getDeclaredMethods()) {
                if (!m.getReturnType().equals(NfcAdapter.class)) continue;
                if (m.getParameterTypes().length != 0) continue;
                if (Modifier.isStatic(m.getModifiers())) continue;
                hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Log.i(TAG, "Blocked NfcManager." + chain.getExecutable().getName());
                    return null;
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "hookNfcManager failed: " + t);
        }
    }

    private void hookPackageManager(PackageLoadedParam param) {
        try {
            Class<?> pmClass = param.getDefaultClassLoader()
                    .loadClass("android.app.ApplicationPackageManager");
            for (Method m : pmClass.getDeclaredMethods()) {
                String name = m.getName();
                if (name.equals("hasSystemFeature")) {
                    hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept(chain -> {
                        Object arg0 = chain.getArg(0);
                        if (arg0 instanceof String
                                && ((String) arg0).toLowerCase().contains("nfc")) {
                            Log.i(TAG, "Blocked hasSystemFeature(" + arg0 + ")");
                            return false;
                        }
                        return chain.proceed();
                    });
                } else if (name.equals("getSystemAvailableFeatures")
                        && m.getParameterTypes().length == 0) {
                    hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept(chain ->
                            stripNfcFeatures(chain.proceed()));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "hookPackageManager failed: " + t);
        }
    }

    private static Object stripNfcFeatures(Object result) {
        if (!(result instanceof FeatureInfo[])) return result;
        FeatureInfo[] in = (FeatureInfo[]) result;
        List<FeatureInfo> out = new ArrayList<>();
        for (FeatureInfo fi : in) {
            if (fi == null) continue;
            if (fi.name != null && fi.name.toLowerCase().contains("nfc")) continue;
            out.add(fi);
        }
        return out.toArray(new FeatureInfo[0]);
    }
}

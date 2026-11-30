package dam.project.pss.security;

import android.content.Context;
import android.content.SharedPreferences;

public class EncryptedPreferencesManager {

    private static final String PREF_NAME = "pss_secure_prefs";
    private static EncryptedPreferencesManager instance;

    private final SharedPreferences sharedPreferences;
    private final KeystoreManager keystoreManager;

    private EncryptedPreferencesManager(Context context) {
        this.sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.keystoreManager = KeystoreManager.getInstance();
    }

    public static synchronized EncryptedPreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new EncryptedPreferencesManager(context);
        }
        return instance;
    }

    public void putEncryptedString(String key, String value) {
        if (value == null) {
            sharedPreferences.edit().remove(key).apply();
            return;
        }
        String encryptedValue = keystoreManager.encrypt(value);
        if (encryptedValue != null) {
            sharedPreferences.edit().putString(key, encryptedValue).apply();
        }
    }

    public String getEncryptedString(String key, String defaultValue) {
        String encryptedValue = sharedPreferences.getString(key, null);
        if (encryptedValue == null) {
            return defaultValue;
        }
        String decryptedValue = keystoreManager.decrypt(encryptedValue);
        return decryptedValue != null ? decryptedValue : defaultValue;
    }

    public void putBoolean(String key, boolean value) {
        sharedPreferences.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    public void putLong(String key, long value) {
        sharedPreferences.edit().putLong(key, value).apply();
    }

    public long getLong(String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }

    public void remove(String key) {
        sharedPreferences.edit().remove(key).apply();
    }

    public void clear() {
        sharedPreferences.edit().clear().apply();
    }
}

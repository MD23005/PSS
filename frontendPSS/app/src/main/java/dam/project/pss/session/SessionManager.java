package dam.project.pss.session;

import android.content.Context;

import dam.project.pss.security.EncryptedPreferencesManager;

public class SessionManager {

    private static final String KEY_IS_LOGGED_IN = "key_is_logged_in";
    private static final String KEY_IS_ONLINE_SESSION = "key_is_online_session";
    private static final String KEY_LOCAL_USER_ID = "key_local_user_id";
    private static final String KEY_CLOUD_USER_ID = "key_cloud_user_id";
    private static final String KEY_USER_EMAIL = "key_user_email";
    private static final String KEY_USER_ROL = "key_user_rol";
    private static final String KEY_JWT_TOKEN = "key_jwt_token";

    private static SessionManager instance;

    private final EncryptedPreferencesManager securePrefs;

    private SessionManager(Context context) {
        this.securePrefs = EncryptedPreferencesManager.getInstance(context);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void createOnlineSession(int localUserId, Long cloudUserId, String email, String rol, String token) {
        securePrefs.putBoolean(KEY_IS_LOGGED_IN, true);
        securePrefs.putBoolean(KEY_IS_ONLINE_SESSION, true);
        securePrefs.putLong(KEY_LOCAL_USER_ID, localUserId);
        if (cloudUserId != null) {
            securePrefs.putLong(KEY_CLOUD_USER_ID, cloudUserId);
        }
        securePrefs.putEncryptedString(KEY_USER_EMAIL, email);
        securePrefs.putEncryptedString(KEY_USER_ROL, rol);
        securePrefs.putEncryptedString(KEY_JWT_TOKEN, token);
    }

    public void createOfflineSession(int localUserId, Long cloudUserId, String email, String rol) {
        securePrefs.putBoolean(KEY_IS_LOGGED_IN, true);
        securePrefs.putBoolean(KEY_IS_ONLINE_SESSION, false);
        securePrefs.putLong(KEY_LOCAL_USER_ID, localUserId);
        if (cloudUserId != null) {
            securePrefs.putLong(KEY_CLOUD_USER_ID, cloudUserId);
        }
        securePrefs.putEncryptedString(KEY_USER_EMAIL, email);
        securePrefs.putEncryptedString(KEY_USER_ROL, rol);
        securePrefs.remove(KEY_JWT_TOKEN); // No JWT in offline session
    }

    public boolean isLoggedIn() {
        return securePrefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isOnlineSession() {
        return securePrefs.getBoolean(KEY_IS_ONLINE_SESSION, false);
    }

    public int getLocalUserId() {
        return (int) securePrefs.getLong(KEY_LOCAL_USER_ID, -1);
    }

    public Long getCloudUserId() {
        long id = securePrefs.getLong(KEY_CLOUD_USER_ID, -1);
        return id != -1 ? id : null;
    }

    public String getUserEmail() {
        return securePrefs.getEncryptedString(KEY_USER_EMAIL, null);
    }

    public String getUserRol() {
        return securePrefs.getEncryptedString(KEY_USER_ROL, null);
    }

    public String getJwtToken() {
        return securePrefs.getEncryptedString(KEY_JWT_TOKEN, null);
    }

    public UserSession getUserSession() {
        if (!isLoggedIn()) {
            return null;
        }
        return new UserSession(
                getLocalUserId(),
                getCloudUserId(),
                getUserEmail(),
                getUserRol(),
                getJwtToken(),
                isOnlineSession()
        );
    }

    public void clearSession() {
        securePrefs.clear();
    }
}

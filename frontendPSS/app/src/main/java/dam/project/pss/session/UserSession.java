package dam.project.pss.session;

public class UserSession {

    private final int localUserId;
    private final Long cloudUserId;
    private final String email;
    private final String rol;
    private final String jwtToken;
    private final boolean isOnlineSession;

    public UserSession(int localUserId, Long cloudUserId, String email, String rol, String jwtToken, boolean isOnlineSession) {
        this.localUserId = localUserId;
        this.cloudUserId = cloudUserId;
        this.email = email;
        this.rol = rol;
        this.jwtToken = jwtToken;
        this.isOnlineSession = isOnlineSession;
    }

    public int getLocalUserId() {
        return localUserId;
    }

    public Long getCloudUserId() {
        return cloudUserId;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public boolean isOnlineSession() {
        return isOnlineSession;
    }
}

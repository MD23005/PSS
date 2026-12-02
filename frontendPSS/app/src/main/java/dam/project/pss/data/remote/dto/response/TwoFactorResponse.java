package dam.project.pss.data.remote.dto.response;

public class TwoFactorResponse {

    private boolean enviado;
    private boolean verificado;
    private String mensaje;

    public TwoFactorResponse() {
    }

    public TwoFactorResponse(boolean enviado, boolean verificado, String mensaje) {
        this.enviado = enviado;
        this.verificado = verificado;
        this.mensaje = mensaje;
    }

    public boolean isEnviado() {
        return enviado;
    }

    public void setEnviado(boolean enviado) {
        this.enviado = enviado;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public void setVerificado(boolean verificado) {
        this.verificado = verificado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}

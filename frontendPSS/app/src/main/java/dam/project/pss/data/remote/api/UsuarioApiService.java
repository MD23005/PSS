package dam.project.pss.data.remote.api;

import java.util.List;

import dam.project.pss.data.remote.dto.request.UsuarioDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UsuarioApiService {

    @POST("api/usuarios/sync")
    Call<ApiResponse<UsuarioDto>> registrarUsuario(@Body UsuarioDto usuarioDto);

    @PUT("api/usuarios/sync")
    Call<ApiResponse<UsuarioDto>> actualizarUsuario( @Body UsuarioDto usuarioDto);

    @GET("api/usuarios/{id}")
    Call<ApiResponse<UsuarioDto>> obtenerUsuarioPorId(@Path("id") Long id);

    @GET("api/usuarios/")
    Call<ApiResponse<List<UsuarioDto>>> listarUsuarios();
}

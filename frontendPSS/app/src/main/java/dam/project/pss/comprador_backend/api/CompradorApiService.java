package dam.project.pss.comprador_backend.api;

import java.util.List;

import dam.project.pss.comprador_backend.dto.CompradorRegistroRequest;
import dam.project.pss.comprador_backend.dto.CompradorResponse;
import dam.project.pss.comprador_backend.dto.CrearOfertaRequest;
import dam.project.pss.comprador_backend.dto.OfertaResponse;
import dam.project.pss.comprador_backend.dto.SubastaResponse;
import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface CompradorApiService {

    @POST("api/compradores")
    Call<CompradorResponse> registrarComprador(
            @Body CompradorRegistroRequest request
    );

    @POST("api/v1/auth/comprador-login")
    Call<ApiResponse<AuthResponse>> loginComprador(
            @Body LoginRequest request
    );

    // Obtener todas las subastas disponibles.
    @GET("api/subastas")
    Call<List<SubastaResponse>> listarSubastas();

    // Obtener el detalle de una subasta.
    @GET("api/subastas/{id}")
    Call<SubastaResponse> obtenerSubasta(
            @Path("id") long id
    );

    // Registrar una oferta usando la identidad del JWT.
    @POST("api/ofertas")
    Call<OfertaResponse> registrarOferta(
            @Body CrearOfertaRequest request
    );

    // Consultar las ofertas del comprador autenticado.
    @GET("api/ofertas/mis-ofertas")
    Call<List<OfertaResponse>> obtenerMisOfertas();
}
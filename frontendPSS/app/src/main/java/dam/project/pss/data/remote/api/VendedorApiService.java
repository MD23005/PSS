package dam.project.pss.data.remote.api;

import java.util.List;

import dam.project.pss.data.remote.dto.request.VendedorDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface VendedorApiService {

    @POST("api/v1/vendedores")
    Call<ApiResponse<VendedorDto>> registrarVendedor(@Body VendedorDto vendedorDto);

    @PUT("api/v1/vendedores/{id}")
    Call<ApiResponse<VendedorDto>> actualizarVendedor(@Path("id") Long id, @Body VendedorDto vendedorDto);

    @GET("api/v1/vendedores/{id}")
    Call<ApiResponse<VendedorDto>> obtenerVendedorPorId(@Path("id") Long id);

    @GET("api/v1/vendedores")
    Call<ApiResponse<List<VendedorDto>>> listarVendedores();
}

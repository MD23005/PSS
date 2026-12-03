package dam.project.pss.data.remote.api;

import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.entity.Producto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ProductoApiService {

    @POST("api/productos/crear")
    Call<ApiResponse<Producto>> crearProducto(@Body Producto producto);
}

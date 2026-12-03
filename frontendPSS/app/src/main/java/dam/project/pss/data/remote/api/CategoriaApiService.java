package dam.project.pss.data.remote.api;

import java.util.List;

import dam.project.pss.database.entity.Categoria;
import retrofit2.Call;
import retrofit2.http.GET;

public interface CategoriaApiService {

    @GET("api/categorias")
    Call<List<Categoria>> listarCategorias();
}

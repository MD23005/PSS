package dam.project.pss.netutils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

public class internetVerifier{
    public static boolean existeConexionInternet(Context context){
        if (context == null) return false;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm == null) return false;

        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        if(nc == null) return false;

        return nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}

package dam.project.pss.netutils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;

import androidx.annotation.NonNull;

public class NetMonitor {
    private ConnectivityManager.NetworkCallback callback;
    private final Context context;

    public NetMonitor(Context context){
        this.context = context.getApplicationContext();
    }

    public void start(Runnable onOnline){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm == null) return;

        NetworkRequest req = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        callback = new ConnectivityManager.NetworkCallback(){
            @Override
            public void onAvailable(@NonNull Network network){
                if(onOnline != null) onOnline.run();
            }
        };
        cm.registerNetworkCallback(req,callback);
    }

    public void stop(){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm != null && callback != null){
            cm.unregisterNetworkCallback(callback);
            callback = null;
        }
    }
}

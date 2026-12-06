# Otimizacoes seguras para Compose, Coroutines e Servicos Android
-keepattributes *Annotation*
-dontwarn kotlinx.coroutines.**
-keepclassmembers class * extends android.app.Service {
    public void onCreate();
    public int onStartCommand(android.content.Intent, int, int);
    public void onDestroy();
}
-keepclassmembers class * extends android.service.quicksettings.TileService {
    public void onClick();
    public void onStartListening();
    public void onTileAdded();
}

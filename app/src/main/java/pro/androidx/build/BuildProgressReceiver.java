package pro.androidx.build;

public interface BuildProgressReceiver {
    void onProgress(String progress, int step);
}

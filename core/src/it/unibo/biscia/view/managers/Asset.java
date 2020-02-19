package it.unibo.biscia.view.managers;

public interface Asset<T> {
    String getName();

    String getPath();

    T getInfo();
}

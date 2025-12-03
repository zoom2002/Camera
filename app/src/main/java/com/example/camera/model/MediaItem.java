package com.example.camera.model;

public class MediaItem {
    private long id;
    private String path;
    private int type; // 0 for image, 1 for video
    private long timestamp;

    public MediaItem(long id, String path, int type, long timestamp) {
        this.id = id;
        this.path = path;
        this.type = type;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public String getPath() {
        return path;
    }

    public int getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

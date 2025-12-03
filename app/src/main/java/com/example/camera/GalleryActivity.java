package com.example.camera;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.camera.adapter.MediaAdapter;
import com.example.camera.db.MediaDao;
import com.example.camera.model.MediaItem;

import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView rvImages;
    private RecyclerView rvVideos;
    private MediaAdapter imagesAdapter;
    private MediaAdapter videosAdapter;
    private MediaDao mediaDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        rvImages = findViewById(R.id.rvImages);
        rvVideos = findViewById(R.id.rvVideos);

        rvImages.setLayoutManager(new GridLayoutManager(this, 3));
        rvVideos.setLayoutManager(new GridLayoutManager(this, 3));

        // Disable nested scrolling to ensure they scroll within the main ScrollView
        rvImages.setNestedScrollingEnabled(false);
        rvVideos.setNestedScrollingEnabled(false);

        mediaDao = new MediaDao(this);
        
        List<MediaItem> imagesList = mediaDao.getImages();
        List<MediaItem> videosList = mediaDao.getVideos();

        imagesAdapter = new MediaAdapter(this, imagesList);
        rvImages.setAdapter(imagesAdapter);

        videosAdapter = new MediaAdapter(this, videosList);
        rvVideos.setAdapter(videosAdapter);
    }
}

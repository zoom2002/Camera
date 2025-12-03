package com.example.camera;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.camera.db.MediaDao;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ViewMediaActivity extends AppCompatActivity {

    private ImageView ivFull;
    private VideoView videoView;
    private TextView tvTimestamp;
    private ImageButton btnDelete;

    private MediaDao mediaDao;
    private String path;
    private long id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_media);

        ivFull = findViewById(R.id.ivFull);
        videoView = findViewById(R.id.videoView);
        tvTimestamp = findViewById(R.id.tvTimestamp);
        btnDelete = findViewById(R.id.btnDelete);

        mediaDao = new MediaDao(this);

        path = getIntent().getStringExtra("path");
        int type = getIntent().getIntExtra("type", 0);
        long timestamp = getIntent().getLongExtra("timestamp", 0);
        id = getIntent().getLongExtra("id", -1);

        if (timestamp > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            tvTimestamp.setText(sdf.format(new Date(timestamp)));
            tvTimestamp.setVisibility(View.VISIBLE);
        } else {
            tvTimestamp.setVisibility(View.GONE);
        }

        if (type == 0) { // Photo
            ivFull.setVisibility(View.VISIBLE);
            videoView.setVisibility(View.GONE);
            Glide.with(this).load(path).into(ivFull);
        } else { // Video
            ivFull.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);
            videoView.setVideoPath(path);
            MediaController mediaController = new MediaController(this);
            videoView.setMediaController(mediaController);
            mediaController.setAnchorView(videoView);
            videoView.start();
        }

        btnDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Media")
                .setMessage("Are you sure you want to delete this item?")
                .setPositiveButton("Delete", (dialog, which) -> deleteCurrentMedia())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCurrentMedia() {
        if (id != -1) {
            // Delete from database
            mediaDao.deleteMedia(id);
            
            // Delete file
            if (path != null) {
                File file = new File(path);
                if (file.exists()) {
                    if (file.delete()) {
                        Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to delete file", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            // Finish activity and go back to gallery
            finish();
            Intent intent = new Intent(this, GalleryActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }
}

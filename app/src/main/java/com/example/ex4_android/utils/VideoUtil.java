package com.example.ex4_android.utils;

import android.app.Activity;
import android.content.Intent;
import android.provider.MediaStore;

import androidx.activity.result.ActivityResultLauncher;

public class VideoUtil {

    /**
     * Opens the gallery to select a video.
     */
    public static void openVideoChooser(ActivityResultLauncher<Intent> videoGalleryLauncher) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
        videoGalleryLauncher.launch(intent);
    }

    /**
     * Launches the camera to record a video.
     */
    public static void dispatchRecordVideoIntent(Activity activity, ActivityResultLauncher<Intent> videoCameraLauncher) {
        Intent takeVideoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        videoCameraLauncher.launch(takeVideoIntent);
    }
}

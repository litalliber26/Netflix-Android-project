package com.example.ex4_android.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageUtil {
    private static final String FILE_PROVIDER_AUTHORITY = "com.example.ex4_android.fileprovider";
    /**
     * Opens the gallery to select an image.
     */
    public static void openImageChooser(ActivityResultLauncher<Intent> galleryLauncher) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    /**
     * Creates a file to store the captured image in internal storage.
     */
    public static File createImageFile(Context context) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "JPEG_" + timeStamp + ".jpg";

            // Store images in internal app storage (cache)
            File storageDir = new File(context.getCacheDir(), "images");
            if (!storageDir.exists()) {
                storageDir.mkdirs();
            }

            return new File(storageDir, imageFileName);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /**
     * Launches the camera to capture an image.
     */
    public static void dispatchTakePictureIntent(Activity activity, Context context,
                                                 ActivityResultLauncher<Intent> cameraLauncher,
                                                 ImageUtilCallback callback) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File photoFile = createImageFile(context);

        if (photoFile != null) {
            Uri photoUri = FileProvider.getUriForFile(context, FILE_PROVIDER_AUTHORITY, photoFile);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            callback.onImageFileCreated(photoUri);
            cameraLauncher.launch(takePictureIntent);
        }
    }

    /**
     * Callback interface for handling image file URI.
     */
    public interface ImageUtilCallback {
        void onImageFileCreated(Uri photoUri);
    }
    public static Bitmap getBitmapFromURI(Context context, Uri uri) {
        try {

            InputStream input = context.getContentResolver().openInputStream(uri);
            if (input == null) {
                return null;
            }
            return BitmapFactory.decodeStream(input);
        }
        catch (FileNotFoundException e)
        {
            e.printStackTrace();
        }
        return null;
    }
    public static File saveBitmapIntoSDCardImage(Context context, Bitmap finalBitmap, String fileName) {
        File myDir = new File(context.getCacheDir().getAbsolutePath());

        File file = new File (myDir, fileName);

        try {
            FileOutputStream out = new FileOutputStream(file);
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }
}

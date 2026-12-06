package com.dranik.rxassistant;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;

import java.io.OutputStream;

public class RxDownloadBridge {
    private final Context context;

    public RxDownloadBridge(Context context) {
        this.context = context.getApplicationContext();
    }

    @JavascriptInterface
    public String savePrescriptionPng(String base64Png, String requestedName) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return "ERROR: Saving without storage permission requires Android 10 or newer.";
        }

        Uri savedUri = null;
        try {
            if (base64Png == null || base64Png.isEmpty()) {
                return "ERROR: The image data was empty.";
            }

            String safeName = requestedName == null ? "Prescription.png" : requestedName;
            safeName = safeName.replaceAll("[^A-Za-z0-9._-]", "_");
            if (!safeName.toLowerCase().endsWith(".png")) {
                safeName += ".png";
            }

            byte[] imageBytes = Base64.decode(base64Png, Base64.DEFAULT);
            if (imageBytes.length == 0) {
                return "ERROR: The PNG image was empty.";
            }

            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, safeName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/DrAnikRx");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            savedUri = context.getContentResolver().insert(collection, values);
            if (savedUri == null) {
                return "ERROR: Android could not create the file in Downloads.";
            }

            try (OutputStream output = context.getContentResolver().openOutputStream(savedUri)) {
                if (output == null) {
                    throw new IllegalStateException("Could not open the output file.");
                }
                output.write(imageBytes);
                output.flush();
            }

            ContentValues completed = new ContentValues();
            completed.put(MediaStore.MediaColumns.IS_PENDING, 0);
            context.getContentResolver().update(savedUri, completed, null, null);

            return "OK:Downloads/DrAnikRx/" + safeName;
        } catch (Exception error) {
            if (savedUri != null) {
                try {
                    context.getContentResolver().delete(savedUri, null, null);
                } catch (Exception ignored) {
                    // Best-effort cleanup of an incomplete file.
                }
            }
            String message = error.getMessage();
            return "ERROR:" + (message == null ? "Unknown Android save error." : message);
        }
    }
}

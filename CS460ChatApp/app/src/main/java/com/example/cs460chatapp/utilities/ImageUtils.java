package com.example.cs460chatapp.utilities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

/** Utility methods for storing profile images as Base64 strings. */
public final class ImageUtils {
    /** Prevents creation of utility-class instances. */
    private ImageUtils() { }

    /** Resizes and converts a Bitmap to a compact Base64 JPEG string. */
    public static String encode(Bitmap bitmap) {
        int width = 240;
        int height = Math.max(1, bitmap.getHeight() * width / Math.max(1, bitmap.getWidth()));
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, width, height, true);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        resized.compress(Bitmap.CompressFormat.JPEG, 70, output);
        return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
    }

    /** Converts a Base64 image string back to a Bitmap, or returns null if unavailable. */
    public static Bitmap decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) return null;
        try {
            byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (IllegalArgumentException error) {
            return null;
        }
    }
}

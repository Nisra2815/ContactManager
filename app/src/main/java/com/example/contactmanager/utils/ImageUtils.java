package com.example.contactmanager.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class ImageUtils {

    private static final int MAX_IMAGE_SIZE = 1024; // Max width/height in pixels
    private static final int JPEG_QUALITY = 85; // Compression quality

    /**
     * Create a new image file in app's internal storage
     */
    public static File createImageFile(Context context) throws IOException {
        File directory = new File(context.getFilesDir(), "contact_images");
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IOException("Failed to create directory for images");
            }
        }

        String fileName = "IMG_" + UUID.randomUUID().toString() + ".jpg";
        return new File(directory, fileName);
    }

    /**
     * Save a Bitmap to internal storage with compression
     */
    public static String saveBitmapToFile(Context context, Bitmap bitmap) throws IOException {
        // Resize if too large
        Bitmap resizedBitmap = resizeBitmap(bitmap, MAX_IMAGE_SIZE, MAX_IMAGE_SIZE);

        File file = createImageFile(context);
        FileOutputStream fos = new FileOutputStream(file);
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos);
        fos.flush();
        fos.close();

        // Recycle bitmaps to free memory
        if (resizedBitmap != bitmap) {
            resizedBitmap.recycle();
        }

        return file.getAbsolutePath();
    }

    /**
     * Save image from URI (gallery, drive, camera) to internal storage
     */
    public static String saveImageFromUri(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        if (inputStream == null) {
            throw new IOException("Unable to open image stream");
        }

        // Decode bitmap with options to avoid OOM
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(inputStream, null, options);
        inputStream.close();

        // Calculate sample size
        options.inSampleSize = calculateInSampleSize(options, MAX_IMAGE_SIZE, MAX_IMAGE_SIZE);
        options.inJustDecodeBounds = false;

        // Decode actual bitmap
        inputStream = context.getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
        inputStream.close();

        if (bitmap == null) {
            throw new IOException("Failed to decode image");
        }

        // Handle orientation
        bitmap = handleImageOrientation(context, uri, bitmap);

        // Save to file
        String savedPath = saveBitmapToFile(context, bitmap);
        bitmap.recycle();

        return savedPath;
    }

    /**
     * Handle image orientation based on EXIF data
     */
    private static Bitmap handleImageOrientation(Context context, Uri uri, Bitmap bitmap) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                ExifInterface exif = new ExifInterface(inputStream);
                int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_UNDEFINED);
                inputStream.close();

                return rotateBitmap(bitmap, orientation);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    /**
     * Rotate bitmap based on EXIF orientation
     */
    private static Bitmap rotateBitmap(Bitmap bitmap, int orientation) {
        Matrix matrix = new Matrix();

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.postScale(1, -1);
                break;
            default:
                return bitmap;
        }

        try {
            Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0,
                    bitmap.getWidth(), bitmap.getHeight(),
                    matrix, true);
            if (rotatedBitmap != bitmap) {
                bitmap.recycle();
            }
            return rotatedBitmap;
        } catch (OutOfMemoryError e) {
            e.printStackTrace();
            return bitmap;
        }
    }

    /**
     * Calculate appropriate sample size for bitmap loading
     */
    private static int calculateInSampleSize(BitmapFactory.Options options,
                                             int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    /**
     * Resize bitmap to fit within max dimensions
     */
    private static Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap;
        }

        float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    /**
     * Get Bitmap from URI (deprecated method kept for compatibility)
     */
    @Deprecated
    public static Bitmap getBitmapFromUri(Context context, Uri uri) throws IOException {
        return MediaStore.Images.Media.getBitmap(context.getContentResolver(), uri);
    }

    /**
     * Delete image file from storage
     */
    public static void deleteImageFile(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            File file = new File(imagePath);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (!deleted) {
                    file.deleteOnExit(); // Fallback
                }
            }
        }
    }

    /**
     * Check if file exists
     */
    public static boolean imageFileExists(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return false;
        }
        File file = new File(imagePath);
        return file.exists();
    }

    /**
     * Get file size in bytes
     */
    public static long getFileSize(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return 0;
        }
        File file = new File(imagePath);
        return file.exists() ? file.length() : 0;
    }
}
package com.attendance.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class QRUtils {

    /**
     * Generates a QR code image file.
     * @param data The data to encode in the QR code (e.g., student ID).
     * @param filePath The destination path where the QR image will be saved.
     * @param size The width and height of the square image.
     * @return true if successful, false otherwise.
     */
    public static boolean generateQRCode(String data, String filePath, int size) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    data, BarcodeFormat.QR_CODE, size, size, hints);

            Path path = new File(filePath).toPath();
            
            // Ensure the parent directory exists
            File parentDir = new File(filePath).getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            System.out.println("QR Code generated at: " + filePath);
            return true;
        } catch (WriterException | IOException e) {
            System.err.println("QR Generation Error: " + e.getMessage());
            return false;
        }
    }
}

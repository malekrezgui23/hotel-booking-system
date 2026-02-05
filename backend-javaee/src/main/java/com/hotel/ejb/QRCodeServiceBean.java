package com.hotel.ejb;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.ejb.Stateless;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class QRCodeServiceBean {

    private static final Logger LOGGER = Logger.getLogger(QRCodeServiceBean.class.getName());
    private static final String QR_CODE_DIRECTORY = "/opt/hotel-booking/qrcodes/";
    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;

    public String generateQRCode(String data, String fileName) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 
                                                      QR_CODE_WIDTH, QR_CODE_HEIGHT, hints);

            String filePath = QR_CODE_DIRECTORY + fileName + ".png";
            Path path = FileSystems.getDefault().getPath(filePath);
            
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            
            LOGGER.log(Level.INFO, "QR Code generated successfully: {0}", filePath);
            return filePath;
            
        } catch (WriterException | IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to generate QR Code", e);
            return null;
        }
    }

    public byte[] generateQRCodeBytes(String data) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 
                                                      QR_CODE_WIDTH, QR_CODE_HEIGHT, hints);

            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            return outputStream.toByteArray();
            
        } catch (WriterException | IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to generate QR Code bytes", e);
            return null;
        }
    }
}

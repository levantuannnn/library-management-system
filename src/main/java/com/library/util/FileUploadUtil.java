package com.library.util;

import com.library.exception.ValidationException;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

/** Upload anh bia sach: chi nhan jpeg/png/webp, toi da 5MB. Tra ve ten file da luu (tuong doi), null neu khong co file. */
public final class FileUploadUtil {

    public static final long MAX_SIZE = 5L * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private FileUploadUtil() {
    }

    public static String saveCoverImage(Part part, String uploadDir) throws ValidationException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String contentType = part.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new ValidationException("Anh bia chi chap nhan dinh dang JPEG, PNG hoac WebP");
        }
        if (part.getSize() > MAX_SIZE) {
            throw new ValidationException("Anh bia khong duoc vuot qua 5MB");
        }
        String submitted = part.getSubmittedFileName();
        String ext = extensionFor(contentType, submitted);
        String fileName = UUID.randomUUID() + ext;
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            part.write(dir.resolve(fileName).toString());
        } catch (IOException e) {
            throw new ValidationException("Khong luu duoc anh bia: " + e.getMessage());
        }
        return fileName;
    }

    private static String extensionFor(String contentType, String submittedName) {
        if (submittedName != null) {
            int dot = submittedName.lastIndexOf('.');
            if (dot >= 0) {
                String ext = submittedName.substring(dot).toLowerCase();
                if (ext.equals(".jpg") || ext.equals(".jpeg") || ext.equals(".png") || ext.equals(".webp")) {
                    return ext;
                }
            }
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}

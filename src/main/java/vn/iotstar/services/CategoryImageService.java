
package vn.iotstar.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CategoryImageService {

	private static final Path UPLOAD_DIR = Paths.get("uploads/categories");

	public String saveImage(MultipartFile file) {

		if (file == null || file.isEmpty()) {
			return null;
		}

		try {
			Files.createDirectories(UPLOAD_DIR);

			String originalName = file.getOriginalFilename();
			String extension = "";

			if (originalName != null && originalName.contains(".")) {
				extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
			}

			String fileName = UUID.randomUUID() + extension;

			Path destination = UPLOAD_DIR.resolve(fileName).normalize();

			Files.copy(file.getInputStream(), destination);

			return fileName;

		} catch (IOException e) {
			throw new RuntimeException("Không thể lưu ảnh danh mục: " + e.getMessage(), e);
		}
	}

	public void deleteImage(String fileName) {

		if (fileName == null || fileName.isBlank()) {
			return;
		}

		try {
			Path uploadRoot = UPLOAD_DIR.toAbsolutePath().normalize();
			Path filePath = uploadRoot.resolve(fileName).normalize();

			if (!filePath.startsWith(uploadRoot)) {
				throw new SecurityException("Đường dẫn ảnh không hợp lệ.");
			}

			Files.deleteIfExists(filePath);

		} catch (IOException e) {
			throw new RuntimeException("Không thể xóa ảnh danh mục: " + e.getMessage(), e);
		}
	}
}


package vn.iotstar.controllers;

import java.util.List;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.services.CategoryImageService;
import vn.iotstar.services.CategoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/category")
public class CategoryAPIController {

	private final CategoryService categoryService;
	private final CategoryImageService categoryImageService;

	public CategoryAPIController(CategoryService categoryService, CategoryImageService categoryImageService) {
		this.categoryService = categoryService;
		this.categoryImageService = categoryImageService;
	}

	@GetMapping
	public ResponseEntity<Response> getAllCategories() {

		List<Category> categories = categoryService.findAll();

		return ResponseEntity.ok(new Response(true, "Lấy danh sách danh mục thành công.", categories));
	}

	@GetMapping("/search")
	public ResponseEntity<Response> searchCategories(@RequestParam(required = false) String name,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		if (page < 0 || size <= 0 || size > 100) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "Page phải >= 0 và size phải từ 1 đến 100.", null));
		}

		PageRequest pageable = PageRequest.of(page, size, Sort.by("categoryId").ascending());

		Page<Category> result;

		if (name == null || name.isBlank()) {
			result = categoryService.findAll(pageable);
		} else {
			result = categoryService.findByCategoryNameContaining(name.trim(), pageable);
		}

		return ResponseEntity.ok(new Response(true, "Tìm kiếm và phân trang thành công.", result));
	}

	@PostMapping("/getCategory")
	public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {

		return categoryService.findById(id)
				.map(category -> ResponseEntity.ok(new Response(true, "Tìm thấy danh mục.", category)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new Response(false, "Không tìm thấy danh mục.", null)));
	}

	@PostMapping(value = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Response> addCategory(@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {

		if (categoryName == null || categoryName.isBlank()) {
			return ResponseEntity.badRequest().body(new Response(false, "Tên danh mục không được để trống.", null));
		}

		if (categoryService.findByCategoryName(categoryName.trim()).isPresent()) {
			return ResponseEntity.badRequest().body(new Response(false, "Tên danh mục đã tồn tại.", null));
		}

		if (!isValidImage(icon)) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "File icon phải là ảnh PNG, JPG, JPEG hoặc GIF.", null));
		}

		Category category = new Category();
		category.setCategoryName(categoryName.trim());

		if (icon != null && !icon.isEmpty()) {
			category.setIcon(categoryImageService.saveImage(icon));
		}

		Category savedCategory = categoryService.save(category);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new Response(true, "Thêm danh mục thành công.", savedCategory));
	}

	@PutMapping(value = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Response> updateCategory(@RequestParam("categoryId") Long categoryId,
			@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {

		if (categoryName == null || categoryName.isBlank()) {
			return ResponseEntity.badRequest().body(new Response(false, "Tên danh mục không được để trống.", null));
		}

		Category category = categoryService.findById(categoryId).orElse(null);

		if (category == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new Response(false, "Không tìm thấy danh mục.", null));
		}

		var duplicate = categoryService.findByCategoryName(categoryName.trim());

		if (duplicate.isPresent() && !duplicate.get().getCategoryId().equals(categoryId)) {
			return ResponseEntity.badRequest().body(new Response(false, "Tên danh mục đã tồn tại.", null));
		}

		if (!isValidImage(icon)) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "File icon phải là ảnh PNG, JPG, JPEG hoặc GIF.", null));
		}

		category.setCategoryName(categoryName.trim());

		String oldIcon = category.getIcon();

		if (icon != null && !icon.isEmpty()) {
			category.setIcon(categoryImageService.saveImage(icon));
		}

		Category updatedCategory = categoryService.save(category);

		if (icon != null && !icon.isEmpty() && oldIcon != null) {
			categoryImageService.deleteImage(oldIcon);
		}

		return ResponseEntity.ok(new Response(true, "Cập nhật danh mục thành công.", updatedCategory));
	}

	@DeleteMapping("/deleteCategory")
	public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {

		Category category = categoryService.findById(categoryId).orElse(null);

		if (category == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new Response(false, "Không tìm thấy danh mục.", null));
		}

		try {
			categoryService.deleteById(categoryId);

			if (category.getIcon() != null) {
				categoryImageService.deleteImage(category.getIcon());
			}

			return ResponseEntity.ok(new Response(true, "Xóa danh mục thành công.", null));

		} catch (DataIntegrityViolationException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new Response(false, "Không thể xóa danh mục vì đang được sản phẩm sử dụng.", null));
		}
	}

	private boolean isValidImage(MultipartFile file) {

		if (file == null || file.isEmpty()) {
			return true;
		}

		String contentType = file.getContentType();

		if (contentType == null) {
			return false;
		}

		Set<String> allowedTypes = Set.of("image/png", "image/jpeg", "image/gif");

		return allowedTypes.contains(contentType.toLowerCase());
	}
}

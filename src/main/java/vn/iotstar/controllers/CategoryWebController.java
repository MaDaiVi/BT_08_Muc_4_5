
package vn.iotstar.controllers;

import java.util.Optional;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.iotstar.entity.Category;
import vn.iotstar.services.CategoryImageService;
import vn.iotstar.services.CategoryService;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryWebController {

	private final CategoryService categoryService;
	private final CategoryImageService categoryImageService;

	@GetMapping
	public String listCategories(

			@RequestParam(defaultValue = "") String keyword,

			@RequestParam(defaultValue = "0") int page,

			@RequestParam(defaultValue = "5") int size,

			Model model) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("categoryId").descending());

		Page<Category> categoryPage;

		if (keyword == null || keyword.isBlank()) {
			categoryPage = categoryService.findAll(pageable);
		} else {
			categoryPage = categoryService.findByCategoryNameContaining(keyword.trim(), pageable);
		}

		model.addAttribute("categories", categoryPage);
		model.addAttribute("keyword", keyword);
		model.addAttribute("size", size);

		return "categories/list";
	}

	@GetMapping("/ajax")
	public String ajaxCategories() {
		return "categories/ajax";
	}

	@GetMapping("/create")
	public String createForm(Model model) {

		model.addAttribute("category", new Category());
		model.addAttribute("formTitle", "Thêm danh mục");

		return "categories/form";
	}

	@PostMapping(value = "/create", consumes = "multipart/form-data")
	public String create(

			@ModelAttribute("category") Category category,

			@RequestParam(value = "imageFile", required = false) MultipartFile imageFile,

			Model model,

			RedirectAttributes redirectAttributes) {

		try {

			if (category.getCategoryName() == null || category.getCategoryName().isBlank()) {

				model.addAttribute("formTitle", "Thêm danh mục");
				model.addAttribute("error", "Tên danh mục không được để trống.");

				return "categories/form";
			}

			String name = category.getCategoryName().trim();

			Optional<Category> existing = categoryService.findByCategoryName(name);

			if (existing.isPresent()) {

				model.addAttribute("formTitle", "Thêm danh mục");
				model.addAttribute("error", "Tên danh mục đã tồn tại.");

				return "categories/form";
			}

			category.setCategoryName(name);

			if (imageFile != null && !imageFile.isEmpty()) {

				if (!isValidImage(imageFile)) {
					model.addAttribute("formTitle", "Thêm danh mục");
					model.addAttribute("error", "Chỉ chấp nhận ảnh PNG, JPG, JPEG hoặc GIF.");

					return "categories/form";
				}

				category.setIcon(categoryImageService.saveImage(imageFile));
			}

			categoryService.save(category);

			redirectAttributes.addFlashAttribute("success", "Thêm danh mục thành công.");

			return "redirect:/categories";

		} catch (Exception e) {

			model.addAttribute("formTitle", "Thêm danh mục");
			model.addAttribute("error", "Không thể thêm danh mục: " + e.getMessage());

			return "categories/form";
		}
	}

	@GetMapping("/edit/{id}")
	public String editForm(@PathVariable Long id, Model model) {

		Category category = categoryService.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục."));

		model.addAttribute("category", category);
		model.addAttribute("formTitle", "Cập nhật danh mục");

		return "categories/form";
	}

	@PostMapping(value = "/edit/{id}", consumes = "multipart/form-data")
	public String update(

			@PathVariable Long id,

			@ModelAttribute("category") Category category,

			@RequestParam(value = "imageFile", required = false) MultipartFile imageFile,

			Model model,

			RedirectAttributes redirectAttributes) {

		try {

			Category existing = categoryService.findById(id)
					.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục."));

			if (category.getCategoryName() == null || category.getCategoryName().isBlank()) {

				model.addAttribute("category", existing);
				model.addAttribute("formTitle", "Cập nhật danh mục");
				model.addAttribute("error", "Tên danh mục không được để trống.");

				return "categories/form";
			}

			String name = category.getCategoryName().trim();

			Optional<Category> duplicate = categoryService.findByCategoryName(name);

			if (duplicate.isPresent() && !duplicate.get().getCategoryId().equals(id)) {

				existing.setCategoryName(name);

				model.addAttribute("category", existing);
				model.addAttribute("formTitle", "Cập nhật danh mục");
				model.addAttribute("error", "Tên danh mục đã tồn tại.");

				return "categories/form";
			}

			existing.setCategoryName(name);

			if (imageFile != null && !imageFile.isEmpty()) {

				if (!isValidImage(imageFile)) {

					model.addAttribute("category", existing);
					model.addAttribute("formTitle", "Cập nhật danh mục");
					model.addAttribute("error", "Chỉ chấp nhận ảnh PNG, JPG, JPEG hoặc GIF.");

					return "categories/form";
				}

				String oldImage = existing.getIcon();

				String newImage = categoryImageService.saveImage(imageFile);

				existing.setIcon(newImage);

				categoryService.save(existing);

				categoryImageService.deleteImage(oldImage);

			} else {

				categoryService.save(existing);
			}

			redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công.");

			return "redirect:/categories";

		} catch (Exception e) {

			redirectAttributes.addFlashAttribute("error", "Không thể cập nhật danh mục: " + e.getMessage());

			return "redirect:/categories";
		}
	}

	@GetMapping("/delete/{id}")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		try {

			Category category = categoryService.findById(id)
					.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục."));

			String oldImage = category.getIcon();

			categoryService.deleteById(id);

			categoryImageService.deleteImage(oldImage);

			redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công.");

		} catch (Exception e) {

			redirectAttributes.addFlashAttribute("error",
					"Không thể xóa danh mục. Có thể danh mục đang được sử dụng bởi sản phẩm.");
		}

		return "redirect:/categories";
	}

	private boolean isValidImage(MultipartFile file) {

		String contentType = file.getContentType();

		return contentType != null && (contentType.equals("image/png") || contentType.equals("image/jpeg")
				|| contentType.equals("image/gif"));
	}
}


package vn.iotstar.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.model.Response;
import vn.iotstar.services.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductAPIController {

	private final ProductService productService;

	@GetMapping
	public ResponseEntity<Response> getAllProducts(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		try {
			if (page < 0 || size <= 0) {
				return ResponseEntity.badRequest().body(new Response(false, "Page hoặc size không hợp lệ.", null));
			}

			Page<ProductDTO> products = productService.findAll(keyword, page, size);

			return ResponseEntity.ok(new Response(true, "Lấy danh sách sản phẩm thành công.", products));

		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(new Response(false, "Không thể lấy danh sách sản phẩm.", null));
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<Response> getProduct(@PathVariable Long id) {

		try {
			ProductDTO product = productService.findById(id);

			return ResponseEntity.ok(new Response(true, "Lấy thông tin sản phẩm thành công.", product));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new Response(false, "Không tìm thấy sản phẩm.", null));
		}
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Response> addProduct(@Valid @ModelAttribute ProductDTO dto, BindingResult result) {

		if (result.hasErrors()) {
			return ResponseEntity.badRequest()
					.body(new Response(false, result.getFieldError().getDefaultMessage(), null));
		}

		try {
			ProductDTO product = productService.create(dto);

			return ResponseEntity.status(HttpStatus.CREATED)
					.body(new Response(true, "Thêm sản phẩm thành công.", product));

		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "Không thể thêm sản phẩm: " + e.getMessage(), null));
		}
	}

	@PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Response> updateProduct(@PathVariable Long id, @Valid @ModelAttribute ProductDTO dto,
			BindingResult result) {

		if (result.hasErrors()) {
			return ResponseEntity.badRequest()
					.body(new Response(false, result.getFieldError().getDefaultMessage(), null));
		}

		try {
			ProductDTO product = productService.update(id, dto);

			return ResponseEntity.ok(new Response(true, "Cập nhật sản phẩm thành công.", product));

		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "Không thể cập nhật sản phẩm: " + e.getMessage(), null));
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Response> deleteProduct(@PathVariable Long id) {

		try {
			productService.delete(id);

			return ResponseEntity.ok(new Response(true, "Xóa sản phẩm thành công.", null));

		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "Không thể xóa sản phẩm: " + e.getMessage(), null));
		}
	}

	@DeleteMapping("/image/{imageId}")
	public ResponseEntity<Response> deleteProductImage(@PathVariable Long imageId) {

		try {
			Long productId = productService.deleteImage(imageId);

			return ResponseEntity.ok(new Response(true, "Xóa hình ảnh thành công.", productId));

		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(new Response(false, "Không thể xóa hình ảnh: " + e.getMessage(), null));
		}
	}
}


package vn.iotstar.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductImage;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.ProductImageRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.services.ProductService;

import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.entity.Category;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;

	private final CategoryRepository categoryRepository;

	private final ProductMapper productMapper;

	private final ProductImageRepository imageRepository;

	private static final Path UPLOAD_DIR = Paths.get("uploads/products");

	@Override
	@Transactional(readOnly = true)
	public Page<ProductDTO> findAll(String keyword, int page, int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

		Page<Product> products;

		if (keyword == null || keyword.isBlank()) {

			products = productRepository.findAll(pageable);

		} else {

			products = productRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
		}

		return products.map(productMapper::toDTO);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductDTO> findAllOrderByPriceAsc() {

		List<Product> products = productRepository.findAllByOrderByPriceAsc();

		return products.stream().map(productMapper::toDTO).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductDTO> findByCategoryId(Long categoryId) {

		List<Product> products = productRepository.findByCategory_CategoryId(categoryId);

		return products.stream().map(productMapper::toDTO).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<ProductDTO> findByCategoryId(Long categoryId, int page, int size) {
		Pageable pageable = PageRequest.of(page, size);

		Page<Product> products = productRepository.findByCategory_CategoryId(categoryId, pageable);

		return products.map(productMapper::toDTO);
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDTO findById(Long id) {

		Product product = productRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

		return productMapper.toDTO(product);
	}

	@Override
	public ProductDTO create(ProductDTO dto) {

		try {

			Product product = productMapper.toEntity(dto);

			if (dto.getCategoryId() != null) {
				Category category = categoryRepository.findById(dto.getCategoryId())
						.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

				product.setCategory(category);
			}

			Product saved = productRepository.save(product);

			saveImages(saved, dto.getImageFiles());

			Product result = productRepository.save(saved);

			return productMapper.toDTO(result);

		} catch (IOException e) {

			throw new RuntimeException("Không thể upload hình ảnh", e);
		}
	}

	@Override
	public ProductDTO update(Long id, ProductDTO dto) {

		try {

			Product product = productRepository.findById(id)
					.orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

			productMapper.updateEntity(dto, product);

			if (dto.getCategoryId() != null) {
				Category category = categoryRepository.findById(dto.getCategoryId())
						.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

				product.setCategory(category);
			} else {
				product.setCategory(null);
			}

			saveImages(product, dto.getImageFiles());

			Product updated = productRepository.save(product);

			return productMapper.toDTO(updated);

		} catch (IOException e) {

			throw new RuntimeException("Không thể upload hình ảnh", e);
		}
	}

	@Override
	public String saveImage(MultipartFile file) throws IOException {

		if (file == null || file.isEmpty()) {
			return null;
		}

		Files.createDirectories(UPLOAD_DIR);

		String originalName = file.getOriginalFilename();

		String extension = "";

		if (originalName != null && originalName.contains(".")) {

			extension = originalName.substring(originalName.lastIndexOf("."));
		}

		String fileName = UUID.randomUUID().toString() + extension;

		Path target = UPLOAD_DIR.resolve(fileName);
		Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

		return fileName;
	}

	@Override
	public void saveImages(Product product, List<MultipartFile> files) throws IOException {

		if (files == null || files.isEmpty()) {
			return;
		}

		int currentOrder = product.getImages().size();

		for (MultipartFile file : files) {

			if (file == null || file.isEmpty()) {
				continue;
			}

			String fileName = saveImage(file);

			boolean isPrimary = product.getImages().isEmpty();

			ProductImage image = ProductImage.builder().product(product).imageUrl(fileName).primary(isPrimary)
					.displayOrder(currentOrder++).createdAt(LocalDateTime.now()).build();

			product.getImages().add(image);
		}
	}

	@Override
	public void delete(Long id) {

		Product product = productRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

		if (product.getImages() != null) {

			for (ProductImage image : product.getImages()) {

				deleteFile(image.getImageUrl());
			}
		}
		productRepository.delete(product);
	}

	@Override
	public Long deleteImage(Long imageId) {

		ProductImage image = imageRepository.findById(imageId)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy hình ảnh"));

		Product product = image.getProduct();

		Long productId = product.getId();

		boolean wasPrimary = Boolean.TRUE.equals(image.getPrimary());

		deleteFile(image.getImageUrl());

		product.getImages().remove(image);

		imageRepository.delete(image);

		if (wasPrimary && !product.getImages().isEmpty()) {

			ProductImage newPrimary = product.getImages().get(0);

			newPrimary.setPrimary(true);
			newPrimary.setDisplayOrder(0);
		}

		return productId;
	}

	@Override
	public void deleteFile(String fileName) {

		if (fileName == null || fileName.isBlank()) {
			return;
		}

		try {

			Path uploadRoot = UPLOAD_DIR.toAbsolutePath().normalize();

			Path file = uploadRoot.resolve(fileName).normalize();

			if (!file.startsWith(uploadRoot)) {

				throw new SecurityException("Tên file không hợp lệ");
			}

			Files.deleteIfExists(file);

		} catch (IOException e) {

			System.err.println("Không thể xóa file: " + fileName);
		}
	}
}

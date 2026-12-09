
package vn.iotstar.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.services.CategoryService;
import vn.iotstar.services.ProductService;

import org.springframework.data.domain.Page;
import vn.iotstar.dto.ProductPage;
import vn.iotstar.dto.ProductDTO;

@Controller
public class GraphQLQueryController {

	private final ProductService productService;
	private final CategoryService categoryService;

	public GraphQLQueryController(ProductService productService, CategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

	@QueryMapping
	public List<ProductDTO> products() {
		Page<ProductDTO> page = productService.findAll(null, 0, 100);

		return page.getContent();
	}

	@QueryMapping
	public List<ProductDTO> productsByPriceAsc() {
		return productService.findAllOrderByPriceAsc();
	}

	@QueryMapping
	public List<ProductDTO> productsByCategory(@Argument Long categoryId) {

		return productService.findByCategoryId(categoryId);
	}

	@QueryMapping
	public List<ProductDTO> searchProducts(@Argument String keyword) {
		Page<ProductDTO> page = productService.findAll(keyword, 0, 100);

		return page.getContent();
	}

	@QueryMapping
	public ProductPage productsPage(@Argument String keyword, @Argument Integer page, @Argument Integer size) {

		int currentPage = (page == null) ? 0 : page;
		int pageSize = (size == null) ? 10 : size;

		Page<ProductDTO> result = productService.findAll(keyword, currentPage, pageSize);

		return new ProductPage(result.getContent(), result.getTotalPages(), result.getTotalElements(),
				result.getNumber(), result.getSize());
	}

	@QueryMapping
	public List<Category> searchCategories(@Argument String keyword) {

		return categoryService.findAll().stream().filter(category -> category.getCategoryName() != null
				&& category.getCategoryName().toLowerCase().contains(keyword.toLowerCase())).toList();
	}

	@QueryMapping
	public ProductDTO product(@Argument Long id) {
		return productService.findById(id);
	}

	@QueryMapping
	public List<Category> categories() {
		return categoryService.findAll();
	}

	@QueryMapping
	public Category category(@Argument Long id) {
		return categoryService.findById(id).orElse(null);
	}

	@QueryMapping
	public ProductPage productsByCategoryPage(@Argument Long categoryId, @Argument Integer page,
			@Argument Integer size) {

		int currentPage = (page == null) ? 0 : page;
		int pageSize = (size == null) ? 5 : size;

		Page<ProductDTO> result = productService.findByCategoryId(categoryId, currentPage, pageSize);

		return new ProductPage(result.getContent(), result.getTotalPages(), result.getTotalElements(),
				result.getNumber(), result.getSize());
	}
}

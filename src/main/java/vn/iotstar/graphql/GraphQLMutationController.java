
package vn.iotstar.graphql;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.services.ProductService;

import vn.iotstar.entity.Category;
import vn.iotstar.services.CategoryService;

@Controller
public class GraphQLMutationController {

	private final ProductService productService;

	private final CategoryService categoryService;

	public GraphQLMutationController(ProductService productService, CategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

	@MutationMapping
	public ProductDTO createProduct(@Argument("input") ProductDTO input) {

		return productService.create(input);
	}

	@MutationMapping
	public ProductDTO updateProduct(@Argument Long id, @Argument("input") ProductDTO input) {

		return productService.update(id, input);
	}

	@MutationMapping
	public Boolean deleteProduct(@Argument Long id) {
		productService.delete(id);
		return true;
	}

	@MutationMapping
	public Category createCategory(@Argument("input") Category input) {

		return categoryService.save(input);
	}

	@MutationMapping
	public Category updateCategory(@Argument Long id, @Argument("input") Category input) {

		Category category = categoryService.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

		category.setCategoryName(input.getCategoryName());
		category.setIcon(input.getIcon());

		return categoryService.save(category);
	}

	@MutationMapping
	public Boolean deleteCategory(@Argument Long id) {
	    categoryService.deleteById(id);
	    return true;
	}
}

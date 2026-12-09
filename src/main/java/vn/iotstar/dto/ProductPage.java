
package vn.iotstar.dto;

import java.util.List;

public class ProductPage {

	private List<ProductDTO> content;
	private int totalPages;
	private long totalElements;
	private int number;
	private int size;

	public ProductPage(List<ProductDTO> content, int totalPages, long totalElements, int number, int size) {
		this.content = content;
		this.totalPages = totalPages;
		this.totalElements = totalElements;
		this.number = number;
		this.size = size;
	}

	public List<ProductDTO> getContent() {
		return content;
	}

	public int getTotalPages() {
		return totalPages;
	}

	public long getTotalElements() {
		return totalElements;
	}

	public int getNumber() {
		return number;
	}

	public int getSize() {
		return size;
	}
}

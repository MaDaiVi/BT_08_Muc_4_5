package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import vn.iotstar.entity.Product;
import org.springframework.data.domain.Sort;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );
    
    List<Product> findAllByOrderByPriceAsc();
    
    List<Product> findByCategory_CategoryId(Long categoryId);
    
    Page<Product> findByCategory_CategoryId(Long categoryId, Pageable pageable);
}
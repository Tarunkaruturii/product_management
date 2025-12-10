package com.example.product_management.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.example.product_management.dto.ProductDTO;
import com.example.product_management.model.Product;

public interface ProductService {
	Product saveProduct(Product product);
	List<Product> getAllProducts();
	Product getProductById(Long id);
	Product updateProduct(Long id, Product product);
	void deleteProduct(Long id);
	
	 ProductDTO convertToDTO(Product product) ; 
	 Product convertToEntity(ProductDTO dto);
	 Page<ProductDTO> getAllProductss(int page,int size,String sortBy);
	 List<ProductDTO> convertToDTO(List<Product> products);
	 List<ProductDTO> searchByName(String name);
	 List<ProductDTO> searchByKeyword(String keyword);
	 List<ProductDTO> searchByCategory(String category);
	 List<ProductDTO> searchByPriceRange(double min, double max);
}

package com.example.product_management.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.product_management.dto.ProductDTO;
import com.example.product_management.exception.ProductNotFoundException;
import com.example.product_management.model.Product;
import com.example.product_management.repository.ProductRepository;
import com.example.product_management.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService{

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private ProductRepository productRepository;

	@Override
	public Product saveProduct(Product product) {
		// TODO Auto-generated method stub
		return productRepository.save(product);
	}

	@Override
	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		return productRepository.findAll();
	}

	@Override
	public Product getProductById(Long id) {
		// TODO Auto-generated method stub
		return productRepository.findById(id).orElseThrow(()-> new ProductNotFoundException("Product Not Fount with given :"+id));
	}

	@Override
	public Product updateProduct(Long id, Product product) {
		// TODO Auto-generated method stub
		Product existingProduct=getProductById(id);
		existingProduct.setName(product.getName());
		existingProduct.setCategory(product.getCategory());
		existingProduct.setPrice(product.getPrice());
		return productRepository.save(existingProduct);
	}

	@Override
	public void deleteProduct(Long id) {
		
		productRepository.deleteById(id);
	}
	


	
	  public ProductDTO convertToDTO(Product product) { 
		  return modelMapper.map(product, ProductDTO.class); }
	  
	  public Product convertToEntity(ProductDTO dto) { 
		  return modelMapper.map(dto, Product.class); 
		  }
	  
	  @Override
	    public List<ProductDTO> convertToDTO(List<Product> products) {
	        // Use Java Streams to map each Product to a ProductDTO
	        return products.stream()
	                .map(this::convertToDTO) // Reuses the single-object conversion method
	                .collect(Collectors.toList());
	    }

	  @Override
	  public Page<ProductDTO> getAllProductss(int page,int size,String sortBy) {
		  PageRequest pageable=PageRequest.of(page, size, Sort.by(sortBy));
		  Page<Product> productPage=productRepository.findAll(pageable);

		  return productPage.map(this::convertToDTO);
	  }

	  @Override
	  public List<ProductDTO> searchByName(String name) {
	      return productRepository.findByNameContainingIgnoreCase(name)
	              .stream()
	              .map(this::convertToDTO)
	              .toList();
	  }

	  @Override
	  public List<ProductDTO> searchByKeyword(String keyword) {
	      return productRepository
	              .findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(keyword, keyword)
	              .stream()
	              .map(this::convertToDTO)
	              .toList();
	  }

	  @Override
	  public List<ProductDTO> searchByCategory(String category) {
	      return productRepository.findByCategoryIgnoreCase(category)
	              .stream()
	              .map(this::convertToDTO)
	              .toList();
	  }

	  @Override
	  public List<ProductDTO> searchByPriceRange(double min, double max) {
	      return productRepository.findByPriceBetween(min, max)
	              .stream()
	              .map(this::convertToDTO)
	              .toList();
	  }

	
}

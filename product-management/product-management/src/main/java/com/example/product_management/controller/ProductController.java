package com.example.product_management.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.product_management.dto.ApiResponse;
import com.example.product_management.dto.ProductDTO;
import com.example.product_management.model.Product;
import com.example.product_management.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	@Autowired
	private ProductService productService;
	
	/*
	
	  @PostMapping
	  public Product addProduct(@Valid @RequestBody Product product) {
	  return productService.saveProduct(product); 
	  }
	 
	  */
    
	
	/*
	 * @PostMapping public ProductDTO addProduct(@Valid @RequestBody ProductDTO
	 * productDTO) {
	 * 
	 * Product product = productService.convertToEntity(productDTO); Product saved =
	 * productService.saveProduct(product);
	 * 
	 * return productService.convertToDTO(saved); }
	 */
	  @PostMapping
	    public ApiResponse<ProductDTO> addProduct(@Valid @RequestBody ProductDTO productDTO) {

	        Product product = productService.convertToEntity(productDTO);
	        Product saved = productService.saveProduct(product);

	        ProductDTO responseDTO = productService.convertToDTO(saved);

	        return new ApiResponse<>(true, "Product created successfully", responseDTO);
	    }
	 
/*
	
    @GetMapping
    public List<Product> getAllProducts() {
    	return productService.getAllProducts();
    }
  */
	
/*
 * @GetMapping public List<ProductDTO> getAllProducts() { return
 * productService.getAllProducts() .stream() .map(productService::convertToDTO)
 * .toList(); }
 */
	@GetMapping
    public ApiResponse< List<ProductDTO> > getAllProductss() {
    	
    	List<Product> P = productService.getAllProducts();
    	List<ProductDTO> prod = productService.convertToDTO(P);
    	
        return new ApiResponse <>(true,"records fetched successfully",prod);
    }
    

    /*
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
    	return productService.getProductById(id);
    }
    */
    
   /* @GetMapping("/{id}")
    public ProductDTO getProductById(@PathVariable Long id) {
    	return productService.convertToDTO(productService.getProductById(id));
    }
    */
	
    @GetMapping("/{id}")
    public ApiResponse<ProductDTO> getProductById(@PathVariable Long id) {
    	Product p = productService.getProductById(id);
    	ProductDTO prod = productService.convertToDTO(p);
    	return new ApiResponse<>(true,"products fetched successfully",prod);
    }
    
	/*
	 * @PutMapping("/{id}") public Product updateProduct(@PathVariable Long
	 * id, @Valid @RequestBody Product product) { return
	 * productService.updateProduct(id, product); }
	 */
    //
    @PutMapping("/{id}")
    public ApiResponse<ProductDTO> updateProducts(@PathVariable Long id, @Valid @RequestBody ProductDTO product) {
    	Product prod = productService.convertToEntity(product);
    	Product p = productService.updateProduct(id, prod);
    	ProductDTO pr  = productService.convertToDTO(p);
    	return new ApiResponse<>(true,"Updated Successfully", pr);
    }
    //
    @DeleteMapping("/{id}")
    public ApiResponse deleteProduct(@PathVariable Long id) {
    	productService.deleteProduct(id);
    	return new ApiResponse<>(true,"Deleted Successfully", id);
    }
    
    @GetMapping("/pagination")
    public Page<ProductDTO> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        return productService.getAllProductss(page, size, sortBy);
    }

    @GetMapping("/search/name/{name}")
    public ApiResponse<List<ProductDTO>> searchByName(@PathVariable String name) {
        return new ApiResponse<>(true,"product fetched by name successfully",productService.searchByName(name));
    }

    @GetMapping("/search/keyword/{keyword}")
    public ApiResponse<List<ProductDTO>> searchByKeyword(@PathVariable String keyword) {
        return new ApiResponse<>(true,"product fetched by Keyword successfully",productService.searchByKeyword(keyword));
    }

    @GetMapping("/search/category/{category}")
    public ApiResponse<List<ProductDTO>> searchByCategory(@PathVariable String category) {
        return new ApiResponse<>(true,"product fetched by Category successfully",productService.searchByCategory(category));
    }

    @GetMapping("/search/price")
    public ApiResponse<List<ProductDTO>> searchByPrice(
            @RequestParam double min,
            @RequestParam double max) {
        return new ApiResponse<>(true,"product fetched by Price successfully",productService.searchByPriceRange(min, max));
    }

}

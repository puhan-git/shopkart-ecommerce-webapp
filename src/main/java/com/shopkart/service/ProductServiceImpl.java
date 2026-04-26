package com.shopkart.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;


import com.shopkart.model.Product;
import com.shopkart.repository.ProductRepository;
@Service
public class ProductServiceImpl implements ProductService{
	
	@Autowired
	private ProductRepository productRepository;

	@Override
	public Product saveProduct(Product product) {
	
		return productRepository.save(product);
	}

	
	@Override
	public List<Product> getAllproducts() {
		
		return productRepository.findAll();
	}


	@Override
	public Boolean deleteProduct(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		  if(!ObjectUtils.isEmpty(product)) {
			  productRepository.delete(product);
			  return true;
		  }
		return false;
	}


	@Override
	public Product getProductById(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		return product;
	}


	@Override
	public Product updateProduct(Product product,MultipartFile file) {
		
		 Product dbproduct = getProductById(product.getId());
		 
		 String imagename = file.isEmpty() ? dbproduct.getImage(): file.getOriginalFilename();
		 dbproduct.setTitle(product.getTitle());
		 dbproduct.setDescription(product.getDescription());
		 dbproduct.setCategory(product.getCategory());
		 dbproduct.setPrice(product.getPrice());
		 dbproduct.setStock(product.getStock());
		 dbproduct.setImage(imagename);
		 dbproduct.setIsActive(product.getIsActive());
		 dbproduct.setDiscount(product.getDiscount());
		 
		 //5=100*(5/100); 100-5=95(Discount Module)
		 Double discount = product.getPrice()*(product.getDiscount()/100.0);
		 Double discountprice = product.getPrice()-discount;
		 dbproduct.setDiscountprice(discountprice);
		 
		 
		 Product updateproduct = productRepository.save(dbproduct);
		 
		 if(!ObjectUtils.isEmpty(updateproduct)) {
			 
			 if(!file.isEmpty()) {
				 try {
				    File savefile = new ClassPathResource("static/img").getFile();
					
					Path path = Paths.get(savefile.getAbsolutePath()+File.separator+"Product"+File.separator+file.getOriginalFilename());
					
					Files.copy(file.getInputStream(), path,StandardCopyOption.REPLACE_EXISTING);
					
			 }catch(Exception e) {
				 e.printStackTrace();
			 }
		 }
		  return product;
	   } 
		return null;
	}


	@Override
	public List<Product> getAllActiveProducts(String category) {
		 List<Product> products =null;
		if(ObjectUtils.isEmpty(category)) {
			products = productRepository.findByIsActiveTrue();//show all active product
		}else {
			products= productRepository.findByCategory(category);
		}
	 
		return products;
	}

}

 package com.shopkart.service;



import java.util.List;

import com.shopkart.model.Category;

public interface CategoryService {
	
	public Category saveCategory(Category category);
	
	public Boolean exitCategory(String name);
	
	public List<Category> getAllCategory();
	
	public void removeSessionMessage();
	
	public Boolean deleteCategory(int id);
	
	public Category getCategoryById(int id);
	
	public List<Category> getAllisActiveCategory();
}

package com.shopkart.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.shopkart.model.Category;
import com.shopkart.repository.CategoryRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Service
public class CategoryServiceImpl implements CategoryService{
	
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	
	@Override
	public Category saveCategory(Category category) {
		return categoryRepository.save(category);
	}


	@Override
	public List<Category> getAllCategory() {
		return categoryRepository.findAll();
	}


	@Override
	public Boolean exitCategory(String name) {
		
		return categoryRepository.existsByName(name);
	}
	

//	type casting(ctrl+1)
	@Override
	public void removeSessionMessage() {
		HttpServletRequest request = ((ServletRequestAttributes)(RequestContextHolder.getRequestAttributes())).getRequest();
		HttpSession session = request.getSession();
		session.removeAttribute("successmsg");
		session.removeAttribute("errormsg");
		
	}


	@Override
	public Boolean deleteCategory(int id) {
		Category category = categoryRepository.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(category)) {
			categoryRepository.delete(category);
			return true;
		}
		return false;
	}


	@Override
	public Category getCategoryById(int id) {
		Category category = categoryRepository.findById(id).orElse(null);
		return category;
	}


	@Override
	public List<Category> getAllisActiveCategory() {
		List<Category> Categories = categoryRepository.findByIsActiveTrue();
		return Categories;
	}


	
}

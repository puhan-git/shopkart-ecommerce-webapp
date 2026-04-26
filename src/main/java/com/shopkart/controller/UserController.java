package com.shopkart.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.shopkart.model.Category;
import com.shopkart.model.UserDtls;
import com.shopkart.service.CategoryService;
import com.shopkart.service.UserService;


@Controller
@RequestMapping("/user")
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CategoryService categoryService;
	
	@GetMapping("/")
	public String home() {
		return "user/home";
		
	}
	@ModelAttribute
	public String userdetails(Principal p,Model m) {
		if(p!=null) {
			String email = p.getName();
			UserDtls userdtls = userService.getUserByEmail(email);
			m.addAttribute("user",userdtls);
		}
		List<Category> allisActiveCategory = categoryService.getAllisActiveCategory();
		m.addAttribute("category", allisActiveCategory);
		return null;
		
	}
}

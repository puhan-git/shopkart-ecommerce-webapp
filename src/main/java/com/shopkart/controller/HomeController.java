package com.shopkart.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.shopkart.model.Category;
import com.shopkart.model.Product;
import com.shopkart.model.UserDtls;
import com.shopkart.service.CategoryService;
import com.shopkart.service.ProductService;
import com.shopkart.service.UserService;
import com.shopkart.util.CommonUtils;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@Autowired
	private UserService userService;
	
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

	@GetMapping("/")
	public String index() {
		return "index";
	}

	@GetMapping("/signin")
	public String login() {
		return "login";
	}

	@GetMapping("/signup")
	public String signup() {
		return "signup";
	}

	@GetMapping("/product")
	public String product(Model model, @RequestParam(value = "category", defaultValue = "") String category) {
		System.out.println("category=" + category);
		List<Category> categories = categoryService.getAllisActiveCategory();
		List<Product> products = productService.getAllActiveProducts(category);
		model.addAttribute("categories", categories);
		model.addAttribute("products", products);
		model.addAttribute("paramvalue", category);
		return "product";
	}

	@GetMapping("/view_product/{id}")
	public String view_product(@PathVariable int id, Model model) {
		Product productById = productService.getProductById(id);
		model.addAttribute("product", productById);
		return "view_product";
	}

	@PostMapping("/saveuser")
	public String saveuser(@ModelAttribute UserDtls user, @RequestParam("img") MultipartFile file,HttpSession session) throws IOException {

		String imagename = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
		user.setProfileImage(imagename);

		UserDtls saveuser = userService.saveuser(user);
		if (!ObjectUtils.isEmpty(saveuser)) {
			if(!file.isEmpty()) {
				File savefile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(savefile.getAbsolutePath() + File.separator + "Product" + File.separator
						+ file.getOriginalFilename());
				System.out.println(path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}
			session.setAttribute("successmsg", "Register Successfully..");
		}else {
			session.setAttribute("errormsg", "somthing wrong");
		}
			
		return"redirect:/signup";
	}
	
	//forgot password code
	
	@GetMapping("/forgot_password")
	public String showforgotpassword() {
		return "forgot_password";
		
	}
	
	@PostMapping("/forgot_password")
	public String processforgotpassword(@RequestParam String email,HttpSession session) {
		UserDtls userByEmail = userService.getUserByEmail(email);
		if(ObjectUtils.isEmpty(userByEmail)) {
			
			session.setAttribute("errormsg", "Invalid User");
		}else {
			
			Boolean sendemail = CommonUtils.sendemail();
			
			if(sendemail) {
				session.setAttribute("successmsg", "please check your email.Password link sent");
			}else {
				session.setAttribute("errormsg", "somthing wrong on server ! email not sent");
			}
			
		}
		
		return "redirect:/forgot_password";
		
	}
	@GetMapping("/reset_password")
	public String resetpassword() {
		return "reset_password";
		
	}
	
}

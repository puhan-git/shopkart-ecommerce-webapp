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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.shopkart.model.Category;
import com.shopkart.model.Product;
import com.shopkart.model.UserDtls;
import com.shopkart.service.CategoryService;

import com.shopkart.service.ProductService;
import com.shopkart.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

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
		return "admin/index";
	}

	@GetMapping("/category")
	public String category(Model model) {
		model.addAttribute("category", categoryService.getAllCategory());
		return "/admin/category";
	}

	@PostMapping("/saveCategory")
	public String savecategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		String imagename = file != null ? file.getOriginalFilename() : "default.jpg";
		category.setImageName(imagename);

		Boolean exitCategory = categoryService.exitCategory(category.getName());
		if (exitCategory) {
			session.setAttribute("errormsg", "Category name already exists");
		} else {

			Category saveCategory = categoryService.saveCategory(category);

			if (ObjectUtils.isEmpty(saveCategory)) {
				session.setAttribute("errormsg", "Not saved:internal server error");
			} else {
				File savefile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(savefile.getAbsolutePath() + File.separator + "Category" + File.separator
						+ file.getOriginalFilename());
				System.out.println(path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				session.setAttribute("successmsg", "Saved Successfully..");
			}
		}

		return "redirect:/admin/category";

	}

	@GetMapping("/deleteCategory/{id}")
	public String deleteCategory(@PathVariable int id, HttpSession session) {
		Boolean deleteCategory = categoryService.deleteCategory(id);
		if (deleteCategory) {
			session.setAttribute("successmsg", "Category delete successfully..");
		} else {
			session.setAttribute("errormsg", "Something wrong on server");
		}
		return "redirect:/admin/category";
	}

	@GetMapping("/loadEditCategory/{id}")
	public String loadEditcategory(@PathVariable int id, Model model) {
		model.addAttribute("category", categoryService.getCategoryById(id));
		return "admin/edit_category";
	}

	@PostMapping("/updateCategory")
	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {
		Category oldCategory = categoryService.getCategoryById(category.getId());
		String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();

		if (!ObjectUtils.isEmpty(category)) {
			oldCategory.setName(category.getName());
			oldCategory.setIsActive(category.getIsActive());
			oldCategory.setImageName(imageName);
		}
		Category updateCategory = categoryService.saveCategory(oldCategory);
		if (!ObjectUtils.isEmpty(updateCategory)) {
			if (!file.isEmpty()) {
				File savefile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(savefile.getAbsolutePath() + File.separator + "Category" + File.separator
						+ file.getOriginalFilename());
//				System.out.println(path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}
			session.setAttribute("successmsg", "Category Update Successfully...");
		} else {
			session.setAttribute("errormsg", "Something wrong on server");
		}

		return "redirect:/admin/loadEditCategory/" + category.getId();
	}

	@GetMapping("/addproduct")
	public String addproduct(Model model) {
		List<Category> Category = categoryService.getAllCategory();
		model.addAttribute("Categories", Category);
		return "admin/add_product";
	}

	@PostMapping("/saveproduct")
	public String saveproduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
		product.setImage(imageName);

		product.setDiscount(0);
		product.setDiscountprice(product.getPrice());

		Product saveproduct = productService.saveProduct(product);

		if (!ObjectUtils.isEmpty(saveproduct)) {
			File savefile = new ClassPathResource("static/img").getFile();

			Path path = Paths.get(savefile.getAbsolutePath() + File.separator + "Product" + File.separator
					+ file.getOriginalFilename());
//			System.out.println(path);
			Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			session.setAttribute("successmsg", "Product Saved Successfully..");
		} else {
			session.setAttribute("errormsg", "Something wrong on server");
		}

		return "redirect:/admin/addproduct";
	}

	@GetMapping("/viewproducts")
	public String viewproduct(Model model) {
		// used to pass data from controller to view
		model.addAttribute("products", productService.getAllproducts());
		return "admin/view_product";
	}

	@GetMapping("/deleteProduct/{id}")
	public String deleteproduct(@PathVariable int id, Model model, HttpSession session) {
		Boolean deleteProduct = productService.deleteProduct(id);
		if (deleteProduct) {
			session.setAttribute("successmsg", "product delete Successfully..");
		} else {
			session.setAttribute("errormsg", "Somthing error in server");
		}
		return "redirect:/admin/viewproducts";

	}

	@GetMapping("/loadEditproduct/{id}")
	public String editproduct(@PathVariable int id, Model model) {
		model.addAttribute("product", productService.getProductById(id));
		model.addAttribute("Categories", categoryService.getAllCategory());
		return "/admin/edit_product";

	}

	@PostMapping("/updateproduct")
	public String updateproduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile file,
			HttpSession session) {
		if (product.getDiscount() < 0 || product.getDiscount() > 100) {
			session.setAttribute("errormsg", "Invalid Discount");
		} else {

			Product updateProduct = productService.updateProduct(product, file);
			if (!ObjectUtils.isEmpty(updateProduct)) {
				session.setAttribute("successmsg", "product update successfully");
			} else {
				session.setAttribute("errormsg", "somthing error on server");
			}
		}
		return "redirect:/admin/loadEditproduct/" + product.getId();

	}
	
	@GetMapping("/users")
	public String loadusers(Model m) {
		List<UserDtls> allUser = userService.getAllUser("ROLE_USER");
		m.addAttribute("users", allUser );
		
		return "/admin/users";
		
	}
	@GetMapping("/updatests")
	public String userAccountStatus(@RequestParam Boolean status,@RequestParam Integer id,HttpSession session) {
		Boolean f = userService.updateAccountStatus(status,id);
		if(f) {
			session.setAttribute("successmsg", "Account Status Updated.");
		}else {
			session.setAttribute("errormsg", "somthing error on server");
		}
		
		return "redirect:/admin/users";
		
	}

}

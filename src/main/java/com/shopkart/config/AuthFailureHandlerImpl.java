package com.shopkart.config;


import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.shopkart.model.UserDtls;
import com.shopkart.repository.UserRepository;
import com.shopkart.service.UserService;
import com.shopkart.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;



@Component
public class AuthFailureHandlerImpl  extends SimpleUrlAuthenticationFailureHandler{
	
	@Autowired
	private UserRepository userRepository;
	
     @Autowired
	private UserService userService;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {
		  String email = request.getParameter("username");
		  
		  UserDtls userDtls = userRepository.findByEmail(email);
		  if(userDtls.getIsEnable()) {
			  
			  if(userDtls.getAccountNonLocked()) {
			    
				  if(userDtls.getFailedAttempt()< AppConstant.ATTEMPT_TIME) {
					  userService.increasefaildAttempt(userDtls);
				  }else {
					  userService.userAccountLock(userDtls);
					  exception = new LockedException("Your account is Locked ! failed attempt 3"); 
				  }
			  }else {
				  
				  if(userService.unLockAccountTimeExpried(userDtls)){
					  exception = new LockedException("Your account is UnLocked Try to Login");
				  }else {
					  exception = new LockedException("Your account is Locked please try after some time");
				  }
				
			  }
		  }else {
			  exception = new LockedException("Your account is InActive");
		  }
		  super.setDefaultFailureUrl("/signin?error");
		super.onAuthenticationFailure(request, response, exception);
	}
    
}

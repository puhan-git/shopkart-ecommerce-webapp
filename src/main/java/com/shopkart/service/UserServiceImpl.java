package com.shopkart.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopkart.model.UserDtls;
import com.shopkart.repository.UserRepository;
import com.shopkart.util.AppConstant;


@Service
public class UserServiceImpl implements UserService{
	
    @Autowired
	private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
	
	
	@Override
	public UserDtls saveuser(UserDtls user) {
		user.setRole("ROLE_USER");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);
		
		
		String encodepassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(encodepassword);
		UserDtls saveuser = userRepository.save(user);
		return saveuser;
	}


	@Override
	public UserDtls getUserByEmail(String email) {
	
		return userRepository.findByEmail(email);
	}


	@Override
	public List<UserDtls> getAllUser(String role) {
	
		return userRepository.findByRole(role);
	}


	@Override
	public Boolean updateAccountStatus(Boolean status, Integer id) {
		Optional<UserDtls> findusers = userRepository.findById(id);
		if(findusers.isPresent()) {
			UserDtls userDtls = findusers.get();
			userDtls.setIsEnable(status);
			userRepository.save(userDtls);
			return true;
		}
		return false;
	}


	@Override
	public void increasefaildAttempt(UserDtls user) {
		int attempt = user.getFailedAttempt()+1;
		user.setFailedAttempt(attempt);
		userRepository.save(user);
		
	}


	@Override
	public void userAccountLock(UserDtls user) {
		user.setAccountNonLocked(false);
		user.setLockTime(new Date());
		userRepository.save(user);
		
	}


	@Override
	public Boolean unLockAccountTimeExpried(UserDtls user) {
		long lockTime = user.getLockTime().getTime();
		long unlockTime = lockTime+AppConstant.UNLOCK_DURATION_TIME;
		long currentTime = System.currentTimeMillis();
		if(unlockTime < currentTime) {
			user.setAccountNonLocked(true);
			user.setFailedAttempt(0);
			user.setLockTime(null);
			userRepository.save(user);
			return true;
		}
		return false;
	}


	@Override
	public void resetAttempt(int userId) {
		// TODO Auto-generated method stub
		
	}


	

	

}

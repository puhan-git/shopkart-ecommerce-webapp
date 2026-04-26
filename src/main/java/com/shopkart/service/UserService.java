package com.shopkart.service;

import java.util.List;

import com.shopkart.model.UserDtls;

public interface UserService {
	public UserDtls saveuser(UserDtls user);
	
	public UserDtls getUserByEmail(String email);
	
	public List<UserDtls> getAllUser(String role);

	public Boolean updateAccountStatus(Boolean status, Integer id);
	
	public void increasefaildAttempt(UserDtls user);
	
	public void userAccountLock(UserDtls user);
	
	public Boolean unLockAccountTimeExpried(UserDtls user);
	
	public void resetAttempt(int userId);
}

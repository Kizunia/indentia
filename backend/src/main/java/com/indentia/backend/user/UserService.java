package com.indentia.backend.user;

import com.indentia.backend.common.exception.ResourceNotFoundException;
import com.indentia.backend.user.dto.UserResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public UserResponse getByEmail(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.map(UserResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("User", email));
	}
}

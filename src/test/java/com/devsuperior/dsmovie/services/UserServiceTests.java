package com.devsuperior.dsmovie.services;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.projections.UserDetailsProjection;
import com.devsuperior.dsmovie.repositories.UserRepository;
import com.devsuperior.dsmovie.tests.UserDetailsFactory;
import com.devsuperior.dsmovie.tests.UserFactory;
import com.devsuperior.dsmovie.utils.CustomUserUtil;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {

	@InjectMocks
	private UserService service;

	@Mock
	private UserRepository repository;

	@Mock
	private CustomUserUtil userUtil;

	@Test
	public void authenticatedShouldReturnUserEntityWhenUserExists() {

		UserEntity user = UserFactory.createUserEntity();

		Mockito.when(userUtil.getLoggedUsername()).thenReturn(user.getUsername());
		Mockito.when(repository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));

		UserEntity result = service.authenticated();

		Assertions.assertNotNull(result);
		Assertions.assertEquals("maria@gmail.com", result.getUsername());
	}

	@Test
	public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {

		Mockito.when(userUtil.getLoggedUsername()).thenReturn("maria@gmail.com");
		Mockito.when(repository.findByUsername("maria@gmail.com")).thenReturn(Optional.empty());

		Assertions.assertThrows(UsernameNotFoundException.class, () -> {
			service.authenticated();
		});
	}

	@Test
	public void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {

		String username = "maria@gmail.com";
		List<UserDetailsProjection> list = UserDetailsFactory.createCustomClientUser(username);

		Mockito.when(repository.searchUserAndRolesByUsername(username)).thenReturn(list);

		UserDetails result = service.loadUserByUsername(username);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(username, result.getUsername());
	}

	@Test
	public void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {

		Mockito.when(repository.searchUserAndRolesByUsername("bob@gmail.com")).thenReturn(List.of());

		Assertions.assertThrows(UsernameNotFoundException.class, () -> {
			service.loadUserByUsername("bob@gmail.com");
		});
	}
}

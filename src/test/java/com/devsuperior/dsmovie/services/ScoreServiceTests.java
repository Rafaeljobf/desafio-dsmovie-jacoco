package com.devsuperior.dsmovie.services;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.ScoreFactory;
import com.devsuperior.dsmovie.tests.UserFactory;

@ExtendWith(MockitoExtension.class)
public class ScoreServiceTests {
	
	@InjectMocks
	private ScoreService service;
	
	@Mock
	private UserService userService;
	
	@Mock
	private MovieRepository movieRepository;
	
	@Mock
	private ScoreRepository scoreRepository;
	
	@Test
	public void saveScoreShouldReturnMovieDTO() {
		
		ScoreDTO dto = ScoreFactory.createScoreDTO();
		ScoreEntity score = ScoreFactory.createScoreEntity();
		MovieEntity movie = score.getId().getMovie();
		UserEntity user = score.getId().getUser();
		
		Mockito.when(userService.authenticated()).thenReturn(user);
		Mockito.when(movieRepository.findById(dto.getMovieId())).thenReturn(Optional.of(movie));
		Mockito.when(scoreRepository.saveAndFlush(Mockito.any(ScoreEntity.class))).thenReturn(score);
		Mockito.when(movieRepository.save(Mockito.any(MovieEntity.class))).thenReturn(movie);
		
		MovieDTO result = service.saveScore(dto);
		
		Assertions.assertNotNull(result);
		Assertions.assertEquals(1L, result.getId());
		Assertions.assertEquals("Test Movie", result.getTitle());
		Assertions.assertEquals(Double.valueOf(4.5), result.getScore());
		Assertions.assertEquals(1, result.getCount());
	}
	
	@Test
	public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {
		
		ScoreDTO dto = ScoreFactory.createScoreDTO();
		UserEntity user = UserFactory.createUserEntity();
		
		Mockito.when(userService.authenticated()).thenReturn(user);
		Mockito.when(movieRepository.findById(dto.getMovieId())).thenReturn(Optional.empty());
		
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.saveScore(dto);
		});
	}
}

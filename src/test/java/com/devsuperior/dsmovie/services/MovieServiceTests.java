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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTests {
	
	@InjectMocks
	private MovieService service;
	
	@Mock
	private MovieRepository repository;
	
	@Test
	public void findAllShouldReturnPagedMovieDTO() {
		
		MovieEntity movie = MovieFactory.createMovieEntity();
		Page<MovieEntity> page = new PageImpl<>(List.of(movie));
		Pageable pageable = PageRequest.of(0, 10);
		
		Mockito.when(repository.searchByTitle(Mockito.anyString(), Mockito.any(Pageable.class))).thenReturn(page);
		
		Page<MovieDTO> result = service.findAll("Test Movie", pageable);
		
		Assertions.assertNotNull(result);
		Assertions.assertEquals(1, result.getTotalElements());
		Assertions.assertEquals("Test Movie", result.getContent().get(0).getTitle());
	}
	
	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {
		
		MovieEntity movie = MovieFactory.createMovieEntity();
		
		Mockito.when(repository.findById(1L)).thenReturn(Optional.of(movie));
		
		MovieDTO result = service.findById(1L);
		
		Assertions.assertNotNull(result);
		Assertions.assertEquals(1L, result.getId());
		Assertions.assertEquals("Test Movie", result.getTitle());
	}
	
	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		
		Mockito.when(repository.findById(100L)).thenReturn(Optional.empty());
		
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.findById(100L);
		});
	}
	
	@Test
	public void insertShouldReturnMovieDTO() {
		
		MovieDTO dto = MovieFactory.createMovieDTO();
		MovieEntity movie = MovieFactory.createMovieEntity();
		
		Mockito.when(repository.save(Mockito.any(MovieEntity.class))).thenReturn(movie);
		
		MovieDTO result = service.insert(dto);
		
		Assertions.assertNotNull(result);
		Assertions.assertEquals(1L, result.getId());
		Assertions.assertEquals("Test Movie", result.getTitle());
	}
	
	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {
		
		MovieDTO dto = MovieFactory.createMovieDTO();
		MovieEntity movie = MovieFactory.createMovieEntity();
		
		Mockito.when(repository.getReferenceById(1L)).thenReturn(movie);
		Mockito.when(repository.save(Mockito.any(MovieEntity.class))).thenReturn(movie);
		
		MovieDTO result = service.update(1L, dto);
		
		Assertions.assertNotNull(result);
		Assertions.assertEquals(1L, result.getId());
		Assertions.assertEquals("Test Movie", result.getTitle());
	}
	
	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		
		MovieDTO dto = MovieFactory.createMovieDTO();
		
		Mockito.when(repository.getReferenceById(100L)).thenThrow(EntityNotFoundException.class);
		
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.update(100L, dto);
		});
	}
	
	@Test
	public void deleteShouldDoNothingWhenIdExists() {
		
		Mockito.when(repository.existsById(1L)).thenReturn(true);
		Mockito.doNothing().when(repository).deleteById(1L);
		
		Assertions.assertDoesNotThrow(() -> {
			service.delete(1L);
		});
		
		Mockito.verify(repository, Mockito.times(1)).deleteById(1L);
	}
	
	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		
		Mockito.when(repository.existsById(100L)).thenReturn(false);
		
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.delete(100L);
		});
	}
	
	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		
		Mockito.when(repository.existsById(1L)).thenReturn(true);
		Mockito.doThrow(new DataIntegrityViolationException("Dependent")).when(repository).deleteById(1L);
		
		Assertions.assertThrows(DatabaseException.class, () -> {
			service.delete(1L);
		});
	}
}

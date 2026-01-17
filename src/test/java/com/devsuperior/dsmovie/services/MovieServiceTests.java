package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

@ExtendWith(SpringExtension.class)
public class MovieServiceTests {

    @InjectMocks
    private MovieService service;
    @Mock
    private MovieRepository repository;

    private PageImpl<MovieEntity> page;
    private MovieEntity entity;
    private MovieDTO dto;
    private String title;
    private Long existingId;
    private Long nonExistantId;
    private Long dependantId;

    @BeforeEach
    void setUp() throws Exception {

        entity = MovieFactory.createMovieEntity();
        dto = MovieFactory.createMovieDTO();
        title = "Test Movie";
        page = new PageImpl<>(List.of(entity));
        existingId = 1L;
        nonExistantId = 999L;
        dependantId = 3L;

        Mockito.when(repository.searchByTitle(ArgumentMatchers.eq(title), ArgumentMatchers.any())).thenReturn(page);
        Mockito.when(repository.findById(existingId)).thenReturn(Optional.of(entity));
        Mockito.when(repository.findById(nonExistantId)).thenReturn(Optional.empty());
        Mockito.when(repository.save(ArgumentMatchers.any())).thenReturn(entity);
        Mockito.when(repository.getReferenceById(existingId)).thenReturn(entity);
        Mockito.when(repository.getReferenceById(nonExistantId)).thenThrow(EntityNotFoundException.class);
        Mockito.when(repository.existsById(nonExistantId)).thenReturn(false);
        Mockito.when(repository.existsById(existingId)).thenReturn(true);
        Mockito.doThrow(DataIntegrityViolationException.class).when(repository).deleteById(dependantId);


    }

    @Test
    public void findAllShouldReturnPagedMovieDTO() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<MovieDTO> result = service.findAll(title, pageable);

        Assertions.assertNotNull(result);
        Mockito.verify(repository, times(1)).searchByTitle(title, pageable);
    }

    @Test
    public void findByIdShouldReturnMovieDTOWhenIdExists() {

        MovieDTO dto = service.findById(existingId);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, dto.getId());
    }

    @Test
    public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {

        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.findById(nonExistantId);
        });
    }

    @Test
    public void insertShouldReturnMovieDTO() {
        MovieDTO resultDto = service.insert(dto);

        Assertions.assertNotNull(resultDto);
        Assertions.assertEquals(1L, resultDto.getId());
    }

    @Test
    public void updateShouldReturnMovieDTOWhenIdExists() {
        MovieDTO resultDTO = service.update(existingId, dto);

        Assertions.assertNotNull(resultDTO);
        Assertions.assertEquals(1L, resultDTO.getId());

    }

    @Test
    public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.update(nonExistantId, dto);
        });
    }

    @Test
    public void deleteShouldDoNothingWhenIdExists() {
        Assertions.assertDoesNotThrow(() -> {
            service.delete(existingId);
        });
        Mockito.verify(repository, Mockito.times(1)).deleteById(existingId);
    }

    @Test
    public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.delete(nonExistantId);
        });
    }

    @Test
    public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.delete(dependantId);
        });
    }
}
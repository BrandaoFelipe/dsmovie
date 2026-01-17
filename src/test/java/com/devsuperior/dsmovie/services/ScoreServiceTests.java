package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import com.devsuperior.dsmovie.tests.ScoreFactory;
import com.devsuperior.dsmovie.tests.UserFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(SpringExtension.class)
public class ScoreServiceTests {

    @InjectMocks
    private ScoreService service;
    @Mock
    private ScoreRepository scoreRepository;
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private UserService userService;

    private ScoreDTO scoreDTO;
    private ScoreDTO scoreDTO2;
    private UserEntity user;
    private MovieEntity movie;
    private Long movieId;
    private Long nonValidMovieId;

    @BeforeEach
    void setUp() throws Exception {
        scoreDTO = ScoreFactory.createScoreDTO();
        scoreDTO2 = ScoreFactory.createScoreDTOInvalidMovieId();
        user = UserFactory.createUserEntity();
        movie = MovieFactory.createMovieEntity();
        movieId = 1L;
        nonValidMovieId = 999L;

        Mockito.doReturn(user).when(userService).authenticated();
        Mockito.when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        Mockito.when(movieRepository.findById(nonValidMovieId)).thenReturn(Optional.empty());
        Mockito.when(scoreRepository.saveAndFlush(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());
        Mockito.when(movieRepository.save(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());

    }

    @Test
    public void saveScoreShouldReturnMovieDTO() {
        MovieDTO dto = service.saveScore(scoreDTO);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(1L, dto.getId());
        Assertions.assertEquals(1, dto.getCount());
        Assertions.assertEquals(4.5, dto.getScore());
        Mockito.verify(scoreRepository, Mockito.times(1)).saveAndFlush(Mockito.any());
        Mockito.verify(movieRepository, Mockito.times(1)).save(Mockito.any());

    }

    @Test
    public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {

        Assertions.assertThrows(ResourceNotFoundException.class, () -> service.saveScore(scoreDTO2));
    }
}

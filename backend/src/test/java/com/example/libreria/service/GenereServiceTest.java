
package com.example.libreria.service;

import com.example.libreria.dto.GenereDTO;
import com.example.libreria.dto.request.GenereRequest;
import com.example.libreria.exception.GenereAlreadyExistsException;
import com.example.libreria.exception.GenereNotFoundException;
import com.example.libreria.model.Genere;
import com.example.libreria.model.Libro;
import com.example.libreria.repository.GenereRepository;
import com.example.libreria.repository.LibroRepository;
import com.example.libreria.utility.Mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenereServiceTest {

    @Mock
    private GenereRepository genereRepository;

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private GenereService genereService;

    private Genere genere;
    private GenereDTO genereDTO;

    @BeforeEach
    void setUp() {
        genere = new Genere(1, "Fantasy");
        genereDTO = new GenereDTO(1, "Fantasy");
    }

    @Test
    void getAllTest() {

        when(genereRepository.findAll())
                .thenReturn(List.of(genere));

        when(mapper.convertGenereToGenereDTO(genere))
                .thenReturn(genereDTO);

        List<GenereDTO> risultato = genereService.getAll();

        assertEquals(1, risultato.size());
        assertEquals("Fantasy", risultato.get(0).getNome());
    }

    @Test
    void addGenereTest() {

        GenereRequest request = new GenereRequest("Fantasy");

        when(genereRepository.findByNomeIgnoreCase("Fantasy"))
                .thenReturn(Optional.empty());

        when(genereRepository.save(any(Genere.class)))
                .thenReturn(genere);

        when(mapper.convertGenereToGenereDTO(genere))
                .thenReturn(genereDTO);

        GenereDTO risultato = genereService.addGenere(request);

        assertNotNull(risultato);
        assertEquals("Fantasy", risultato.getNome());

        verify(genereRepository).save(any(Genere.class));
    }

    @Test
    void addGenereAlreadyExistsTest() {

        GenereRequest request = new GenereRequest("Fantasy");

        when(genereRepository.findByNomeIgnoreCase("Fantasy"))
                .thenReturn(Optional.of(genere));

        assertThrows(
                GenereAlreadyExistsException.class,
                () -> genereService.addGenere(request)
        );

        verify(genereRepository, never()).save(any(Genere.class));
    }

    @Test
    void getByIdTest() {

        when(genereRepository.findById(1))
                .thenReturn(Optional.of(genere));

        when(mapper.convertGenereToGenereDTO(genere))
                .thenReturn(genereDTO);

        GenereDTO risultato = genereService.getById(1);

        assertNotNull(risultato);
        assertEquals(1, risultato.getIdGenere());
        assertEquals("Fantasy", risultato.getNome());
    }

    @Test
    void getByIdNotFoundTest() {

        when(genereRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                GenereNotFoundException.class,
                () -> genereService.getById(99)
        );
    }

    @Test
    void modificaGenereTest() {

        when(genereRepository.findById(1))
                .thenReturn(Optional.of(genere));

        when(genereRepository.save(any(Genere.class)))
                .thenReturn(genere);

        when(mapper.convertGenereToGenereDTO(genere))
                .thenReturn(genereDTO);

        GenereDTO risultato =
                genereService.modificaGenere(1, "Fantasy");

        assertNotNull(risultato);
        assertEquals("Fantasy", risultato.getNome());

        verify(genereRepository).save(genere);
    }

    @Test
    void modificaGenereNotFoundTest() {

        when(genereRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                GenereNotFoundException.class,
                () -> genereService.modificaGenere(99, "Fantasy")
        );

        verify(genereRepository, never()).save(any());
    }

    @Test
    void deleteGenereTest() {

        Libro libro = new Libro();
        libro.setGenere(genere);

        when(genereRepository.findById(1))
                .thenReturn(Optional.of(genere));

        when(libroRepository.findAllByGenere(genere))
                .thenReturn(List.of(libro));

        assertDoesNotThrow(
                () -> genereService.deleteGenere(1)
        );

        assertNull(libro.getGenere());

        verify(genereRepository).delete(genere);
    }

    @Test
    void deleteGenereNotFoundTest() {

        when(genereRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                GenereNotFoundException.class,
                () -> genereService.deleteGenere(99)
        );

        verify(genereRepository, never()).delete(any());
    }

    @Test
    void getNumGeneriTest() {

        when(genereRepository.count()).thenReturn(4L);

        Long risultato = genereService.getNumGeneri();

        assertEquals(4L, risultato);
    }
}

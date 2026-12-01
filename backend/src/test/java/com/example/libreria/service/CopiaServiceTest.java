
package com.example.libreria.service;

import com.example.libreria.dto.CopiaDTO;
import com.example.libreria.dto.request.CopiaRequest;
import com.example.libreria.exception.CasaEditriceNotFound;
import com.example.libreria.exception.CopiaNotFoundException;
import com.example.libreria.exception.LibroNotFoundException;
import com.example.libreria.model.CasaEditrice;
import com.example.libreria.model.Copia;
import com.example.libreria.model.Libro;
import com.example.libreria.repository.CasaEditriceRepository;
import com.example.libreria.repository.CopiaRepository;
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
class CopiaServiceTest {

    @Mock
    private CopiaRepository copiaRepository;

    @Mock
    private Mapper mapper;

    @Mock
    private CasaEditriceRepository casaEditriceRepository;

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private CopiaService copiaService;

    private Copia copia;
    private Libro libro;
    private CasaEditrice casa;
    private CopiaDTO copiaDTO;

    @BeforeEach
    void setUp() {

        libro = new Libro();
        libro.setIsbn(123L);

        casa = new CasaEditrice(1, "Mondadori");

        copia = new Copia(5, libro, casa);
        copia.setIdCopia(1);

        copiaDTO = new CopiaDTO();
    }

    @Test
    void getAllTest() {

        when(copiaRepository.findAll())
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato = copiaService.getAll();

        assertEquals(1, risultato.size());
    }

    @Test
    void getAllByNumeroCopieTest() {

        when(copiaRepository.findByNumeroCopie(5))
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato =
                copiaService.getAllByNumeroCopie(5);

        assertEquals(1, risultato.size());
    }

    @Test
    void getByNumeroCopieDisponibiliTest() {

        when(copiaRepository.findAll())
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato =
                copiaService.getByNumeroCopieDisponibili();

        assertEquals(1, risultato.size());
    }

    @Test
    void getByNumeroCopieEsauriteTest() {

        when(copiaRepository.findByNumeroCopie(0))
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato =
                copiaService.getByNumeroCopieEsaurite();

        assertEquals(1, risultato.size());

        verify(copiaRepository).findByNumeroCopie(0);
        verify(mapper).convertCopiaToCopieDTO(copia);
    }

    @Test
    void getAllByCasaEditriceTest() {

        when(casaEditriceRepository.findById(1))
                .thenReturn(Optional.of(casa));

        when(copiaRepository.findAllByCasaEditrice(casa))
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato =
                copiaService.getAllByCasaEditrice(1);

        assertEquals(1, risultato.size());
    }

    @Test
    void getAllByCasaEditriceNotFoundTest() {

        when(casaEditriceRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                CasaEditriceNotFound.class,
                () -> copiaService.getAllByCasaEditrice(99)
        );
    }

    @Test
    void getByIsbnTest() {
        when(libroRepository.findById(123L))
                .thenReturn(Optional.of(libro));

        when(copiaRepository.findAllByLibro(libro))
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato = copiaService.getByIsbn(123L);

        assertEquals(1, risultato.size());
    }

    @Test
    void getByIsbnNotFoundTest() {

        when(libroRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                LibroNotFoundException.class,
                () -> copiaService.getByIsbn(999L)
        );
    }

    @Test
    void addCopiaTest() {

        CopiaRequest request = mock(CopiaRequest.class);

        when(request.getIsbn()).thenReturn(123L);
        when(request.getNumeroCopie()).thenReturn(5);
        when(request.getCasaEditrice()).thenReturn("Mondadori");

        when(libroRepository.findById(123L))
                .thenReturn(Optional.of(libro));

        when(casaEditriceRepository.findByNomeIgnoreCase("Mondadori"))
                .thenReturn(Optional.of(casa));

        when(copiaRepository.save(any(Copia.class)))
                .thenReturn(copia);

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        CopiaDTO risultato = copiaService.addCopia(request);

        assertNotNull(risultato);

        verify(copiaRepository).save(any(Copia.class));
    }

    @Test
    void addCopiaLibroNotFoundTest() {

        CopiaRequest request = mock(CopiaRequest.class);

        when(request.getIsbn()).thenReturn(999L);

        when(libroRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                LibroNotFoundException.class,
                () -> copiaService.addCopia(request)
        );

        verify(copiaRepository, never()).save(any());
    }

    @Test
    void modificaCopiaTest() {

        CopiaRequest request = mock(CopiaRequest.class);

        when(request.getIsbn()).thenReturn(123L);
        when(request.getNumeroCopie()).thenReturn(10);
        when(request.getCasaEditrice()).thenReturn("Mondadori");

        when(copiaRepository.findById(1))
                .thenReturn(Optional.of(copia));

        when(libroRepository.findById(123L))
                .thenReturn(Optional.of(libro));

        when(casaEditriceRepository.findByNomeIgnoreCase("Mondadori"))
                .thenReturn(Optional.of(casa));

        when(copiaRepository.save(any(Copia.class)))
                .thenReturn(copia);

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        CopiaDTO risultato =
                copiaService.modificaCopia(1, request);

        assertNotNull(risultato);
        assertEquals(10, copia.getNumeroCopie());
    }

    @Test
    void modificaCopiaNotFoundTest() {

        when(copiaRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                CopiaNotFoundException.class,
                () -> copiaService.modificaCopia(
                        99, mock(CopiaRequest.class)
                )
        );
    }

    @Test
    void deleteCopiaTest() {

        assertDoesNotThrow(
                () -> copiaService.deleteCopia(1)
        );

        verify(copiaRepository).deleteById(1);
    }

    @Test
    void getNumCopieTest() {

        when(copiaRepository.count()).thenReturn(10L);

        assertEquals(10L, copiaService.getNumCopie());
    }

    @Test
    void getByTitoloLibroTest() {

        when(libroRepository.findByTitoloContainingIgnoreCase("Harry"))
                .thenReturn(List.of(libro));

        when(copiaRepository.findAllByLibroIn(List.of(libro)))
                .thenReturn(List.of(copia));

        when(mapper.convertCopiaToCopieDTO(copia))
                .thenReturn(copiaDTO);

        List<CopiaDTO> risultato =
                copiaService.getByTitoloLibro("Harry");

        assertEquals(1, risultato.size());
    }
}


package com.example.libreria.service;

import com.example.libreria.dto.AutoreDTO;
import com.example.libreria.dto.request.AutoreRequest;
import com.example.libreria.exception.AutoreNotFoundException;
import com.example.libreria.model.Autore;
import com.example.libreria.model.Nazionalita;
import com.example.libreria.repository.AutoreRepository;
import com.example.libreria.repository.NazionalitaRepository;
import com.example.libreria.utility.Mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutoreServiceTest {

    @Mock
    private AutoreRepository autoreRepository;

    @Mock
    private NazionalitaRepository nazionalitaRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private AutoreService autoreService;

    private Autore autore;
    private AutoreDTO autoreDTO;

    @BeforeEach
    void setUp() {

        Nazionalita nazionalita = new Nazionalita("Italiana");

        autore = new Autore(
                "Alessandro",
                "Manzoni",
                LocalDate.of(1785, 3, 7),
                nazionalita
        );

        autore.setIdAutore(1);

        autoreDTO = new AutoreDTO(
                1,
                "Alessandro",
                "Manzoni",
                LocalDate.of(1785, 3, 7)
        );
    }

    @Test
    void getAllTest() {

        when(autoreRepository.findAll())
                .thenReturn(List.of(autore));

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        List<AutoreDTO> risultato = autoreService.getAll();

        assertEquals(1, risultato.size());
        assertEquals("Alessandro", risultato.get(0).getNome());

        verify(autoreRepository).findAll();
    }

    @Test
    void getByIdTest() {

        when(autoreRepository.findById(1))
                .thenReturn(Optional.of(autore));

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        AutoreDTO risultato = autoreService.getById(1);

        assertNotNull(risultato);
        assertEquals(1, risultato.getIdAutore());
        assertEquals("Manzoni", risultato.getCognome());
    }

    @Test
    void getByIdNotFoundTest() {

        when(autoreRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                AutoreNotFoundException.class,
                () -> autoreService.getById(99)
        );
    }

    @Test
    void getByNomeTest() {

        when(autoreRepository.findAllByNomeContainingIgnoreCase("Alessandro"))
                .thenReturn(List.of(autore));

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        List<AutoreDTO> risultato =
                autoreService.getByNome("Alessandro");

        assertEquals(1, risultato.size());
    }

    @Test
    void getByNomeCognomeTest() {

        when(autoreRepository.findAllByNomeAndCognomeIgnoreCase(
                "Alessandro", "Manzoni"))
                .thenReturn(List.of(autore));

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        List<AutoreDTO> risultato =
                autoreService.getByNomeCognome(
                        "Alessandro", "Manzoni"
                );

        assertEquals(1, risultato.size());
        assertEquals("Manzoni", risultato.get(0).getCognome());
    }

    @Test
    void getNumAutoriTest() {

        when(autoreRepository.count()).thenReturn(5L);

        Long risultato = autoreService.getNumAutori();

        assertEquals(5L, risultato);
    }

    @Test
    void addAutoreTest() {

        AutoreRequest request = new AutoreRequest(
                "Alessandro",
                "Manzoni",
                "Italiana",
                LocalDate.of(1785, 3, 7)
        );

        Nazionalita nazionalita = new Nazionalita("Italiana");

        when(nazionalitaRepository.findByNomeIgnoreCase("Italiana"))
                .thenReturn(Optional.of(nazionalita));

        when(autoreRepository.save(any(Autore.class)))
                .thenReturn(autore);

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        AutoreDTO risultato = autoreService.addAutore(request);

        assertNotNull(risultato);
        assertEquals("Alessandro", risultato.getNome());

        verify(autoreRepository).save(any(Autore.class));
    }

    @Test
    void addAutoreWithNewNationalityTest() {

        AutoreRequest request = new AutoreRequest(
                "Alessandro",
                "Manzoni",
                "Italiana",
                LocalDate.of(1785, 3, 7)
        );

        when(nazionalitaRepository.findByNomeIgnoreCase("Italiana"))
                .thenReturn(Optional.empty());

        when(nazionalitaRepository.save(any(Nazionalita.class)))
                .thenReturn(new Nazionalita("Italiana"));

        when(autoreRepository.save(any(Autore.class)))
                .thenReturn(autore);

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        AutoreDTO risultato = autoreService.addAutore(request);

        assertNotNull(risultato);

        verify(nazionalitaRepository).save(any(Nazionalita.class));
        verify(autoreRepository).save(any(Autore.class));
    }

    @Test
    void modificaAutoreTest() {

        AutoreRequest request = new AutoreRequest(
                "Alessandro",
                "Manzoni",
                "Italiana",
                LocalDate.of(1785, 3, 7)
        );

        Nazionalita nazionalita = new Nazionalita("Italiana");

        when(autoreRepository.findById(1))
                .thenReturn(Optional.of(autore));

        when(nazionalitaRepository.findByNomeIgnoreCase("Italiana"))
                .thenReturn(Optional.of(nazionalita));

        when(autoreRepository.save(any(Autore.class)))
                .thenReturn(autore);

        when(mapper.convertAutoreToAutoreDTO(autore))
                .thenReturn(autoreDTO);

        AutoreDTO risultato =
                autoreService.modificaAutore(1, request);

        assertNotNull(risultato);

        verify(autoreRepository).save(autore);
    }

    @Test
    void modificaAutoreNotFoundTest() {

        AutoreRequest request = new AutoreRequest(
                "Alessandro",
                "Manzoni",
                "Italiana",
                LocalDate.of(1785, 3, 7)
        );

        when(autoreRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                AutoreNotFoundException.class,
                () -> autoreService.modificaAutore(99, request)
        );
    }

    @Test
    void deleteAutoreTest() {

        when(autoreRepository.findById(1))
                .thenReturn(Optional.of(autore));

        assertDoesNotThrow(
                () -> autoreService.deleteByIdAutore(1)
        );

        verify(autoreRepository).delete(autore);
    }

    @Test
    void deleteAutoreNotFoundTest() {

        when(autoreRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                AutoreNotFoundException.class,
                () -> autoreService.deleteByIdAutore(99)
        );

        verify(autoreRepository, never()).delete(any());
    }
}

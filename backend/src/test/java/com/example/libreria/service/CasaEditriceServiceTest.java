
package com.example.libreria.service;

import com.example.libreria.dto.CasaEditriceDTO;
import com.example.libreria.dto.request.CasaEditriceRequest;
import com.example.libreria.exception.CasaEditriceAlreadyExists;
import com.example.libreria.exception.CasaEditriceNotFound;
import com.example.libreria.model.CasaEditrice;
import com.example.libreria.model.Copia;
import com.example.libreria.repository.CasaEditriceRepository;
import com.example.libreria.repository.CopiaRepository;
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
class CasaEditriceServiceTest {

    @Mock
    private CasaEditriceRepository casaEditriceRepository;

    @Mock
    private CopiaRepository copiaRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private CasaEditriceService casaEditriceService;

    private CasaEditrice casa;
    private CasaEditriceDTO casaDTO;

    @BeforeEach
    void setUp() {
        casa = new CasaEditrice(1, "Mondadori");
        casaDTO = new CasaEditriceDTO();
        casaDTO.setNome("Mondadori");
    }

    @Test
    void getAllTest() {

        when(casaEditriceRepository.findAll())
                .thenReturn(List.of(casa));

        when(mapper.convertCasaEditriceToCasaEditriceDTO(casa))
                .thenReturn(casaDTO);

        List<CasaEditriceDTO> risultato =
                casaEditriceService.getAll();

        assertEquals(1, risultato.size());
        assertEquals("Mondadori", risultato.get(0).getNome());
    }

    @Test
    void getByNomeTest() {

        when(casaEditriceRepository.findByNomeIgnoreCase("Mondadori"))
                .thenReturn(Optional.of(casa));

        when(mapper.convertCasaEditriceToCasaEditriceDTO(casa))
                .thenReturn(casaDTO);

        CasaEditriceDTO risultato =
                casaEditriceService.getByNome("Mondadori");

        assertNotNull(risultato);
        assertEquals("Mondadori", risultato.getNome());
    }

    @Test
    void getByNomeNotFoundTest() {

        when(casaEditriceRepository.findByNomeIgnoreCase("Sconosciuta"))
                .thenReturn(Optional.empty());

        assertThrows(
                CasaEditriceNotFound.class,
                () -> casaEditriceService.getByNome("Sconosciuta")
        );
    }

    @Test
    void getNumCaseTest() {

        when(casaEditriceRepository.count()).thenReturn(3L);

        assertEquals(3L, casaEditriceService.getNumCase());
    }

    @Test
    void addCasaTest() {

        CasaEditriceRequest request =
                new CasaEditriceRequest("Mondadori");

        when(casaEditriceRepository.findByNomeIgnoreCase("Mondadori"))
                .thenReturn(Optional.empty());

        when(casaEditriceRepository.save(any(CasaEditrice.class)))
                .thenReturn(casa);

        when(mapper.convertCasaEditriceToCasaEditriceDTO(casa))
                .thenReturn(casaDTO);

        CasaEditriceDTO risultato =
                casaEditriceService.addCasa(request);

        assertNotNull(risultato);
        assertEquals("Mondadori", risultato.getNome());

        verify(casaEditriceRepository).save(any(CasaEditrice.class));
    }

    @Test
    void addCasaAlreadyExistsTest() {

        CasaEditriceRequest request =
                new CasaEditriceRequest("Mondadori");

        when(casaEditriceRepository.findByNomeIgnoreCase("Mondadori"))
                .thenReturn(Optional.of(casa));

        assertThrows(
                CasaEditriceAlreadyExists.class,
                () -> casaEditriceService.addCasa(request)
        );

        verify(casaEditriceRepository, never()).save(any());
    }

    @Test
    void modificaCasaTest() {

        CasaEditriceRequest request =
                new CasaEditriceRequest("Feltrinelli");

        when(casaEditriceRepository.findById(1))
                .thenReturn(Optional.of(casa));

        when(casaEditriceRepository.save(any(CasaEditrice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CasaEditriceDTO nuovoDTO = new CasaEditriceDTO();
        nuovoDTO.setNome("Feltrinelli");

        when(mapper.convertCasaEditriceToCasaEditriceDTO(any(CasaEditrice.class)))
                .thenReturn(nuovoDTO);

        CasaEditriceDTO risultato =
                casaEditriceService.modificaCasa(1, request);

        assertEquals("Feltrinelli", risultato.getNome());
        assertEquals("Feltrinelli", casa.getNome());
    }

    @Test
    void modificaCasaNotFoundTest() {

        when(casaEditriceRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                CasaEditriceNotFound.class,
                () -> casaEditriceService.modificaCasa(
                        99,
                        new CasaEditriceRequest("Feltrinelli")
                )
        );

        verify(casaEditriceRepository, never()).save(any());
    }

    @Test
    void deleteCasaTest() {

        Copia copia = mock(Copia.class);

        when(casaEditriceRepository.findById(1))
                .thenReturn(Optional.of(casa));

        when(copiaRepository.findAllByCasaEditrice(casa))
                .thenReturn(List.of(copia));

        boolean risultato = casaEditriceService.delete(1);

        assertTrue(risultato);

        verify(copia).setCasaEditrice(null);
        verify(casaEditriceRepository).delete(casa);
    }

    @Test
    void deleteCasaNotFoundTest() {

        when(casaEditriceRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                CasaEditriceNotFound.class,
                () -> casaEditriceService.delete(99)
        );

        verify(casaEditriceRepository, never()).delete(any());
    }
}

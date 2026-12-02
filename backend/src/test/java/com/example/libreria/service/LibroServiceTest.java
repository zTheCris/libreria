package com.example.libreria.service;

import com.example.libreria.dto.GenereDTO;
import com.example.libreria.dto.LibroDTO;
import com.example.libreria.exception.LibroNotFoundException;
import com.example.libreria.model.Autore;
import com.example.libreria.model.Genere;
import com.example.libreria.model.Libro;
import com.example.libreria.model.Nazionalita;
import com.example.libreria.repository.AutoreRepository;
import com.example.libreria.repository.CopiaRepository;
import com.example.libreria.repository.GenereRepository;
import com.example.libreria.repository.LibroRepository;
import com.example.libreria.utility.Mapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


// JUnit 5.0
@ExtendWith(MockitoExtension.class)
public class LibroServiceTest {
    @Mock
    private LibroRepository libroRepository;
    @Mock
    private GenereRepository genereRepository;
    @Mock
    private AutoreRepository autoreRepository;
    @Mock
    private Mapper mapper;
    @Mock
    private CopiaRepository copiaRepository;

    @InjectMocks
    private LibroService libroService;

    private Libro libroMock;
    private LibroDTO libroMockDTO;


    // Faccio il mock di alcuni libri
    @BeforeEach
    void inizializzaMock() {
        Autore autoreMock = new Autore("Alessandro", "Manzoni", LocalDate.now(), new Nazionalita("Italiano"));
        Genere genereMock = new Genere("Romanzo");
        autoreMock.setIdAutore(1);
        libroMock = new Libro(
                9384824L,
                "I promessi sposi",
                LocalDate.of(1795, 3, 7),
                20,
                genereMock
        );
        libroMock.setAutori(new HashSet<>());
        libroMock.getAutori().add(autoreMock);

        libroMockDTO = new LibroDTO(
                libroMock.getIsbn(),
                libroMock.getTitolo(),
                libroMock.getAnno(),
                new GenereDTO(1, libroMock.getGenere().getNome()),
                libroMock.getPrezzo(),
                new HashSet<>()
        );
    }
    /*
    Nel testing, vige la regola delle triple A:
    - Arrange: preparo il contesto e i dati necessari per il test
    - Act: eseguo l'azione da testare
    - Assert: verifico che il risultato ottenuto sia quello atteso
     */
    @Test
    void testGetByIsbn(){
        // Arrange
        when(libroRepository.findById(9384824L))
                .thenReturn(Optional.of(libroMock));
        when(mapper.convertLibroToLibroDTO(libroMock))
                .thenReturn(libroMockDTO);
        // Act
        LibroDTO risultato = libroService.getByIsbn(9384824L);
        // Assert, assicuriamoci sia lo stesso
        assertEquals(libroMockDTO,risultato);

    }
    // Adesso proviamo a testare quando il Libro non viene trovato
    @Test
    void testGetByIsbnNonTrovato(){
        // Arrange: provo a caricare un libro che non esiste
        when(libroRepository.findById(0L))
                .thenReturn(Optional.empty());
        assertThrows(LibroNotFoundException.class, () ->{
            libroService.getByIsbn(0L);
        });
    }
    @Test
    void testGetAll(){
        // Dato che ho solo un libro, mi aspetto che la findAll
        // mi dia una lista con SOLO il libro che ho creato
        when(libroRepository.findAll())
                .thenReturn(List.of(libroMock));
        // Lo devo convertire in mapper, per vedere se il res di service matcha.
        when(mapper.convertLibroToLibroDTO(libroMock))
                .thenReturn(libroMockDTO);
        // Act
        List<LibroDTO> res = libroService.getAll();
        // Assert della grandezza, se la grandezza è tanti quanti Libri ho:
        assertEquals(1,res.size());
        // Il primo Libro è lo stesso di cui ho il Mock convertito in DTO?
        assertEquals(libroMockDTO,res.getFirst());
    }
    @Test
    void testGetByGenere(){
        when(libroRepository.findByGenere_Nome("Romanzo"))
                .thenReturn(List.of(libroMock));
        when(mapper.convertLibroToLibroDTO(libroMock))
                .thenReturn(libroMockDTO);
        List<LibroDTO> res = libroService.getByGenere("Romanzo");
        assertEquals(libroMockDTO,res.getFirst());
    }

}

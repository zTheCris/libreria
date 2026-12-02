package com.example.libreria.service;

import com.example.libreria.dto.CopiaDTO;
import com.example.libreria.dto.LibroDTO;
import com.example.libreria.dto.request.LibroCopiaRequest;
import com.example.libreria.dto.request.LibroRequest;
import com.example.libreria.exception.*;
import com.example.libreria.model.*;
import com.example.libreria.repository.*;

import com.example.libreria.utility.Mapper;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

@Service
public class LibroService {
    private final LibroRepository libroRepository;
    private final GenereRepository genereRepository;
    private final AutoreRepository autoreRepository;
    private final Mapper mapper;
    private final CopiaRepository copiaRepository;
    private final CasaEditriceRepository casaEditriceRepository;


    public LibroService(LibroRepository libroRepository, GenereRepository genereRepository, AutoreRepository autoreRepository, Mapper mapper, CopiaRepository copiaRepository, CasaEditriceRepository casaEditriceRepository) {
        this.libroRepository = libroRepository;
        this.genereRepository = genereRepository;
        this.autoreRepository = autoreRepository;
        this.mapper = mapper;
        this.copiaRepository = copiaRepository;
        this.casaEditriceRepository = casaEditriceRepository;
    }

    /*
 ========================================
                GET
 ========================================
  */

    /**
     * Restituisce tutti i libri del Database attraverso {@code libroRepository.}
     *
     * @return la lista di tutti i libri, lista vuota se non presenti.
     */
    public List<LibroDTO> getAll() {
        return libroRepository.findAll().stream().map(mapper::convertLibroToLibroDTO).toList();
    }

    public Long getNumLibri() {
        return libroRepository.count();
    }

    /**
     * Restituisce il Libro dato l'ISBN.
     *
     * @param isbn il codice ISBN del Libro.
     * @return l'oggetto Libro trovato nel Database.
     * @throws LibroNotFoundException se l'ISBN non esiste nel Database.
     */
    public LibroDTO getByIsbn(Long isbn) {
        return mapper.convertLibroToLibroDTO(libroRepository.findById(isbn)
                .orElseThrow(() -> new LibroNotFoundException("Libro non trovato.")));
    }


//    public List<Libro> getAllLibro(){
//        return libroRepository.findAll();
//    }

    /**
     * Restituisce tutti i libri nel Database se la Stringa ({@code titolo}) è in uno o più record.
     *
     * @return la lista di tutti i libri che contengono la Stringa titolo nel campo {@code titolo}, lista vuota se non presenti.
     * @throws LibroNotFoundException se il Libro con il titolo non è stato trovato nel Database.
     */
    public List<LibroDTO> getByTitolo(String titolo) {
        List<Libro> rispostaDB = libroRepository.findByTitoloContainingIgnoreCase(titolo);
        // Dato che questo metodo mi restituisce solo un array vuoto se il titolo non c'è nel db, la devo gestire io.
        if (rispostaDB.isEmpty()) throw new LibroNotFoundException("Libro non trovato.");
        return rispostaDB.stream().map(mapper::convertLibroToLibroDTO).toList();

    }

    /**
     * Restituisce tutti i libri nel Database in base al titolo ESATTO.
     *
     * @return la lista di tutti i libri filtrati per titolo, lista vuota se non presenti.
     * @throws LibroNotFoundException se il Libro con il titolo ESATTO non è stato trovato nel Database.
     */
    public LibroDTO getByTitoloEsatto(String titolo) {
        // 1. Chiamo il DB.
        // 2. Vedo se il libro esiste.
        // 3. Se non esiste, lancio un eccezione che verrà gestita dal GlobalExceptionHandler del RestController.
        // 4. Se lo trova, converto la risposta del database (Libro) nel suo DTO.
        // 5. Lo rimando indietro.
        return mapper.convertLibroToLibroDTO(libroRepository.findByTitoloIgnoreCase(titolo)
                .orElseThrow(() -> new LibroNotFoundException("Libro non trovato")));
    }

    /**
     * Restituisce tutti i libri nel Database che sono stati scritti da ALMENO uno degli autori inseriti.
     *
     * @return la lista di tutti i libri filtrati per titolo, lista vuota se non presenti.
     * @throws AutoreNotFoundException se l'autore non esiste nel Database.
     */

    public List<LibroDTO> getByAutori(String autori) {
        Set<Integer> autoriIDS = getIntegerSet(autori);
        if (autoriIDS.isEmpty()) throw new IllegalArgumentException("Non sono stati passati autori. Riprovare");
        Set<Autore> autoriDB = new HashSet<>(autoreRepository.findAllById(autoriIDS));

        // Controllo se gli autori esistono, altrimenti eccezione
        if (autoriIDS.size() != autoriDB.size())
            // Qualche autore o nessun autore non è stato trovato.
            throw new AutoreNotFoundException("Uno o più autori inseriti non sono nel Database. Riprovare");
        /*
        Il problema qui sta che nella entity io ho definito gli autori come Set.
        Dato che una Set non permette duplicati, la query che devo fare per farmi restituire dal DB
        Una lista di Autori senza duplicati, devo usare la method query con la DISTINCT.
         */
        return libroRepository.findDistinctByAutoriIn(autoriDB).stream().map(mapper::convertLibroToLibroDTO).toList();
    }



    public List<LibroDTO> getByGenere(String genere) {
        return libroRepository.findByGenere_Nome(genere)
            .stream()
            .map(mapper::convertLibroToLibroDTO)
            .toList();
    }

    /**
     * Restituisce tutti i libri nel Database in base al titolo ESATTO.
     *
     * @return la lista di tutti i libri filtrati per titolo, lista vuota se non presenti.
     * @throws LibroNotFoundException se il Libro con il titolo ESATTO non è stato trovato nel Database.
     */

    public List<LibroDTO> getByAnno(Integer anno) {
        // Dato che non ho il controllo sulla validità del dato tramite Validation lo faccio qui.
        if (anno <= 0) throw new IllegalArgumentException("Anno inserito non valido");
        List<Libro> rispostaDB = libroRepository.findByAnnoLessThanEqualOrderByAnnoDesc((LocalDate.of(anno, 12, 31)));
        List<LibroDTO> libriDTOret = new ArrayList<>();
        for (Libro libro : rispostaDB)
            libriDTOret.add(mapper.convertLibroToLibroDTO(libro));
        return libriDTOret;

    }

    public List<LibroDTO> getByPrezzo(Integer prezzo) {
        return libroRepository.findAllByPrezzo(prezzo).stream().map(mapper::convertLibroToLibroDTO).toList();
    }

    public List<LibroDTO> getByPrezzoMaggiore(Integer prezzo) {
        return libroRepository.findAllByPrezzoGreaterThanEqual(prezzo).stream().map(mapper::convertLibroToLibroDTO).toList();
    }


    /*
    ========================================
                   POST
    ========================================
     */
    // AggiungiLibro

    /**
     * Aggiunge un Libro al Database, inserendo anche il Genere se non esiste. Il {@code libroRequest} che arriva in ingresso viene poi
     * controllato. Se il libro già esiste, è più opportuno passare per il metodo modificaLibro.
     * E' OBBLIGATORIO per l'inserimento di un Libro, che prima si inserisca l'Autore attraverso {@code AutoreService}.
     *
     * @param libroRequest il libro che il Client vuole salvare nel Database.
     * @return il Libro salvato, convertito in DTO.
     * @throws LibroAlreadyExistsException se il libro già esiste nel database.
     * @throws AutoreNotFoundException     se gli autori nel database dati dalla lista {@code autoriIDs} non sono stati trovati.
     */
    @Transactional(rollbackFor = Exception.class)
    public LibroDTO addLibro(LibroRequest libroRequest) {
        // Prima di tutto, poichè nel database ISBN non è auto increment, devo vedere se quel libro esiste.
        if (libroRepository.findById(libroRequest.getIsbn()).isPresent())
            // Se esiste, sarebbe piu' opportuno passare dal metodo modificaLibro
            throw new LibroAlreadyExistsException("Libro già esistente. Utilizzare la funzione di modifica.");

        // Ora controllo se gli autori che mi sono stati mandati esistono davvero nel Database.
        List<Autore> autori = autoreRepository.findAllById(libroRequest.getAutoriIDs());

        if (autori.size() != libroRequest.getAutoriIDs().size())
            // Dato che nell'oggetto di richiesta gli mando solo gli id, non ho le informazioni per crearne uno nuovo.
            // Devo mandare un eccezione
            throw new AutoreNotFoundException("Uno o più autori inseriti non sono nel database.");

        // Ora che ho verificato tutto, creo il Libro con i campi mandati da libroRequest.
        // Se il genere che mi ha mandato non lo trovo, lo inserisco nel DB.
        Genere genereObj = genereRepository.findByNomeIgnoreCase(libroRequest.getGenere())
                // Optional ha un metodo oltre alla orElseThrow che invece di lanciare un eccezione, esegue qualcosa.
                .orElseGet(() -> genereRepository.save(new Genere(libroRequest.getGenere())));

        Libro libro = new Libro(libroRequest.getIsbn(), libroRequest.getTitolo(), libroRequest.getData(), libroRequest.getPrezzo(), genereObj);

        libro.setAutori(new HashSet<>(autori)); // Con IntelliJ ho fatto .toSet e il cast di una List a Set è questo:

        // Ora ritorno al Client il Libro che ha salvato convertito in DTO
        return mapper.convertLibroToLibroDTO(libroRepository.save(libro));

    }

    /**
     * Il metodo aggiunge un {@code Libro} nel Database e la sua copia associata. Il metodo permette al frontend di fare una sola chiamata HTTP
     * cosi da rendere l'operazione atomica in caso fallisca. ATTENZIONE: La tabella SQL {@code Copie} ha il vincolo di integrità UNIQUE che impedisce di associare
     * 2 Copie allo stesso Libro e alla stessa casa editrice.
     * @param libroCopiaRequest
     * @return la nuova {@code Copia} associata al {@code Libro}, convertita in DTO.
     */
    @Transactional(rollbackFor = Exception.class)
    public CopiaDTO addLibroConCopia(@Valid LibroCopiaRequest libroCopiaRequest) {
        // Provo a salvare il libro nel Database usando la addLibro
        LibroDTO libroDTO = addLibro(libroCopiaRequest.getLibro());
        // Se lha salvato, dovrei riuscire a ricavarlo dal DB con la findById
        Libro libro = libroRepository.findById(libroDTO.getIsbn())
                .orElseThrow(() -> new LibroNotFoundException("Il libro non è stato aggiunto correttamente."));
        // Se tutto va bene, mi creo la copia. Prima però, verifico che la casa editrice passata dal client esista.
        CasaEditrice casaEditrice = casaEditriceRepository.findById(libroCopiaRequest.getCasaEditrice().getId_casaeditrice())
                .orElseThrow(() -> new CasaEditriceNotFound("Casa editrice non trovata."));

        // Devo controllare che la Copia associata al Libro e alla casa editrice non sia presnete.
        if(copiaRepository.existsByLibroAndCasaEditrice(libro,casaEditrice))
            throw new CopiaAlreadyExistsException("La copia del libro "+libro.getTitolo() + ", associata alla casa editrice "+casaEditrice.getNome() + " esiste già.");
        // Ora che ho tutto, creo la copia e la rispedisco al client.
        Copia copia = new Copia(libroCopiaRequest.getNumeroCopie(), libro, casaEditrice);
        return mapper.convertCopiaToCopieDTO(copiaRepository.save(copia));
    }

    /*
    ========================================
                   PUT
    ========================================
     */

    /**
     * Modifica un Libro nel database. Esegue gli stessi passaggi della {@code addLibro()}, ma con la differenza che prima controlla se il Libro
     * esiste nel Database.
     *
     * @param libroRequest il libro che il Client vuole modificare.
     * @return il libro modificato nel Database.
     * @throws LibroNotFoundException  se il {@code Libro} non è stato trovato nel Database.
     * @throws AutoreNotFoundException se uno o più autori non sono stati trovati nel Database.
     */
    @Transactional(rollbackFor = Exception.class)
    public LibroDTO modificaLibro(LibroRequest libroRequest) {
        // Vedo se trovo il libro.
        Libro libro = libroRepository.findById(libroRequest.getIsbn()).orElseThrow(() -> new LibroNotFoundException("Libro non trovato."));

        List<Autore> autori = autoreRepository.findAllById(libroRequest.getAutoriIDs());

        // Controllo se TUTTI gli autori che mi ha passato il client esistono PRIMA di creare il genere.
        if (autori.size() != libroRequest.getAutoriIDs().size())
            // Qualche autore o nessun autore non è stato trovato.
            throw new AutoreNotFoundException("Uno o più autori inseriti non sono nel Database. Riprovare");

        // Vedo se trovo il genere che mi ha passato il Client
        Genere genereObj = genereRepository.findByNomeIgnoreCase(libroRequest.getGenere())
                // Optional ha un metodo oltre alla orElseThrow che invece di lanciare un eccezione, esegue qualcosa.
                .orElseGet(() -> genereRepository.save(new Genere(libroRequest.getGenere())));
        // Ho tutto, posso creare l'oggetto.
        libro.setGenere(genereObj);

        // Setto gli autori del libro
        libro.setAutori(new HashSet<>(autori));

        // Ora che ho tutto, setto l'autore e aggiorno con save
        return mapper.convertLibroToLibroDTO(libroRepository.save(libro));
    }
    /*
    ========================================
                   DELETE
    ========================================
     */

    /**
     * Elimina il Libro dal database in base al codice {@code ISBN} del Libro,
     * Visto che le tabelle {@code Copie} e {@code Libri_Autori} dipendono da {@code Libro}, è opportuno rimuovere i record sia in Copie sia in Libri_Autori,
     * cosi da rispettare la coerenza del database.
     * Il metodo prevede l'utilizzi di {@code @Transactional} poiché si stanno eseguendo query su più tabelle, cosi da evitare
     * incongruenza tra le varie tabelle.
     *
     * @param isbn l'ISBN del Libro da eliminare
     */
    // Poichè è un operazione che comprende piu' entità, è meglio usare la transazione.
    @Transactional(rollbackFor = Exception.class)
    public void deleteLibro(Long isbn) {
        /*
        Dato che il libro spunta piu' volte all'interno di altre tabelle,
        cancello direttamente i record da quelle tabelle per mantenere il database consistente.
        In ordine: Libri_Autori, Copie.
        */
        // Controllo se il libro che mi ha passato esiste e
        Libro libro = libroRepository.findById(isbn).orElseThrow(() -> new LibroNotFoundException("Libro non trovato."));
        // Elimino da LibriAutori
        libroRepository.deleteLibroFromLibriAutori(isbn);
        // Elimino da copie
        copiaRepository.deleteLibroFromCopie(isbn);
        // Finalmente, elimino il libro.
        libroRepository.delete(libro);
    }

    /*

    Il modo per poterlo fare con una delete, è dire a Hibernate tutti i riferimenti in cui
    Libro compare in altre tabelle, mappandoli con @OneToMany o @ManyToMany usando il mappedBy.
    Insieme al mappedBy, si può usare l'attributo cascade all'interno dei parametri delle Annotazioni
    per dire a Hibernate che quando viene effettuata una DELETE, bisogna fare un eliminazione a cascata.

     */

    /*
    ========================================
                METODI PRIVATI
    ========================================
     */

    /**
     * Metodo utilizzato per poter supportare il passaggio di ID di autori direttamente da URL. Utilizzato nel metodo della ricerca
     * @param stringaDaOperare la stringa su cui ricavare il Set di interi
     * @return il Set contenente gli ID degli autori
     */
    private Set<Integer> getIntegerSet(String stringaDaOperare) {
        // Faccio le validazioni, per vedere se effettivamente mi è stato mandato qualcosa di valido
        if (stringaDaOperare.isBlank()){
            throw new IllegalArgumentException("Hai inviato un valore vuoto.");
        }

        try{
            // Uso la funzione split delle Stringhe che mi creano un array statico ([]), e apro uno Stream su quell'array.
            return Arrays.stream(stringaDaOperare.split(","))
                    // Per ogni elemento, lo provo a convertire in Integer. Se va male, NumberFormatException
                    .map(Integer::parseInt)
                    // Raccoglie lo Stream di interi e lo trasforma in un Set, cosi da scartare i duplicati.
                    .collect(Collectors.toSet());
        } catch (NumberFormatException e){
            throw new IllegalArgumentException("Gli ID forniti non sono validi, assicurarsi di aver passato correttamente dei numeri.");
        } catch (PatternSyntaxException e){
            throw new IllegalArgumentException("Gli ID devono essere separati da una virgola.");
        }
    }

}

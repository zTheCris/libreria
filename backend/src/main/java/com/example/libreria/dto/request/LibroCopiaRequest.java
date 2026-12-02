package com.example.libreria.dto.request;

import com.example.libreria.model.CasaEditrice;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class LibroCopiaRequest {
    @NotNull(message = "Il libro deve essere presente.")
    private LibroRequest libro;
    @NotNull(message = "La casa editrice deve essere presente.")
    private CasaEditrice casaEditrice;
    @NotNull(message = "Il numero delle copie deve essere presente.")
    @PositiveOrZero(message = "Il numero delle copie non può essere negativo.")
    private Integer numeroCopie;

    public LibroCopiaRequest() {
    }
    public LibroCopiaRequest(LibroRequest libro, CasaEditrice casaEditrice, Integer numeroCopie) {
        this.libro = libro;
        this.casaEditrice = casaEditrice;
        this.numeroCopie = numeroCopie;
    }

    public LibroRequest getLibro() {
        return libro;
    }

    public void setLibro(LibroRequest libro) {
        this.libro = libro;
    }

    public CasaEditrice getCasaEditrice() {
        return casaEditrice;
    }

    public void setCasaEditrice(CasaEditrice casaEditrice) {
        this.casaEditrice = casaEditrice;
    }

    public Integer getNumeroCopie() {
        return numeroCopie;
    }

    public void setNumeroCopie(Integer numeroCopie) {
        this.numeroCopie = numeroCopie;
    }


}

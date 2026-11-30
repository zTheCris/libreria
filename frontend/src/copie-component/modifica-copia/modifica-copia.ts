import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CasaEditrice } from '../../casa-editrice';
import { Libro } from '../../libro';
import { CaseEditriciService } from '../../case-editrici-service';
import { CopieService } from '../../copie-service';
import { LibriService } from '../../libri-service';
import { CopiaRequest } from '../../copia-request';
import { ActivatedRoute } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import Swal from 'sweetalert2';
import { Copia } from '../../copia';

@Component({
  selector: 'app-modifica-copia',
  imports: [ReactiveFormsModule],
  templateUrl: './modifica-copia.html',
  styleUrl: './modifica-copia.css',
})
export class ModificaCopia {
  formCopia = new FormGroup({
    libro: new FormControl<Libro | null>(null),
    casaEditrice: new FormControl<CasaEditrice | null>(null),
    numeroCopie: new FormControl(0),
  });

  copiaService = inject(CopieService);
  libriService = inject(LibriService);
  caseService = inject(CaseEditriciService);
  idCopia = -1;
  route = inject(ActivatedRoute);
  libriFiltrata = signal<Libro[]>([]);
  libriSelezionati: Libro[] = [];

  caseSelezionate: CasaEditrice[] = [];
  caseFiltrate = signal<CasaEditrice[]>([]);

  confrontaLibri = (a: Libro, b: Libro) => a?.isbn === b?.isbn;

  confrontaCase = (a: CasaEditrice, b: CasaEditrice) =>
  a?.id_casaeditrice === b?.id_casaeditrice;

  copia = signal<Copia | null>(null);

  modificaCopia() {
    const copia: CopiaRequest = {
      isbn: this.libriSelezionati.at(0)?.isbn ?? null,
      casaEditrice: this.caseSelezionate.at(0)?.nome ?? '',
      numeroCopie: this.formCopia.value.numeroCopie ?? 0,
    };
    console.log(copia);

    // Provo a fare addCopia
    this.copiaService
      .modificaCopia(copia,this.idCopia)
      .pipe()
      .subscribe({
        next: (value: Copia) => {
          Swal.fire({ title: 'Copia inserita correttamente!', icon: 'success' });
        },
        error: (err: HttpErrorResponse) => {
          this.mostraSwal(err);
        },
      });
  }
  /**
   * Aggiunge un Libro alla lista di Libri selezionati. Quando un libro viene selezionato, lo rimuoviamo dalla lista dei Libri
   * per far si che dall'option non spunta il libro selezionato.
   * @returns
   */
  aggiungiLibro() {
    // Me lo prendo dal form
    const libro = this.formCopia.value?.libro;
    // Vedo se il libro non è nella lista di filtrata
    if (this.libriSelezionati.includes(libro!)) {
      Swal.fire({ title: 'Libro già selezionato', icon: 'warning' });
      // Esco
      return;
    }
    if (this.libriSelezionati.length === 1) {
      this.libriSelezionati.pop();
    }
    if (libro) {
      // Lo aggiungo alla lista di autori selezionati
      this.libriSelezionati.push(libro);
      // Adesso, filtro la libriFiltrata per rimuovere il libro che ho selezionato.
    }
  }
  aggiungiCasa() {
    const casa = this.formCopia.value?.casaEditrice;
    if (this.caseSelezionate.includes(casa!)) {
      Swal.fire({ title: 'Casa già selezionata', icon: 'warning' });
      // Esco
      return;
    }
    if (this.caseSelezionate.length === 1) {
      this.caseSelezionate.pop();
    }
    if (casa) {
      // Lo aggiungo alla lista
      this.caseSelezionate.push(casa);
      // console.log(this.caseSelezionate)
    }
  }
  mostraSwal(err: HttpErrorResponse) {
    Swal.fire({ title: err.error?.messaggio, icon: 'error' });
  }
  popolaForm() {
    this.formCopia.patchValue({
      libro: this.copia()?.libro ?? null,
      casaEditrice: this.copia()?.casaEditrice ?? null,
      numeroCopie: this.copia()?.numeroCopie,
    });
  }
  chiediIdCopia() {
    Swal.fire({
      title: 'Inserisci ID della copia da modificare',
      input: 'number',
      inputPlaceholder: 'ID copia',
      inputAttributes: {
        min: '1',
        step: '1',
      },
      showCancelButton: true,
      confirmButtonText: 'Cerca',
      cancelButtonText: 'Annulla',
      inputValidator: (value) => {
        if (!value || Number(value) <= 0 || !Number.isInteger(Number(value))) {
          return 'Inserisci un ID valido!';
        }
        return null;
      },
    }).then((result) => {
      if (result.isConfirmed) {
        this.idCopia = Number(result.value);
        this.caricaCopia();
      }
    });
  }
  caricaCopia() {
    this.copiaService
      .getById(this.idCopia)
      .pipe()
      .subscribe({
        next: (res: Copia) => {
          this.copia.set(res);
          this.popolaForm();
          this.aggiungiCasa();
          this.aggiungiLibro();
          console.log(res);
        },
        error: (err: HttpErrorResponse) => {
          this.mostraSwal(err);
        },
      });
  }

  constructor() {
    this.libriService.getAll().pipe().subscribe({
      next: (res:Libro[]) => {
          this.libriFiltrata.set(res);
      },
      error: (err:HttpErrorResponse) => {
          this.mostraSwal(err)
      }
    })

    this.caseService.getAll().pipe().subscribe({
      next: (res:CasaEditrice[]) => {
        this.caseFiltrate.set(res);
      },
      error:(err:HttpErrorResponse) => {
          this.mostraSwal(err);
      },
    })
    // Prendo la copia per ID
    if (this.route.snapshot.params['id']) {
      this.idCopia = Number(this.route.snapshot.params['id']);
      this.caricaCopia();
    }else{
      this.chiediIdCopia();
    }
  }
}

import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Libro } from '../../libro';
import { CasaEditrice } from '../../casa-editrice';
import Swal from 'sweetalert2';
import { CopieService } from '../../copie-service';
import { LibriService } from '../../libri-service';
import { HttpErrorResponse } from '@angular/common/http';
import { CaseEditriciService } from '../../case-editrici-service';
import { Copia } from '../../copia';
import { CopiaRequest } from '../../copia-request';

@Component({
  selector: 'app-aggiungi-copia',
  imports: [ReactiveFormsModule],
  templateUrl: './aggiungi-copia.html',
  styleUrl: './aggiungi-copia.css',
})
export class AggiungiCopia {

  formCopia = new FormGroup({
    libro: new FormControl<Libro | null>(null),
    casaEditrice: new FormControl<CasaEditrice | null>(null),
    numeroCopie: new FormControl(0)
  })
  libriFiltrata = signal<Libro[]>([]);
  libriSelezionati : Libro[] = [];

  caseSelezionate : CasaEditrice[] = [];
  caseFiltrate = signal<CasaEditrice[]>([]);

  copiaService = inject(CopieService);
  libriService = inject(LibriService);
  caseService = inject(CaseEditriciService);

  aggiungiCopia() {
    const copia : CopiaRequest = {
      isbn: this.libriSelezionati.at(0)?.isbn ?? null,
      casaEditrice: this.caseSelezionate.at(0)?.nome ?? '',
      numeroCopie: this.formCopia.value.numeroCopie ?? 0
    }
    // Provo a fare addCopia
    this.copiaService.addCopia(copia).pipe().subscribe({
      next: (value: Copia) => {
          Swal.fire({title:"Copia inserita correttamente!",icon:'success'})
      },
      error: (err:HttpErrorResponse) => {
          this.mostraSwal(err);
      },
    })
  }
  /**
   * Aggiunge un Libro alla lista di Libri selezionati. Quando un libro viene selezionato, lo rimuoviamo dalla lista dei Libri
   * per far si che dall'option non spunta il libro selezionato.
   * @returns
   */
  aggiungiLibro(){
    // Me lo prendo dal form
    const libro = this.formCopia.value?.libro
    // Vedo se il libro non è nella lista di filtrata
    if(this.libriSelezionati.includes(libro!)){
      Swal.fire({title:"Libro già selezionato",icon:'warning'})
      // Esco
      return;
    }
    if(this.libriSelezionati.length===1){
      this.libriSelezionati.pop();
    }
    if(libro){
      // Lo aggiungo alla lista di autori selezionati
      this.libriSelezionati.push(libro);
      // Adesso, filtro la libriFiltrata per rimuovere il libro che ho selezionato.
    }
  }
  aggiungiCasa() {
    const casa = this.formCopia.value?.casaEditrice;
    if(this.caseSelezionate.includes(casa!)){
      Swal.fire({title:"Casa già selezionata",icon:'warning'})
      // Esco
      return;
    }
    if(this.caseSelezionate.length===1){
      this.caseSelezionate.pop();
    }
    if(casa){
      // Lo aggiungo alla lista
      this.caseSelezionate.push(casa);
      // console.log(this.caseSelezionate)
    }
  }

  constructor(){
    this.libriService.getAll().pipe().subscribe({
      next: (res:Libro[]) =>{
          this.libriFiltrata.set(res);
      },
      error: (err:HttpErrorResponse) => {
        this.mostraSwal(err);
      }
    })
    this.caseService.getAll().pipe().subscribe({
      next: (res:CasaEditrice[]) => {
          this.caseFiltrate.set(res)
      },
      error: (err:HttpErrorResponse) => {
        this.mostraSwal(err);
      }
    })

  }
  mostraSwal(err: HttpErrorResponse) {
    Swal.fire({ title: err.error?.messaggio, icon: 'error' });
  }
}

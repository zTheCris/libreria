import { CopieService } from './../../copie-service';
import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Copia } from '../../copia';
import { HttpErrorResponse } from '@angular/common/http';
import Swal from 'sweetalert2';
import { StringResponse } from '../../string-response';

@Component({
  selector: 'app-mostra-copie',
  imports: [RouterLink],
  templateUrl: './mostra-copie.html',
  styleUrl: './mostra-copie.css',
})
export class MostraCopie implements OnInit {
  copieService = inject(CopieService);
  listaFiltrata = signal<Copia[] | null>([]);
  router = inject(Router);
  cerca(query: string) {
    if (!query) this.listaFiltrata.set(this.copieService.listaCopie());
    else {
      // Chiamo solo quando mi arriva una stringa
      this.copieService
        .getCopiaByLibro(query)
        .pipe()
        .subscribe({
          next: (res: Copia[]) => {
            this.listaFiltrata.set(res);
          },
          error: (err: HttpErrorResponse) => {
            console.log(err.error?.messaggio);
            this.mostraSwal(err);
          },
        });
    }
  }
  elimina(id: number) {
    //
     Swal.fire({
          title: 'Sei sicuro?',
          text: 'Non potrai recuperare questa copia dopo averla eliminato!',
          icon: 'warning',
          showCancelButton: true,
          confirmButtonColor: '#d33',
          cancelButtonColor: '#3085d6',
          confirmButtonText: 'Sì, elimina',
          cancelButtonText: 'Annulla',
        }).then((result) => {
          if (result.isConfirmed) {
            this.copieService.eliminaCopia(id).subscribe({
              // ATTENZIONE: LA NEXT DELL'OBSERVABLE ENTRA SOLO SE C'E' UN JSON DI RISPOSTA!!!!!!!!!
              next: (res: StringResponse) => {
                Swal.fire({
                  title: 'Eliminato!',
                  text: res.result,
                  icon: 'success',
                });
                // Quando lho eliminato, richiamo la getAll per aggiornare il signal
                this.copieService.getAll().subscribe((res) => {
                  this.copieService.listaCopie.set(res);
                });
              },
              error: (err: HttpErrorResponse) => {
                Swal.fire({
                  title: 'Errore!',
                  text: err.error?.messaggio ?? "Impossibile eliminare la copia.",
                  icon: 'error',
                });
              },
            });
            // Ora devo aggiornare la lista dei libri.
          }
        });
  }
  modifica(id: number) {
    this.router.navigate(['copie/modificacopia/'+id]);
  }

  mostraSwal(err: HttpErrorResponse) {
    Swal.fire({ title: err.error?.messaggio, icon: 'error' });
  }
  ngOnInit() {
    // Chiamo il service delle copie
    this.copieService
      .getAll()
      .pipe()
      .subscribe({
        next: (res: Copia[]) => {
          this.copieService.listaCopie.set(res);
          this.listaFiltrata.set(res);
        },
        error: (err: HttpErrorResponse) => {
          this.mostraSwal(err);
        },
      });
  }
}

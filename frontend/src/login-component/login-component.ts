import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import Swal  from 'sweetalert2';
import { LoginService } from './../login-service';
import { JwtToken } from './../jwt-token';
import { Component, inject, OnInit, DestroyRef } from '@angular/core';
import { FormGroup, FormControl, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { timer } from 'rxjs';
import { StringResponse } from '../string-response';
@Component({
  selector: 'app-login-component',
  imports: [ReactiveFormsModule],
  templateUrl: './login-component.html',
  styleUrl: './login-component.css',
})
export class LoginComponent implements OnInit{
  loginService = inject(LoginService);
  router = inject(Router);
  destroyRef = inject(DestroyRef);

  profileForm = new FormGroup({
    email: new FormControl(''),
    password: new FormControl(''),
  });

  // Chiama il service login
  login() {
    this.loginService.login(this.profileForm.value.email!,this.profileForm.value.password!).subscribe({
      next: (res: JwtToken) =>{
        // Lo setto nel service
        this.loginService.salvaToken(res);

        timer(1500).subscribe(()=>{
          this.router.navigate(['/']);
        })
      },
      error: (err: HttpErrorResponse) =>{
        Swal.fire({title: "Errore. Probabili credenziali sbagliate",icon:'error'})
      }
    })

  }
  // Uso onInit cosi eseguo il body SOLO alla fine del caricamento
  // del DOM.
  ngOnInit(){
    if(!this.loginService.isTokenExpired()){
      Swal.fire({title:"Sei già autenticato!",icon:'info',})
    }
    // Provo a chiamare il DB
    this.loginService.ping()
    .pipe(takeUntilDestroyed(this.destroyRef))
    .subscribe({
      next: (res: StringResponse) => {
          // Se va tutto bene, non mando niente (oppure loggo)
          console.log("Risposta dal server: "+ res.result);
      },
      error: (err:HttpErrorResponse) => {
        if(err.status===0)
          Swal.fire({title:"Errore durante la comunicazione con il server. Contattare assistenza.",icon:'error'})

      },
    })
    // if(this.loginService.getToken()!=null && this.loginService.isTokenExpired()){
    //   Swal.fire({title:"Autenticazione scaduta.",icon:'error'})
    // }
  }
}

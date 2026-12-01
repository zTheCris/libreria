import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-card',
  imports: [RouterLink],
  templateUrl: './card.html',
  styleUrl: './card.css',
})
export class Card {
  titolo = input.required<string>();
  descrizione = input.required<string>();
  immagine = input.required<string>();
  redirect = input.required<string>();
}

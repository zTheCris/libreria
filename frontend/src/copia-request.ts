import { CasaEditrice } from "./casa-editrice";
import { Libro } from "./libro";

export interface CopiaRequest {
  isbn: number | null,
  casaEditrice: string,
  numeroCopie: number
}

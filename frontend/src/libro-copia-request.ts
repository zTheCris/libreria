import { CasaEditrice } from './casa-editrice';
import { LibroRequest } from './libro-request';
export interface LibroCopiaRequest {
  libro: LibroRequest | null,
  casaEditrice: CasaEditrice | null,
  numeroCopie: number | null
}

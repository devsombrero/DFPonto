import { Injectable } from '@angular/core';
import { NativeDateAdapter } from '@angular/material/core';

/** Lê datas digitadas como `dd/MM/aaaa`; o adaptador nativo usaria o formato americano. */
@Injectable()
export class AdaptadorDataBr extends NativeDateAdapter {
  override parse(valor: unknown, formato?: object): Date | null {
    if (typeof valor === 'string') {
      const partes = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(valor.trim());
      if (partes) {
        const [dia, mes, ano] = partes.slice(1).map(Number);
        const data = new Date(ano, mes - 1, dia);
        return data.getDate() === dia && data.getMonth() === mes - 1 ? data : this.invalid();
      }
    }
    return super.parse(valor, formato);
  }
}

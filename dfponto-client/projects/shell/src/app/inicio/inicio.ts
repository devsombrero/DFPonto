import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina } from '@dfponto/shared';
import { DOMINIOS } from '../navegacao';

@Component({
  selector: 'dfp-inicio',
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, CabecalhoPagina],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss',
})
export class Inicio {
  protected readonly dominios = DOMINIOS;
}

import { Component, input } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ESTADOS_CIVIS, SEXOS } from './campos-colaborador';

@Component({
  selector: 'dfp-campos-pessoais',
  imports: [
    ReactiveFormsModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './campos-pessoais.html',
  styleUrl: '../formulario.scss',
})
export class CamposPessoais {
  readonly grupo = input.required<FormGroup>();
  protected readonly sexos = SEXOS;
  protected readonly estadosCivis = ESTADOS_CIVIS;
}

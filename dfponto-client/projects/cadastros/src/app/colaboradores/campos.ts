import { Component, input } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

const IMPORTS = [ReactiveFormsModule, MatFormFieldModule, MatInputModule];

@Component({
  selector: 'dfp-campos-contato',
  imports: IMPORTS,
  template: `
    <div class="campos" [formGroup]="grupo()">
      <mat-form-field>
        <mat-label>E-mail corporativo</mat-label>
        <input matInput type="email" formControlName="emailCorporativo" />
        <mat-error>Informe um e-mail válido</mat-error>
      </mat-form-field>
      <mat-form-field>
        <mat-label>E-mail pessoal</mat-label>
        <input matInput type="email" formControlName="emailPessoal" />
        <mat-error>Informe um e-mail válido</mat-error>
      </mat-form-field>
      <mat-form-field>
        <mat-label>Celular</mat-label>
        <input matInput formControlName="celular" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Telefone</mat-label>
        <input matInput formControlName="telefone" />
      </mat-form-field>
    </div>
  `,
  styleUrl: '../formulario.scss',
})
export class CamposContato {
  readonly grupo = input.required<FormGroup>();
}

@Component({
  selector: 'dfp-campos-endereco',
  imports: IMPORTS,
  template: `
    <div class="campos" [formGroup]="grupo()">
      <mat-form-field>
        <mat-label>CEP</mat-label>
        <input matInput formControlName="cep" inputmode="numeric" maxlength="8" />
        <mat-error>CEP deve ter 8 dígitos</mat-error>
      </mat-form-field>
      <mat-form-field class="largo">
        <mat-label>Logradouro</mat-label>
        <input matInput formControlName="logradouro" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Número</mat-label>
        <input matInput formControlName="numero" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Complemento</mat-label>
        <input matInput formControlName="complemento" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Bairro</mat-label>
        <input matInput formControlName="bairro" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Cidade</mat-label>
        <input matInput formControlName="cidade" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>UF</mat-label>
        <input matInput formControlName="uf" maxlength="2" />
        <mat-error>UF com 2 letras maiúsculas</mat-error>
      </mat-form-field>
    </div>
  `,
  styleUrl: '../formulario.scss',
})
export class CamposEndereco {
  readonly grupo = input.required<FormGroup>();
}

@Component({
  selector: 'dfp-campos-documentos',
  imports: IMPORTS,
  template: `
    <div class="campos" [formGroup]="grupo()">
      <mat-form-field>
        <mat-label>CTPS (número)</mat-label>
        <input matInput formControlName="ctpsNumero" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>CTPS (série)</mat-label>
        <input matInput formControlName="ctpsSerie" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>CNH</mat-label>
        <input matInput formControlName="cnhNumero" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Reservista</mat-label>
        <input matInput formControlName="reservista" />
      </mat-form-field>
      <mat-form-field>
        <mat-label>Título de eleitor</mat-label>
        <input matInput formControlName="tituloEleitor" />
      </mat-form-field>
    </div>
  `,
  styleUrl: '../formulario.scss',
})
export class CamposDocumentos {
  readonly grupo = input.required<FormGroup>();
}

import {Component, OnInit} from '@angular/core';
import { TurnoService } from '../../services/turno.service';
import { CommonModule, DatePipe, NgClass } from '@angular/common';
import { TurnosFilterComponent } from '../turnos-filter/turnos-filter.component';
import { FiltroTurnos, Turno } from '../../models/turno.model';

@Component({
  selector: 'app-turnos-list',
  standalone: true,
  imports: [
    DatePipe,
    TurnosFilterComponent,
    CommonModule
  ],
  templateUrl: './turnos-list.component.html'
})
export class TurnosListComponent implements  OnInit{
  turnos: Turno[] = [];
  filtro: FiltroTurnos = {};
  error: string = '';

  constructor(private tSrv: TurnoService) { }

  ngOnInit() {
    this.cargarTurnos({});
  }

  onFiltrar(obj: FiltroTurnos) {
    this.filtro = obj;
    this.cargarTurnos(obj);
  }

  cargarTurnos(obj: FiltroTurnos) {
    // Obtener los turnos que solo tengan el status 'OCUPADO'
    this.tSrv.getTurnos(obj).subscribe({
      next: (data: Turno[]) => {
        this.turnos = data.filter(turno => turno.status === 'OCUPADO');
        this.error = '';
      },
      error: (error) => {
        this.error = 'Error al cargar los turnos: ' + error.message;
        console.error('Error al cargar los turnos:', error);
      }
    });
  }
}

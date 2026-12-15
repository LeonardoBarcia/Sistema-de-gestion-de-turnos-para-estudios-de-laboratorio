import {Component, inject, Input, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Turno, TurnoInput } from '../../models/turno.model';
import {Paciente} from "../../models/paciente.model";
import {Estudio} from "../../models/estudio.model";
import {Extractor} from "../../models/extractor.model";
import {PacienteService} from "../../services/paciente.service";
import {EstudioService} from "../../services/estudio.service";
import {ExtractorService} from "../../services/extractor.service";
import {TurnoService} from "../../services/turno.service";

@Component({
  selector: 'app-alta-turno',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './alta-turno.component.html'
})
export class AltaTurnoComponent implements OnInit {
  @Input() turnoSeleccionado: Turno | null = null;
  pacientes: Paciente[] = [];
  estudios: Estudio[] = [];
  extractores: Extractor[] = [];


  turnoForm: TurnoInput = {
    paciente_id: 0,
    estudio_id: 0,
    extractor_id: 0,
    fechaHora: '',
    observaciones: ''
  };

  private turnoService = inject(TurnoService);

  constructor(
    private pacienteSrv: PacienteService,
    private estudioSrv: EstudioService,
    private extractorSrv: ExtractorService
  ) {
    this.pacienteSrv.getPacientes().subscribe(resp => this.pacientes = resp);
    this.estudioSrv.getEstudios().subscribe(resp => this.estudios = resp);
    this.extractorSrv.getExtractores().subscribe(resp => this.extractores = resp);
  }

  ngOnInit(): void {
    if (this.turnoSeleccionado) {
      this.turnoForm = {
        paciente_id: this.turnoSeleccionado.paciente?.id || 0,
        estudio_id: this.turnoSeleccionado.estudio?.id || 0,
        extractor_id: this.turnoSeleccionado.extractor?.id || 0,
        fechaHora: this.turnoSeleccionado.fechaHora,
        observaciones: this.turnoSeleccionado.observaciones || ''
      };
    }
  }

  onSubmit(): void {
    if (this.turnoForm.paciente_id && this.turnoForm.estudio_id &&
        this.turnoForm.extractor_id && this.turnoForm.fechaHora) {

      this.turnoService.altaTurno(this.turnoForm).subscribe({
        next: (turno) => {
          console.log('Turno creado exitosamente:', turno);
        },
        error: (error) => {
          console.error('Error al crear el turno:', error);
        }
      });
    } else {
      console.error('Por favor complete todos los campos obligatorios');
    }
  }

  limpiarFormulario(): void {
    this.turnoForm = {
      paciente_id: 0,
      estudio_id: 0,
      extractor_id: 0,
      fechaHora: '',
      observaciones: ''
    };
  }
}

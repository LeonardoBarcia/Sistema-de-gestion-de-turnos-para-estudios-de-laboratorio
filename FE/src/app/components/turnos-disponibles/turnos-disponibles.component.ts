import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';
import { TurnoService } from '../../services/turno.service';
import { ExtractorService } from '../../services/extractor.service';
import { Turno } from '../../models/turno.model';
import { Extractor } from '../../models/extractor.model';

@Component({
    selector: 'app-turnos-disponibles',
    standalone: true,
    imports: [CommonModule, FormsModule, AltaTurnoComponent],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent implements OnInit {
    turnosDisponibles: Turno[] = [];
    extractores: Extractor[] = [];
    extractorSeleccionado: number | null = null;
    mostrarAltaTurno = false;
    turnoSeleccionado: Turno | null = null;
    cargando = false;
    error = '';

    constructor(
        private turnoService: TurnoService,
        private extractorService: ExtractorService
    ) {}

    ngOnInit(): void {
        this.cargarExtractores();
        this.cargarTurnosDisponibles();
    }

    cargarExtractores(): void {
        this.extractorService.getExtractores().subscribe({
            next: (extractores) => {
                this.extractores = extractores;
            },
            error: (error) => {
                console.error('Error al cargar extractores:', error);
                this.error = 'Error al cargar los extractores';
            }
        });
    }

    cargarTurnosDisponibles(): void {
        this.cargando = true;
        this.error = '';

        const filtro = {
            extractor_id: this.extractorSeleccionado || undefined
        };

        this.turnoService.getTurnos(filtro).subscribe({
            next: (turnos) => {
                this.turnosDisponibles = turnos.filter(turno => !turno.paciente);
                this.cargando = false;
            },
            error: (error) => {
                console.error('Error al cargar turnos disponibles:', error);
                this.error = 'Error al cargar los turnos disponibles';
                this.cargando = false;
            }
        });
    }

    onExtractorChange(): void {
        this.cargarTurnosDisponibles();
    }

    seleccionarTurno(turno: Turno): void {
        this.turnoSeleccionado = turno;
        this.mostrarAltaTurno = true;
    }

    cancelarAltaTurno(): void {
        this.mostrarAltaTurno = false;
        this.turnoSeleccionado = null;
        this.cargarTurnosDisponibles();
    }

    formatearFecha(fechaHora: string): string {
        const fecha = new Date(fechaHora);
        return fecha.toLocaleDateString('es-ES', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    obtenerNombreExtractor(extractorId: number): string {
        const extractor = this.extractores.find(e => e.id === extractorId);
        return extractor ? extractor.nombre_completo : 'Extractor no encontrado';
    }
}

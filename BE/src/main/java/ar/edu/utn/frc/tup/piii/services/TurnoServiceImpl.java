package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.*;
import ar.edu.utn.frc.tup.piii.entities.*;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoServiceImpl implements TurnoService {

    private final TurnoRepository turnoRepository;

    private final ModelMapper modelMapper;

    private final ExtractorService extractorService;

    private final PacienteService pacienteService;

    private final EstudioService estudioService;

    private final DisponibilidadTurnosRepository disponibilidadTurnosRepository;

    @Override
    public TurnoDTO createTurno(NewTurnoDTO newTurnoDTO) {
       //primer validacion El paciente, extractor y estudio deben existir
        if(pacienteService.getPacienteById(newTurnoDTO.getPacienteId()) == null||
            extractorService.getExtractorById(newTurnoDTO.getExtractorId())==null||
            estudioService.getEstudioById(newTurnoDTO.getEstudioId())==null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Extractor, Paciente o Estudio no existen");
        }

        //segunda validacion de Unicamente se permite agendar un turno por paciente y día
        LocalDate fechaturno = newTurnoDTO.getFechaHora().toLocalDate();
        if(turnoRepository.findTurnoEntitiesByPacienteId(newTurnoDTO.getPacienteId()).stream()
                .anyMatch(t->t.getFechaHora().toLocalDate().equals(fechaturno) && t.getStatus() == TurnoStatus.OCUPADO)){
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST,"El paciente ya tiene un turno agendado para el día indicado");
        }

        //tercera validacion de Un extractor no puede tomar más de un turno al mismo tiempo
        if(turnoRepository.findTurnoEntitiesByExtractorId(newTurnoDTO.getExtractorId()).stream()
                .anyMatch(t->t.getFechaHora().toLocalDate().equals(fechaturno) && t.getStatus() ==TurnoStatus.OCUPADO )){
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST,"Ya existe un turno para el extractor en esa fecha y hora");
        }

        //cuarta validacion de El turno debe estar disponible y haber estado programado previamente
        TurnoEntity turnoDisponible = turnoRepository.findTurnoEntitiesByFechaHoraAndExtractorId(
                        newTurnoDTO.getFechaHora(), newTurnoDTO.getExtractorId()).stream()
                .filter(t -> t.getStatus() == TurnoStatus.DISPONIBLE)
                .findFirst()
                .orElse(null);
        if(turnoDisponible ==null){
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST,"No hay turnos disponibles en ese horario para ese extractor");

        }
        // guardar los turnos cuando pasen todas las validaciones
        turnoDisponible.setPaciente(modelMapper.map(pacienteService.getPacienteById(newTurnoDTO.getPacienteId()),PacienteEntity.class));
        turnoDisponible.setEstudio(modelMapper.map(estudioService.getEstudioById(newTurnoDTO.getEstudioId()), EstudioEntity.class));
        turnoDisponible.setObservaciones(newTurnoDTO.getObservaciones());
        turnoDisponible.setStatus(TurnoStatus.OCUPADO);

        return modelMapper.map(turnoRepository.save(turnoDisponible),TurnoDTO.class);

    }

    @Override
    public List<TurnoDTO> getAllTurnosByExtractor(Long extractorId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByExtractorId(extractorId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByPaciente(Long pacienteId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByPacienteId(pacienteId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByEstudio(Long estudioId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByEstudioId(estudioId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByFecha(LocalDate fecha) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFecha(fecha);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnos() {
        List<TurnoEntity> turnoEntities = turnoRepository.findAll();
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    /*
        HELP:
        * Para componer LocalDateTime a partir de LocalDate y LocalTime, se puede usar el metodo atDate() de LocalTime.
          Ejemplo: LocalDateTime fechaHora = disponibilidad.getHoraInicio().atDate(fecha);
        * Se puede obtener la lista de intervalos de turnos desde la base de datos usando el repositorio DisponibilidadTurnosRepository.
          Ejemplo: List<DisponibilidadTurnosEntity> disponibilidades = disponibilidadTurnosRepository.findAll();
     */
    @Override
    public List<TurnoDTO> programarTurnos(LocalDate fecha) {
        if (!turnoRepository.findTurnoEntitiesByFecha(fecha).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los turnos ya están programados para la fecha indicada");
        }

        List<DisponibilidadTurnosEntity> disponibilidades = disponibilidadTurnosRepository.findAll();
        List<ExtractorDTO> extractores = extractorService.getAllExtractores();
        List<TurnoEntity> turnosProgramados = new ArrayList<>();

        for (ExtractorDTO extractorDTO : extractores) {
            ExtractorEntity extractor = modelMapper.map(extractorDTO, ExtractorEntity.class);
            
            for (DisponibilidadTurnosEntity disponibilidad : disponibilidades) {
                LocalDateTime fechaHora = disponibilidad.getHoraInicio().atDate(fecha);
                
                TurnoEntity turno = new TurnoEntity();
                turno.setExtractor(extractor);
                turno.setFechaHora(fechaHora);
                turno.setStatus(TurnoStatus.DISPONIBLE);
                turno.setPaciente(null);
                turno.setEstudio(null);
                turno.setObservaciones(null);
                turnosProgramados.add(turno);
            }
        }

        return modelMapper.map(turnoRepository.saveAll(turnosProgramados), new TypeToken<List<TurnoDTO>>() {}.getType());
    }
}

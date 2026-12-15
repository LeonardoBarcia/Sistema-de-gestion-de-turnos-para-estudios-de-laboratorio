package ar.edu.utn.frc.tup.piii.controllers;

import ar.edu.utn.frc.tup.piii.dtos.TurnoDTO;
import ar.edu.utn.frc.tup.piii.services.TurnoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;



@SpringBootTest
@AutoConfigureMockMvc
class TurnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TurnoService turnoService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void getTurnosTest() throws Exception {
        List<TurnoDTO> turnos = new ArrayList<>();
        Mockito.when(turnoService.getAllTurnos()).thenReturn(turnos);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/turnos"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(objectMapper.writeValueAsString(turnos)));

        Mockito.verify(turnoService).getAllTurnos();
    }

    @Test
    void getTurnosByEstudioTest() throws Exception {
        Long estudioId = 1L;
        List<TurnoDTO> turnos = new ArrayList<>();
        Mockito.when(turnoService.getAllTurnosByEstudio(estudioId)).thenReturn(turnos);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/turnos")
                        .param("estudio_id", estudioId.toString()))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(objectMapper.writeValueAsString(turnos)));

        Mockito.verify(turnoService).getAllTurnosByEstudio(estudioId);
    }

    @Test
    void getTurnosByExtractorTest() throws Exception {
        Long extractorID = 1L;
        List<TurnoDTO> turnos = new ArrayList<>();
        Mockito.when(turnoService.getAllTurnosByExtractor(extractorID)).thenReturn(turnos);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/turnos")
                        .param("extractor_id", extractorID.toString()))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(objectMapper.writeValueAsString(turnos)));

        Mockito.verify(turnoService).getAllTurnosByExtractor(extractorID);
    }

    @Test
    void getTurnosByFechaHoraTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void getTurnosByPacienteTest() throws Exception {
        Long pacienteID = 1L;
        List<TurnoDTO> turnos = new ArrayList<>();
        Mockito.when(turnoService.getAllTurnosByPaciente(pacienteID)).thenReturn(turnos);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/turnos")
                        .param("paciente_id", pacienteID.toString()))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(objectMapper.writeValueAsString(turnos)));

        Mockito.verify(turnoService).getAllTurnosByPaciente(pacienteID);
    }

    @Test
    void createNewTurnoTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void programarTurnosTest() throws Exception {
        fail("No test implemented yet");
    }
}
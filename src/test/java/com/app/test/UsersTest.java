package com.app.test;

import com.app.test.entity.Users;
import com.app.test.repository.UsersRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Asegura que los datos se reviertan después de cada test
@Slf4j
class UsersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsersRepository usersRepository; // Inyectamos el repositorio para preparar los datos

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateUser() throws Exception {
        // GIVEN: Creamos un objeto de usuario que queremos enviar
        Users newUser = new Users(null, "betsa", "betsa.cohen@example.com", LocalDateTime.now());

        // WHEN: Enviamos una petición POST al endpoint /api/users
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated()); // THEN: Verificamos que el estado HTTP sea 201 Created

        // THEN: Verificamos que el usuario realmente fue guardado en la base de datos
        Optional<Users> foundUser = usersRepository.findByUsername("betsa");
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("betsa.cohen@example.com");
    }

    @Test
    void testUpdateUserSuccess() throws Exception {
        // GIVEN: Un usuario existente en la base de datos
        LocalDateTime now = LocalDateTime.now();
        Optional<Users> savedUser = usersRepository.findByUsername("john_doe");
        assertThat(savedUser).isPresent();

        log.info("Existing user in testUpdateUserSuccess is: {}", savedUser);

        // Detalles del usuario para la actualización
        Users updatedDetails = new Users(null, "updatedUser", "updated@example.com", now); // ID es null, se usa el del path

        // WHEN: Se envía una petición PUT para actualizar el usuario
        mockMvc.perform(put("/api/users/{id}", savedUser.get().getId()) // Usamos el ID del usuario guardado
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDetails)))
                .andExpect(status().isOk()); // THEN: Verificamos que el estado HTTP sea 200 OK

        // THEN: Verificamos que los datos se actualizaron en la base de datos
        Optional<Users> foundUser = usersRepository.findById(savedUser.get().getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("updatedUser");
        assertThat(foundUser.get().getEmail()).isEqualTo("updated@example.com");
    }

    @Test
    void testUpdateUserFail() throws Exception {
        // GIVEN: Un usuario existente en la base de datos
        LocalDateTime now = LocalDateTime.now();
        Users savedUser = new Users(null, "betsa", "betsa.cohen@example.com", LocalDateTime.now());

        log.info("Non-existing user in testUpdateUserFail is: {}", savedUser);

        // Detalles del usuario para la actualización
        Users updatedDetails = new Users(null, "updatedUser", "updated@example.com", now); // ID es null, se usa el del path

        // WHEN: Se envía una petición PUT para actualizar el usuario
        mockMvc.perform(put("/api/users/{id}", savedUser.getId()) // Usamos el ID del usuario guardado
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDetails)))
                .andExpect(status().isNotFound()); // THEN: Verificamos que el estado HTTP sea 404
    }

    @Test
    void testDeleteUser() throws Exception {

        Optional<Users> savedUser = usersRepository.findByUsername("john_doe");
        assertThat(savedUser).isPresent();
        // GIVEN: Un usuario existente en la base de datos
        LocalDateTime now = LocalDateTime.now();
        // WHEN: Se envía una petición PUT para actualizar el usuario
        mockMvc.perform(delete("/api/users/{id}", savedUser.get().getId())) // Usamos el ID del usuario guardado
                .andExpect(status().isNoContent());

        // THEN: Verificamos que los datos se actualizaron en la base de datos
        Optional<Users> foundUser = usersRepository.findById(savedUser.get().getId());
        assertThat(foundUser).isNotPresent();
    }
}
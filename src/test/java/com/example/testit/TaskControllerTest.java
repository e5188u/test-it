package com.example.testit;

import com.example.testit.adapter.user.CurrentUserServiceFake;
import com.example.testit.model.Task;
import com.example.testit.model.User;
import com.example.testit.repository.TaskRepository;
import com.example.testit.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private CurrentUserServiceFake currentUserServiceFake;

    private Long userId;

    @BeforeEach
    void setUp() {
        User user = new User("testuser");
        userRepository.save(user);
        userId = user.getId();
        currentUserServiceFake.setCurrent(userId);
    }

    @Test
    void getAllTasks_shouldReturn401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAllTasks_shouldReturnEmptyList_initially() throws Exception {
        mockMvc.perform(get("/tasks")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void createTask_shouldCreateTask() throws Exception {
        String taskJson = """
            {
                "title": "Test Task",
                "description": "Test Description"
            }
            """;

        mockMvc.perform(post("/tasks")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("OUVERT"));
    }

    @Test
    void getTasksByUser_shouldReturnUserTasks() throws Exception {
        mockMvc.perform(get("/tasks/user/{userId}", userId)
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    //  Partie 2 :

    @Test
    void user_canRead_but_cannotCreate() throws Exception {
        mockMvc.perform(get("/tasks")
                        .with(httpBasic("user", "user123")))
                .andExpect(status().isOk());

        String taskJson = """
            {
                "title": "t1",
                "description": "d1"
            }
            """;

        mockMvc.perform(post("/tasks")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void manager_canCreateTask() throws Exception {
        String taskJson = """
            {
                "title": "t1",
                "description": "d1"
            }
            """;

        mockMvc.perform(post("/tasks")
                        .with(httpBasic("manager", "manager123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("t1"));
    }

    @Test
    void delete_isRestrictedToAdmin() throws Exception {
        Task t = new Task();
        t.setTitle("to delete");
        t.setDescription("desc");
        taskRepository.save(t);

        mockMvc.perform(delete("/tasks/{id}", t.getId())
                        .with(httpBasic("manager", "manager123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/tasks/{id}", t.getId())
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().is2xxSuccessful());
    }
    @Test
    void admin_canReadTasks() throws Exception {
        mockMvc.perform(get("/tasks").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());
    }


}

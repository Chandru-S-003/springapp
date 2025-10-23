package com.examly.springapp;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ActiveProfiles("test")
@SpringBootTest(classes = SpringappApplication.class)
@AutoConfigureMockMvc
class SpringappAttendanceTests {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper om = new ObjectMapper();

    // -------------------- API Tests --------------------

    @Order(1)
    @Test
    void should_add_attendance_and_return_200() throws Exception {
        String attendanceData = """
            {
              "studentName": "John Doe",
              "classroom": "Math101",
              "attendanceDateTime": "%s",
              "performanceScore": 85.0
            }
        """.formatted(LocalDateTime.now());

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentName").value("John Doe"))
            .andExpect(jsonPath("$.classroom").value("Math101"))
            .andExpect(jsonPath("$.performanceScore").value(85.0));
    }

    @Order(2)
    @Test
    void should_allow_duplicate_student_and_return_200() throws Exception {
        String attendanceData = """
            {
              "studentName": "John Doe",
              "classroom": "Science201",
              "attendanceDateTime": "%s",
              "performanceScore": 92.0
            }
        """.formatted(LocalDateTime.now());

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData))
            .andExpect(status().isOk());
    }

    @Order(3)
    @Test
    void should_return_all_attendance_as_array() throws Exception {
        mockMvc.perform(get("/api/attendance/all")
                .with(jwt())
                .accept(MediaType.APPLICATION_JSON))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Order(4)
    @Test
    void should_return_attendance_by_classroom() throws Exception {
        mockMvc.perform(get("/api/attendance/byClassroom")
                .with(jwt())
                .param("classroom", "Math101")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Order(5)
    @Test
    void should_return_empty_array_for_nonexistent_classroom() throws Exception {
        mockMvc.perform(get("/api/attendance/byClassroom")
                .with(jwt())
                .param("classroom", "NonexistentClassroom")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Order(6)
    @Test
    void should_return_attendance_sorted_by_date() throws Exception {
        mockMvc.perform(get("/api/attendance/sortedByDate")
                .with(jwt())
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Order(7)
    @Test
    void should_delete_attendance_successfully() throws Exception {
        // Create an attendance record first
        String attendanceData = """
            {
              "studentName": "Delete Student",
              "classroom": "TempClass",
              "attendanceDateTime": "%s",
              "performanceScore": 75.0
            }
        """.formatted(LocalDateTime.now());

        String response = mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);

        JsonNode node = om.readTree(response);
        long id = node.get("id").asLong();
        assertTrue(id > 0);

        // Delete the attendance record
        mockMvc.perform(delete("/api/attendance/{id}", id).with(jwt()))
            .andExpect(status().isOk());
    }

    @Order(8)
    @Test
    void should_handle_multiple_students_same_classroom() throws Exception {
        String attendanceData1 = """
            {
              "studentName": "Alice Smith",
              "classroom": "Physics102",
              "attendanceDateTime": "%s",
              "performanceScore": 88.0
            }
        """.formatted(LocalDateTime.now());

        String attendanceData2 = """
            {
              "studentName": "Bob Johnson",
              "classroom": "Physics102",
              "attendanceDateTime": "%s",
              "performanceScore": 91.0
            }
        """.formatted(LocalDateTime.now());

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData1))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData2))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/attendance/byClassroom")
                .with(jwt())
                .param("classroom", "Physics102"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Order(9)
    @Test
    void should_allow_same_student_different_performance_scores() throws Exception {
        String attendanceData1 = """
            {
              "studentName": "Charlie Brown",
              "classroom": "Chemistry101",
              "attendanceDateTime": "%s",
              "performanceScore": 70.0
            }
        """.formatted(LocalDateTime.now().minusHours(2));

        String attendanceData2 = """
            {
              "studentName": "Charlie Brown",
              "classroom": "Chemistry101",
              "attendanceDateTime": "%s",
              "performanceScore": 85.0
            }
        """.formatted(LocalDateTime.now());

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performanceScore").value(70.0));

        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(attendanceData2))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performanceScore").value(85.0));
    }
    @Order(10)
    @Test
    void should_allow_same_student_multiple_scores() throws Exception {
        String firstEntry = """
            {
              "studentName": "Charlie Brown",
              "classroom": "Chemistry101",
              "attendanceDateTime": "%s",
              "performanceScore": 72.0
            }
        """.formatted(LocalDateTime.now().minusMinutes(90));
    
        String secondEntry = """
            {
              "studentName": "Charlie Brown",
              "classroom": "Chemistry101",
              "attendanceDateTime": "%s",
              "performanceScore": 88.5
            }
        """.formatted(LocalDateTime.now());
    
        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(firstEntry))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performanceScore").value(72.0));
    
        mockMvc.perform(post("/api/attendance/add")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(secondEntry))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performanceScore").value(88.5));
    }
    
    // -------------------- Project Structure Tests --------------------

    @Test
    void controller_directory_should_exist() { 
        assertDir("src/main/java/com/examly/springapp/controller"); 
    }

    @Test
    void attendance_controller_file_should_exist() { 
        assertFile("src/main/java/com/examly/springapp/controller/StudentAttendanceController.java"); 
    }

    @Test
    void model_directory_should_exist() { 
        assertDir("src/main/java/com/examly/springapp/model"); 
    }

    @Test
    void attendance_model_file_should_exist() { 
        assertFile("src/main/java/com/examly/springapp/model/StudentAttendance.java"); 
    }

    @Test
    void repository_directory_should_exist() { 
        assertDir("src/main/java/com/examly/springapp/repository"); 
    }

    @Test
    void attendance_repository_file_should_exist() { 
        assertFile("src/main/java/com/examly/springapp/repository/StudentAttendanceRepository.java"); 
    }

    @Test
    void service_directory_should_exist() { 
        assertDir("src/main/java/com/examly/springapp/service"); 
    }

    @Test
    void attendance_service_interface_should_exist() { 
        checkClassExists("com.examly.springapp.service.StudentAttendanceService"); 
    }

    @Test
    void attendance_service_impl_class_should_exist() { 
        checkClassExists("com.examly.springapp.service.StudentAttendanceServiceImpl"); 
    }

    @Test
    void attendance_model_should_have_required_fields() { 
        checkFieldExists("com.examly.springapp.model.StudentAttendance", "studentName");
        checkFieldExists("com.examly.springapp.model.StudentAttendance", "classroom");
        checkFieldExists("com.examly.springapp.model.StudentAttendance", "attendanceDateTime");
        checkFieldExists("com.examly.springapp.model.StudentAttendance", "performanceScore");
    }

    // -------------------- Helpers --------------------

    private void assertDir(String path) {
        assertTrue(new java.io.File(path).exists(), "Missing directory: " + path);
    }

    private void assertFile(String path) {
        assertTrue(new java.io.File(path).exists(), "Missing file: " + path);
    }

    private void checkClassExists(String className) {
        try { 
            Class.forName(className); 
        }
        catch (ClassNotFoundException e) { 
            fail("Class " + className + " does not exist."); 
        }
    }

    private void checkFieldExists(String className, String fieldName) {
        try {
            Class<?> clazz = Class.forName(className);
            clazz.getDeclaredField(fieldName);
        } catch (ClassNotFoundException | NoSuchFieldException e) {
            fail("Field " + fieldName + " in class " + className + " does not exist.");
        }
    }
}
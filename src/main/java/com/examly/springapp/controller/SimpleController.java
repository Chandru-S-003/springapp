package com.examly.springapp.controller;

import com.examly.springapp.model.StudentAttendance;
import com.examly.springapp.service.StudentAttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*")
public class SimpleController {

    @Autowired
    private StudentAttendanceService service;

    @GetMapping("/")
    public String home() {
        return "Backend is running - Student Attendance API";
    }

    @PostMapping("/add")
    public StudentAttendance addAttendance(@RequestBody StudentAttendance attendance) {
        return service.addAttendance(attendance);
    }

    @GetMapping("/all")
    public List<StudentAttendance> getAllAttendance() {
        return service.getAllAttendance();
    }


    @GetMapping("/classroom/{classroom}")
    public List<StudentAttendance> getAttendanceByClassroom(@PathVariable String classroom) {
        return service.getAttendanceByClassroom(classroom);
    }

    @GetMapping("/sorted")
    public List<StudentAttendance> getAttendanceSortedByDate() {
        return service.getAttendanceSortedByDate();
    }


    @DeleteMapping("/delete/{id}")
    public String deleteAttendance(@PathVariable Long id) {
        service.deleteAttendance(id);
        return "Deleted attendance record with ID: " + id;
    }
}

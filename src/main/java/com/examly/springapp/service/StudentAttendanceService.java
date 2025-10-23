package com.examly.springapp.service;

import com.examly.springapp.model.StudentAttendance;
import java.util.List;

public interface StudentAttendanceService {
    
    StudentAttendance addAttendance(StudentAttendance attendance);
    
    List<StudentAttendance> getAllAttendance();
    
    List<StudentAttendance> getAttendanceByClassroom(String classroom);
    
    List<StudentAttendance> getAttendanceSortedByDate();
    
    void deleteAttendance(Long id);
}
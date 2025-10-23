package com.examly.springapp.service;

import com.examly.springapp.model.StudentAttendance;
import com.examly.springapp.repository.StudentAttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentAttendanceServiceImpl implements StudentAttendanceService {
    
    @Autowired
    private StudentAttendanceRepository repository;
    
    @Override
    public StudentAttendance addAttendance(StudentAttendance attendance) {
        return repository.save(attendance);
    }
    
    @Override
    public List<StudentAttendance> getAllAttendance() {
        return repository.findAll();
    }
    
    @Override
    public List<StudentAttendance> getAttendanceByClassroom(String classroom) {
        return repository.findByClassroom(classroom);
    }
    
    @Override
    public List<StudentAttendance> getAttendanceSortedByDate() {
        return repository.findAllOrderByAttendanceDateTimeAsc();
    }
    
    @Override
    public void deleteAttendance(Long id) {
        repository.deleteById(id);
    }
}

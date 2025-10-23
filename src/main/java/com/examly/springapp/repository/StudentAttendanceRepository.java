package com.examly.springapp.repository;

import com.examly.springapp.model.StudentAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    
    List<StudentAttendance> findByClassroom(String classroom);
    
    @Query("SELECT s FROM StudentAttendance s ORDER BY s.attendanceDateTime ASC")
    List<StudentAttendance> findAllOrderByAttendanceDateTimeAsc();
}
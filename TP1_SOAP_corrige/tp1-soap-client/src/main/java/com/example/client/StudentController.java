package com.example.client;

import com.example.soap.student.Student;
import com.example.soap.student.StudentDetailsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Petit endpoint REST pour tester le client dans le navigateur :
 * http://localhost:8081/student/Sajal
 */
@RestController
public class StudentController {

    @Autowired
    private StudentClient studentClient;

    @GetMapping("/student/{name}")
    public ResponseEntity<Student> getStudent(@PathVariable String name) {
        StudentDetailsResponse response = studentClient.getStudent(name);
        if (response == null || response.getStudent() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response.getStudent());
    }
}

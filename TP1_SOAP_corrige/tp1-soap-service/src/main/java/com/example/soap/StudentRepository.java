package com.example.soap;

import com.example.soap.student.Student;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * "Base de donnees" fictive : des etudiants codes en dur dans une HashMap.
 */
@Repository
public class StudentRepository {

    private static final Map<String, Student> students = new HashMap<>();

    @PostConstruct
    public void initData() {
        addStudent("Sajal", 5, "Pune");
        addStudent("Kajal", 5, "Chicago");
        addStudent("Lokesh", 6, "Delhi");
        addStudent("Sukesh", 7, "Noida");
    }

    private void addStudent(String name, int standard, String address) {
        Student student = new Student();
        student.setName(name);
        student.setStandard(standard);
        student.setAddress(address);
        students.put(name, student);
    }

    public Student findStudent(String name) {
        Assert.notNull(name, "The Student's name must not be null");
        return students.get(name);
    }
}

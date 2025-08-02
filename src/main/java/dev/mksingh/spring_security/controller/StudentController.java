package dev.mksingh.spring_security.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.mksingh.spring_security.entity.Student;

@RestController
@RequestMapping("/students")
public class StudentController {
    private ArrayList<Student> students = new ArrayList<Student>(List.of(
            new Student("1", "mksingh", 100),
            new Student("2", "Mukesh", 100)));

    @GetMapping
    public List<Student> getStudents() {
        return students;
    }

    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable String id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
    }

    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        this.students.add(student);
        return student;
    }

}

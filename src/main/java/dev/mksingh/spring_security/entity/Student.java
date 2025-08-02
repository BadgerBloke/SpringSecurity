package dev.mksingh.spring_security.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Student {

    @Id
    private String id;
    private String name;
    private Integer marks;

    public Student(String id, String name, Integer marks) {
        this.id = id;
        this.name = name;
        this.marks = marks;
    }
}

package com.studentcrud;

import javafx.beans.property.*;

/**
 * Model class representing a Student record.
 * Uses JavaFX properties for TableView data binding.
 */
public class Student {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty course;
    private final StringProperty yearLevel;

    public Student(int id, String name, String course, String yearLevel) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.course = new SimpleStringProperty(course);
        this.yearLevel = new SimpleStringProperty(yearLevel);
    }

    // Getters
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getCourse() { return course.get(); }
    public String getYearLevel() { return yearLevel.get(); }

    // JavaFX Property accessors (required for TableView column binding)
    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public StringProperty courseProperty() { return course; }
    public StringProperty yearLevelProperty() { return yearLevel; }
}

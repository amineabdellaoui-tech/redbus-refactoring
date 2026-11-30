package com.redbus.model;
import java.util.Objects;

public class Passenger {
    private final int age;
    private final String name;
    private final String gender;

    public Passenger(int age, String name, String gender) {
        this.name = Objects.requireNonNull(name, "name");
        this.gender = Objects.requireNonNull(gender, "gender");
        this.age = age;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
}
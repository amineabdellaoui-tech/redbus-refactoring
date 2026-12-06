
package com.redbus.model;

import java.util.Objects;

public class Passenger {
    private final int age;
    private final String name;
    private final Gender gender;

    public Passenger(int age, String name, Gender gender) {
        this.name = Objects.requireNonNull(name, "name");
        this.gender = Objects.requireNonNull(gender, "gender");
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Gender getGender() {
        return gender;
    }
}

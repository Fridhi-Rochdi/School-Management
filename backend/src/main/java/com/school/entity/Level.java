package com.school.entity;

/**
 * Level Enum
 * Defines academic levels for students
 */
public enum Level {
    KINDERGARTEN("Kindergarten"),
    ELEMENTARY_1("Elementary Grade 1"),
    ELEMENTARY_2("Elementary Grade 2"),
    ELEMENTARY_3("Elementary Grade 3"),
    ELEMENTARY_4("Elementary Grade 4"),
    ELEMENTARY_5("Elementary Grade 5"),
    MIDDLE_SCHOOL_6("Middle School Grade 6"),
    MIDDLE_SCHOOL_7("Middle School Grade 7"),
    MIDDLE_SCHOOL_8("Middle School Grade 8"),
    HIGH_SCHOOL_9("High School Grade 9"),
    HIGH_SCHOOL_10("High School Grade 10"),
    HIGH_SCHOOL_11("High School Grade 11"),
    HIGH_SCHOOL_12("High School Grade 12"),
    UNDERGRADUATE_1("Undergraduate Year 1"),
    UNDERGRADUATE_2("Undergraduate Year 2"),
    UNDERGRADUATE_3("Undergraduate Year 3"),
    UNDERGRADUATE_4("Undergraduate Year 4"),
    GRADUATE("Graduate"),
    POSTGRADUATE("Postgraduate");

    private final String displayName;

    Level(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

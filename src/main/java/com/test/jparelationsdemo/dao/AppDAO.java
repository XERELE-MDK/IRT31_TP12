package com.test.jparelationsdemo.dao;

import com.test.jparelationsdemo.entity.*;

import java.util.List;

public interface AppDAO {

    void save(Instructor instructor);

    Instructor findInstructorById(int id);

    void deleteInstructorById(int id);

    InstructorDetail findInstructorDetailById(int id);

    void deleteInstructorDetailById(int id);

    void save(Course course);

    void deleteCourseById(int id);

    Course findCourseAndStudentsByCourseId(int id);

    Student findStudentAndCoursesByStudentId(int id);

    void update(Student student);

    void deleteStudentById(int id);

    Course findCourseById(int id);

    List<Instructor> findAllInstructors();

    List<Instructor> findAllInstructorsJoinFetch();

    List<Course> findCoursesByInstructorId(int id);

    Instructor findInstructorByIdJoinFetch(int id);
}
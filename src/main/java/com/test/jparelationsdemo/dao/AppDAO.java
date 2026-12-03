package com.test.jparelationsdemo.dao;

import com.test.jparelationsdemo.entity.*;

import java.util.List;

public interface AppDAO {

    // Ex. 5.1 / 5.2 : OneToOne unidirectionnel
    void save(Instructor instructor);

    Instructor findInstructorById(int id);

    void deleteInstructorById(int id);

    // Ex. 5.3 : OneToOne bidirectionnel
    InstructorDetail findInstructorDetailById(int id);

    void deleteInstructorDetailById(int id);

    // Ex. 5.5 : OneToMany unidirectionnel (Course -> Review)
    void save(Course course);

    void deleteCourseById(int id);

    // ===== TP12 =====

    // Ex. 5.3 : ManyToMany + JOIN FETCH
    Course findCourseAndStudentsByCourseId(int id);

    Student findStudentAndCoursesByStudentId(int id);

    // Ex. 5.4 : merge + suppression en rompant les associations
    void update(Student student);

    void deleteStudentById(int id);

    // Ex. 5.5 : fetch EAGER vs LAZY
    Course findCourseById(int id);

    // Ex. 5.6 : problème N+1
    List<Instructor> findAllInstructors();

    List<Instructor> findAllInstructorsJoinFetch();

    // Ex. 5.7 : LazyInitializationException
    List<Course> findCoursesByInstructorId(int id);

    Instructor findInstructorByIdJoinFetch(int id);
}
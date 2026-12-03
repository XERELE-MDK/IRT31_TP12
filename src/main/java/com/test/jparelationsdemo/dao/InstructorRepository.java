package com.test.jparelationsdemo.dao;

import com.test.jparelationsdemo.entity.Instructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InstructorRepository extends JpaRepository<Instructor, Integer> {

    @Override
    @EntityGraph(attributePaths = {"courses", "instructorDetail"})
    Optional<Instructor> findById(Integer id);

    @EntityGraph(value = "Instructor.coursesAndDetail")
    Optional<Instructor> findWithGraphById(Integer id);

    @Query("select i from Instructor i JOIN FETCH i.courses where i.id = :id")
    Instructor findInstructorWithCourses(@Param("id") int id);
}

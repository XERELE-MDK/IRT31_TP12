package com.test.jparelationsdemo.dao;

import com.test.jparelationsdemo.entity.Instructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

// TP12 Ex. 5.7 : solutions "Spring Data JPA" à la LazyInitializationException.
public interface InstructorRepository extends JpaRepository<Instructor, Integer> {

    // Solution 3 : @EntityGraph -> Spring ajoute les JOIN nécessaires à la requête de findById.
    @Override
    @EntityGraph(attributePaths = {"courses", "instructorDetail"})
    Optional<Instructor> findById(Integer id);

    // Variante : réutiliser le graphe nommé déclaré sur l'entité (@NamedEntityGraph).
    @EntityGraph(value = "Instructor.coursesAndDetail")
    Optional<Instructor> findWithGraphById(Integer id);

    // Alternative : écrire soi-même le JOIN FETCH avec @Query.
    @Query("select i from Instructor i JOIN FETCH i.courses where i.id = :id")
    Instructor findInstructorWithCourses(@Param("id") int id);
}

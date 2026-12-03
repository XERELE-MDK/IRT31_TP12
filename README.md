# IRT31_TP12

Lab 12 — `@ManyToMany`, fetch types and the N+1 problem (Spring Boot 4, JPA / Hibernate, JDK 25, MariaDB).

- `Course ⇄ Student` many-to-many mapping with the `course_student` join table.
- Fetch EAGER vs LAZY, N+1 reproduced and fixed with `JOIN FETCH`.
- `LazyInitializationException` and its three fixes (separate query, `JOIN FETCH`, `@EntityGraph`).

## Run

1. Create the schema: `sql/script.sql` (database `hb-05-many-to-many`, user `springstudent`).
2. Uncomment one exercise at a time in `JpaRelationsDemoApplication`, then run the app.

## Files

- `RESPONSES.MD`: cascade table, classic pitfalls and answers to the questions (French).
- `LOGS.md`: annotated SQL logs for each exercise (French).

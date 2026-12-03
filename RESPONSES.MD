# REPONSES.md — TP 12 : `@ManyToMany`, types de Fetch et problème N+1

**Étudiant :** Mohamed Elhafed Kah — matricule ESP 251015
**Module :** Spring Boot 4 — JPA / Hibernate : mappings avancés, partie 2 (JDK 25)

---

## Exercice 5.8 — Récapitulatif des cascades

| Relation | Cascade retenue | Justification (durée de vie) |
|---|---|---|
| `@OneToOne Instructor → InstructorDetail` | `ALL` | La fiche détail appartient à l'instructeur : elle naît et meurt avec lui. |
| `@OneToMany Course → Review` | `ALL` | Un avis n'existe pas sans son cours. |
| `@OneToMany Instructor ⇄ Course` / `@ManyToOne Course → Instructor` | tout sauf `REMOVE` | Un cours et un instructeur vivent indépendamment. |
| `@ManyToMany Course ⇄ Student` | tout sauf `REMOVE` | Supprimer un cours ne doit pas supprimer les étudiants (et inversement). |

### Les pièges classiques

1. **`LazyInitializationException`** — *Détection :* exception « no session » quand on lit une collection LAZY après la transaction (Ex. 5.7). *Éviter :* charger la collection avant (`JOIN FETCH`, `@EntityGraph`).
2. **Problème N+1** — *Détection :* dans les logs, 1 `select` puis un `select` par ligne (Ex. 5.6 : 4 requêtes pour 3 instructeurs). *Éviter :* `JOIN FETCH`.
3. **Oubli de `addX()`** — *Détection :* l'objet est bien inséré mais la FK ou la ligne de jonction manque. *Éviter :* toujours passer par `addStudent` / `addCourse` / `add`.
4. **Cascade `REMOVE` mal placé** — *Détection :* un `delete` inattendu sur l'autre table. *Éviter :* `REMOVE` seulement quand l'enfant n'existe pas sans le parent.
5. **Confusion `mappedBy` / `@JoinColumn`** — *Détection :* colonne ou table de jonction en double, ou relation jamais écrite. *Éviter :* `@JoinColumn`/`@JoinTable` du côté propriétaire, `mappedBy` de l'autre.

---

## Questions de compréhension

### 1. Qui porte la `@JoinTable` ?

Le **côté propriétaire** (ici `Course`).

- `joinColumns` : la colonne qui pointe vers le **propriétaire** → `course_id` → `Course`.
- `inverseJoinColumns` : la colonne qui pointe vers l'**autre côté** → `student_id` → `Student`.

### 2. Pourquoi pas de `CascadeType.REMOVE` sur `Course ⇄ Student` ?

Parce qu'un étudiant suit plusieurs cours.
Scénario catastrophe : on supprime le cours « Chimie » → tous ses étudiants sont supprimés, et ils disparaissent aussi de leurs autres cours (Maths, Physique…).

### 3. Fetch par défaut

| Annotation | Défaut |
|---|---|
| `@OneToOne` | EAGER |
| `@ManyToOne` | EAGER |
| `@OneToMany` | LAZY |
| `@ManyToMany` | LAZY |

Heuristique : **« vers un seul objet » = EAGER, « vers une collection » = LAZY** (ce qui se termine par *One* est EAGER, par *Many* est LAZY).

### 4. Le problème N+1

Pour N parents, Hibernate fait **1 requête** pour la liste, puis **1 requête par parent** pour charger ses enfants : **1 + N requêtes**.
Cause : les enfants ne sont pas chargés avec la liste, mais parent par parent.
Dans les logs : un `select ... from instructor`, puis **le même `select` répété N fois** avec seulement le paramètre qui change (`where id=?` → 1, 2, 3).

### 5. Pourquoi `JOIN FETCH` règle les deux problèmes ?

Il charge le parent **et** ses enfants **en une seule requête SQL** (une jointure).
- Plus de requête par parent → plus de N+1.
- La collection est déjà remplie quand la transaction se ferme → plus de `LazyInitializationException`.

### 6. Quand survient une `LazyInitializationException` ?

Quand on accède à une association **LAZY non encore chargée** alors que la **session/transaction est fermée** (entité détachée).
Solutions : requête séparée, **`JOIN FETCH`**, `@EntityGraph`.
La plus idiomatique : **`JOIN FETCH`** (ou `@EntityGraph` avec Spring Data).

### 7. Supprimer un étudiant : pourquoi le retirer des cours d'abord ?

Parce que c'est `Course` (propriétaire) qui gère la table `course_student`. Hibernate ne supprime les lignes de jonction que si on retire l'étudiant de `course.getStudents()`.
Si on l'oublie : les lignes `course_student` restent et le `DELETE` de l'étudiant échoue avec une **violation de clé étrangère** (vérifié, voir LOGS.md, Ex. 5.4 C).

### 8. Qui écrit dans `course_student` ?

**Hibernate, automatiquement**, au `flush`/`commit`, quand la collection `students` du côté propriétaire change :
- ajout d'un étudiant dans `course.getStudents()` → `insert` ;
- retrait d'un étudiant ou suppression du cours → `delete`.

On n'écrit **jamais** soi-même dans cette table : on modifie seulement les collections Java.

package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "language")
public class Language {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "language_id")
    private Byte id;

    // ИСПРАВЛЕНО: CHAR(20) вместо VARCHAR(20)
    @Column(name = "name", nullable = false, columnDefinition = "CHAR(20)")
    private String name;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "language")
    private Set<Film> films = new HashSet<>();

    @OneToMany(mappedBy = "originalLanguage")
    private Set<Film> originalLanguageFilms = new HashSet<>();

    public Language() {
        this.lastUpdate = LocalDateTime.now();
    }

    public Language(String name) {
        this();
        this.name = name;
    }

    public Byte getId() { return id; }
    public void setId(Byte id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public Set<Film> getFilms() { return films; }
    public void setFilms(Set<Film> films) { this.films = films; }

    public Set<Film> getOriginalLanguageFilms() { return originalLanguageFilms; }
    public void setOriginalLanguageFilms(Set<Film> originalLanguageFilms) { this.originalLanguageFilms = originalLanguageFilms; }

    @Override
    public String toString() {
        return "Language{id=" + id + ", name='" + name + "'}";
    }
}
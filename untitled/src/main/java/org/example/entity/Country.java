package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "country")
public class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id")
    private Short id;

    @Column(name = "country", nullable = false, length = 50)
    private String country;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "country")
    private Set<City> cities = new HashSet<>();

    public Country() {
        this.lastUpdate = LocalDateTime.now();
    }

    public Country(String country) {
        this();
        this.country = country;
    }

    public Short getId() { return id; }
    public void setId(Short id) { this.id = id; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public Set<City> getCities() { return cities; }
    public void setCities(Set<City> cities) { this.cities = cities; }

    @Override
    public String toString() {
        return "Country{id=" + id + ", country='" + country + "'}";
    }
}
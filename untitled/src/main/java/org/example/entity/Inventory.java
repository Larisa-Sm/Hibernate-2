package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "inventory")
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer id; // MEDIUMINT UNSIGNED → Integer

    @ManyToOne
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @ManyToOne
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "inventory")
    private Set<Rental> rentals = new HashSet<>();

    public Inventory() {
        this.lastUpdate = LocalDateTime.now();
    }

    public Inventory(Film film, Store store) {
        this();
        this.film = film;
        this.store = store;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Store getStore() { return store; }
    public void setStore(Store store) { this.store = store; }

    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public Set<Rental> getRentals() { return rentals; }
    public void setRentals(Set<Rental> rentals) { this.rentals = rentals; }

    @Override
    public String toString() {
        return "Inventory{id=" + id + ", film=" +
                (film != null ? film.getTitle() : "null") +
                ", store=" + (store != null ? store.getId() : "null") + "}";
    }
}
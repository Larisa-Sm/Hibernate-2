package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "store")
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Byte id;

    @OneToOne
    @JoinColumn(name = "manager_staff_id", nullable = false, unique = true)
    private Staff managerStaff;

    @ManyToOne
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "store")
    private Set<Customer> customers = new HashSet<>();

    @OneToMany(mappedBy = "store")
    private Set<Inventory> inventories = new HashSet<>();

    @OneToMany(mappedBy = "store")
    private Set<Staff> staff = new HashSet<>();

    public Store() {
        this.lastUpdate = LocalDateTime.now();
    }

    public Store(Staff managerStaff, Address address) {
        this();
        this.managerStaff = managerStaff;
        this.address = address;
    }

    public Byte getId() { return id; }
    public void setId(Byte id) { this.id = id; }

    public Staff getManagerStaff() { return managerStaff; }
    public void setManagerStaff(Staff managerStaff) { this.managerStaff = managerStaff; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public Set<Customer> getCustomers() { return customers; }
    public void setCustomers(Set<Customer> customers) { this.customers = customers; }

    public Set<Inventory> getInventories() { return inventories; }
    public void setInventories(Set<Inventory> inventories) { this.inventories = inventories; }

    public Set<Staff> getStaff() { return staff; }
    public void setStaff(Set<Staff> staff) { this.staff = staff; }

    @Override
    public String toString() {
        return "Store{id=" + id + ", manager=" +
                (managerStaff != null ? managerStaff.getFirstName() + " " + managerStaff.getLastName() : "null") + "}";
    }
}
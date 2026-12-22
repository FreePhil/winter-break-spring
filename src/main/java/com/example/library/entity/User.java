package com.example.library.entity;


import jakarta.persistence.*;
@Entity
@Table(name = "members")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true)
    public String username;
    public String passwordHash;
    public String role;
    public boolean enabled = true;

    protected User() {}
    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

}

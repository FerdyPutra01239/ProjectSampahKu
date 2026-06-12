package com.sinclab.wastemanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Abstract base class Person.
 * Menerapkan konsep OOP:
 *  - Abstract Class: tidak bisa diinstansiasi langsung
 *  - Encapsulation: semua field private, akses via getter/setter (Lombok)
 *  - Inheritance: diwariskan ke class Warga
 */
@MappedSuperclass
@Getter
@Setter
public abstract class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nama tidak boleh kosong")
    @Column(nullable = false, length = 100)
    private String nama;

    @NotBlank(message = "Nomor telepon tidak boleh kosong")
    @Column(name = "no_telepon", nullable = false, length = 15)
    private String noTelepon;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Abstract method — wajib di-override oleh subclass (Polymorphism).
     * Setiap entitas punya representasi info yang berbeda.
     */
    public abstract String getInfo();

    /**
     * Validasi nomor telepon (contoh encapsulation + validasi di dalam class).
     */
    public void setNoTelepon(String noTelepon) {
        if (noTelepon == null || !noTelepon.matches("^(\\+62|0)[0-9]{8,12}$")) {
            throw new IllegalArgumentException("Nomor telepon tidak valid. Format: 08xxx atau +62xxx");
        }
        this.noTelepon = noTelepon;
    }
}

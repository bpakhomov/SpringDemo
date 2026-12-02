package com.example.application_service.entity;


import com.example.application_service.enums.ApplicationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "applications")
public class Application {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private int id;

    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.IN_PROGRESS;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Column(name = "term_days", nullable = false)
    private int termDays;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "photos")
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private List<Photo> photos = new ArrayList<>();

    public Application(User user, int amount, int termMonths) {
        this.user = user;
        this.amount = amount;
        this.termDays = termMonths;
    }

    public Application() {    }

    @Override
    public String toString() {
        return "Application{" +
                "\nid=" + id +
                ",\nuser=" + user.getId() +
                ",\nstatus=" + status +
                ",\namount=" + amount +
                ",\ntermMonths=" + termDays +
                "\n}";
    }

    public void addPhoto(Photo photo) {
        photos.add(photo);
        photo.setApplication(this);
    }

    public void setTermMonths(int termMonths) {
        this.termDays = termMonths;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setTermMonths(byte termMonths) {
        if ( 1 <= termMonths && termMonths <= 12)
            this.termDays = termMonths;
    }

    public int getTermMonths() {
        return termDays;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public int getId() {
        return id;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}

package com.awd.conference.conference.entity;

import com.awd.conference.organizer.entity.Organizer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "conference")
public class Conference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    /** Colonne renommée : "date" est un mot réservé dans plusieurs SGBD. */
    @Column(name = "conference_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private int nbrMax;

    @Column(nullable = false)
    private int nbrReservation;

    /** Chemin de l'image servie par le front Angular, ex : /images/conferences/c1.jpg */
    private String picture;

    /**
     * Une conférence a plusieurs organisateurs, un organisateur peut organiser plusieurs conférences.
     * Conference est le côté propriétaire : c'est elle qui remplit la table de jointure conference_organizer.
     */
    @ManyToMany
    @JoinTable(name = "conference_organizer",
            joinColumns = @JoinColumn(name = "conference_id"),
            inverseJoinColumns = @JoinColumn(name = "organizer_id"))
    private Set<Organizer> organizers = new LinkedHashSet<>();

    public Conference() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getNbrMax() { return nbrMax; }
    public void setNbrMax(int nbrMax) { this.nbrMax = nbrMax; }

    public int getNbrReservation() { return nbrReservation; }
    public void setNbrReservation(int nbrReservation) { this.nbrReservation = nbrReservation; }

    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }

    public Set<Organizer> getOrganizers() { return organizers; }
    public void setOrganizers(Set<Organizer> organizers) { this.organizers = organizers; }
}

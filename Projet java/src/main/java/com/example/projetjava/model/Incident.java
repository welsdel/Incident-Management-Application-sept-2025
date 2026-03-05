package com.example.projetjava.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Entité JPA représentant la table Incidents en base MySQL.
 * Elle applique aussi la validation nécessaire lors des POST.
 */
@Entity
@Table(name = "Incidents")
public class Incident {

    /** Clé primaire auto-incrémentée */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IncidentId")
    private Long incidentId;

    /** Titre obligatoire entre 3 et 200 caractères */
    @NotBlank(message = "Le titre est obligatoire.")
    @Size(min = 3, max = 200)
    @Column(name = "Titre", nullable = false, length = 200)
    private String titre;

    /** Description optionnelle */
    @Column(name = "Description", columnDefinition = "TEXT")
    private String description;

    /** Gravité : 1 = Mineur, 2 = Majeur, 3 = Critique */
    @Min(1) @Max(3)
    @Column(name = "Gravite", nullable = false)
    private Integer gravite;

    /** Statut : 1 = Ouvert, 2 = En cours, 3 = Résolu */
    @Min(1) @Max(3)
    @Column(name = "Statut", nullable = false)
    private Integer statut;

    /** Date de création gérée par MySQL */
    @Column(name = "DateCreation", insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    // --- Constructeur requis par JPA
    public Incident() {}

    // --- Getters / Setters
    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getGravite() { return gravite; }
    public void setGravite(Integer gravite) { this.gravite = gravite; }

    public Integer getStatut() { return statut; }
    public void setStatut(Integer statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
}

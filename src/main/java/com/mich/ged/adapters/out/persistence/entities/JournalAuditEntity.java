package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "journal_audit")
public class JournalAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_journal")
    private Long idJournal;

    @Column(name = "utilisateur_id")
    private Long idUtilisateur;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "entite")
    private String entite;

    @Column(name = "id_entite")
    private Long idEntite;

    @Column(name = "details")
    private String details;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    public JournalAuditEntity() {
    }

    public Long getIdJournal() { return idJournal; }
    public void setIdJournal(Long idJournal) { this.idJournal = idJournal; }

    public Long getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Long idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntite() { return entite; }
    public void setEntite(String entite) { this.entite = entite; }

    public Long getIdEntite() { return idEntite; }
    public void setIdEntite(Long idEntite) { this.idEntite = idEntite; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }
}

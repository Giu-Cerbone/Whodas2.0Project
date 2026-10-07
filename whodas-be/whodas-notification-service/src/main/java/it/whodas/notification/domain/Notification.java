package it.whodas.notification.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entita' per la tabella notifications.
 *
 * Rappresenta una notifica inviata dal backend al front-end. La chiave primaria
 * 'id' e' generata da una sequence esplicita (notification_seq) come richiesto
 * dalla specifica: "una chiave unica legata a una sequenza".
 *
 * Le colonne riflettono la struttura JSON richiesta:
 * {tipo_obj, type_message, oggetto, description, dataSpedizione,
 *  dataLettura, dataElimina} piu le info dell'operatore utente collegato
 * (user_id, username) e lo stato della notifica
 * ('SPEDITO','LETTO','MODIFICATO','CANCELLATO').
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_seq")
    @SequenceGenerator(name = "notification_seq", sequenceName = "notification_seq", allocationSize = 1)
    private Long id;

    @Column(name = "tipo_obj", nullable = false, length = 50)
    private String tipoObj = "notifiche";

    @Column(name = "type_message", nullable = false, length = 50)
    private String typeMessage;

    @Column(name = "oggetto", nullable = false, length = 255)
    private String oggetto;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "data_spedizione", nullable = false)
    private LocalDateTime dataSpedizione;

    @Column(name = "data_lettura")
    private LocalDateTime dataLettura;

    @Column(name = "data_elimina")
    private LocalDateTime dataElimina;

    @Column(name = "stato", nullable = false, length = 20)
    private String stato = "SPEDITO";

    @Column(name = "user_id", length = 255)
    private String userId;

    @Column(name = "username", length = 255)
    private String username;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Notification() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipoObj() { return tipoObj; }
    public void setTipoObj(String tipoObj) { this.tipoObj = tipoObj; }
    public String getTypeMessage() { return typeMessage; }
    public void setTypeMessage(String typeMessage) { this.typeMessage = typeMessage; }
    public String getOggetto() { return oggetto; }
    public void setOggetto(String oggetto) { this.oggetto = oggetto; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getDataSpedizione() { return dataSpedizione; }
    public void setDataSpedizione(LocalDateTime dataSpedizione) { this.dataSpedizione = dataSpedizione; }
    public LocalDateTime getDataLettura() { return dataLettura; }
    public void setDataLettura(LocalDateTime dataLettura) { this.dataLettura = dataLettura; }
    public LocalDateTime getDataElimina() { return dataElimina; }
    public void setDataElimina(LocalDateTime dataElimina) { this.dataElimina = dataElimina; }
    public String getStato() { return stato; }
    public void setStato(String stato) { this.stato = stato; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

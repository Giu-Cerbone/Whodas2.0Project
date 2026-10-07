package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationDto {

    private Long id;

    private String tipoObj = "notifiche";

    private String typeMessage;

    private String oggetto;

    private String description;

    private LocalDateTime dataSpedizione;

    private LocalDateTime dataLettura;

    private LocalDateTime dataElimina;

    private String stato;

    private String userId;

    private String username;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public NotificationDto() {}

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

    public boolean isRead() {
        return dataLettura != null;
    }

    public boolean isDeleted() {
        return dataElimina != null;
    }
}

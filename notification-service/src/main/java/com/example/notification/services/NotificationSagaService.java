package com.example.notification.services;

import com.ecom.contratevent.commun.CommandePayload;
import com.example.notification.dto.NotificationEmailDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class NotificationSagaService {
    private static final Logger log = LoggerFactory.getLogger(NotificationSagaService.class);

    private final NotificationService mail;
    private final RestClient users;
    private final String fallbackEmail;

    public NotificationSagaService(
            NotificationService mail,
            @Value("${app.user-service.url:http://localhost:8081}") String userServiceUrl,
            @Value("${app.notification.fallback-email:test@example.com}") String fallbackEmail) {
        this.mail = mail;
        this.users = RestClient.builder().baseUrl(userServiceUrl).build();
        this.fallbackEmail = fallbackEmail;
    }

    public void confirmer(CommandePayload commande) {
        envoyer(commande, "Don confirmé", "Votre don n° " + commande.commandeId() + " est confirmé.");
    }

    public void annuler(CommandePayload commande, String motif) {
        String detail = motif == null || motif.isBlank() ? "" : " Motif : " + motif;
        envoyer(commande, "Don annulé", "Votre don n° " + commande.commandeId() + " a été annulé." + detail);
    }

    private void envoyer(CommandePayload commande, String objet, String contenu) {
        String email = resolveEmail(commande.clientId());
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Adresse e-mail absente pour le client " + commande.clientId());
        }
        mail.envoyerEmail(new NotificationEmailDto(email, objet, contenu));
    }

    private String resolveEmail(String clientId) {
        try {
            Utilisateur user = users.get()
                    .uri("/users/{id}", clientId)
                    .retrieve()
                    .body(Utilisateur.class);
            if (user != null && user.email() != null && !user.email().isBlank()) {
                return user.email();
            }
        } catch (RestClientResponseException ex) {
            log.warn("Appel user-service en échec ({}) pour client {}, repli sur {}",
                    ex.getStatusCode(), clientId, fallbackEmail);
        } catch (Exception ex) {
            log.warn("user-service injoignable pour client {}, repli sur {}", clientId, fallbackEmail);
        }
        return fallbackEmail;
    }

    public record Utilisateur(String email) {}
}
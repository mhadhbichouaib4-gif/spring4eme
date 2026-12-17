package com.esprit.reclamation.client;

import com.esprit.reclamation.dto.CommandeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign synchrone vers panier-commande-service.
 */
@FeignClient(name = "panier-commande-service", url = "${commande.service.url:http://localhost:8082}")
public interface CommandeClient {

    @GetMapping("/api/commandes/{id}")
    CommandeDTO getCommande(@PathVariable("id") Long id);
}

package com.esprit.reclamation.client;

import com.esprit.reclamation.dto.LivraisonDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign synchrone vers livraison-service.
 */
@FeignClient(name = "livraison-service", url = "${livraison.service.url:http://localhost:8083}")
public interface LivraisonClient {

    @GetMapping("/api/livraisons/commande/{orderId}")
    LivraisonDTO getLivraisonParCommande(@PathVariable("orderId") Long orderId);
}

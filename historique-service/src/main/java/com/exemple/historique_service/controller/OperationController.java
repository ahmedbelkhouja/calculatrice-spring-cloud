package com.exemple.historique_service.controller;

import com.exemple.historique_service.client.CalculClient;
import com.exemple.historique_service.model.Operation;
import com.exemple.historique_service.service.OperationService;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/operations")
public class OperationController {

    private static final Logger log = LoggerFactory.getLogger(OperationController.class);

    private static final List<String> OPERATEURS =
            List.of("somme", "soustraction", "produit", "division");

    private final OperationService operationService;
    private final CalculClient calculClient;

    public OperationController(OperationService operationService,
                               CalculClient calculClient) {
        this.operationService = operationService;
        this.calculClient = calculClient;
    }

    /** Ask calcul-service for the result and store it on the operation.
     *  Returns an error ResponseEntity if impossible, null otherwise. */
    private ResponseEntity<Object> calculer(Operation op) {
        if (!OPERATEURS.contains(op.getOperateur())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", "operateur inconnu : " + op.getOperateur()));
        }
        try {
            String body = calculClient.calculer(op.getOperateur(), op.getA(), op.getB());
            double r = Double.parseDouble(body.trim());
            op.setResultat(r);
            return null;

        } catch (FeignException.BadRequest e) {
            log.warn("Feign 400 from calcul-service: {}", e.contentUTF8());
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", "calcul impossible (division par 0 ?)"));
        } catch (FeignException e) {
            log.error("Feign error calling CALCUL-SERVICE: status={} body={}",
                    e.status(), e.contentUTF8(), e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("erreur", "calcul-service indisponible"));
        }
    }

    @PostMapping
    public ResponseEntity<Object> creer(@RequestBody Operation op) {
        ResponseEntity<Object> err = calculer(op);
        if (err != null) return err;

        Operation saved = operationService.ajouter(op);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping
    public List<Operation> lister() {
        return operationService.lister();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Operation> lire(@PathVariable("id") int id) {
        Operation op = operationService.lire(id);
        if (op == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(op);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> modifier(@PathVariable("id") int id,
                                           @RequestBody Operation op) {
        if (!operationService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        ResponseEntity<Object> err = calculer(op);
        if (err != null) return err;

        operationService.remplacer(id, op);
        return ResponseEntity.ok(op);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> supprimer(@PathVariable("id") int id) {
        Operation removed = operationService.supprimer(id);
        if (removed == null) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
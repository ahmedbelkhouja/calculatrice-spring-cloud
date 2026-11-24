package com.exemple.historique_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "CALCUL-SERVICE")
public interface CalculClient {

    @GetMapping("/calcul/{op}")
    String calculer(@PathVariable("op") String op,
                    @RequestParam("a") int a,
                    @RequestParam("b") int b);
}
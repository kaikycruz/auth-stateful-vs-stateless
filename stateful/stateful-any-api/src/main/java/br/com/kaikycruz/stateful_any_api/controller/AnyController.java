package br.com.kaikycruz.stateful_any_api.controller;

import br.com.kaikycruz.stateful_any_api.dto.AnyResponse;
import br.com.kaikycruz.stateful_any_api.service.AnyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resource")
public class AnyController {

    private final AnyService anyService;

    @GetMapping
    public ResponseEntity<AnyResponse> getResource(@RequestHeader ("Authorization") String accessToken) {
        return ResponseEntity.ok(anyService.getData(accessToken));
    }
}

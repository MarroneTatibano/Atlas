package com.atlas.atlas.controller;

import com.atlas.atlas.model.StatusAtlas;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Status", description = "Verificação de funcionamento da API")
public class InicioController {

    @GetMapping("/")
    @Operation(summary = "Verifica se a API está no ar")
    public StatusAtlas inicio() {
        return new StatusAtlas(
                "Atlas",
                "Sistema funcionando!"
        );
    }
}

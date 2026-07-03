package com.portfolio.integration.external;

import com.portfolio.integration.external.dto.ExternalMemberRequest;
import com.portfolio.integration.external.dto.ExternalMemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/external/members")
@RequiredArgsConstructor
@Tag(name = "API Externa de Membros (Mock)", description = "Simula API REST externa para cadastro e consulta de membros")
public class ExternalMemberController {

    private final MockExternalMemberStore store;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar membro na API externa mockada")
    public ExternalMemberResponse create(@Valid @RequestBody ExternalMemberRequest request) {
        return store.save(request.getNome(), request.getAtribuicao());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar membro por ID na API externa")
    public ExternalMemberResponse findById(@PathVariable Long id) {
        return store.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membro externo não encontrado: " + id));
    }

    @GetMapping
    @Operation(summary = "Listar todos os membros da API externa")
    public List<ExternalMemberResponse> findAll() {
        return store.findAll();
    }
}

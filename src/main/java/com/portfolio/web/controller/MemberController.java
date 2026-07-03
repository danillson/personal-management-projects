package com.portfolio.web.controller;

import com.portfolio.service.MemberService;
import com.portfolio.web.dto.MemberSummary;
import com.portfolio.mapper.MemberMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Membros", description = "Consulta de membros sincronizados da API externa")
@SecurityRequirement(name = "basicAuth")
public class MemberController {

    private final MemberService memberService;
    private final MemberMapper memberMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Consultar membro sincronizado por ID interno")
    public MemberSummary findById(@PathVariable Long id) {
        return memberMapper.toSummary(memberService.findById(id));
    }

    @GetMapping("/sync/{externalId}")
    @Operation(summary = "Sincronizar e consultar membro pela API externa")
    public MemberSummary sync(@PathVariable Long externalId) {
        return memberMapper.toSummary(memberService.syncFromExternal(externalId));
    }
}

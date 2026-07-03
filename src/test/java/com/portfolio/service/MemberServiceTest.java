package com.portfolio.service;

import com.portfolio.domain.enums.MemberRole;
import com.portfolio.domain.model.Member;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.integration.external.ExternalMemberClient;
import com.portfolio.integration.external.dto.ExternalMemberResponse;
import com.portfolio.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ExternalMemberClient externalMemberClient;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("Deve retornar membro já sincronizado pelo externalId")
    void shouldReturnExistingMemberOnSync() {
        Member existing = Member.builder()
                .id(10L)
                .externalId(1L)
                .name("Maria")
                .role(MemberRole.GERENTE)
                .build();
        when(memberRepository.findByExternalId(1L)).thenReturn(Optional.of(existing));

        Member result = memberService.syncFromExternal(1L);

        assertThat(result).isEqualTo(existing);
        verify(externalMemberClient, never()).fetchById(any());
        verify(memberRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve criar membro a partir da API externa quando não existir localmente")
    void shouldCreateMemberFromExternalApi() {
        when(memberRepository.findByExternalId(2L)).thenReturn(Optional.empty());
        when(externalMemberClient.fetchById(2L)).thenReturn(
                ExternalMemberResponse.builder()
                        .id(2L)
                        .nome("João")
                        .atribuicao("funcionario")
                        .build()
        );
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> {
            Member member = invocation.getArgument(0);
            member.setId(20L);
            return member;
        });

        Member result = memberService.syncFromExternal(2L);

        assertThat(result.getId()).isEqualTo(20L);
        assertThat(result.getExternalId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("João");
        assertThat(result.getRole()).isEqualTo(MemberRole.FUNCIONARIO);
        verify(externalMemberClient).fetchById(2L);
    }

    @Test
    @DisplayName("Deve buscar membro por ID interno")
    void shouldFindById() {
        Member member = Member.builder().id(5L).name("Ana").build();
        when(memberRepository.findById(5L)).thenReturn(Optional.of(member));

        assertThat(memberService.findById(5L)).isEqualTo(member);
    }

    @Test
    @DisplayName("Deve lançar exceção quando membro não existir")
    void shouldThrowWhenMemberNotFound() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Membro não encontrado");
    }
}

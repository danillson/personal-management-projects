package com.portfolio.service;

import com.portfolio.domain.enums.MemberRole;
import com.portfolio.domain.model.Member;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.integration.external.ExternalMemberClient;
import com.portfolio.integration.external.dto.ExternalMemberResponse;
import com.portfolio.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final ExternalMemberClient externalMemberClient;

    @Transactional
    public Member syncFromExternal(Long externalId) {
        return memberRepository.findByExternalId(externalId)
                .orElseGet(() -> createFromExternal(externalId));
    }

    @Transactional(readOnly = true)
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado: " + id));
    }

    private Member createFromExternal(Long externalId) {
        ExternalMemberResponse external = externalMemberClient.fetchById(externalId);
        Member member = Member.builder()
                .externalId(external.getId())
                .name(external.getNome())
                .role(MemberRole.fromExternalValue(external.getAtribuicao()))
                .build();
        return memberRepository.save(member);
    }
}

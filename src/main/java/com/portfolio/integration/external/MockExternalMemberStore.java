package com.portfolio.integration.external;

import com.portfolio.integration.external.dto.ExternalMemberResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class MockExternalMemberStore {

    private final AtomicLong sequence = new AtomicLong(1);
    private final Map<Long, ExternalMemberResponse> members = new ConcurrentHashMap<>();

    public ExternalMemberResponse save(String nome, String atribuicao) {
        Long id = sequence.getAndIncrement();
        ExternalMemberResponse member = ExternalMemberResponse.builder()
                .id(id)
                .nome(nome)
                .atribuicao(atribuicao)
                .build();
        members.put(id, member);
        return member;
    }

    public Optional<ExternalMemberResponse> findById(Long id) {
        return Optional.ofNullable(members.get(id));
    }

    public List<ExternalMemberResponse> findAll() {
        return new ArrayList<>(members.values());
    }
}

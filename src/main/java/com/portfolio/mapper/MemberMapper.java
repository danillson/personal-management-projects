package com.portfolio.mapper;

import com.portfolio.domain.model.Member;
import com.portfolio.web.dto.MemberSummary;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberMapper {

    MemberSummary toSummary(Member member);
}

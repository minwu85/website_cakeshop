package com.cakeshop.mapper;

import com.cakeshop.entity.TeamMember;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface TeamMemberMapper {
    List<TeamMember> selectAll();

    TeamMember selectById(@Param("memberId") Integer memberId);

    int insert(TeamMember member);

    /** Photo is kept when null. */
    int update(TeamMember member);

    int delete(@Param("memberId") Integer memberId);
}

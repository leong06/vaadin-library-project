package hu.pte.mik.vaddinlibraryproject.service;

import hu.pte.mik.vaddinlibraryproject.dto.MemberDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Member;
import hu.pte.mik.vaddinlibraryproject.mapper.MemberMapper;
import hu.pte.mik.vaddinlibraryproject.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    @Transactional(readOnly = true)
    public List<MemberDTO> listAllMembers() {
        List<Member> members = memberRepository.findAll();
        return memberMapper.toDTOList(members);
    }

    @Transactional(readOnly = true)
    public MemberDTO loadMember(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + id));
        return memberMapper.toDTO(member);
    }

    @Transactional
    public MemberDTO create(MemberDTO dto) {
        Member member = memberMapper.toEntity(dto);
        Member saved = memberRepository.save(member);
        return memberMapper.toDTO(saved);
    }

    @Transactional
    public MemberDTO edit(Long id, MemberDTO dto) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + id));

        member.setName(dto.name());
        member.setEmail(dto.email());
        member.setMembershipDate(dto.membershipDate());

        Member saved = memberRepository.save(member);
        return memberMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + id));
        memberRepository.delete(member);
    }
}

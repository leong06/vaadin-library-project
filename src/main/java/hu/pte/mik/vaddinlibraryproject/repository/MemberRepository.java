package hu.pte.mik.vaddinlibraryproject.repository;

import hu.pte.mik.vaddinlibraryproject.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Member> findByNameContainingIgnoreCase(String name);
}

package org.n3gd0r.crm.crmsecurity.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJpaTokenBlacklistRepository extends JpaRepository<TokenData, String> {
}

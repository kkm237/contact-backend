package io.github.kkm237.repository;

import io.github.kkm237.model.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContactRepository extends JpaRepository<Contact, String> {

    Page<Contact> findByOwnerId(String ownerId, Pageable pageable);

    @Query("SELECT c FROM Contact c WHERE c.owner.id = :ownerId AND (" +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(c.phone) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(c.company) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Contact> searchByOwner(@Param("ownerId") String ownerId, @Param("q") String query, Pageable pageable);

    long countByOwnerId(String ownerId);
}

package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.metadata.entity.Office;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByNin(String nin);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    Optional<User> findByCheckNumber(String checkNumber);
    Optional<User> findByRegNumber(String regNumber);
    List<User> findByUserType(String userType);
    Optional<User> findByOffice(Office office);
    Optional<User> findByAccountStatus(String accountStatus);

    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrNin(
            String firstName, String lastName, String email, String nin, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
            "(u.designation IS NOT NULL AND u.designation != '') AND " +
            "(LOWER(u.firstName) LIKE LOWER(:term) OR LOWER(u.lastName) LIKE LOWER(:term) OR LOWER(u.nin) LIKE LOWER(:term))")
    Page<User> searchInternalUsers(@Param("term") String term, @Param("term") String term2, @Param("term3") String term3, @Param("term4") String term4, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
            "(u.designation IS NULL OR u.designation = '') AND " +
            "(LOWER(u.firstName) LIKE LOWER(:term) OR LOWER(u.lastName) LIKE LOWER(:term) OR LOWER(u.nin) LIKE LOWER(:term))")
    Page<User> searchExternalUsers(@Param("term") String term, @Param("term") String term2, @Param("term3") String term3, @Param("term4") String term4, Pageable pageable);

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.userRoles ur
            LEFT JOIN FETCH ur.role r
            LEFT JOIN FETCH r.rolePermissions rp
            LEFT JOIN FETCH rp.permission
            WHERE u.email = :email
            """)
    Optional<User> findByEmailWithAuthorities(@Param("email") String email);

    @Query("""
        SELECT u FROM User u
        JOIN u.userRoles ur
        JOIN ur.role r
        WHERE r.name = :roleName
        """)
    Page<User> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    @Query("SELECT new com.samwel.srlis.actor.dto.UserDTO(u.userId, u.firstName, u.lastName) FROM User u")
    List<UserDTO> findAllBasicDTOs();

}
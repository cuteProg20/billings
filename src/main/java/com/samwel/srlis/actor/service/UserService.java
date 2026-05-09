package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.metadata.entity.Office;
import org.hibernate.usertype.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Page<UserDTO> getUsers(String searchTerm, String userTypeFilter, Pageable pageable);
    UserDTO createUser(UserDTO userDTO);
    UserDTO getUserById(Long userId);
    UserDTO updateUser(Long userId, UserDTO userDTO);
    void deleteUser(Long userId);
    Optional<User> findByNin(String nin);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    Optional<User> findByCheckNumber(String checkNumber);
    Optional<User> findByRegNumber(String regNumber);
    List<User> findByUserType(String userType);
    Optional<User> findByOffice(Office office);
    Optional<User> findByAccountStatus(String accountStatus);
    User getCurrentUser(Authentication authentication);
    List<UserDTO> getAllUsers();
}
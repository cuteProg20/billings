package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.mapper.UserMapper;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.security.CustomUserDetails;
import com.samwel.srlis.actor.service.UserService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.entity.Office;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private static final String RESOURCE_NAME = "User";
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> getUsers(String searchTerm, String userTypeFilter, Pageable pageable) {
        log.info("Fetching Users. Search: '{}', Filter: '{}'", searchTerm, userTypeFilter);

        Page<User> userPage;
        String term = searchTerm != null ? "%" + searchTerm + "%" : "";

        // Determine which repository method to call based on search and filter
        if (userTypeFilter != null && !userTypeFilter.isEmpty()) {

            // If filtering, we use a dedicated method that handles the 'designation IS NOT NULL' check.
            // NOTE: This requires adding a custom query method to UserRepository.

            if ("INTERNAL".equalsIgnoreCase(userTypeFilter)) {
                // Requires custom query: find users where designation is NOT NULL
                userPage = userRepository.searchInternalUsers(term, term, term, searchTerm, pageable);
            } else if ("EXTERNAL".equalsIgnoreCase(userTypeFilter)) {
                // Requires custom query: find users where designation is NULL or empty
                userPage = userRepository.searchExternalUsers(term, term, term, searchTerm, pageable);
            } else {
                // Default to generic search if filter value is unrecognized
                userPage = userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrNin(
                        term, term, term, searchTerm, pageable);
            }

        } else if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Only searching, no type filter
            userPage = userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrNin(
                    term, term, term, searchTerm, pageable);
        } else {
            // Default: Pagination and sorting only
            userPage = userRepository.findAll(pageable);
        }

        log.debug("Returning {} users (Page {} of {})", userPage.getNumberOfElements(), userPage.getNumber(), userPage.getTotalPages());
        return userPage.map(userMapper::toDTO);
    }

    @Override
    @Transactional
    public UserDTO createUser(UserDTO userDTO) {
        log.info("Attempting to create new user with NIN: {}", userDTO.getNin());

        if (userRepository.findByNin(userDTO.getNin()).isPresent()) {
            throw new IllegalArgumentException("User NIN must be unique: " + userDTO.getNin());
        }

        User user = userMapper.toEntity(userDTO);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        String password = UUID.randomUUID().toString();
        log.info("Creating new user with Password === *** === : {}", password);
        user.setPasswordHash(bCryptPasswordEncoder.encode(password));
        user.setAccountStatus(ActiveStatus.ACTIVE.toString());
        user.setRegNumber(generateRegNumber());

        if (userDTO.getDesignation() != null && !userDTO.getDesignation().trim().isEmpty() &&
                userDTO.getCheckNumber() != null && !userDTO.getCheckNumber().trim().isEmpty()) {
            user.setUserType(AccessType.INTERNAL.toString());
        } else {
            user.setUserType(AccessType.INTERNAL.toString());
        }
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getUserId());

        return userMapper.toDTO(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", userId));

        return userMapper.toDTO(user);
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long userId, UserDTO userDTO) {
        log.info("Updating User with ID: {}", userId);

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", userId));

        User updatedUser = userMapper.toEntity(userDTO);

        // Preserve PK, NIN, and audit fields
        updatedUser.setUserId(userId);
        updatedUser.setNin(existingUser.getNin()); // Preserve unique identifier
        updatedUser.setCreatedAt(existingUser.getCreatedAt());
        updatedUser.setUpdatedAt(LocalDateTime.now());

        return userMapper.toDTO(userRepository.save(updatedUser));
    }

    public User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UsernameNotFoundException("No authenticated user");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUser();
        }

        throw new IllegalStateException("Principal is not CustomUserDetails");
    }

    /**
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAllBasicDTOs();
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.warn("Soft deleting User with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", userId));

        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
        log.info("User ID {} marked as deleted.", userId);
    }

    /**
     * @param nin
     * @return
     */
    @Override
    public Optional<User> findByNin(String nin) {
        return  userRepository.findByNin(nin);
    }

    /**
     * @param email
     * @return
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * @param phone
     * @return
     */
    @Override
    public Optional<User> findByPhone(String phone) {
        return userRepository.findByPhone(phone);
    }

    /**
     * @param checkNumber
     * @return
     */
    @Override
    public Optional<User> findByCheckNumber(String checkNumber) {
        return userRepository.findByCheckNumber(checkNumber);
    }

    /**
     * @param regNumber
     * @return
     */
    @Override
    public Optional<User> findByRegNumber(String regNumber) {
        return userRepository.findByRegNumber(regNumber);
    }

    /**
     * @param userType
     * @return
     */
    @Override
    public List<User> findByUserType(String userType) {
        return userRepository.findByUserType(userType);
    }

    /**
     * @param office
     * @return
     */
    @Override
    public Optional<User> findByOffice(Office office) {
        return userRepository.findByOffice(office);
    }

    /**
     * @param accountStatus
     * @return
     */
    @Override
    public Optional<User> findByAccountStatus(String accountStatus) {
        return userRepository.findByAccountStatus(accountStatus);
    }


    public enum ActiveStatus {
        ACTIVE,
        INACTIVE
    }

    public enum AccessType {
        INTERNAL,
        EXTERNAL
    }

    public enum Gender {
        MALE,
        FEMALE
    }

    public String generateRegNumber() {
        int currentYear = java.time.Year.now().getValue();
        long count = userRepository.count() + 1;
        return String.format("SRLIS/%d/%04d", currentYear, count);
    }
}
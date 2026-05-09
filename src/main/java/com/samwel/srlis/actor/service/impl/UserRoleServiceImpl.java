package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.junction.UserRoleDTO;
import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.actor.entity.junction.UserRoleId;
import com.samwel.srlis.actor.mapper.junction.UserRoleMapper;
import com.samwel.srlis.actor.repository.RoleRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.repository.UserRoleRepository;
import com.samwel.srlis.actor.service.UserRoleService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleMapper userRoleMapper;

    private static final String RESOURCE_NAME = "UserRole Link";

    @Override
    @Transactional
    public UserRoleDTO assignRoleToUser(Long userId, Long roleId) {
        log.info("Attempting to assign Role ID {} to User ID {}", roleId, userId);

        UserRoleId id = new UserRoleId(userId, roleId);
        if (userRoleRepository.existsById(id)) {
            throw new IllegalArgumentException("Role is already assigned to this User.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "Id", userId));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "Id", roleId));

        UserRole link = UserRole.builder()
                .id(id)
                .user(user)
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();

        UserRole savedLink = userRoleRepository.save(link);
        log.info("Successfully assigned Role {} to User {}.", roleId, userId);
        return userRoleMapper.toDto(savedLink);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRoleDTO> getRolesByUserId(Long userId) {
        log.debug("Fetching all role links for User ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "Id", userId);
        }

        return userRoleRepository.findById_UserId(userId).stream()
                .map(userRoleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        UserRoleId id = new UserRoleId(userId, roleId);
        log.warn("Removing Role link: U{} <-> R{}", userId, roleId);

        if (!userRoleRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESOURCE_NAME, "CompositeId", id.toString());
        }

        userRoleRepository.deleteById(id);
        log.info("Successfully removed Role link.");
    }
}
package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.junction.UserRoleDTO;
import java.util.List;

public interface UserRoleService {

    UserRoleDTO assignRoleToUser(Long userId, Long roleId);
    List<UserRoleDTO> getRolesByUserId(Long userId);
    void removeRoleFromUser(Long userId, Long roleId);
}
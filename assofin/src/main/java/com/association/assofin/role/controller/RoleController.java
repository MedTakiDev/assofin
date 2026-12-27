package com.association.assofin.role.controller;

import com.association.assofin.role.dto.request.CreateRoleRequestDTO;
import com.association.assofin.role.dto.request.RolePageRequestDTO;
import com.association.assofin.role.dto.request.UpdateRoleRequestDTO;
import com.association.assofin.role.dto.response.RoleResponseDTO;
import com.association.assofin.role.permissions.RolePermissions;
import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.security.permission.RequiresPermission;
import com.association.assofin.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("roles")
@RequiredArgsConstructor
@Tag(name = "role")
public class RoleController {
    private final RoleService roleService;

    @GetMapping
    @RequiresPermission(RolePermissions.Names.READ)
    public PageResponse<RoleResponseDTO> getRoles(@ParameterObject @Valid RolePageRequestDTO request) {
        return roleService.findRolesPage(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequiresPermission(RolePermissions.Names.CREATE)
    public RoleResponseDTO create(@RequestBody @Valid CreateRoleRequestDTO request) {
        return roleService.save(request);
    }

    @PatchMapping("/{id}")
    @RequiresPermission(RolePermissions.Names.UPDATE)
    public RoleResponseDTO updateRole(@PathVariable Long id, @RequestBody @Valid UpdateRoleRequestDTO request) {
        return roleService.updateRole(id, request);
    }

    /** 204; 409 for a system role or a role still assigned to users. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RequiresPermission(RolePermissions.Names.DELETE)
    public void deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
    }
}

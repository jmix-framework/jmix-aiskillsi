package io.jmix.aiskillsi.security.role;

import io.jmix.security.role.annotation.RowLevelRole;

/**
 * Empty row-level companion of {@link AiskillsiUserRole} with the same code, so an identity
 * provider can send the code in its role claim without a "row-level role not found" warning.
 */
@RowLevelRole(name = "AI skills: agent toolkit page (row-level stub)", code = AiskillsiUserRole.CODE)
public interface AiskillsiUserRowLevelRole {
}

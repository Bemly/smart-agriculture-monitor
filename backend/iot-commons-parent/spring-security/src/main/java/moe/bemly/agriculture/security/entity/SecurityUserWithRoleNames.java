package moe.bemly.agriculture.security.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SecurityUserWithRoleNames extends SecurityUser {

    private String roleNames;
}

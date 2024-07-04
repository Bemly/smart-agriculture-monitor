package moe.bemly.agriculture.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountBo {
    private String username;
    private String password;
    private String userId;
}

package moe.bemly.agriculture.message.center.status;

import moe.bemly.agriculture.security.status.AbstractUserStatus;
import org.springframework.stereotype.Component;

@Component
public class MyUserAbstractStatus extends AbstractUserStatus {
 public boolean getUserStatus(String username) {
  return true;
 }
}

package moe.bemly.agriculture.service;

import javax.servlet.http.HttpServletRequest;

public interface IJwtService {

    String getId(String token);

    String getUsername(String token);

    String getToken(HttpServletRequest req,String keyName);
}

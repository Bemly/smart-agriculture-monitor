package moe.bemly.agriculture.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

import java.util.Map;

public interface ITokenService {

    String createToken(Map<String, Object> maps, String username, String id);

    Jws<Claims> parseToken(String token);

    boolean verifyToken(String token);

    String refreshToken(String token);

}

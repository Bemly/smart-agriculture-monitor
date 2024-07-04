package moe.bemly.agriculture.service.impl;
import io.jsonwebtoken.*;
import org.joda.time.DateTime;
import moe.bemly.agriculture.service.ITokenService;

import java.util.Map;

public class TokenService implements ITokenService {

    private String sign;

    private Integer expire;

    public void setExpire(Integer expire) {
        this.expire = expire;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String createToken(Map<String, Object> maps, String username, String id) {
        return Jwts.builder()

                .setSubject(username)

                .setId(id)

                .setExpiration(DateTime.now().plusSeconds(this.expire).toDate())
                .signWith(SignatureAlgorithm.HS512, this.sign)
                .compressWith(CompressionCodecs.GZIP)
                .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parser().setSigningKey(this.sign)
                .parseClaimsJws(token);
    }

    public boolean verifyToken(String token) {
        try {
            Jwts.parser().setSigningKey(this.sign)
                    .parseClaimsJws(token);
            return true;
        } catch (Exception err) {
            return false;
        }
    }

    public String refreshToken(String token) {

        Jws<Claims> claimsJws = parseToken(token);
        Claims body = claimsJws.getBody();
        String username = body.getSubject();
        String id = body.getId();

        return createToken(null, username, id);
    }
}

package moe.bemly.agriculture.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.service.utils.StringUtils;
import javax.servlet.http.HttpServletRequest;

public class JwtService implements IJwtService {

    private String sign;

    private Integer expire;

    public void setExpire(Integer expire) {
        this.expire = expire;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getId(String token) {
        Jws<Claims> claimsJws = Jwts.parser().setSigningKey(this.sign)
                .parseClaimsJws(token);
        return claimsJws.getBody().getId();
    }

    public String getUsername(String token) {
        Jws<Claims> claimsJws = Jwts.parser().setSigningKey(this.sign)
                .parseClaimsJws(token);
        return claimsJws.getBody().getSubject();
    }

    public String getToken(HttpServletRequest req, String keyName) {

        String token = req.getHeader(keyName);
        if (StringUtils.isEmpty(token)) {
            token = req.getParameter(keyName);
        }
        return token;
    }
}

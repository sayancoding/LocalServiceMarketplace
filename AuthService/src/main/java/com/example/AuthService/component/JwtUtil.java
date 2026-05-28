package com.example.AuthService.component;

import com.example.AuthService.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class JwtUtil {
    private final String SECRET = "ewsedfuygiuopnibknoadandindoSIMCALSKNVMOASIVNOAVNANVOANVOASINVOOVAKSNVOAIVOAIVNOAIVN";

    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRole().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hr
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    public Claims validateToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims extractAll(String token){
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token).getBody();
    }
    public boolean isExpired(String token){
        Claims claim = Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token).getBody();

        Date expireDate = claim.getExpiration();
        return expireDate.before(new Date());
    }
}

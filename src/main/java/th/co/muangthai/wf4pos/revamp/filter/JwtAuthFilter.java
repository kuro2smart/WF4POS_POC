package th.co.muangthai.wf4pos.revamp.filter;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.stereotype.Component;
import th.co.muangthai.wf4pos.revamp.exception.AccessTokenException;
import th.co.muangthai.wf4pos.revamp.service.utils.ResponseUtil;

import java.io.IOException;
import java.security.Key;
import java.util.Collections;

@Component
public final class JwtAuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String apiKeyHeader = request.getHeader("X-API-Key");
        boolean authenticated = false;

       try {
           // 1. ตรวจสอบ API Key
           if (checkApiKey(apiKeyHeader)) {
               authenticated = true;
               setAuthenticationContext("API_KEY_USER");
           }
           // 2. ตรวจสอบ JWT Token
           else if (authHeader != null && authHeader.startsWith("Bearer ")) {
               final String token = authHeader.substring(7);
            /*if (validateToken(token)) {
                authenticated = true;
                setAuthenticationContext("TOKEN_USER");
            }*/
           }

           if (!authenticated) {
               throw new AccessTokenException("Token/API-Key", "Invalid API Key or Token.");
           }

           filterChain.doFilter(request, response);
       }catch (final AccessTokenException ex) {
           ResponseUtil.writeErrorResponse(response, HttpStatus.UNAUTHORIZED, ex.getMessage());
       } finally {

       }
    }

    // Logic ตรวจสอบ API Key
    private boolean checkApiKey(final String apiKeyHeader) {
        // Implement logic to validate API Key against a secure store
//        return "YOUR_SECURE_API_KEY".equals(apiKeyHeader);
        return null != apiKeyHeader && !apiKeyHeader.isEmpty();
    }

    // Logic ตรวจสอบ JWT Token
    private boolean validateToken(final String token) {
        try {
            //Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (final Exception e) {
            return false;
        }
    }

   /* private Key getSigningKey() {
        final byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }*/

    // ตั้งค่า Security Context
    private void setAuthenticationContext(final String username) {
        final UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}

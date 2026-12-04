package ma.enset.sdia;
import java.util.*;
import org.springframework.context.annotation.*;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
@Configuration public class SecurityConfig {
  @Bean SecurityFilterChain filter(HttpSecurity http) throws Exception {
    return http.csrf(csrf -> csrf.disable())
      .authorizeHttpRequests(auth -> auth.requestMatchers("/api/health").permitAll()
        .requestMatchers(org.springframework.http.HttpMethod.POST,"/api/**").hasRole("ADMIN")
        .anyRequest().hasAnyRole("USER","ADMIN"))
      .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(roles())))
      .build();
  }
  private Converter<Jwt, AbstractAuthenticationToken> roles() {
    return jwt -> {
      Map<String,Object> access = jwt.getClaimAsMap("realm_access");
      Collection<?> names = access == null ? List.of() : (Collection<?>)access.getOrDefault("roles",List.of());
      var authorities = names.stream().filter(String.class::isInstance).map(String.class::cast)
        .map(role -> new SimpleGrantedAuthority("ROLE_"+role)).toList();
      return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    };
  }
}

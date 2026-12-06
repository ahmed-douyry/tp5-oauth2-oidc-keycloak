package ma.enset.sdia;
import feign.RequestInterceptor;
import org.springframework.context.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
@Configuration public class JwtForwarder {
  @Bean RequestInterceptor forwardJwt() { return template -> {
    var auth=SecurityContextHolder.getContext().getAuthentication();
    if(auth instanceof JwtAuthenticationToken jwt) template.header("Authorization","Bearer "+jwt.getToken().getTokenValue());
  }; }
}

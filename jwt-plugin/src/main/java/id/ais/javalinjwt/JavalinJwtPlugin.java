package id.ais.javalinjwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import io.javalin.config.JavalinState;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.plugin.ContextPlugin;
import org.jetbrains.annotations.NotNull;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.function.Consumer;

public class JavalinJwtPlugin extends ContextPlugin<JavalinJwtPlugin.JwtConfig, JavalinJwtPlugin.JwtExtension> {

    public static class JwtConfig {
        public String secretKey = "64bit-bit-long-character-using-hmac512-algo-secret-key";
        public Algorithm algorithm = Algorithm.HMAC512(secretKey);
        public Date exp = Date.from(Instant.now().plus(7, ChronoUnit.DAYS));
        public String issuer = "javalin-jwt";
    }

    public JavalinJwtPlugin(Consumer<JwtConfig> jwtConfigConsumer) {
        super(jwtConfigConsumer, new JwtConfig());
    }

    @Override
    public void onStart(@NotNull JavalinState state) {
        super.onStart(state);
        state.routes.beforeMatched(ctx -> {
            if(!ctx.routeRoles().isEmpty()){
                String authHeader = ctx.header("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    throw new UnauthorizedResponse("Header Authorization not found or invalid format");
                }
                String token = authHeader.substring(7);
                try {
                    var decode =  JWT.require(pluginConfig.algorithm).build().verify(token);
                } catch (Exception e) {
                    throw new UnauthorizedResponse("Invalid token or expired");
                }

            }
        });
    }

    @Override
    public JwtExtension createExtension(@NotNull Context context) {
        return new JwtExtension(context);
    }

    public class JwtExtension {

        private final Context context;

        public JwtExtension(Context context) {
            this.context = context;
        }

        public String generateToken(@NotNull Map<String, ?> payload) throws JWTCreationException {

            String tokenGen = JWT.create()
                    .withPayload(payload)
                    .withIssuer(pluginConfig.issuer)
                    .withExpiresAt(pluginConfig.exp)
                    .withIssuedAt(new Date())
                    .sign(pluginConfig.algorithm);
            return tokenGen;
        }

        public DecodedJWT verify(@NotNull String token) throws JWTVerificationException {
            JWTVerifier jwtVerifier = JWT.require(pluginConfig.algorithm)
                    .withIssuer(pluginConfig.issuer)
                    .build();
            return jwtVerifier.verify(token);
        }


    }

}

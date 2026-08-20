package id.ais.javalinjwt;

import com.auth0.jwt.interfaces.DecodedJWT;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JavalinJwtPluginTest {

    private final Context ctx = mock(Context.class);


    @Test
    void testExtension() {

        var jwtPlugin = new JavalinJwtPlugin(jwtConfig -> {
            jwtConfig.secretKey = "secret-key-jwt-64-bit";
        });



        var jwtExtension = jwtPlugin.createExtension(ctx);

        var token = jwtExtension.generateToken(Map.of("role","admin","username","aisatriani"));
        DecodedJWT verify = jwtExtension.verify(token);
        assertEquals("admin",verify.getClaim("role").asString());
    }
}

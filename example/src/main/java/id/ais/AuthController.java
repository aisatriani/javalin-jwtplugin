package id.ais;

import id.ais.javalinjwt.JavalinJwtPlugin;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Objects;

public class AuthController {
    public static void login(@NotNull Context ctx) {
        var req = ctx.bodyValidator(LoginRequest.class)
                .check(loginRequest -> !loginRequest.email().isEmpty(),"email tidak boleh kosong")
                .check(loginRequest -> !loginRequest.password().isEmpty(),"password tidak boleh kosong")
                .get();

        if(!Objects.equals(req.email(), "demo@gmail.com") || !Objects.equals(req.password(), "secret")){
            throw new UnauthorizedResponse("Username or password failed");
        }

        String token = ctx.with(JavalinJwtPlugin.class).generateToken(Map.of("email", req.email()));
        ctx.json(Map.of("token",token, "email",req.email()));
    }
}

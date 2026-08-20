package id.ais;

import id.ais.javalinjwt.JavalinJwtPlugin;
import id.ais.javalinjwt.JwtRole;
import io.javalin.Javalin;

import java.util.Map;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;

public class Main {

    public static Javalin app() {
        return Javalin.create(config -> {
            config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
                jwtConfig.secretKey = "secret-key-using-hmac512-place-here";
            }));
            config.routes.get("/",ctx -> {
                ctx.result("welcome");
            });
            config.routes.post("/auth/login", AuthController::login);
            config.routes.apiBuilder(() -> {
               path("/protected",()->{
                   get(ctx -> {
                       var email = ctx.with(JavalinJwtPlugin.class).getClaim("email");
                       ctx.json(Map.of("message","welcome " + email));
                   }, JwtRole.MEMBER);
               });
            });
        });
    }

    public static void main(String[] args) {
        Main.app().start();
    }
}

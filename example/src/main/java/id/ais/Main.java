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
            // register plugin jwt
            config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
                jwtConfig.secretKey = "secret-key-using-algorithm-hmac512-place-here";
            }));
            // jika role tidak di definisikan dianggap route ini ada public routes
            config.routes.get("/",ctx -> {
                ctx.result("welcome");
            });
            //akan melakukan pengecekan akses jika Role di definisikan
            config.routes.get("/protected", ProtectedRoute::index, Role.AUTHENTICATED);
            config.routes.post("/auth/login", AuthController::login);
            config.routes.apiBuilder(() -> {
               path("/protected",()->{
                   get(ctx -> {
                       ctx.json(Map.of("message","welcome protected user" ));
                   }, JwtRole.MEMBER);
               });
            });
        });
    }

    public static void main(String[] args) {
        Main.app().start();
    }
}

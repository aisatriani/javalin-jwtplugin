package id.ais.javalinjwt;

import io.javalin.security.Roles;
import io.javalin.security.RouteRole;

public enum JwtRole implements RouteRole {
    MEMBER, ADMIN
}

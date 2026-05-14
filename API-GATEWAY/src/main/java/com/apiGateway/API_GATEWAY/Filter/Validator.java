package com.apiGateway.API_GATEWAY.Filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.util.List;
import java.util.function.Predicate;

@Component
public class Validator {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public static final List<String> endPoints = List.of(
            "/register",
            "/login",
            "/validateToken/{token}"
    );

    public Predicate<ServerHttpRequest> predicate = serverHttpRequest -> {
        String requestPath = serverHttpRequest.getURI().getPath();
        return endPoints.stream()
                .noneMatch(uri -> pathMatcher.match(uri, requestPath));
    };
}

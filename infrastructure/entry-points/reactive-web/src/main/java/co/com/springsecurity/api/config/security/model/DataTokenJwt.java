package co.com.springsecurity.api.config.security.model;

import java.util.List;

public record DataTokenJwt(List<String> roles,
                           List<String> authorities) {
}

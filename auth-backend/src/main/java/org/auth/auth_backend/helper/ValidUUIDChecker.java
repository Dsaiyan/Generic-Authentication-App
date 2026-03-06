package org.auth.auth_backend.helper;

import org.springframework.stereotype.Component;

@Component
public class ValidUUIDChecker {
    public boolean isValidUUID(String id) {
        return id == null || !id.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    }

}

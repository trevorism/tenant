package com.trevorism.controller

import io.micronaut.http.HttpStatus
import io.micronaut.http.exceptions.HttpStatusException
import io.micronaut.security.authentication.Authentication

class PlatformCaller {

    static void require(Authentication authentication) {
        if (authentication?.attributes?.get("tenant")) {
            throw new HttpStatusException(HttpStatus.FORBIDDEN, "Limited to platform callers")
        }
    }
}

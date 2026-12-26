package com.trevorism.controller

import com.trevorism.model.TenantRequest
import com.trevorism.model.TenantRequestInput
import com.trevorism.model.SubscriptionView
import com.trevorism.model.TenantRequestView
import com.trevorism.secure.Roles
import com.trevorism.secure.Secure
import com.trevorism.service.TenantProvisioningService
import com.trevorism.service.TenantRequestException
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Delete
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.Status
import io.micronaut.http.exceptions.HttpStatusException
import io.micronaut.security.authentication.Authentication
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.inject.Inject

@Controller("/subscribedtenant")
class SubscribedTenantController {

    @Inject
    TenantProvisioningService tenantProvisioningService

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Request a new subscribed tenant for the current caller **Secure")
    @Secure(Roles.USER)
    @Post(value = "/", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @Status(HttpStatus.CREATED)
    TenantRequestView requestTenant(@Body TenantRequestInput input, Authentication authentication) {
        return TenantRequestView.from(invoke { tenantProvisioningService.requestTenant(input, authentication) })
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Reports whether a tenant name and domain are still free **Secure")
    @Secure(Roles.USER)
    @Post(value = "/availability", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    Map checkAvailability(@Body TenantRequestInput input) {
        return invoke { tenantProvisioningService.checkAvailability(input) }
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Gets the subscribed tenant request of the current caller **Secure")
    @Secure(Roles.USER)
    @Get(value = "/me", produces = MediaType.APPLICATION_JSON)
    HttpResponse<TenantRequestView> getCurrentRequest(Authentication authentication) {
        TenantRequest request = invoke { tenantProvisioningService.getRequestForCaller(authentication) }
        return request ? HttpResponse.ok(TenantRequestView.from(request)) : HttpResponse.noContent()
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Gets the subscription backing the current caller **Secure")
    @Secure(Roles.USER)
    @Get(value = "/subscription", produces = MediaType.APPLICATION_JSON)
    SubscriptionView getSubscription(Authentication authentication) {
        return invoke { tenantProvisioningService.getSubscriptionForCaller(authentication) }
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Creates a subscription checkout session for a tenant request **Secure")
    @Secure(Roles.USER)
    @Post(value = "/{requestId}/session", produces = MediaType.APPLICATION_JSON)
    Map createCheckoutSession(String requestId, Authentication authentication) {
        return invoke { tenantProvisioningService.createCheckoutSession(requestId, authentication) }
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Creates a billing portal session for the current caller **Secure")
    @Secure(Roles.USER)
    @Post(value = "/portal", produces = MediaType.APPLICATION_JSON)
    Map createBillingPortalSession(Authentication authentication) {
        return invoke { tenantProvisioningService.createBillingPortalSession(authentication) }
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Creates the tenant for a request once the subscription is active **Secure")
    @Secure(Roles.USER)
    @Post(value = "/{requestId}/tenant", produces = MediaType.APPLICATION_JSON)
    TenantRequestView provision(String requestId, Authentication authentication) {
        return TenantRequestView.from(invoke { tenantProvisioningService.provision(requestId, authentication) })
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Deletes an unprovisioned tenant request owned by the caller **Secure")
    @Secure(Roles.USER)
    @Delete(value = "/{requestId}", produces = MediaType.APPLICATION_JSON)
    TenantRequest deleteRequest(String requestId, Authentication authentication) {
        PlatformCaller.require(authentication)
        return invoke { tenantProvisioningService.deleteRequest(requestId, authentication) }
    }

    @Tag(name = "Subscribed Tenant Operations")
    @Operation(summary = "Reconciles subscribed tenants against their subscription state **Secure")
    @Secure(value = Roles.SYSTEM, allowInternal = true)
    @Post(value = "/reconciliation", produces = MediaType.APPLICATION_JSON)
    Map synchronizeEntitlements(Authentication authentication) {
        PlatformCaller.require(authentication)
        return tenantProvisioningService.synchronizeEntitlements()
    }

    private static <T> T invoke(Closure<T> closure) {
        try {
            return closure.call()
        } catch (TenantRequestException e) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, e.message)
        }
    }
}

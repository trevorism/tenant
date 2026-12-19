package com.trevorism.controller

import com.trevorism.data.Repository
import com.trevorism.data.model.filtering.SimpleFilter
import com.trevorism.model.Tenant
import com.trevorism.model.TenantBillingMode
import com.trevorism.model.TenantStatus
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.exceptions.HttpStatusException
import io.micronaut.security.authentication.Authentication
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertThrows

class TenantControllerTest {

    private static final Authentication PLATFORM_CALLER = authentication([:])
    private static final Authentication TENANT_APP = authentication([tenant: "t1"])

    @Test
    void testSystemRoutesRefuseACallerInsideATenant() {
        TenantController controller = new TenantController()
        List<Closure> calls = [
                { controller.listTenant(TENANT_APP) },
                { controller.getTenant("7", TENANT_APP) },
                { controller.saveTenant(new Tenant(name: "Free"), TENANT_APP) },
                { controller.removeTenant("9", TENANT_APP) }
        ]

        calls.each { call ->
            assert assertThrows(HttpStatusException, () -> call()).status == HttpStatus.FORBIDDEN
        }
    }

    private static Authentication authentication(Map attributes) {
        [getName: { "caller" }, getRoles: { ["user"] }, getAttributes: { attributes }] as Authentication
    }

    private static TenantController controllerWith(Repository<Tenant> repository) {
        TenantController controller = new TenantController()
        controller.@tenantRepository = repository
        return controller
    }

    @Test
    void testGetCurrentTenantReturnsTheTenantMatchingTheClaim() {
        SimpleFilter captured = null
        Tenant expected = new Tenant(id: "1", name: "Acme", domain: "acme.com", guid: "guid-abc")
        TenantController controller = controllerWith([filter: { SimpleFilter filter ->
            captured = filter
            [expected]
        }] as Repository)

        HttpResponse<Tenant> actual = controller.getCurrentTenant(authentication([tenant: "guid-abc"]))

        assert actual.status == HttpStatus.OK
        assert actual.body().is(expected)
        assert captured.field == "guid"
        assert captured.value == "guid-abc"
    }

    @Test
    void testGetCurrentTenantReturnsNoContentWhenCallerHasNoTenantClaim() {
        boolean queried = false
        TenantController controller = controllerWith([filter: { SimpleFilter filter ->
            queried = true
            []
        }] as Repository)

        assert controller.getCurrentTenant(authentication([:])).status == HttpStatus.NO_CONTENT
        assert !queried
    }

    @Test
    void testGetCurrentTenantReturnsNoContentWhenClaimIsBlank() {
        TenantController controller = controllerWith([filter: { SimpleFilter filter -> [] }] as Repository)

        assert controller.getCurrentTenant(authentication([tenant: ""])).status == HttpStatus.NO_CONTENT
    }

    @Test
    void testGetCurrentTenantReturnsNotFoundWhenNoTenantMatchesTheClaim() {
        TenantController controller = controllerWith([filter: { SimpleFilter filter -> [] }] as Repository)

        assert controller.getCurrentTenant(authentication([tenant: "missing"])).status == HttpStatus.NOT_FOUND
    }

    @Test
    void testGetCurrentTenantReturnsNoContentWhenUnauthenticated() {
        TenantController controller = controllerWith([filter: { SimpleFilter filter -> [] }] as Repository)

        assert controller.getCurrentTenant(null).status == HttpStatus.NO_CONTENT
    }

    @Test
    void testListTenantDelegatesToTheRepository() {
        Tenant tenant = new Tenant(id: "1", name: "Acme")
        TenantController controller = controllerWith([list: { [tenant] }] as Repository)

        assert controller.listTenant(PLATFORM_CALLER) == [tenant]
    }

    @Test
    void testGetTenantDelegatesToTheRepository() {
        Tenant tenant = new Tenant(id: "7", name: "Acme")
        TenantController controller = controllerWith([get: { String id -> id == "7" ? tenant : null }] as Repository)

        assert controller.getTenant("7", PLATFORM_CALLER).is(tenant)
    }

    @Test
    void testSaveTenantAlwaysAssignsAServerMintedGuid() {
        Tenant created = null
        TenantController controller = controllerWith([create: { Tenant tenant ->
            created = tenant
            tenant
        }] as Repository)

        controller.saveTenant(new Tenant(name: "Acme", domain: "acme.com", guid: "attacker-supplied"), PLATFORM_CALLER)

        assert created.guid != "attacker-supplied"
        assert UUID.fromString(created.guid)
    }

    @Test
    void testSaveTenantAlwaysCreatesAnUnbilledTenant() {
        Tenant created = null
        TenantController controller = controllerWith([create: { Tenant tenant ->
            created = tenant
            tenant
        }] as Repository)

        controller.saveTenant(new Tenant(name: "Sandbox", domain: "sandbox.test", billingMode: "SUBSCRIPTION"), PLATFORM_CALLER)

        assert created.billingMode == TenantBillingMode.UNBILLED
    }

    @Test
    void testSaveTenantAlwaysCreatesAnActiveTenant() {
        Tenant created = null
        TenantController controller = controllerWith([create: { Tenant tenant ->
            created = tenant
            tenant
        }] as Repository)

        controller.saveTenant(new Tenant(name: "Sandbox", domain: "sandbox.test", status: "SUSPENDED"), PLATFORM_CALLER)

        assert created.status == TenantStatus.ACTIVE
    }

    @Test
    void testRemoveTenantDelegatesToTheRepository() {
        Tenant tenant = new Tenant(id: "9")
        TenantController controller = controllerWith([delete: { String id -> id == "9" ? tenant : null }] as Repository)

        assert controller.removeTenant("9", PLATFORM_CALLER).is(tenant)
    }
}

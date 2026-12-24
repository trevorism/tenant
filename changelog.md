## 1.8.0

Use micronaut-utility-beans 3.0.3 (micronaut-security-utils 4.1.0): a request whose token arrives while a cold instance
is still loading the published key set waits for it instead of being rejected with 401. Start from a JDK AOT cache
trained at deploy time and compile with C1 only, so a cold instance is ready in about half the time without a burst of
compilation memory.

## 1.7.0

Use micronaut-utility-beans 3.0.2 and secure-http-utils 3.4.0: an app token is fetched once per process, shared by
concurrent callers, and refreshed a minute before it expires, so the acceptance suite mints one token per run instead of
one per scenario.

## 1.6.0

Upgrade to Micronaut platform 5.2.11 and Gradle 9.9.4, and run controllers on virtual threads
(`thread-selection: AUTO`), so a slow downstream call no longer holds up other requests on the instance. Libraries
aligned with the platform: micronaut-utility-beans 3.0.1.

## 1.5.0

Trust only auth's published key set for access tokens (micronaut-utility-beans 3.0.0): tokens signed with the former
shared HS512 key are refused, and the key set loads at startup and refreshes in the background, so requests never fetch
keys themselves.

## 1.4.0

Verify access tokens with the shared `TokenVerifier` (micronaut-utility-beans 2.3.0): RS256 tokens signed by a key in
auth's published key set are accepted alongside legacy HS512 tokens, which still need `signingKey`.

## 1.3.1

Limit the platform routes to callers outside any tenant: listing, reading, creating and deleting tenants, deleting a
tenant request, and reconciling subscriptions. A tenant app's token is refused with 403.

## 1.3.0

Allow for subscribed tenants to query stripe for their subscription status and billing history.

## 1.2.0

Handle google/microsoft based logins for subscribed tenants as an error for now.

## 1.1.0

Give a lapsed subscription a seven day grace period before its tenant is suspended, and let the
scheduler reach entitlement reconciliation with its internal token.

## 1.0.0

Tie tenant creation to billing. Tenants now carry a billing mode and an active/suspended status,
and entitlement reconciliation suspends the tenant record alongside its administrator.

## 0.5.0

Include versioning plugin, add a /me endpoint.

## 0.4.0

Upgrade micronaut to 5.0.0, dependencies to latest versions. Upgrade to java 25, Gradle 9.5.1.

## 0.3.0

Upgrade micronaut, dependencies to latest versions. Upgrade to java 21.

## 0.2.0

Upgrade micronaut, dependencies to latest versions

## 0.1.0

Initial implementation
